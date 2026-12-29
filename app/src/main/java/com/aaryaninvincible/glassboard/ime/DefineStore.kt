package com.aaryaninvincible.glassboard.ime

import android.content.Context
import java.util.Locale

/** One dictionary sense: part of speech ("noun", "verb", ...) and a short offline definition. */
data class WordSense(
  val word: String,
  val partOfSpeech: String,
  val definition: String,
)

/**
 * Offline dictionary backed by a bundled `defs.tsv` asset (derived from the public-domain WordNet
 * database). Loaded lazily on a background thread the first time a definition is requested.
 */
class DefineStore private constructor(context: Context) {
  private val appContext = context.applicationContext

  @Volatile private var entries: Map<String, List<WordSense>>? = null

  val isLoaded: Boolean get() = entries != null

  /** Loads the bundled dictionary if needed; safe to call from any thread. */
  fun preload() {
    load()
  }

  fun lookup(raw: String): List<WordSense> {
    val word = normalize(raw)
    if (word.isEmpty()) return emptyList()
    val map = load()
    map[word]?.let { return it }
    for (candidate in fallbacks(word)) {
      map[candidate]?.let { senses -> return senses.map { it.copy(word = candidate) } }
    }
    return emptyList()
  }

  private fun load(): Map<String, List<WordSense>> {
    entries?.let { return it }
    synchronized(this) {
      entries?.let { return it }
      val built = LinkedHashMap<String, MutableList<WordSense>>()
      runCatching {
        appContext.assets.open("defs.tsv").bufferedReader().useLines { lines ->
          lines.forEach { line ->
            val t1 = line.indexOf('\t')
            if (t1 <= 0) return@forEach
            val t2 = line.indexOf('\t', t1 + 1)
            if (t2 <= t1) return@forEach
            val word = line.substring(0, t1)
            val pos = when (line.substring(t1 + 1, t2)) {
              "n" -> "noun"
              "v" -> "verb"
              "a" -> "adjective"
              "r" -> "adverb"
              else -> "word"
            }
            val definition = line.substring(t2 + 1).trim()
            if (definition.isNotEmpty()) {
              built.getOrPut(word) { mutableListOf() }.add(WordSense(word, pos, definition))
            }
          }
        }
      }
      val frozen = built.mapValues { it.value.toList() }
      entries = frozen
      return frozen
    }
  }

  private fun fallbacks(word: String): List<String> {
    val out = ArrayList<String>(6)
    fun add(candidate: String) {
      if (candidate.length >= 2 && candidate != word && candidate !in out) out.add(candidate)
    }
    when {
      word.endsWith("ies") && word.length > 4 -> add(word.dropLast(3) + "y")
      word.endsWith("es") && word.length > 3 -> add(word.dropLast(2))
      word.endsWith("s") && !word.endsWith("ss") -> add(word.dropLast(1))
    }
    if (word.endsWith("ing") && word.length > 5) {
      val stem = word.dropLast(3)
      add(stem)
      add(stem + "e")
    }
    if (word.endsWith("ed") && word.length > 4) {
      val stem = word.dropLast(2)
      add(stem)
      add(stem + "e")
    }
    if (word.endsWith("er") && word.length > 4) {
      add(word.dropLast(2))
      add(word.dropLast(1))
    }
    if (word.endsWith("est") && word.length > 5) add(word.dropLast(3))
    if (word.endsWith("ly") && word.length > 4) add(word.dropLast(2))
    return out
  }

  private fun normalize(raw: String): String {
    val lower = raw.trim().lowercase(Locale.ROOT)
    return buildString {
      for (ch in lower) {
        if (ch.isLetter() || ch == '\'' || ch == '-') append(ch)
        else if (isNotEmpty()) break
      }
    }.trim('\'', '-')
  }

  companion object {
    @Volatile private var instance: DefineStore? = null

    fun get(context: Context): DefineStore =
      instance ?: synchronized(this) {
        instance ?: DefineStore(context).also { instance = it }
      }
  }
}
