package com.aaryaninvincible.glassboard

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.widget.Toast
import java.security.MessageDigest
import kotlin.system.exitProcess

/**
 * Refuses to run a release build whose signing certificate does not match the Glassboard release
 * key. Together with R8 shrinking / obfuscation and a non-debuggable release build this makes
 * repackaged or re-signed copies (and copied code) unusable and unreadable.
 *
 * Debug builds are signed with the local debug key and are skipped.
 */
object IntegrityGuard {
  private const val EXPECTED_PACKAGE = "com.aaryaninvincible.glassboard"
  internal const val RELEASE_CERT_SHA256 =
    "d18a0c9297d5f18389db9c69898d79078157ef557543baa7efd7beef46828344"

  @Volatile private var verified = false

  fun enforce(context: Context) {
    if (verified) return
    val app = context.applicationContext
    val info = app.applicationInfo
    val debuggable = (info.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    if (debuggable) {
      verified = true
      return
    }
    if (info.packageName == EXPECTED_PACKAGE && signerDigests(app, info.packageName).contains(RELEASE_CERT_SHA256)) {
      verified = true
      return
    }
    fail(app)
  }

  private fun signerDigests(context: Context, packageName: String): Set<String> {
    val pm = context.packageManager
    return runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signing = info.signingInfo ?: return emptySet()
        val signatures =
          if (signing.hasMultipleSigners()) signing.apkContentsSigners else signing.signingCertificateHistory
        signatures.orEmpty().map { sha256(it.toByteArray()) }.toSet()
      } else {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        info.signatures.orEmpty().map { sha256(it.toByteArray()) }.toSet()
      }
    }.getOrDefault(emptySet())
  }

  private fun sha256(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    val out = StringBuilder(digest.size * 2)
    for (b in digest) {
      val v = b.toInt() and 0xFF
      out.append("0123456789abcdef"[v ushr 4]).append("0123456789abcdef"[v and 0x0F])
    }
    return out.toString()
  }

  private fun fail(context: Context) {
    runCatching { Toast.makeText(context, "Glassboard integrity check failed", Toast.LENGTH_LONG).show() }
    runCatching { Process.killProcess(Process.myPid()) }
    exitProcess(1)
  }
}
