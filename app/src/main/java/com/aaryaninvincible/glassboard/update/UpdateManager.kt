package com.aaryaninvincible.glassboard.update

import android.app.Application
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import com.aaryaninvincible.glassboard.IntegrityGuard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.security.MessageDigest

/** One published GitHub release that carries an installable APK asset. */
data class ReleaseInfo(
  val tagName: String,
  val versionName: String,
  val apkName: String,
  val apkUrl: String,
  val apkSize: Long,
  val notes: String,
  val releaseUrl: String,
)

enum class UpdatePhase {
  IDLE,
  CHECKING,
  UP_TO_DATE,
  AVAILABLE,
  DOWNLOADING,
  VERIFYING,
  READY_TO_INSTALL,
  NEEDS_PERMISSION,
  ERROR,
}

data class UpdateState(
  val phase: UpdatePhase = UpdatePhase.IDLE,
  val info: ReleaseInfo? = null,
  val progress: Int = -1,
  val message: String? = null,
  val lastCheckedAt: Long = 0L,
  val hasUpdate: Boolean = false,
)

/** Compact text model rendered as the slim update strip on the keyboard (and its floating pill). */
data class UpdateBanner(
  val title: String,
  val subtitle: String,
  val progress: Int = -1,
  val busy: Boolean = false,
)

fun UpdateState.toBanner(): UpdateBanner? {
  val version = info?.versionName ?: return null
  if (!hasUpdate) return null
  return when (phase) {
    UpdatePhase.DOWNLOADING ->
      UpdateBanner(
        title = "Updating to v$version",
        subtitle = if (progress in 0..100) "Downloading $progress%" else "Downloading…",
        progress = progress,
        busy = true,
      )
    UpdatePhase.VERIFYING ->
      UpdateBanner(title = "Updating to v$version", subtitle = "Verifying signature…", busy = true)
    UpdatePhase.READY_TO_INSTALL ->
      UpdateBanner(title = "Update v$version ready", subtitle = "Tap to open installer", progress = 100)
    UpdatePhase.NEEDS_PERMISSION ->
      UpdateBanner(title = "Update v$version", subtitle = "Allow installs · tap to continue")
    UpdatePhase.ERROR ->
      UpdateBanner(title = "Update v$version", subtitle = "Tap to retry")
    else ->
      UpdateBanner(title = "Update v$version", subtitle = "GitHub release · tap to update")
  }
}

/**
 * Checks GitHub Releases for a newer Glassboard build, downloads the release APK over HTTPS and
 * hands it to the system installer after verifying the package name, version and signing
 * certificate. This is the only code in the app that touches the network; no user data is sent.
 */
object UpdateManager {
  private const val API_LATEST = "https://api.github.com/repos/${UpdatePolicy.REPO}/releases/latest"
  private const val PREFS = "glassboard_updates"
  private const val CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L
  private const val MAX_APK_BYTES = 60L * 1024L * 1024L
  private const val MAX_API_BYTES = 512 * 1024
  private const val MAX_NOTES_CHARS = 1400
  private const val MAX_REDIRECTS = 5

  private const val KEY_LAST_CHECKED = "last_checked"
  private const val KEY_TAG = "release_tag"
  private const val KEY_VERSION = "release_version"
  private const val KEY_APK_NAME = "release_apk_name"
  private const val KEY_APK_URL = "release_apk_url"
  private const val KEY_APK_SIZE = "release_apk_size"
  private const val KEY_NOTES = "release_notes"
  private const val KEY_RELEASE_URL = "release_url"

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val lock = Any()
  private val mainHandler = Handler(Looper.getMainLooper())

  private val _state = MutableStateFlow(UpdateState())
  val state: StateFlow<UpdateState> = _state.asStateFlow()

  @Volatile private var appContext: Context? = null
  private var loaded = false
  private var checking = false
  private var updating = false
  private var pendingAutoUpdate = false

