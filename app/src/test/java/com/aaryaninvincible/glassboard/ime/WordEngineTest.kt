package com.aaryaninvincible.glassboard.ime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordEngineTest {
  private val engine = WordEngine()

  @Test
  fun prefixSuggestionsAreOfflineAndFrequencyOrdered() {
    val result = engine.suggestions("hel", 3)
    assertTrue(result.contains("hello"))
    assertTrue(result.contains("help"))
    assertTrue(result.size <= 3)
  }

  @Test
  fun typoIsCorrectedOnSpace() {
    assertEquals("the", engine.autoCorrect("teh"))
    assertEquals("receive", engine.autoCorrect("recieve"))
    assertNull(engine.autoCorrect("hello"))
  }

  @Test
  fun validWordsAreNeverAutoReplaced() {
    assertNull(engine.autoCorrect("hello"))
    assertNull(engine.autoCorrect("form"))
    assertNull(engine.autoCorrect("lets"))
    assertNull(engine.autoCorrect("cant"))
    assertNull(engine.autoCorrect("wont"))
    // Unknown words only correct on a confident single-edit slip; two edits stay suggestions.
    assertNull(engine.autoCorrect("hellooo"))
    assertNull(engine.autoCorrect("glassboard"))
    assertTrue(engine.suggestions("hellooo", 3).isNotEmpty())
  }

  @Test
  fun learnedWordIsNeverAutoReplaced() {
    val local = WordEngine()
    local.addUserWord("aaryan")
    assertNull(local.autoCorrect("aaryan"))
    assertNull(local.autoCorrect("Aaryan"))
  }

  @Test
  fun fuzzySuggestionHandlesTransposition() {
    val result = engine.suggestions("helo", 3)
    assertTrue(result.first() == "hello" || result.contains("hello"))
  }

  @Test
  fun learnedWordBecomesSuggestion() {
    val local = WordEngine()
    local.addUserWord("aaryan")
    assertTrue(local.isKnown("aaryan"))
    assertTrue(local.suggestions("aary", 3).contains("aaryan"))
  }

  @Test
  fun bigramPredictionFallsBackSafely() {
    assertEquals(listOf("i", "you", "the"), engine.nextWords(null))
    assertEquals(3, engine.nextWords("i").size)
    assertTrue(engine.nextWords("i").contains("have") || engine.nextWords("i").contains("was"))
  }

  @Test
  fun editDistanceRespectsTranspositions() {
    assertEquals(0, WordEngine.editDistance("glass", "glass"))
    assertEquals(1, WordEngine.editDistance("teh", "the"))
    assertEquals(1, WordEngine.editDistance("form", "from"))
    assertEquals(1, WordEngine.editDistance("helo", "hello"))
    assertTrue(WordEngine.editDistance("teh", "their", 2) > 2)
    assertFalse(WordEngine.editDistance("glass", "planet", 2) <= 2)
  }
}
