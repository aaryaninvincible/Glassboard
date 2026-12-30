package com.aaryaninvincible.glassboard.ui.keyboard

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Small Giphy stickers client for the keyboard's Sticker panel. Uses the supplied Glassboard
 * public key and Android's built-in HTTP + JSON APIs so no extra dependency is needed. The only
 * request made is a read-only trending list; sticker GIFs are downloaded only when tapped.
 */
internal object GiphyStickers {
  const val API_KEY = "jbzfFsThPIRa3QPpzzD7z3C5tdJoAmhY"
  private const val TRENDING = "https://api.giphy.com/v1/stickers/trending"

  data class Sticker(
    val id: String,
    val title: String,
    val previewUrl: String,
    val gifUrl: String,
  )

  suspend fun trending(limit: Int = 16): List<Sticker> =
    withContext(Dispatchers.IO) {
      try {
        val body = String(get(URL("$TRENDING?api_key=$API_KEY&limit=$limit&rating=pg-13")), Charsets.UTF_8)
        val root = JSONObject(body)
        val data = root.getJSONArray("data")
        val result = ArrayList<Sticker>()
        for (i in 0 until data.length()) {
          val item = data.getJSONObject(i)
          val images = item.optJSONObject("images")
          if (images != null) {
            val gif = images.optJSONObject("original") ?: images.optJSONObject("downsized")
            val gifUrl = gif?.optString("url").orEmpty()
            val still = images.optJSONObject("fixed_width_still") ?: images.optJSONObject("downsized_still")
            val previewUrl =
              still?.optString("url")?.takeIf { it.isNotBlank() }
                ?: images.optJSONObject("fixed_width")?.optString("url").orEmpty()
            if (gifUrl.isNotBlank() && previewUrl.isNotBlank()) {
              result.add(Sticker(item.optString("id"), item.optString("title"), previewUrl, gifUrl))
            }
          }
        }
        result
      } catch (t: Throwable) {
        emptyList()
      }
    }

  suspend fun loadPreview(url: String): ImageBitmap? =
    withContext(Dispatchers.IO) {
      runCatching {
        val bytes = get(URL(url))
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
      }.getOrNull()
    }

  suspend fun download(sticker: Sticker, dir: File): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        dir.mkdirs()
        val file = File(dir, "giphy_${sticker.id}.gif")
        if (!file.exists() || file.length() == 0L) {
          file.writeBytes(get(URL(sticker.gifUrl)))
        }
        file.absolutePath.takeIf { file.length() > 0L }
      }.getOrNull()
    }

  private fun get(url: URL): ByteArray {
    val connection =
      (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 6000
        readTimeout = 8000
        requestMethod = "GET"
        setRequestProperty("Accept", "*/*")
      }
    try {
      val code = connection.responseCode
      if (code !in 200..299) error("HTTP $code")
      return connection.inputStream.use { it.readBytes() }
    } finally {
      connection.disconnect()
    }
  }
}
