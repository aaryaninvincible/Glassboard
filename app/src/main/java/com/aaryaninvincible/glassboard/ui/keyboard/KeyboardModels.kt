package com.aaryaninvincible.glassboard.ui.keyboard

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.aaryaninvincible.glassboard.data.ClipItem
import com.aaryaninvincible.glassboard.data.Snippet
import com.aaryaninvincible.glassboard.ui.theme.GbTheme

enum class Panel { LETTERS, SYMBOLS, SYMBOLS_2, EMOJI, STICKERS, CLIPBOARD, TOOLS, DICTIONARY, TRANSLATE }

/** Quick toggles shown in the keyboard's Tools grid. */
enum class QuickOption {
  INCOGNITO,
  ONE_HAND,
  SQUARE_KEYS,
  EMOJI_KEY,
  KEY_BOX,
  HAPTICS,
  SOUND,
  KEY_POPUPS,
  SUGGESTIONS,
  AUTO_CORRECT,
  AUTO_CAPS,
  RESIZE_HANDLES,
  SUGGESTION_STRIP,
  FLOATING,
  STICKER, // Giphy stickers
}

enum class ShiftState { OFF, ON, CAPS }

enum class KeyKind { LETTER, NUMBER, SYMBOL, FUNCTION, SPACE, ENTER, SHIFT, BACKSPACE }

enum class SpecialKey {
  NONE,
  SHIFT,
  BACKSPACE,
  ENTER,
  SPACE,
  COMMA,
  PERIOD,
  TO_SYMBOLS,
  TO_SYMBOLS_2,
  TO_LETTERS,
  EMOJI,
}

enum class GbIcon {
  NONE,
  SHIFT,
  CAPS,
  BACKSPACE,
  ENTER,
  GLOBE,
  SETTINGS,
  CLIPBOARD,
  EMOJI,
  SPARKLE,
  PIN,
  TRASH,
  CLOSE,
  CHECK,
  DROP,
  SHIELD,
  ARROW_LEFT,
  ONE_HAND,
  EYE,
  EYE_OFF,
  RESIZE,
  SOUND,
  PALETTE,
  KEYCAP,
  EXPAND,
  BOOK,
  TRANSLATE,
  GRID,
  MORE,
  FLOAT,
  UPDATE,
  SEARCH,
}

@Immutable
data class KeySpec(
  val id: String,
  val label: String,
  val output: String = label,
  val special: SpecialKey = SpecialKey.NONE,
  val kind: KeyKind = KeyKind.SYMBOL,
  val icon: GbIcon = GbIcon.NONE,
  /** Lowercase accented alternatives shown on long-press. */
  val altLabels: List<String> = emptyList(),
  val weight: Float = 1f,
  val isLetter: Boolean = false,
) {
  val isTypable: Boolean
    get() = kind == KeyKind.LETTER || kind == KeyKind.NUMBER || kind == KeyKind.SYMBOL
}

data class KeyPopup(
  val label: String,
  val x: Float,
  val y: Float,
)

data class AccentPopup(
  val keyId: String,
  val baseLabel: String,
  val alternatives: List<String>,
  val selectedIndex: Int,
  val anchorX: Float,
  val anchorY: Float,
)

data class KeyRow(
  val keys: List<KeySpec>,
  val horizontalInsetDp: Float = 0f,
)

@Immutable
data class KeyboardUiState(
  val panel: Panel = Panel.LETTERS,
  val shift: ShiftState = ShiftState.OFF,
  val suggestions: List<String> = emptyList(),
  val composing: String = "",
  val shortcutPreview: Boolean = false,
  val popup: KeyPopup? = null,
  val accent: AccentPopup? = null,
  val cursorMode: Boolean = false,
  val privateField: Boolean = false,
  /** Runtime-only palette selected for the app currently being typed in (adaptive mode). */
  val adaptiveTheme: GbTheme? = null,
  /** Most recent typing token (current composing word, or the last committed word) for lookup tools. */
  val lookupWord: String = "",
  /** Target language index for the offline translator panel (1..9, excludes English as target by default). */
  val translateTarget: Int = 1,
)

interface KeyCallbacks {
  fun onDown(key: KeySpec, centerX: Float, topY: Float)

  fun onLongPress(key: KeySpec, centerX: Float, topY: Float)

  fun onRepeat(key: KeySpec)

  fun onDrag(key: KeySpec, totalDx: Float)

  fun onRelease(key: KeySpec)

  fun onCancel(key: KeySpec)
}

interface KeyboardActions {
  val keys: KeyCallbacks

  fun onSuggestion(index: Int)

  fun openPanel(panel: Panel)

  fun insertEmoji(emoji: String)

  fun pasteClip(clip: ClipItem)

  /** Inserts an image clip into the editor (commitContent, with clipboard fallback). */
  fun pasteImage(path: String)

  fun toggleOption(option: QuickOption)

  /** Sets the keyboard language (layout + phrasebook suggestions). */
  fun setLanguage(language: Int)

  /** Cycles the keyboard language forward or backward. */
  fun cycleLanguage(delta: Int = 1)

  fun setTranslateTarget(language: Int)

  /** Commits a translated word/phrase, replacing the current composing word when there is one. */
  fun commitTranslation(text: String)

  fun pinClip(id: Long)

  fun deleteClip(id: Long)

  fun clearUnpinnedClips()

  fun insertSnippet(snippet: Snippet)

  fun toggleIncognito()

  fun cycleOneHand()

  fun setOneHand(mode: Int)

  fun setTheme(theme: GbTheme)

  fun toggleSquareKeys()

  fun switchIme()

  fun openSettings()

  fun setSuggestionStrip(show: Boolean)

  /** Moves the floating card centre to percentage coordinates (0-100) of the usable screen. */
  fun setFloatingPosition(xPercent: Int, yPercent: Int)

  /** Drag handle resize: positive delta grows height. */
  fun adjustHeight(deltaDp: Float)

  /** Edge resize: positive delta widens the keyboard (percentage points of screen width). */
  fun adjustWidth(deltaPercent: Float)

  fun onKeyboardSize(widthPx: Int, heightPx: Int)
}

/**
 * Everything the pure-UI keyboard surface needs. The keyboard state is read lazily through a
 * provider so a keystroke never recomposes the whole keyboard tree — only the small slices that
 * actually changed (the suggestion row, a popup, or one key's shift flag). The model instance
 * itself is remembered by the host and only changes when settings or panel data change.
 */
@Stable
class KeyboardUiModel(
  private val stateProvider: () -> KeyboardUiState,
  val settings: com.aaryaninvincible.glassboard.data.SettingsState,
  val clips: List<ClipItem>,
  val recentEmojis: List<String>,
  val snippets: List<Snippet>,
) {
  val state: KeyboardUiState get() = stateProvider()

  /** Same live state and panel data, rendered with a different palette/settings snapshot. */
  fun withSettings(newSettings: com.aaryaninvincible.glassboard.data.SettingsState): KeyboardUiModel =
    if (newSettings == settings) this else KeyboardUiModel(stateProvider, newSettings, clips, recentEmojis, snippets)
}
