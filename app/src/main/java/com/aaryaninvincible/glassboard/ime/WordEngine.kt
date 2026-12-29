package com.aaryaninvincible.glassboard.ime

import kotlin.math.abs
import kotlin.math.min

/**
 * 100% offline prediction engine: bundled frequency-ordered dictionary, a small bigram table,
 * typo corrections and the user's own learned words. No network APIs, no downloaded models.
 */
internal class WordEngine(userWords: Collection<String> = emptyList()) {
  private val dictionary = DictionaryData.words
  private val frequency = HashMap<String, Int>(dictionary.size * 2).also { map ->
    dictionary.forEachIndexed { index, word -> map[word] = index }
  }
  private val user = LinkedHashSet<String>()

  init {
    setUserWords(userWords)
  }

  fun setUserWords(words: Collection<String>) {
    user.clear()
    words.forEach { clean ->
      val w = clean.lowercase().trim()
      if (w.isNotEmpty() && w !in frequency) user.add(w)
    }
  }

  fun addUserWord(word: String) {
    val w = word.lowercase().trim()
    if (w.length in 2..24 && w !in frequency) user.add(w)
  }

  fun isKnown(word: String): Boolean {
    val lower = word.lowercase()
    return lower in frequency || lower in user
  }

  /** Returns up to [limit] prefix/fuzzy candidates for the word currently being typed. Lowercase. */
  fun suggestions(query: String, limit: Int = 3): List<String> {
    val q = query.lowercase()
    if (q.isEmpty()) return emptyList()
    val out = LinkedHashSet<String>()

    TYPO_CORRECTIONS[q]?.let { out.add(it) }

    val known = isKnown(q)
    if (known && out.size < limit) out.add(q)

    // User-learned words get priority over the bundled dictionary.
    if (out.size < limit) {
      // Copy first: calling Set.reversed() directly can bind to a Java 21 SequencedCollection method
      // when compiled on newer JDKs, which does not exist on older Android runtimes.
      for (w in user.toList().asReversed()) {
        if (w.startsWith(q) && (known || q.length >= 2 || w == q)) {
          out.add(w)
          if (out.size >= limit) break
        }
      }
    }

    if (out.size < limit) {
      for (w in dictionary) {
        if (w.startsWith(q)) {
          out.add(w)
          if (out.size >= limit) break
        }
      }
    }

    // Fuzzy matches (typos, transpositions) fill any remaining slots.
    if (out.size < limit && q.length >= 3) {
      val maxDistance = if (q.length <= 4) 1 else 2
      val candidates = ArrayList<Pair<String, Int>>()
      for (w in user) {
        if (w !in out && w.length >= 2 && abs(w.length - q.length) <= maxDistance) {
          val d = editDistance(q, w, maxDistance)
          if (d <= maxDistance) candidates.add(w to d)
        }
      }
      for (w in dictionary) {
        if (w in out) continue
        if (abs(w.length - q.length) > maxDistance) continue
        // Cheap length filter before running the DP.
        val d = editDistance(q, w, maxDistance)
        if (d <= maxDistance) candidates.add(w to d)
      }
      candidates.sortWith(compareBy<Pair<String, Int>> { it.second }.thenBy { frequency[it.first] ?: Int.MAX_VALUE })
      for ((w, _) in candidates) {
        out.add(w)
        if (out.size >= limit) break
      }
    }

    return out.take(limit)
  }

  /** Returns the correction to apply when space is pressed, or null to keep the typed word. */
  fun autoCorrect(word: String, limit: Int = 1): String? {
    val q = word.lowercase()
    if (q.isEmpty()) return null
    // Never rewrite something that is already a real word (dictionary or user-learned).
    if (isKnown(q)) return null
    // These typo-map keys are also valid English words; keep them as suggestions only.
    if (q in VALID_WORDS) return null
    TYPO_CORRECTIONS[q]?.let { return it }
    if (q.length < 3) return null
    if (!q.all { it in 'a'..'z' || it == '\'' }) return null
    val top = suggestions(q, 1).firstOrNull() ?: return null
    if (top == q || top.contains(' ') || top.contains('\'')) return null
    // Conservative: only a single-edit slip is confident enough to auto-replace. Distance-2
    // fuzzy guesses stay suggestions, never forced corrections.
    return if (editDistance(q, top, 1) <= 1) top else null
  }

  /** Offline bigram next-word prediction. Always returns up to three lowercase words. */
  fun nextWords(previous: String?): List<String> {
    val key = previous?.lowercase()?.trim { it !in 'a'..'z' && it != '\'' } ?: return DEFAULT_NEXT
    if (key.isEmpty()) return DEFAULT_NEXT
    return DictionaryData.nextWords[key]?.take(3) ?: DEFAULT_NEXT
  }

  companion object {
    private val DEFAULT_NEXT = listOf("i", "you", "the")
    private val VALID_WORDS = setOf("cant", "wont", "lets")

    /** Optimal string alignment (Damerau–Levenshtein) distance, with early exit above [limit]. */
    internal fun editDistance(a: String, b: String, limit: Int = Int.MAX_VALUE): Int {
      if (a == b) return 0
      if (abs(a.length - b.length) > limit) return limit + 1
      val n = a.length
      val m = b.length
      var prevPrev = IntArray(m + 1)
      var prev = IntArray(m + 1) { it }
      var curr = IntArray(m + 1)
      for (i in 1..n) {
        curr[0] = i
        for (j in 1..m) {
          val cost = if (a[i - 1] == b[j - 1]) 0 else 1
          var value = min(min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost)
          if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
            value = min(value, prevPrev[j - 2] + 1)
          }
          curr[j] = value
        }
        val tmp = prevPrev
        prevPrev = prev
        prev = curr
        curr = tmp
      }
      return prev[m]
    }
  }
}