  private class UpdateException(message: String) : Exception(message)

  private sealed interface FetchResult {
    data class Release(val info: ReleaseInfo) : FetchResult
    data class NoApk(val tagName: String) : FetchResult
    data object NoRelease : FetchResult
  }

  internal sealed interface ParsedRelease {
    data class Ok(val info: ReleaseInfo) : ParsedRelease
    data class NoApk(val tagName: String) : ParsedRelease
    data object Invalid : ParsedRelease
  }

  /** Reads the installed Glassboard version from the package manager (single source of truth). */
  fun currentVersionName(context: Context): String {
    val app = context.applicationContext
    return runCatching {
      @Suppress("DEPRECATION")
      app.packageManager.getPackageInfo(app.packageName, 0).versionName
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: "0"
  }

  private fun currentVersionCode(context: Context): Long {
    val app = context.applicationContext
    return runCatching {
      val info = app.packageManager.getPackageInfo(app.packageName, 0)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else {
        @Suppress("DEPRECATION") info.versionCode.toLong()
      }
    }.getOrDefault(0L)
  }

  private fun init(context: Context): Context {
    val app = context.applicationContext
    appContext = app
    if (!loaded) {
      synchronized(lock) {
        if (!loaded) {
          loadCache(app)
          loaded = true
        }
      }
    }
    return app
  }

  /** Called from Application.onCreate: restores the cached update state and checks if stale. */
  fun checkIfStale(context: Context) {
    val app = init(context)
    val last = _state.value.lastCheckedAt
    val now = System.currentTimeMillis()
    if (last > 0L && now - last in 0 until CHECK_INTERVAL_MS) return
    checkNow(app)
  }

  /** Asks GitHub for the latest release. Safe to call from any thread; network runs off the UI. */
  fun checkNow(context: Context) {
    val app = init(context)
    synchronized(lock) {
      if (checking || updating) return
      checking = true
    }
    scope.launch {
      try {
        doCheck(app)
      } finally {
        synchronized(lock) { checking = false }
        maybeContinuePendingUpdate(app)
      }
    }
  }

  /**
   * Starts (or resumes) installing the available update. Downloads only from the official GitHub
   * release, verifies its signature, then opens the system installer. When the "install unknown
   * apps" permission is missing, opens that settings page and resumes automatically on return.
   */
  fun startUpdate(context: Context) {
    val app = init(context)
    var openSettings = false
    var infoToInstall: ReleaseInfo? = null
    var needCheck = false
    synchronized(lock) {
      if (updating) return
      val current = _state.value
      val info = current.info
      if (current.hasUpdate && info != null) {
        if (!canInstallPackages(app)) {
          _state.value = current.copy(phase = UpdatePhase.NEEDS_PERMISSION, message = null)
          openSettings = true
        } else {
          infoToInstall = info
        }
      } else {
        pendingAutoUpdate = true
        if (!checking) needCheck = true
      }
    }
    when {
      openSettings -> openInstallPermissionSettings(app)
      infoToInstall != null -> beginUpdate(app, infoToInstall!!)
      needCheck -> checkNow(app)
    }
  }

  /** Re-arms a paused update after the user returns from the install-permission or installer UI. */
  fun resumePending(context: Context) {
    val app = init(context)
    val resume =
      synchronized(lock) {
        _state.value.phase == UpdatePhase.NEEDS_PERMISSION && canInstallPackages(app)
      }
    if (resume) startUpdate(app)
  }

  fun canInstallPackages(context: Context): Boolean {
    val app = context.applicationContext
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      runCatching { app.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
    } else {
      true
    }
  }

  fun openInstallPermissionSettings(context: Context) {
    val app = context.applicationContext
    val intent =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${app.packageName}"))
      } else {
        Intent(Settings.ACTION_SECURITY_SETTINGS)
      }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { app.startActivity(intent) }.onFailure {
      _state.update { it.copy(phase = UpdatePhase.ERROR, message = "Couldn't open install settings.") }
    }
  }

