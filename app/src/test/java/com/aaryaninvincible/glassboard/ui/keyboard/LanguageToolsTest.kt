package com.aaryaninvincible.glassboard.ui.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageToolsTest {
  @Test
  fun englishUsesQwertyAndFrenchUsesAzerty() {
    val english = KeyboardLayouts.rowsFor(Panel.LETTERS, language = 0).first().keys.joinToString("") { it.output }
    val french = KeyboardLayouts.rowsFor(Panel.LETTERS, language = 2).first().keys.joinToString("") { it.output }
    assertEquals("qwertyuiop", english)
    assertEquals("azertyuiop", french)
  }

  @Test
  fun russianAndHindiHaveNativeLayouts() {
    val russian = KeyboardLayouts.rowsFor(Panel.LETTERS, language = 6).first().keys.joinToString("") { it.output }
    val hindi = KeyboardLayouts.rowsFor(Panel.LETTERS, language = 7).first().keys.joinToString("") { it.output }
    assertEquals("йцукенгшщзхъ", russian)
    assertEquals("ौैाीूबहगदज", hindi)
  }

  @Test
  fun languageCycleWrapsBothWays() {
    assertEquals(0, Languages.cycle(Languages.ALL.lastIndex, 1))
    assertEquals(Languages.ALL.lastIndex, Languages.cycle(0, -1))
  }

  @Test
  fun phrasesTranslateBothDirections() {
    assertEquals("gracias", TranslatorData.translate("thank you", 0, 1))
    assertEquals("thank you", TranslatorData.translate("gracias", 1, 0))
    assertEquals("Buenos días", TranslatorData.translate("Good morning", 0, 1))
    assertEquals("नमस्ते", TranslatorData.translate("hello", 0, 7))
    assertEquals("hello", TranslatorData.translate("नमस्ते", 7, 0))
  }

  @Test
  fun greedyWordByWordKeepsUnknownWords() {
    assertEquals("gracias amigo", TranslatorData.translate("thank you friend", 0, 1))
    assertEquals("qwerty zyx", TranslatorData.translate("qwerty zyx", 0, 1))
    assertEquals("thank you", TranslatorData.translate("thank you", 0, 0))
  }

  @Test
  fun nonEnglishSuggestionsComeFromPhrasebook() {
    val dutchLike = TranslatorData.suggestions(2, "bo")
    assertTrue(dutchLike.contains("bonjour"))
    assertTrue(TranslatorData.suggestions(0, "bo").isEmpty())
  }
}
