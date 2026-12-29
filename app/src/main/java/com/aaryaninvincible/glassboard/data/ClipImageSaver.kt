package com.aaryaninvincible.glassboard.data

import android.content.ClipDescription
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Saves clipboard screenshots into app-private storage as downsized JPEGs so the clipboard vault
 * can show thumbnails and paste them back. Used by both the IME and the in-app preview.
 */
object ClipImageSaver {
  const val MAX_STORED_IMAGES = 24

  fun isImageClip(context: Context, mimeType: String?, description: ClipDescription, uri: Uri): Boolean {
    if (mimeType?.startsWith("image/") == true) return true
    if (description.hasMimeType("image/*")) return true
    if (mimeType != null) return false
    val label = description.label?.toString()?.lowercase().orEmpty()
    if (label.contains("screenshot") || label.contains("image") || label.contains("photo")) return true
    // Some screenshot providers leave the MIME blank; sniff the first bytes for PNG / JPEG magic.
    return runCatching {
      context.contentResolver.openInputStream(uri)?.use { input ->
        val head = ByteArray(4)
        if (input.read(head) < 4) return@use false
        val png = head[0] == 0x89.toByte() && head[1] == 0x50.toByte() && head[2] == 0x4E.toByte() && head[3] == 0x47.toByte()
        val jpg = head[0] == 0xFF.toByte() && head[1] == 0xD8.toByte()
        png || jpg
      } ?: false
    }.getOrDefault(false)
  }

  /** Copies the clipboard image into `filesDir/clips` as a downsized JPEG and returns its path. */
  fun save(context: Context, uri: Uri): String? =
    runCatching {
      val dir = File(context.filesDir, "clips").apply { mkdirs() }
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
      var sample = 1
      while (bounds.outWidth / sample > 1440 || bounds.outHeight / sample > 1440) sample *= 2
      val opts = BitmapFactory.Options().apply { inSampleSize = sample }
      val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
      val file = File(dir, "clip_${System.currentTimeMillis()}.jpg")
      val ok =
        runCatching {
          FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out) }
        }.getOrDefault(false)
      bitmap.recycle()
      if (!ok || !file.exists() || file.length() == 0L) {
        file.delete()
        null
      } else {
        dir.listFiles()
          ?.filter { it.name.startsWith("clip_") && it.name.endsWith(".jpg") }
          ?.sortedByDescending { it.lastModified() }
          ?.drop(MAX_STORED_IMAGES)
          ?.forEach { it.delete() }
        file.absolutePath
      }
    }.getOrNull()
}