  private fun maybeContinuePendingUpdate(app: Context) {
    val shouldStart =
      synchronized(lock) {
        if (!pendingAutoUpdate || checking || updating) return
        pendingAutoUpdate = false
        _state.value.hasUpdate
      }
    if (shouldStart) startUpdate(app)
  }

  private fun loadCache(context: Context) {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val last = prefs.getLong(KEY_LAST_CHECKED, 0L)
    val tag = prefs.getString(KEY_TAG, null)
    val version = prefs.getString(KEY_VERSION, null)
    val apkUrl = prefs.getString(KEY_APK_URL, null)
    val cached =
      if (!tag.isNullOrBlank() && !version.isNullOrBlank() && !apkUrl.isNullOrBlank()) {
        ReleaseInfo(
          tagName = tag,
          versionName = version,
          apkName = prefs.getString(KEY_APK_NAME, null).orEmpty(),
          apkUrl = apkUrl,
          apkSize = prefs.getLong(KEY_APK_SIZE, 0L),
          notes = prefs.getString(KEY_NOTES, null).orEmpty(),
          releaseUrl = prefs.getString(KEY_RELEASE_URL, null) ?: UpdatePolicy.RELEASES_PAGE,
        )
      } else {
        null
      }
    val newer = cached != null && UpdatePolicy.isNewer(cached.tagName, currentVersionName(context))
    if (cached != null && !newer) {
      clearCachedInfo(prefs)
      runCatching { updatesDir(context).deleteRecursively() }
    }
    _state.value =
      UpdateState(
        phase = if (newer) UpdatePhase.AVAILABLE else UpdatePhase.IDLE,
        info = if (newer) cached else null,
        lastCheckedAt = last,
        hasUpdate = newer,
      )
  }

  private fun persistInfo(context: Context, info: ReleaseInfo, now: Long) {
    context
      .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
      .edit()
      .putLong(KEY_LAST_CHECKED, now)
      .putString(KEY_TAG, info.tagName)
      .putString(KEY_VERSION, info.versionName)
      .putString(KEY_APK_NAME, info.apkName)
      .putString(KEY_APK_URL, info.apkUrl)
      .putLong(KEY_APK_SIZE, info.apkSize)
      .putString(KEY_NOTES, info.notes)
      .putString(KEY_RELEASE_URL, info.releaseUrl)
      .apply()
  }

  private fun persistNoUpdate(context: Context, now: Long) {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    clearCachedInfo(prefs)
    prefs.edit().putLong(KEY_LAST_CHECKED, now).apply()
  }

  private fun clearCachedInfo(prefs: android.content.SharedPreferences) {
    prefs
      .edit()
      .remove(KEY_TAG)
      .remove(KEY_VERSION)
      .remove(KEY_APK_NAME)
      .remove(KEY_APK_URL)
      .remove(KEY_APK_SIZE)
      .remove(KEY_NOTES)
      .remove(KEY_RELEASE_URL)
      .apply()
  }

