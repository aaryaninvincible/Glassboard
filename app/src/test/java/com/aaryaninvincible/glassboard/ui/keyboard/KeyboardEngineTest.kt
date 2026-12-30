package com.aaryaninvincible.glassboard.ui.keyboard

import android.content.SharedPreferences
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import com.aaryaninvincible.glassboard.data.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardEngineTest {
  private class MemoryPrefs : SharedPreferences {
    private val values = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = values.toMutableMap()

    override fun getString(key: String, defValue: String?): String? = (values[key] as? String) ?: defValue

    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
      @Suppress("UNCHECKED_CAST") ((values[key] as? Set<String>)?.toMutableSet() ?: defValues)

    override fun getInt(key: String, defValue: Int): Int = (values[key] as? Int) ?: defValue

    override fun getLong(key: String, defValue: Long): Long = (values[key] as? Long) ?: defValue

    override fun getFloat(key: String, defValue: Float): Float = (values[key] as? Float) ?: defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean = (values[key] as? Boolean) ?: defValue

    override fun contains(key: String): Boolean = values.containsKey(key)

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    override fun edit(): SharedPreferences.Editor =
      object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private var clear = false

        override fun putString(key: String, value: String?): SharedPreferences.Editor = apply { pending[key] = value }

        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor =
          apply { pending[key] = values }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply { pending[key] = value }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply { pending[key] = value }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply { pending[key] = value }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply { pending[key] = value }

        override fun remove(key: String): SharedPreferences.Editor = apply { pending.remove(key) }

        override fun clear(): SharedPreferences.Editor = apply { clear = true }

        override fun commit(): Boolean {
          if (clear) values.clear()
          for ((key, value) in pending) {
            if (value == null) values.remove(key) else values[key] = value
          }
          return true
        }

        override fun apply() {
          commit()
        }
      }
  }

  /** Mirrors the composing-region behaviour of a real InputConnection closely enough for engine tests. */
  private class FakeEditor : EditorSession {
    var text = ""
    var cursor = 0
    private var composingStart = -1
    private var composingEnd = -1

    override fun commitText(text: String) {
      val start = if (composingStart >= 0) composingStart else cursor
      val end = if (composingStart >= 0) composingEnd else cursor
      this.text = this.text.substring(0, start) + text + this.text.substring(end)
      cursor = start + text.length
      composingStart = -1
      composingEnd = -1
    }

    override fun setComposingText(text: String) {
      val start = if (composingStart >= 0) composingStart else cursor
      val end = if (composingStart >= 0) composingEnd else cursor
      this.text = this.text.substring(0, start) + text + this.text.substring(end)
      if (text.isEmpty()) {
        cursor = start
        composingStart = -1
        composingEnd = -1
      } else {
        composingStart = start
        composingEnd = start + text.length
        cursor = composingEnd
      }
    }

    override fun finishComposingText() {
      composingStart = -1
      composingEnd = -1
    }

    override fun deleteBackwardCodePoint() {
      if (composingStart >= 0) {
        text = text.removeRange(composingStart, composingEnd)
        cursor = composingStart
        composingStart = -1
        composingEnd = -1
        return
      }
      if (cursor <= 0) return
      text = text.removeRange(cursor - 1, cursor)
      cursor--
    }

    override fun moveCursor(direction: Int) {
      cursor = (cursor + direction).coerceIn(0, text.length)
    }

    override fun performEnter() = commitText("\n")

    override fun textBeforeCursor(maxChars: Int): String {
      val end = cursor.coerceIn(0, text.length)
      return text.substring((end - maxChars).coerceAtLeast(0), end)
    }

    override fun pasteImage(path: String) = Unit
  }

  private val editor = FakeEditor()
  private val prefs = SettingsStore(MemoryPrefs(), null)
  private val engine = KeyboardEngine(prefs, editor, NoopFeedback, density = 2.5f)

  private object NoopFeedback : KeyboardFeedback {
    override fun tap(heavy: Boolean, enter: Boolean) = Unit

    override fun longPress() = Unit

    override fun openSettings() = Unit

    override fun switchKeyboard() = Unit

    override fun requestClipboardCapture() = Unit
  }

  private fun start() {
    engine.startInput(password = false, autoCaps = false, startOnSymbols = false, restarting = false)
  }

  private fun letter(ch: String): KeySpec =
    KeySpec(id = "letter_$ch", label = ch, output = ch, kind = KeyKind.LETTER, isLetter = true)

  private fun tap(key: KeySpec) {
    engine.keys.onDown(key, 100f, 100f)
    engine.keys.onRelease(key)
  }

  private fun type(text: String) {
    text.forEach { tap(letter(it.toString())) }
  }

  private fun tapSpace() {
    tap(KeySpec(id = "space", label = "space", output = " ", special = SpecialKey.SPACE, kind = KeyKind.SPACE))
  }

  private fun tapBackspace() {
    tap(KeySpec(id = "backspace", label = "backspace", output = "", special = SpecialKey.BACKSPACE, kind = KeyKind.BACKSPACE))
  }

  @Test
  fun legacyLakeStyleGetsRoundedKeysButKeepsSubsequentEdits() {
    val memory = MemoryPrefs()
    memory.edit().putString("theme", "LIQUID").putBoolean("key_box", true).apply()
    val store = SettingsStore(memory, null)
    assertEquals(275, store.settings.value.keyboardHeightDp)
    assertEquals(338, store.settings.value.copy(keyboardHeightDp = 338).withLakeTheme(GbTheme.MOONCAT).keyboardHeightDp)
    assertEquals(10, store.settings.value.cornerRadiusDp)
    assertEquals(0, store.settings.value.keyFont)
    store.update { it.copy(cornerRadiusDp = 0, keyFont = 5) }
    val restored = SettingsStore(memory, null).settings.value
    assertEquals(0, restored.cornerRadiusDp)
    assertEquals(5, restored.keyFont)
    val next = restored.withLakeTheme(GbTheme.HANAMI)
    assertEquals(10, next.cornerRadiusDp)
    assertEquals(2, next.keyGapDp)
    assertEquals(true, next.keyBox)
  }

  @Test
  fun interactiveSettingsSurviveRestart() {
    val memory = MemoryPrefs()
    val store = SettingsStore(memory, null)
    for (palette in listOf(GbTheme.LIQUID, GbTheme.HANAMI, GbTheme.MOONCAT)) {
      store.update { it.copy(theme = palette, sceneMotion = false, soundPack = 23) }
      val restored = SettingsStore(memory, null).settings.value
      assertEquals(palette, restored.theme)
      assertEquals(false, restored.sceneMotion)
      assertEquals(23, restored.soundPack)
    }
  }

  @Test
  fun backspaceThenRetypeKeepsTheWholeWord() {
    start()
    type("hello")
    assertEquals("hello", editor.text)
    tapBackspace()
    assertEquals("hell", editor.text)
    type("o")
    assertEquals("hello", editor.text)
    tapSpace()
    assertEquals("hello ", editor.text)
  }

  @Test
  fun deletingACommittedSpaceDoesNotRemoveTheRetypedWord() {
    start()
    type("hello")
    tapSpace()
    tapBackspace()
    assertEquals("hello", editor.text)
    tapSpace()
    type("world")
    tapSpace()
    assertEquals("hello world ", editor.text)
  }

  @Test
  fun delayedComposingEchoDoesNotResetTheWord() {
    start()
    type("he")
    // The host delivers the selection callback for the first keystroke after the second was typed.
    engine.onUpdateSelection(0, 1, 1, 1)
    type("llo")
    tapSpace()
    assertEquals("hello ", editor.text)
  }

  @Test
  fun movingCursorToAnEarlierPositionStartsFreshCompositionThere() {
    start()
    type("hello")
    // User taps the start of the field: the host moves selection and notifies the IME.
    editor.finishComposingText()
    editor.moveCursor(-5)
    engine.onUpdateSelection(-1, -1, 0, 0)
    type("x")
    assertEquals("xhello", editor.text)
    tapSpace()
    assertEquals("x hello", editor.text)
  }

  @Test
  fun staleComposingSpanIsFinishedWhenSelectionMovesInsideIt() {
    start()
    type("hello")
    // Host moves the caret inside the composing word but leaves the span around it.
    editor.moveCursor(-5)
    engine.onUpdateSelection(0, 5, 0, 0)
    type("x")
    assertEquals("xhello", editor.text)
  }

  @Test
  fun backspaceInEmptyFieldDoesNotDisableNextAutocorrect() {
    start()
    tapBackspace()
    tapBackspace()
    type("teh")
    tapSpace()
    assertEquals("the ", editor.text)
  }

  @Test
  fun typoIsCorrectedOnceButManualBackspaceEditIsRespected() {
    start()
    type("teh")
    tapSpace()
    assertEquals("the ", editor.text)
    type("teh")
    tapBackspace()
    type("h")
    tapSpace()
    assertEquals("the teh ", editor.text)
  }

  @Test
  fun validWordIsCommittedExactlyAsTyped() {
    start()
    type("form")
    tapSpace()
    assertEquals("form ", editor.text)
  }
}
