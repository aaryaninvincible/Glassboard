package com.aaryaninvincible.glassboard.ui.keyboard

import android.graphics.Movie
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Small Giphy client for the keyboard's Sticker panel: trending and search for both stickers and
 * GIFs. Uses the supplied Glassboard public key and Android's built-in HTTP + JSON APIs so no
 * extra dependency is needed. GIFs are downloaded only when tapped or previewed in the panel.
 */
internal object GiphyStickers {
  const val API_KEY = "jbzfFsThPIRa3QPpzzD7z3C5tdJoAmhY"
  private const val BASE = "https://api.giphy.com/v1"
  private const val RATING = "pg-13"
  const val KIND_STICKERS = 0
  const val KIND_GIFS = 1

  private val movieCache = object : LruCache<String, Movie>(40) {}

  data class Sticker(
    val id: String,
    val title: String,
    /** Small looping 200px GIF used for the animated tile preview. */
    val previewUrl: String,
    /** Compact GIF that gets downloaded and inserted when tapped. */
    val gifUrl: String,
  )

  suspend fun fetch(kind: Int, query: String, limit: Int = 18): List<Sticker> =
    withContext(Dispatchers.IO) {
      try {
        val type = if (kind == KIND_GIFS) "gifs" else "stickers"
        val q = query.trim()
        val action = if (q.isEmpty()) "trending" else "search"
        val url =
          buildString {
            append("$BASE/$type/$action?api_key=$API_KEY&limit=$limit&rating=$RATING&lang=en")
            if (q.isNotEmpty()) append("&q=").append(URLEncoder.encode(q, "UTF-8"))
          }
        val root = JSONObject(String(get(URL(url)), Charsets.UTF_8))
        val data = root.optJSONArray("data") ?: return@withContext emptyList()
        val result = ArrayList<Sticker>()
        for (i in 0 until data.length()) {
          val item = data.optJSONObject(i) ?: continue
          val images = item.optJSONObject("images") ?: continue
          val preview =
            images
              .optJSONObject("fixed_width")
              ?.optString("url")
              .orEmpty()
              .ifBlank { images.optJSONObject("fixed_height")?.optString("url").orEmpty() }
              .ifBlank { images.optJSONObject("downsized")?.optString("url").orEmpty() }
          val media =
            images
              .optJSONObject("fixed_width_downsampled")
              ?.optString("url")
              .orEmpty()
              .ifBlank { images.optJSONObject("fixed_width")?.optString("url").orEmpty() }
              .ifBlank { images.optJSONObject("original")?.optString("url").orEmpty() }
          if (preview.isNotBlank() && media.isNotBlank()) {
            val id = item.optString("id").ifBlank { preview.hashCode().toString() }
            result.add(Sticker(id, item.optString("title"), preview, media))
          }
        }
        result
      } catch (t: Throwable) {
        emptyList()
      }
    }

  /** Decodes a preview GIF into a hardware-independent [Movie] and caches it in memory. */
  suspend fun loadMovie(url: String): Movie? {
    movieCache.get(url)?.let { return it }
    return withContext(Dispatchers.IO) {
      runCatching {
          val bytes = get(URL(url))
          Movie.decodeByteArray(bytes, 0, bytes.size)
        }
        .getOrNull()
        ?.also { movieCache.put(url, it) }
    }
  }

  suspend fun download(sticker: Sticker, dir: File): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        dir.mkdirs()
        val safeId = sticker.id.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "sticker" }
        val file = File(dir, "giphy_$safeId.gif")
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
        readTimeout = 9000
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