  private suspend fun doCheck(context: Context) {
    val previous = _state.value
    synchronized(lock) {
      if (updating) return
      _state.value = previous.copy(phase = UpdatePhase.CHECKING, message = null)
    }
    try {
      val result = fetchLatest(context)
      synchronized(lock) {
        if (updating) return
        val now = System.currentTimeMillis()
        when (result) {
          is FetchResult.Release -> {
            val newer = UpdatePolicy.isNewer(result.info.tagName, currentVersionName(context))
            if (newer) {
              persistInfo(context, result.info, now)
              _state.value =
                UpdateState(
                  phase = UpdatePhase.AVAILABLE,
                  info = result.info,
                  lastCheckedAt = now,
                  hasUpdate = true,
                )
            } else {
              persistNoUpdate(context, now)
              runCatching { updatesDir(context).deleteRecursively() }
              _state.value =
                UpdateState(
                  phase = UpdatePhase.UP_TO_DATE,
                  lastCheckedAt = now,
                  hasUpdate = false,
                )
            }
          }
          FetchResult.NoRelease -> {
            persistNoUpdate(context, now)
            runCatching { updatesDir(context).deleteRecursively() }
            _state.value =
              UpdateState(
                phase = UpdatePhase.UP_TO_DATE,
                message = "No releases published yet.",
                lastCheckedAt = now,
                hasUpdate = false,
              )
          }
          is FetchResult.NoApk -> {
            persistNoUpdate(context, now)
            _state.value =
              UpdateState(
                phase = UpdatePhase.ERROR,
                message = "Release ${result.tagName} has no APK attached yet.",
                lastCheckedAt = now,
                hasUpdate = false,
              )
          }
        }
      }
    } catch (t: Throwable) {
      synchronized(lock) {
        if (!updating) {
          _state.update {
            it.copy(phase = UpdatePhase.ERROR, progress = -1, message = friendlyMessage(t))
          }
        }
      }
    }
  }

