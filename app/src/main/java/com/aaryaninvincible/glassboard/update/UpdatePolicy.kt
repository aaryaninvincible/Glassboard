package com.aaryaninvincible.glassboard.update

import java.net.URI

/**
 * Pure update rules shared by the release checker on device and the JVM unit tests: how GitHub
 * release tags are compared with the installed version, and which download hosts/APK names are
 * trusted. No Android imports so these can be exercised directly in tests.
 */
object UpdatePolicy {
  const val REPO = "aaryaninvincible/Glassboard"
  const val RELEASES_PAGE = "https://github.com/$REPO/releases"

  private val VERSION_RE = Regex("^[vV]?(\\d+(?:\\.\\d+){0,3})(?:[-+][0-9A-Za-z.-]+)?$")

  /** Normalises a release tag like `v1.3.0` or `1.3` to dotted numbers; null when unparseable. */
  fun normalizeVersion(raw: String): String? {
    val parts = parseVersion(raw) ?: return null
    val trimmed = parts.dropLastWhile { it == 0 }.ifEmpty { listOf(0) }
    return trimmed.joinToString(".")
  }

  /** Compares two version names; returns >0 when [a] is newer than [b]. Unparseable sorts lowest. */
  fun compareVersions(a: String, b: String): Int {
    val pa = parseVersion(a) ?: return if (parseVersion(b) == null) 0 else -1
    val pb = parseVersion(b) ?: return 1
    for (i in 0 until 4) {
      val diff = pa[i].compareTo(pb[i])
      if (diff != 0) return diff
    }
    return 0
  }

  fun isNewer(candidateTag: String, currentVersionName: String): Boolean =
    compareVersions(candidateTag, currentVersionName) > 0

  internal fun parseVersion(raw: String): List<Int>? {
    val match = VERSION_RE.matchEntire(raw.trim()) ?: return null
    val parts = match.groupValues[1].split('.').map { it.toIntOrNull() ?: return null }
    return List(4) { index -> parts.getOrElse(index) { 0 } }
  }

  /** The download URL published by the GitHub API must point at this repo's release downloads. */
  fun isAllowedDownloadUrl(raw: String): Boolean {
    val uri = runCatching { URI(raw) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true) || uri.userInfo != null) return false
    val host = uri.host?.lowercase() ?: return false
    val path = uri.path ?: return false
    if (host == "github.com") {
      return path.startsWith("/$REPO/releases/download/", ignoreCase = true) &&
        path.endsWith(".apk", ignoreCase = true)
    }
    return false
  }

  /** Redirects during a release asset download may only land on GitHub-controlled HTTPS hosts. */
  fun isAllowedRedirectUrl(raw: String): Boolean {
    val uri = runCatching { URI(raw) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true) || uri.userInfo != null) return false
    val host = uri.host?.lowercase() ?: return false
    return host == "github.com" || host == "githubusercontent.com" || host.endsWith(".githubusercontent.com")
  }

  data class ApkAsset(val name: String, val url: String, val size: Long)

  /** Chooses the release APK asset. Prefers the conventional release build over debug/test APKs. */
  fun selectApk(assets: List<ApkAsset>, tagName: String): ApkAsset? {
    val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) && isAllowedDownloadUrl(it.url) }
    if (apks.isEmpty()) return null
    val version = normalizeVersion(tagName)
    if (version != null) {
      apks.firstOrNull { it.name.equals("Glassboard-$version-release.apk", ignoreCase = true) }?.let { return it }
      apks.firstOrNull { it.name.contains(version, ignoreCase = true) && it.name.contains("release", ignoreCase = true) }?.let { return it }
    }
    apks.firstOrNull { it.name.contains("release", ignoreCase = true) && !it.name.contains("debug", ignoreCase = true) }?.let { return it }
    return apks.firstOrNull { !it.name.contains("debug", ignoreCase = true) } ?: apks.first()
  }
}
