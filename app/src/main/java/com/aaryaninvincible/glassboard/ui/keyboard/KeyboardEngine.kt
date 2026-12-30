package com.aaryaninvincible.glassboard.ui.keyboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aaryaninvincible.glassboard.data.ClipItem
import com.aaryaninvincible.glassboard.data.SettingsStore
import com.aaryaninvincible.glassboard.data.Snippet
import com.aaryaninvincible.glassboard.ime.WordEngine
import com.aaryaninvincible.glassboard.ui.theme.AdaptiveThemes
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import androidx.compose.runtime.Stable
import kotlin.math.roundToInt

/** Bridge between the keyboard engine and the active text field (IME InputConnection or demo field). */
interface EditorSession {
  fun commitText(text: String)

  fun setComposingText(text: String)

  /** Ends the active composing region while keeping its text in the editor. */
  fun finishComposingText()

  fun deleteBackwardCodePoint()

  fun moveCursor(direction: Int)

  fun performEnter()

  fun textBeforeCursor(maxChars: Int): String

  /** Commits a screenshot/image clip to the editor (rich input, or clipboard fallback). */
  fun pasteImage(path: String)
}

/** Haptics, sounds and app-level actions supplied by the IME service or preview host. */
interface KeyboardFeedback {
  fun tap(heavy: Boolean = false, enter: Boolean = false)

  fun longPress()

  fun openSettings()

  fun switchKeyboard()

  fun requestClipboardCapture()
}

/**
 * Host-independent keyboard brain. It handles composing text, offline suggestions/autocorrect,
 * shortcuts, emoji, clipboard, panels, shift/caps and accent selection, and publishes observable UI
 * state. The same engine drives the real IME and the interactive in-app preview.
 */