  private fun fetchLatest(context: Context): FetchResult {
    val conn = (URL(API_LATEST).openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"
      connectTimeout = 9000
      readTimeout = 11000
      instanceFollowRedirects = false
      setRequestProperty("Accept", "application/vnd.github+json")
      setRequestProperty("User-Agent", "Glassboard/${currentVersionName(context)} (Android)")
      setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
    }
    try {
      val code = conn.responseCode
      if (code == HttpURLConnection.HTTP_NOT_FOUND) return FetchResult.NoRelease
      if (code == 403 || code == 429) throw UpdateException("GitHub rate limit reached. Try again later.")
      if (code != HttpURLConnection.HTTP_OK) throw UpdateException("GitHub returned HTTP $code.")
      val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
        val out = StringBuilder()
        val buffer = CharArray(4096)
        var total = 0
        while (true) {
          val read = reader.read(buffer)
          if (read < 0) break
          total += read
          if (total > MAX_API_BYTES) break
          out.append(buffer, 0, read)
        }
        out.toString()
      }
      return when (val parsed = parseLatestRelease(body)) {
        is ParsedRelease.Ok -> FetchResult.Release(parsed.info)
        is ParsedRelease.NoApk -> FetchResult.NoApk(parsed.tagName)
        ParsedRelease.Invalid -> throw UpdateException("GitHub returned an unexpected release format.")
      }
    } finally {
      conn.disconnect()
    }
  }

  private fun beginUpdate(context: Context, info: ReleaseInfo) {
    synchronized(lock) {
      if (updating) return
      updating = true
      _state.update {
        it.copy(
          phase = UpdatePhase.DOWNLOADING,
          info = info,
          hasUpdate = true,
          progress = 0,
          message = null,
        )
      }
    }
    scope.launch {
      val dir = updatesDir(context)
      val target = File(dir, "glassboard-${info.versionName}.apk")
      val part = File(dir, target.name + ".part")
      try {
        if (!dir.exists()) dir.mkdirs()
        dir.listFiles()?.forEach { file ->
          if (file.name != target.name && file.name != part.name) runCatching { file.delete() }
        }
        if (!target.exists() || target.length() == 0L) {
          downloadTo(context, info, part, target)
        }
        synchronized(lock) {
          _state.update {
            if (it.phase == UpdatePhase.DOWNLOADING) it.copy(phase = UpdatePhase.VERIFYING, progress = 100)
            else it
          }
        }
        verifyApkOrThrow(context, target)
        val opened = withContext(Dispatchers.Main.immediate) { launchInstaller(context, target) }
        synchronized(lock) {
          updating = false
          _state.update {
            if (opened) {
              it.copy(
                phase = UpdatePhase.READY_TO_INSTALL,
                progress = 100,
                message = "Installer opened. Confirm to finish updating.",
              )
            } else {
              it.copy(
                phase = UpdatePhase.ERROR,
                progress = -1,
                message = "Couldn't open the system installer. Tap to try again.",
              )
            }
          }
        }
      } catch (e: CancellationException) {
        synchronized(lock) { updating = false }
        throw e
      } catch (t: Throwable) {
        runCatching { target.delete() }
        runCatching { part.delete() }
        synchronized(lock) {
          updating = false
          _state.update {
            it.copy(phase = UpdatePhase.ERROR, progress = -1, message = friendlyMessage(t))
          }
        }
      }
    }
  }

  private fun downloadTo(context: Context, info: ReleaseInfo, part: File, target: File) {
    var current = URL(info.apkUrl)
    var redirects = 0
    while (true) {
      val allowed =
        if (redirects == 0) UpdatePolicy.isAllowedDownloadUrl(current.toString())
        else UpdatePolicy.isAllowedRedirectUrl(current.toString())
      if (!allowed) throw UpdateException("Update download link is not an official GitHub release URL.")
      val conn = (current.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12000
        readTimeout = 30000
        instanceFollowRedirects = false
        setRequestProperty("Accept", "application/octet-stream")
        setRequestProperty("User-Agent", "Glassboard/${currentVersionName(context)} (Android)")
      }
      try {
        val code = conn.responseCode
        if (code in 300..399) {
          if (++redirects > MAX_REDIRECTS) throw UpdateException("Too many redirects while downloading the update.")
          val location = conn.getHeaderField("Location") ?: throw UpdateException("GitHub sent an empty redirect.")
          current = URL(current, location)
          continue
        }
        if (code != HttpURLConnection.HTTP_OK) throw UpdateException("Download failed (HTTP $code).")
        val total = conn.contentLengthLong.takeIf { it > 0L } ?: info.apkSize
        if (total > MAX_APK_BYTES) throw UpdateException("Update file is larger than expected.")
        var downloaded = 0L
        var lastPercent = -1
        val buffer = ByteArray(16 * 1024)
        conn.inputStream.use { input ->
          FileOutputStream(part).use { out ->
            while (true) {
              val read = input.read(buffer)
              if (read < 0) break
              downloaded += read
              if (downloaded > MAX_APK_BYTES) throw UpdateException("Update file is too large.")
              out.write(buffer, 0, read)
              if (total > 0L) {
                val percent = ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                if (percent != lastPercent) {
                  lastPercent = percent
                  _state.update { state ->
                    if (state.phase == UpdatePhase.DOWNLOADING) state.copy(progress = percent) else state
                  }
                }
              }
            }
            out.fd.sync()
          }
        }
        if (downloaded <= 0L) throw UpdateException("Downloaded update file is empty.")
        if (target.exists()) target.delete()
        if (!part.renameTo(target)) {
          part.copyTo(target, overwrite = true)
          part.delete()
        }
        return
      } catch (t: Throwable) {
        runCatching { part.delete() }
        throw t
      } finally {
        conn.disconnect()
      }
    }
  }

  private fun verifyApkOrThrow(context: Context, file: File) {
    if (!file.isFile || file.length() <= 0L) throw UpdateException("Downloaded update file is missing.")
    val pm = context.packageManager
    val flags =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES
      else {
        @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
      }
    val archive =
      pm.getPackageArchiveInfo(file.absolutePath, flags) ?: throw UpdateException("Downloaded file isn't a valid APK.")
    if (archive.packageName != context.packageName) throw UpdateException("Downloaded APK is for a different app.")
    val archiveCode =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) archive.longVersionCode
      else {
        @Suppress("DEPRECATION") archive.versionCode.toLong()
      }
    if (archiveCode <= currentVersionCode(context)) {
      throw UpdateException("Downloaded APK is not newer than the installed app.")
    }
    val hostDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    val expected =
      if (hostDebuggable) installedSignerDigests(context)
      else setOf(IntegrityGuard.RELEASE_CERT_SHA256)
    val actual = archiveSignerDigests(archive)
    if (expected.isEmpty() || actual.isEmpty() || actual.intersect(expected).isEmpty()) {
      throw UpdateException("Update signature check failed. Install only official Glassboard releases.")
    }
  }

  private fun archiveSignerDigests(info: PackageInfo): Set<String> =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val signing = info.signingInfo ?: return emptySet()
        val signatures =
          if (signing.hasMultipleSigners()) signing.apkContentsSigners else signing.signingCertificateHistory
        signatures.orEmpty().map { sha256(it.toByteArray()) }.toSet()
      } else {
        @Suppress("DEPRECATION")
        info.signatures.orEmpty().map { sha256(it.toByteArray()) }.toSet()
      }
    }.getOrDefault(emptySet())

  private fun installedSignerDigests(context: Context): Set<String> =
    runCatching {
      val pm = context.packageManager
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        archiveSignerDigests(pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES))
      } else {
        @Suppress("DEPRECATION")
        archiveSignerDigests(pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES))
      }
    }.getOrDefault(emptySet())

  private fun launchInstaller(context: Context, file: File): Boolean =
    runCatching {
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
      val intent =
        Intent(Intent.ACTION_VIEW)
          .setDataAndType(uri, "application/vnd.android.package-archive")
          .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
      intent.clipData = ClipData.newRawUri("Glassboard update", uri)
      context.startActivity(intent)
      true
    }.getOrDefault(false)

  private fun updatesDir(context: Context): File = File(context.cacheDir, "updates")

  private fun sha256(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    val out = StringBuilder(digest.size * 2)
    for (b in digest) {
      val v = b.toInt() and 0xFF
      out.append("0123456789abcdef"[v ushr 4]).append("0123456789abcdef"[v and 0x0F])
    }
    return out.toString()
  }

  private fun friendlyMessage(t: Throwable): String =
    when (t) {
      is UpdateException -> t.message ?: "Update failed."
      is UnknownHostException -> "No connection. Check your network and try again."
      is SocketTimeoutException -> "GitHub took too long to respond. Try again."
      is IOException -> "Network problem while contacting GitHub. Try again."
      else -> "Update failed. Try again."
    }

  /** Parses the GitHub `/releases/latest` response, ignoring draft/prerelease entries. */
  internal fun parseLatestRelease(json: String): ParsedRelease {
    val root = runCatching { JSONObject(json) }.getOrNull() ?: return ParsedRelease.Invalid
    if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) return ParsedRelease.Invalid
    val tag = root.optString("tag_name").trim()
    val version = UpdatePolicy.normalizeVersion(tag) ?: return ParsedRelease.Invalid
    val assetsJson = root.optJSONArray("assets")
    val assets = mutableListOf<UpdatePolicy.ApkAsset>()
    if (assetsJson != null) {
      for (i in 0 until assetsJson.length()) {
        val asset = assetsJson.optJSONObject(i) ?: continue
        val name = asset.optString("name")
        val url = asset.optString("browser_download_url")
        if (name.isNotEmpty() && url.isNotEmpty()) {
          assets += UpdatePolicy.ApkAsset(name, url, asset.optLong("size", 0L))
        }
      }
    }
    val apk = UpdatePolicy.selectApk(assets, tag) ?: return ParsedRelease.NoApk(tag)
    val notes = root.optString("body").trim().take(MAX_NOTES_CHARS)
    val htmlUrl = root.optString("html_url")
    val releaseUrl =
      if (htmlUrl.startsWith("https://github.com/")) htmlUrl else UpdatePolicy.RELEASES_PAGE
    return ParsedRelease.Ok(
      ReleaseInfo(
        tagName = tag,
        versionName = version,
        apkName = apk.name,
        apkUrl = apk.url,
        apkSize = apk.size,
        notes = notes,
        releaseUrl = releaseUrl,
      )
    )
  }
}