@Stable
class KeyboardEngine(
  private val prefs: SettingsStore,
  private val editor: EditorSession,
  private val feedback: KeyboardFeedback,
  private val density: Float,
) : KeyboardActions {
  private val settings get() = prefs.settings.value
  private val wordEngine = WordEngine(prefs.userWords.value)

  var state by mutableStateOf(KeyboardUiState())
    private set

  private var currentWord = ""
  private var lastWord: String? = null
  private var inputPassword = false
  private var keyboardWidthPx = 1080
  private var keyboardHeightPx = 700
  private var lastShiftTapMs = 0L
  private var longPressHandled = false
  private var cursorDragSteps = 0
  private var lastPackageName: String? = null
  private var pendingHeightDp = 0f
  private var pendingWidthPercent = 0f
  private var currentWordUserEdited = false
  private var suppressAutoCorrect = false
  private val recentComposingWrites = ArrayDeque<Pair<Int, Long>>()

  private val privateMode: Boolean
    get() = inputPassword || settings.incognito

  /** Bundled predictions, and auto-correct are English-only; other languages pause them. */
  private val englishMode: Boolean
    get() = settings.language == 0

  private val isShifted: Boolean
    get() = state.shift == ShiftState.ON || state.shift == ShiftState.CAPS

  // ---- IME lifecycle ---------------------------------------------------------------------------

  fun startInput(
    password: Boolean,
    autoCaps: Boolean,
    startOnSymbols: Boolean,
    restarting: Boolean,
    packageName: String? = null,
  ) {
    inputPassword = password
    lastPackageName = packageName
    currentWord = ""
    lastWord = null
    longPressHandled = false
    cursorDragSteps = 0
    pendingHeightDp = 0f
    pendingWidthPercent = 0f
    currentWordUserEdited = false
    suppressAutoCorrect = false
    recentComposingWrites.clear()
    wordEngine.setUserWords(prefs.userWords.value)
    val shift = if (autoCaps && settings.autoCapitalize) ShiftState.ON else ShiftState.OFF
    val adaptive = if (settings.adaptiveTheme) AdaptiveThemes.themeFor(packageName) else null
    state =
      state.copy(
        panel = if (startOnSymbols) Panel.SYMBOLS else Panel.LETTERS,
        shift = shift,
        popup = null,
        accent = null,
        cursorMode = false,
        composing = "",
        privateField = password,
        adaptiveTheme = adaptive,
        lookupWord = "",
      )
    updateSuggestions()
  }

  fun finishInput() {
    currentWord = ""
    longPressHandled = false
    cursorDragSteps = 0
    state = state.copy(popup = null, accent = null, cursorMode = false)
  }

  /** Incognito and password/private fields must never feed the clipboard vault. */
  fun isClipboardCaptureAllowed(): Boolean = !privateMode && settings.clipboardHistory

  /** Re-reads learned words and predictions after settings change while a keyboard is already open. */
  fun refreshSettings() {
    wordEngine.setUserWords(prefs.userWords.value)
    val adaptive = if (settings.adaptiveTheme) AdaptiveThemes.themeFor(lastPackageName) else null
    if (state.adaptiveTheme != adaptive) state = state.copy(adaptiveTheme = adaptive)
    updateSuggestions()
  }

  /** Clears composing state after the host editor was wiped or replaced from outside the keyboard. */
  fun resetComposition() {
    currentWord = ""
    lastWord = null
    longPressHandled = false
    cursorDragSteps = 0
    currentWordUserEdited = false
    suppressAutoCorrect = false
    recentComposingWrites.clear()
    state = state.copy(composing = "", popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  fun onUpdateSelection(composingStart: Int, composingEnd: Int, newSelStart: Int, newSelEnd: Int) {
    if (currentWord.isEmpty()) return
    // Our own setComposingText calls echo back through onUpdateSelection, often several frames
    // later and after another key was pressed. Remember every length we recently wrote and only
    // treat the callback as our echo when it still describes that composing tail. Anything else
    // (tapping an earlier word, app-side edits, a selection outside the word) is an external
    // move: end the stale word now so the next letters land at the real cursor.
    val now = System.nanoTime()
    while (recentComposingWrites.isNotEmpty() && now - recentComposingWrites.first().second > ECHO_WINDOW_NANOS) {
      recentComposingWrites.removeFirst()
    }
    val composingLength = if (composingStart >= 0 && composingEnd >= composingStart) composingEnd - composingStart else -1
    val fromOurWrite =
      composingStart >= 0 &&
        newSelStart == composingEnd &&
        newSelEnd == composingEnd &&
        recentComposingWrites.any { it.first == composingLength }
    if (fromOurWrite) return
    currentWord = ""
    currentWordUserEdited = false
    suppressAutoCorrect = false
    recentComposingWrites.clear()
    state = state.copy(composing = "", popup = null, accent = null)
    // Commit any composing span the host did not clear yet; otherwise the next letter would
    // replace that stale span instead of being inserted at the new cursor position.
    editor.finishComposingText()
    lastWord = lastWordFrom(editor.textBeforeCursor(128))
    updateSuggestions()
  }

  // ---- Key handling ----------------------------------------------------------------------------

  override val keys =
    object : KeyCallbacks {
      override fun onDown(key: KeySpec, centerX: Float, topY: Float) {
        longPressHandled = false
        cursorDragSteps = 0
        val heavy = key.kind == KeyKind.SPACE || key.kind == KeyKind.BACKSPACE
        feedback.tap(heavy, key.kind == KeyKind.ENTER)
        val showPopup = settings.keyPopups && key.isTypable && state.accent == null
        state =
          state.copy(
            popup = if (showPopup) KeyPopup(popupLabel(key), centerX, topY) else null,
          )
      }

      override fun onLongPress(key: KeySpec, centerX: Float, topY: Float) {
        when (key.special) {
          SpecialKey.SHIFT -> {
            longPressHandled = true
            feedback.longPress()
            val next = if (state.shift == ShiftState.CAPS) ShiftState.OFF else ShiftState.CAPS
            state = state.copy(shift = next, popup = null)
          }
          SpecialKey.BACKSPACE -> {
            longPressHandled = true
            feedback.longPress()
            deleteBackward()
          }
          SpecialKey.SPACE -> {
            longPressHandled = true
            cursorDragSteps = 0
            feedback.longPress()
            if (currentWord.isNotEmpty()) commitCurrentWord(addSpace = false, allowAutoCorrect = false)
            state = state.copy(cursorMode = true, popup = null)
          }
          SpecialKey.NONE -> {
            if (key.isLetter && key.altLabels.isNotEmpty()) {
              longPressHandled = true
              feedback.longPress()
              val shifted = isShifted
              val alternatives = key.altLabels.map { if (shifted) it.uppercase() else it }
              state =
                state.copy(
                  popup = null,
                  accent =
                    AccentPopup(
                      keyId = key.id,
                      baseLabel = if (shifted) key.label.uppercase() else key.label.lowercase(),
                      alternatives = alternatives,
                      selectedIndex = 0,
                      anchorX = centerX,
                      anchorY = topY,
                    ),
                )
            }
          }
          else -> Unit
        }
      }

      override fun onRepeat(key: KeySpec) {
        if (key.special == SpecialKey.BACKSPACE) deleteBackward()
      }

      override fun onDrag(key: KeySpec, totalDx: Float) {
        if (state.cursorMode && key.special == SpecialKey.SPACE) {
          val stepPx = 14f * density
          val steps = (totalDx / stepPx).toInt()
          if (steps != cursorDragSteps) {
            val delta = steps - cursorDragSteps
            val direction = if (delta < 0) -1 else 1
            repeat(kotlin.math.abs(delta)) { editor.moveCursor(direction) }
            cursorDragSteps = steps
          }
          return
        }
        val accent = state.accent
        if (accent != null && accent.keyId == key.id) {
          val selected = KeyboardGeometry.accentIndexAt(accent.anchorX, totalDx, accent.alternatives.size, keyboardWidthPx, density)
          if (selected != accent.selectedIndex) state = state.copy(accent = accent.copy(selectedIndex = selected))
        }
      }

      override fun onRelease(key: KeySpec) {
        val accent = state.accent
        if (accent != null && accent.keyId == key.id) {
          val picked = accent.alternatives.getOrNull(accent.selectedIndex)
          state = state.copy(accent = null, popup = null)
          longPressHandled = false
          if (picked != null) {
            appendToWord(picked)
            if (state.shift == ShiftState.ON) state = state.copy(shift = ShiftState.OFF)
            updateSuggestions()
          }
          return
        }
        if (state.cursorMode) {
          state = state.copy(cursorMode = false, popup = null)
          longPressHandled = false
          return
        }
        val handled = longPressHandled
        longPressHandled = false
        state = state.copy(popup = null)
        if (!handled) performClick(key)
      }

      override fun onCancel(key: KeySpec) {
        longPressHandled = false
        cursorDragSteps = 0
        state = state.copy(popup = null, accent = null, cursorMode = false)
      }
    }

  private fun performClick(key: KeySpec) {
    when (key.special) {
      SpecialKey.SHIFT -> onShiftTap()
      SpecialKey.BACKSPACE -> deleteBackward()
      SpecialKey.SPACE -> onSpace()
      SpecialKey.ENTER -> onEnter()
      SpecialKey.COMMA -> onPunctuation(",")
      SpecialKey.PERIOD -> onPunctuation(".")
      SpecialKey.TO_SYMBOLS -> switchPanel(Panel.SYMBOLS)
      SpecialKey.TO_SYMBOLS_2 -> switchPanel(Panel.SYMBOLS_2)
      SpecialKey.TO_LETTERS -> switchPanel(Panel.LETTERS)
      SpecialKey.EMOJI -> switchPanel(if (state.panel == Panel.EMOJI) Panel.LETTERS else Panel.EMOJI)
      SpecialKey.NONE ->
        when (key.kind) {
          KeyKind.LETTER -> typeLetter(key.output)
          KeyKind.NUMBER, KeyKind.SYMBOL -> insertSymbol(key.output)
          else -> Unit
        }
    }
  }

  private fun switchPanel(panel: Panel) {
    state = state.copy(panel = panel, popup = null, accent = null, cursorMode = false)
  }

  // ---- Text editing ----------------------------------------------------------------------------

  private fun popupLabel(key: KeySpec): String =
    if (key.isLetter) {
      if (isShifted) key.label.uppercase() else key.label.lowercase()
    } else {
      key.label
    }

  private fun typeLetter(letter: String) {
    val ch = if (isShifted) letter.uppercase() else letter.lowercase()
    appendToWord(ch)
    if (state.shift == ShiftState.ON) state = state.copy(shift = ShiftState.OFF)
    updateSuggestions()
  }

  private fun writeComposing(text: String) {
    val now = System.nanoTime()
    recentComposingWrites.addLast(text.length to now)
    while (recentComposingWrites.size > 24) recentComposingWrites.removeFirst()
    editor.setComposingText(text)
  }

  private fun appendToWord(text: String) {
    currentWord += text
    writeComposing(currentWord)
    state = state.copy(composing = currentWord)
  }

  private fun deleteBackward() {
    if (currentWord.isNotEmpty()) {
      // Backspacing inside the active word means the user is taking manual control: never
      // auto-replace or auto-remove this word when they finish retyping it.
      currentWordUserEdited = true
      val next = currentWord.dropLast(1)
      currentWord = next
      if (next.isEmpty()) {
        recentComposingWrites.clear()
        editor.setComposingText("")
        editor.finishComposingText()
      } else {
        writeComposing(next)
      }
      state = state.copy(composing = next)
      updateSuggestions()
    } else {
      // Deleting committed text: the next word is a manual rewrite, so leave it exactly typed.
      // Backspace at the very start of the field deletes nothing and must not disable autocorrect.
      if (editor.textBeforeCursor(1).isNotEmpty()) suppressAutoCorrect = true
      editor.deleteBackwardCodePoint()
      lastWord = null
      updateSuggestions()
    }
  }

  private fun autoCorrectAllowed(): Boolean =
    settings.autoCorrect &&
      settings.suggestions &&
      englishMode &&
      !privateMode &&
      !currentWordUserEdited &&
      !suppressAutoCorrect

  private fun insertSymbol(symbol: String) {
    if (currentWord.isNotEmpty()) commitCurrentWord(addSpace = false, allowAutoCorrect = false)
    currentWordUserEdited = false
    suppressAutoCorrect = false
    editor.commitText(symbol)
    lastWord = null
    val shouldCap = settings.autoCapitalize && symbol.lastOrNull() in SENTENCE_END && state.shift != ShiftState.CAPS
    state = state.copy(shift = if (shouldCap) ShiftState.ON else if (state.shift == ShiftState.ON) ShiftState.OFF else state.shift)
    updateSuggestions()
  }

  private fun onPunctuation(punctuation: String) {
    val hadWord = currentWord.isNotEmpty()
    if (hadWord) commitCurrentWord(addSpace = false, allowAutoCorrect = punctuation.lastOrNull() in SENTENCE_END)
    currentWordUserEdited = false
    suppressAutoCorrect = false
    val before = editor.textBeforeCursor(1).lastOrNull()
    editor.commitText(punctuation)
    if (hadWord || before?.isLetterOrDigit() == true) editor.commitText(" ")
    val shouldCap = settings.autoCapitalize && punctuation.lastOrNull() in SENTENCE_END && state.shift != ShiftState.CAPS
    state = state.copy(shift = if (shouldCap) ShiftState.ON else if (state.shift == ShiftState.ON) ShiftState.OFF else state.shift)
    lastWord = null
    updateSuggestions()
  }

  private fun onShiftTap() {
    val now = System.currentTimeMillis()
    val next =
      when (state.shift) {
        ShiftState.OFF -> {
          lastShiftTapMs = now
          ShiftState.ON
        }
        ShiftState.ON -> {
          if (now - lastShiftTapMs in 0..DOUBLE_TAP_MS) {
            lastShiftTapMs = 0L
            ShiftState.CAPS
          } else {
            lastShiftTapMs = now
            ShiftState.OFF
          }
        }
        ShiftState.CAPS -> {
          lastShiftTapMs = 0L
          ShiftState.OFF
        }
      }
    state = state.copy(shift = next)
  }

  private fun onSpace() {
    if (currentWord.isNotEmpty()) {
      val typed = currentWord
      val shortcut = if (!privateMode) prefs.snippets.value.firstOrNull { it.trigger == typed.lowercase() } else null
      val committed =
        when {
          shortcut != null -> shortcut.expansion.trimEnd()
          autoCorrectAllowed() -> wordEngine.autoCorrect(typed)?.let { applyCase(it, typed) } ?: typed
          else -> typed
        }
      editor.commitText("$committed ")
      if (!privateMode) learn(committed)
      currentWord = ""
      currentWordUserEdited = false
      suppressAutoCorrect = false
      lastWord = lastWordFrom(committed)
      val nextShift =
        when {
          state.shift == ShiftState.CAPS -> ShiftState.CAPS
          settings.autoCapitalize && committed.trimEnd().lastOrNull() in SENTENCE_END -> ShiftState.ON
          else -> ShiftState.OFF
        }
      state = state.copy(composing = "", shift = nextShift)
      updateSuggestions()
      return
    }

    suppressAutoCorrect = false
    val before = editor.textBeforeCursor(2)
    val canDoubleSpace =
      settings.doubleSpacePeriod &&
        before.length >= 2 &&
        before.last() == ' ' &&
        !before[before.length - 2].isWhitespace() &&
        before[before.length - 2] !in SENTENCE_END
    if (canDoubleSpace) {
      editor.deleteBackwardCodePoint()
      editor.commitText(". ")
      lastWord = null
      if (settings.autoCapitalize && state.shift != ShiftState.CAPS) state = state.copy(shift = ShiftState.ON)
    } else {
      editor.commitText(" ")
      lastWord = null
      if (state.shift == ShiftState.ON) state = state.copy(shift = ShiftState.OFF)
    }
    updateSuggestions()
  }

  private fun onEnter() {
    if (currentWord.isNotEmpty()) {
      commitCurrentWord(addSpace = false, allowAutoCorrect = true)
      if (settings.autoCapitalize && state.shift != ShiftState.CAPS) state = state.copy(shift = ShiftState.ON)
    }
    editor.performEnter()
    lastWord = null
    state = state.copy(composing = "", popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  /** Commits any composing word and returns the text that was committed (without trailing space). */
  private fun commitCurrentWord(addSpace: Boolean, allowAutoCorrect: Boolean): String {
    val typed = currentWord
    if (typed.isEmpty()) return ""
    val committed =
      if (allowAutoCorrect && autoCorrectAllowed()) {
        wordEngine.autoCorrect(typed)?.let { applyCase(it, typed) } ?: typed
      } else {
        typed
      }
    editor.commitText(if (addSpace) "$committed " else committed)
    if (!privateMode) learn(committed)
    currentWord = ""
    currentWordUserEdited = false
    suppressAutoCorrect = false
    lastWord = lastWordFrom(committed)
    state = state.copy(composing = "")
    return committed
  }

  private fun learn(text: String) {
    if (privateMode) return
    text.split(Regex("[^A-Za-z']+")).forEach { token ->
      val clean = token.lowercase().trim('\'')
      if (clean.length in 3..24 && clean.all { it in 'a'..'z' || it == '\'' } && !wordEngine.isKnown(clean)) {
        wordEngine.addUserWord(clean)
        prefs.addUserWord(clean)
      }
    }
  }

  // ---- Suggestions -----------------------------------------------------------------------------

  private fun updateSuggestions() {
    val lookup = if (privateMode) "" else currentWord.ifEmpty { lastWord ?: "" }
    if (privateMode || !settings.suggestions) {
      state = state.copy(suggestions = emptyList(), shortcutPreview = false, lookupWord = lookup)
      return
    }
    if (currentWord.isNotEmpty()) {
      val shortcut = prefs.snippets.value.firstOrNull { it.trigger == currentWord.lowercase() }
      val words =
        if (englishMode) {
          wordEngine.suggestions(currentWord, if (shortcut != null) 2 else 3).map { applyCase(it, currentWord) }
        } else {
          // Non-English layouts complete from the bundled offline phrasebook words.
          TranslatorData.suggestions(settings.language, currentWord).map { applyCase(it, currentWord) }
        }
      val list = if (shortcut != null) (listOf(shortcut.expansion) + words).distinct().take(3) else words.distinct().take(3)
      state = state.copy(suggestions = list, shortcutPreview = shortcut != null, lookupWord = lookup)
    } else {
      val list = if (englishMode) wordEngine.nextWords(lastWord).map { displayNextWord(it) }.distinct().take(3) else emptyList()
      state = state.copy(suggestions = list, shortcutPreview = false, lookupWord = lookup)
    }
  }

  private fun displayNextWord(word: String): String =
    when {
      state.shift != ShiftState.OFF -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
      word == "i" -> "I"
      else -> word
    }

  private fun applyCase(candidate: String, typed: String): String {
    if (candidate.isEmpty()) return candidate
    val letters = typed.filter { it.isLetter() }
    return when {
      letters.isNotEmpty() && letters.all { it.isUpperCase() } -> candidate.uppercase()
      letters.isNotEmpty() && letters.first().isUpperCase() -> candidate.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
      candidate == "i" || candidate.startsWith("i'") || candidate.startsWith("I'") -> candidate.replaceFirstChar { it.uppercase() }
      else -> candidate
    }
  }

  private fun lastWordFrom(text: String): String? {
    val token = text.trim().split(Regex("\\s+")).lastOrNull()?.trim { !it.isLetter() && it != '\'' } ?: return null
    return token.lowercase().takeIf { it.isNotEmpty() }
  }

  // ---- KeyboardActions (panels, clipboard, tools) ---------------------------------------------

  override fun onSuggestion(index: Int) {
    val selected = state.suggestions.getOrNull(index) ?: return
    feedback.tap()
    if (currentWord.isNotEmpty()) {
      val shortcut = if (!privateMode) prefs.snippets.value.firstOrNull { it.trigger == currentWord.lowercase() } else null
      if (index == 0 && state.shortcutPreview && shortcut != null) {
        commitExpansion(shortcut.expansion, addSpace = true)
      } else {
        editor.commitText("$selected ")
        if (!privateMode) learn(selected)
        currentWord = ""
        currentWordUserEdited = false
        suppressAutoCorrect = false
        lastWord = lastWordFrom(selected)
        val nextShift =
          when {
            state.shift == ShiftState.CAPS -> ShiftState.CAPS
            settings.autoCapitalize && selected.trimEnd().lastOrNull() in SENTENCE_END -> ShiftState.ON
            else -> ShiftState.OFF
          }
        state = state.copy(composing = "", shift = nextShift)
        updateSuggestions()
      }
    } else {
      editor.commitText("$selected ")
      lastWord = lastWordFrom(selected)
      val nextShift =
        when {
          state.shift == ShiftState.CAPS -> ShiftState.CAPS
          settings.autoCapitalize && selected.trimEnd().lastOrNull() in SENTENCE_END -> ShiftState.ON
          else -> ShiftState.OFF
        }
      state = state.copy(shift = nextShift)
      updateSuggestions()
    }
  }

  private fun commitExpansion(expansion: String, addSpace: Boolean) {
    val clean = expansion.trimEnd()
    editor.commitText(if (addSpace) "$clean " else clean)
    if (!privateMode) learn(clean)
    currentWord = ""
    currentWordUserEdited = false
    suppressAutoCorrect = false
    lastWord = lastWordFrom(clean)
    val nextShift =
      when {
        state.shift == ShiftState.CAPS -> ShiftState.CAPS
        settings.autoCapitalize && clean.lastOrNull() in SENTENCE_END -> ShiftState.ON
        else -> ShiftState.OFF
      }
    state = state.copy(composing = "", shift = nextShift)
    updateSuggestions()
  }

  override fun openPanel(panel: Panel) {
    feedback.tap()
    val previous = state.panel
    val next = if (state.panel == panel && panel != Panel.LETTERS) Panel.LETTERS else panel
    state = state.copy(panel = next, popup = null, accent = null, cursorMode = false)
    if (next == Panel.CLIPBOARD) feedback.requestClipboardCapture()
    if (next == Panel.STICKERS) prefs.update { it.copy(sticker = true) }
    else if (previous == Panel.STICKERS) prefs.update { it.copy(sticker = false) }
  }

  override fun insertEmoji(emoji: String) {
    feedback.tap()
    if (currentWord.isNotEmpty()) commitCurrentWord(addSpace = false, allowAutoCorrect = false)
    currentWordUserEdited = false
    suppressAutoCorrect = false
    editor.commitText(emoji)
    prefs.addRecentEmoji(emoji)
    lastWord = null
    state = state.copy(composing = "")
    updateSuggestions()
  }

  override fun pasteClip(clip: ClipItem) {
    feedback.tap()
    if (clip.imagePath != null) {
      pasteImage(clip.imagePath)
      return
    }
    if (currentWord.isNotEmpty()) commitCurrentWord(addSpace = false, allowAutoCorrect = false)
    currentWordUserEdited = false
    suppressAutoCorrect = false
    editor.commitText(clip.text)
    lastWord = lastWordFrom(clip.text)
    state = state.copy(panel = Panel.LETTERS, composing = "", popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  override fun pasteImage(path: String) {
    if (currentWord.isNotEmpty()) commitCurrentWord(addSpace = false, allowAutoCorrect = false)
    editor.pasteImage(path)
    lastWord = null
    state = state.copy(panel = Panel.LETTERS, composing = "", popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  override fun toggleOption(option: QuickOption) {
    feedback.tap()
    prefs.update { s ->
      when (option) {
        QuickOption.INCOGNITO -> s.copy(incognito = !s.incognito)
        QuickOption.ONE_HAND -> s.copy(oneHand = (s.oneHand + 1) % 3)
        QuickOption.SQUARE_KEYS -> s.copy(keyShape = if (s.keyShape == 1) 0 else 1)
        QuickOption.EMOJI_KEY -> s.copy(emojiKey = !s.emojiKey)
        QuickOption.KEY_BOX -> s.copy(keyBox = !s.keyBox)
        QuickOption.HAPTICS -> s.copy(haptics = !s.haptics)
        QuickOption.SOUND -> s.copy(sound = !s.sound)
        QuickOption.KEY_POPUPS -> s.copy(keyPopups = !s.keyPopups)
        QuickOption.SUGGESTIONS -> s.copy(suggestions = !s.suggestions)
        QuickOption.AUTO_CORRECT -> s.copy(autoCorrect = !s.autoCorrect)
        QuickOption.AUTO_CAPS -> s.copy(autoCapitalize = !s.autoCapitalize)
        QuickOption.RESIZE_HANDLES -> s.copy(resizeHandles = !s.resizeHandles)
        QuickOption.SUGGESTION_STRIP -> s.copy(showSuggestionStrip = !s.showSuggestionStrip)
        QuickOption.FLOATING -> s.copy(floating = !s.floating, oneHand = if (!s.floating) s.oneHand else 0)
        QuickOption.STICKER -> s.copy(sticker = !s.sticker)
      }
    }
    updateSuggestions()
  }

  override fun setLanguage(language: Int) {
    feedback.tap()
    val next = language.coerceIn(0, Languages.ALL.lastIndex)
    if (next == settings.language) return
    prefs.update { it.copy(language = next) }
    // The translator defaults to reading from the newly chosen keyboard language into English.
    state = state.copy(panel = Panel.LETTERS, popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  override fun cycleLanguage(delta: Int) {
    setLanguage(Languages.cycle(settings.language, delta))
  }

  override fun setTranslateTarget(language: Int) {
    feedback.tap()
    state = state.copy(translateTarget = language.coerceIn(0, Languages.ALL.lastIndex))
  }

  override fun commitTranslation(text: String) {
    feedback.tap()
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    // commitText replaces an active composing region, so the original word is swapped in place.
    editor.commitText(trimmed)
    currentWord = ""
    currentWordUserEdited = false
    suppressAutoCorrect = false
    lastWord = lastWordFrom(trimmed)
    state = state.copy(composing = "", panel = Panel.LETTERS, popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  override fun pinClip(id: Long) {
    feedback.tap()
    prefs.toggleClipPin(id)
  }

  override fun deleteClip(id: Long) {
    feedback.tap()
    prefs.removeClip(id)
  }

  override fun clearUnpinnedClips() {
    feedback.tap()
    prefs.clearUnpinnedClips()
  }

  override fun insertSnippet(snippet: Snippet) {
    feedback.tap()
    if (currentWord.isNotEmpty()) commitCurrentWord(addSpace = false, allowAutoCorrect = false)
    currentWordUserEdited = false
    suppressAutoCorrect = false
    editor.commitText(snippet.expansion.trimEnd())
    lastWord = lastWordFrom(snippet.expansion)
    val clean = snippet.expansion.trimEnd()
    val nextShift =
      when {
        state.shift == ShiftState.CAPS -> ShiftState.CAPS
        settings.autoCapitalize && clean.lastOrNull() in SENTENCE_END -> ShiftState.ON
        else -> ShiftState.OFF
      }
    state = state.copy(panel = Panel.LETTERS, composing = "", shift = nextShift, popup = null, accent = null, cursorMode = false)
    updateSuggestions()
  }

  override fun toggleIncognito() {
    feedback.tap()
    prefs.update { it.copy(incognito = !it.incognito) }
    updateSuggestions()
  }

  override fun cycleOneHand() {
    feedback.tap()
    prefs.update { it.copy(oneHand = (it.oneHand + 1) % 3) }
  }

  override fun setOneHand(mode: Int) {
    feedback.tap()
    prefs.update { it.copy(oneHand = mode.coerceIn(0, 2)) }
  }

  override fun setTheme(theme: GbTheme) {
    feedback.tap()
    prefs.update { it.copy(theme = theme) }
  }

  override fun toggleSquareKeys() {
    feedback.tap()
    prefs.update { it.copy(keyShape = if (it.keyShape == 1) 0 else 1) }
  }

  override fun switchIme() = feedback.switchKeyboard()

  override fun openSettings() = feedback.openSettings()

  override fun setSuggestionStrip(show: Boolean) {
    feedback.tap()
    prefs.update { it.copy(showSuggestionStrip = show) }
  }

  override fun setFloatingPosition(xPercent: Int, yPercent: Int) {
    prefs.update { it.copy(floatingX = xPercent.coerceIn(0, 100), floatingY = yPercent.coerceIn(0, 100)) }
  }

  override fun adjustHeight(deltaDp: Float) {
    pendingHeightDp += deltaDp
    val step = pendingHeightDp.roundToInt()
    if (step == 0) return
    pendingHeightDp -= step
    prefs.update { it.copy(keyboardHeightDp = (it.keyboardHeightDp + step).coerceIn(240, 460)) }
  }

  override fun adjustWidth(deltaPercent: Float) {
    pendingWidthPercent += deltaPercent
    val step = pendingWidthPercent.roundToInt()
    if (step == 0) return
    pendingWidthPercent -= step
    prefs.update { it.copy(keyboardWidthPercent = (it.keyboardWidthPercent + step).coerceIn(60, 100)) }
  }

  override fun onKeyboardSize(widthPx: Int, heightPx: Int) {
    keyboardWidthPx = widthPx.coerceAtLeast(1)
    keyboardHeightPx = heightPx.coerceAtLeast(1)
  }

  companion object {
    private const val DOUBLE_TAP_MS = 380L
    private const val ECHO_WINDOW_NANOS = 700_000_000L
    private val SENTENCE_END = setOf('.', '!', '?')
  }
}
