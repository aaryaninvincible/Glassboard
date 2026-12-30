package com.aaryaninvincible.glassboard.data

import android.content.Context
import android.content.SharedPreferences
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class SettingsState(
  val theme: GbTheme = GbTheme.NOTHING,
  /** 0 = Subtle, 1 = Balanced, 2 = Full. Controls typing effect intensity. */
  val sceneMotion: Boolean = true,
  val animationLevel: Int = 2,
  val glassPercent: Int = 62,
  /** Key corner radius in dp for the Rounded key shape. 0 = square corners. */
  val cornerRadiusDp: Int = 0,
  /** 0 Rounded, 1 Square, 2 Pill, 3 Bevel, 4 Arch, 5 Leaf. */
  val keyShape: Int = 0,
  /** Key label size as a percentage of the default (85–125). */
  val keyTextPercent: Int = 100,
  /** 0 Sans, 1 Serif, 2 Mono, 3 Cursive, 4 Classic, 5 Dot matrix (Nothing). */
  val keyFont: Int = 5,
  /** Draw glass boxes behind keys. Turn off for floating labels on the canvas. */
  val keyBox: Boolean = false,
  val keyboardHeightDp: Int = 316,
  /** Keyboard surface width as a percentage of the screen (60–100). */
  val keyboardWidthPercent: Int = 100,
  /** Extra left/right padding around the key grid. */
  val horizontalPaddingDp: Int = 4,
  /** Padding below the bottom key row. */
  val verticalPaddingDp: Int = 4,
  /** Gap between keys. */
  val keyGapDp: Int = 5,
  val resizeHandles: Boolean = true,
  /** Slide to correct / drag-off cancel so accidental brushes never type the wrong key. */
  val mistouchGuard: Boolean = true,
  /** 0 Ripple, 1 Bubbles, 2 Glow, 3 Spark, 4 Off, 5 Pulse, 6 Stars, 7 Laser, 8 RGB Wave, 9 Comet, 10 Glitch, 11 Thunder, 12 Hex. */
  val typingEffect: Int = 4,
  /** 0 Both, 1 Inside only, 2 Outside only. */
  val effectArea: Int = 0,
  /** 0 = off, 1 = left, 2 = right. */
  val oneHand: Int = 0,
  /** Suggestion strip above the keys. When off a slim ribbon keeps Emoji/Tools one tap away. */
  val showSuggestionStrip: Boolean = true,
  /** Dedicated emoji key in the bottom row. */
  val emojiKey: Boolean = true,
  /** Adapt the keyboard palette to the app being typed in (offline, package-name based). */
  val adaptiveTheme: Boolean = false,
  /** RGB theme mode: 0 Cycle, 1 Wave, 2 Breathe, 3 Static. */
  val rgbMode: Int = 0,
  /** 0..19: System, Blue, Brown, Red, Black, Thocky, Membrane, Old PC, Chiclet, Phone, Mech, Soft, Metal, Deep, Shallow, Typewriter, Pop, Laser, Click, Wizarding. */
  val soundPack: Int = 0,
  /** 0 Black, 1 Image wallpaper, 2 Video wallpaper. */
  val backgroundKind: Int = 0,
  val wallpaperUri: String? = null,
  val videoUri: String? = null,
  /** 0 Off, 1 RGB flow, 2 Stars, 3 Neon grid, 4 Waves, 5 Aurora, 6 Embers, 7 Ripples, 8 Matrix rain, 9 Bokeh drift, 10 Floating candles, 11 Serpents, 12 Thunderstorm, 13 Haunted. */
  val bgAnimation: Int = 0,
  /** Wallpaper dimming / darkening 0–85%. */
  val bgDim: Int = 35,
  val customAccent: Int = 0xFF62E8FF.toInt(),
  val customAccent2: Int = 0xFF8B5CF6.toInt(),
  val customBg: Int = 0xFF05070C.toInt(),
  val suggestions: Boolean = true,
  val autoCorrect: Boolean = true,
  val autoCapitalize: Boolean = true,
  val doubleSpacePeriod: Boolean = true,
  val keyPopups: Boolean = true,
  val haptics: Boolean = true,
  val sound: Boolean = false,
  /** Giphy stickers in the keyboard (requires API key: jbzfFsThPIRa3QPpzzD7z3C5tdJoAmhY) */
  val sticker: Boolean = false,
  val clipboardHistory: Boolean = true,
  val incognito: Boolean = false,
  /** 0 English, 1 Spanish, 2 French, 3 German, 4 Portuguese, 5 Italian, 6 Russian, 7 Hindi, 8 Indonesian, 9 Turkish. */
  val language: Int = 0,
  /** Floating (movable) keyboard card, Gboard-style. */
  val floating: Boolean = false,
  /** Floating card centre position, percent of usable screen width/height (0-100). */
  val floatingX: Int = 50,
  val floatingY: Int = 68,
) {
  fun withLakeTheme(palette: GbTheme) = copy(
    theme = palette, keyBox = true, bgAnimation = 0, backgroundKind = 0,
    keyShape = 0, cornerRadiusDp = 10, keyFont = 0, keyGapDp = 2,
    horizontalPaddingDp = 9, verticalPaddingDp = 8,
    keyboardHeightDp = if (keyboardHeightDp == 316) 275 else keyboardHeightDp,
  )

  val glassAlpha: Float get() = glassPercent / 100f
}

data class Snippet(val trigger: String, val expansion: String)

/** [imagePath] is an app-private screenshot file; text clips leave it null and keep [text]. */
data class ClipItem(
  val id: Long,
  val text: String,
  val pinned: Boolean,
  val createdAt: Long,
  val imagePath: String? = null,
) {
  val isImage: Boolean get() = imagePath != null
}

/**
 * Single, process-wide store for settings, snippets, clipboard vault, recents and learned words.
 * Everything is persisted in local SharedPreferences; nothing ever leaves the device.
 */
class SettingsStore internal constructor(
  private val prefs: SharedPreferences,
  private val appContext: Context?,
) {
  private constructor(context: Context) : this(
    context.applicationContext.getSharedPreferences("glassboard_prefs", Context.MODE_PRIVATE),
    context.applicationContext,
  )

  private val _settings = MutableStateFlow(loadSettings())
  val settings: StateFlow<SettingsState> = _settings.asStateFlow()

  private val _snippets = MutableStateFlow(loadSnippets())
  val snippets: StateFlow<List<Snippet>> = _snippets.asStateFlow()

  private val _clips = MutableStateFlow(loadClips())
  val clips: StateFlow<List<ClipItem>> = _clips.asStateFlow()

  private val _recentEmojis = MutableStateFlow(loadRecentEmojis())
  val recentEmojis: StateFlow<List<String>> = _recentEmojis.asStateFlow()

  private val _userWords = MutableStateFlow(loadUserWords())
  val userWords: StateFlow<List<String>> = _userWords.asStateFlow()

  fun update(transform: (SettingsState) -> SettingsState) {
    val next = transform(_settings.value).normalized()
    if (next == _settings.value) return
    _settings.value = next
    prefs
      .edit()
      .putBoolean("lake_style_saved", true)
      .putString(KEY_THEME, next.theme.key)
      .putBoolean(KEY_SCENE, next.sceneMotion)
      .putInt(KEY_ANIM, next.animationLevel)
      .putInt(KEY_GLASS, next.glassPercent)
      .putInt(KEY_RADIUS, next.cornerRadiusDp)
      .putInt(KEY_KEY_SHAPE, next.keyShape)
      .putInt(KEY_KEY_TEXT, next.keyTextPercent)
      .putInt(KEY_KEY_FONT, next.keyFont)
      .putBoolean(KEY_KEY_BOX, next.keyBox)
      .putInt(KEY_TYPING_EFFECT, next.typingEffect)
      .putInt(KEY_EFFECT_AREA, next.effectArea)
      .putInt(KEY_WIDTH, next.keyboardWidthPercent)
      .putInt(KEY_HEIGHT, next.keyboardHeightDp)
      .putInt(KEY_PAD_H, next.horizontalPaddingDp)
      .putInt(KEY_PAD_V, next.verticalPaddingDp)
      .putInt(KEY_GAP, next.keyGapDp)
      .putBoolean(KEY_RESIZE_HANDLES, next.resizeHandles)
      .putBoolean(KEY_MISTOUCH, next.mistouchGuard)
      .putInt(KEY_ONE_HAND, next.oneHand)
      .putBoolean(KEY_SUGGESTION_STRIP, next.showSuggestionStrip)
      .putBoolean(KEY_EMOJI_KEY, next.emojiKey)
      .putBoolean(KEY_ADAPTIVE, next.adaptiveTheme)
      .putInt(KEY_RGB_MODE, next.rgbMode)
      .putInt(KEY_SOUND_PACK, next.soundPack)
      .putInt(KEY_BG_KIND, next.backgroundKind)
      .putString(KEY_WALLPAPER, next.wallpaperUri)
      .putString(KEY_VIDEO, next.videoUri)
      .putInt(KEY_BG_ANIM, next.bgAnimation)
      .putInt(KEY_BG_DIM, next.bgDim)
      .putInt(KEY_CUSTOM_ACCENT, next.customAccent)
      .putInt(KEY_CUSTOM_ACCENT2, next.customAccent2)
      .putInt(KEY_CUSTOM_BG, next.customBg)
      .putBoolean(KEY_SUGGESTIONS, next.suggestions)
      .putBoolean(KEY_AUTOCORRECT, next.autoCorrect)
      .putBoolean(KEY_AUTOCAP, next.autoCapitalize)
      .putBoolean(KEY_DOUBLE_SPACE, next.doubleSpacePeriod)
      .putBoolean(KEY_POPUPS, next.keyPopups)
      .putBoolean(KEY_HAPTICS, next.haptics)
      .putBoolean(KEY_STICKER, next.sticker)
      .putBoolean(KEY_SOUND, next.sound)
      .putBoolean(KEY_CLIPBOARD, next.clipboardHistory)
      .putBoolean(KEY_INCOGNITO, next.incognito)
      .putInt(KEY_LANGUAGE, next.language)
      .putBoolean(KEY_FLOATING, next.floating)
      .putInt(KEY_FLOATING_X, next.floatingX)
      .putInt(KEY_FLOATING_Y, next.floatingY)
      .apply()
  }

  fun resetSettings() {
    update { SettingsState() }
  }

  // ---- Text shortcuts -------------------------------------------------------------------------

  fun addSnippet(trigger: String, expansion: String): String? {
    val cleanTrigger = trigger.trim().lowercase().filter { it.isLetterOrDigit() && it.code < 128 }
    val cleanExpansion = expansion.trim()
    if (cleanTrigger.isEmpty() || cleanTrigger.length > 14) return "Trigger must be 1–14 letters or digits."
    if (cleanExpansion.isEmpty()) return "Expansion cannot be empty."
    if (cleanExpansion.length > 280) return "Keep expansions under 280 characters."
    val existing = _snippets.value.toMutableList()
    existing.removeAll { it.trigger == cleanTrigger }
    existing.add(0, Snippet(cleanTrigger, cleanExpansion))
    _snippets.value = existing.take(60)
    persistSnippets()
    return null
  }

  fun removeSnippet(trigger: String) {
    val next = _snippets.value.filterNot { it.trigger == trigger }
    if (next.size == _snippets.value.size) return
    _snippets.value = next
    persistSnippets()
  }

  // ---- Clipboard vault ------------------------------------------------------------------------

  /** Returns true when a new or refreshed clip was stored. */
  fun addClip(raw: String): Boolean {
    val text = raw.trim()
    if (text.isEmpty()) return false
    val now = System.currentTimeMillis()
    val current = _clips.value
    val existing = current.firstOrNull { it.text == text }
    val next = mutableListOf<ClipItem>()
    if (existing != null) {
      next += existing.copy(createdAt = now)
    } else {
      val newId = (current.maxOfOrNull { it.id } ?: 0L) + 1L
      next += ClipItem(newId, text.take(MAX_CLIP_CHARS), pinned = false, createdAt = now)
    }
    current.filterTo(next) { it.text != text }
    val trimmed = next.toMutableList()
    while (trimmed.size > MAX_CLIPS) {
      val index = trimmed.indexOfLast { !it.pinned }
      if (index < 0) break
      trimmed.removeAt(index)
    }
    val changed = trimmed != current
    if (changed) {
      _clips.value = trimmed
      persistClips()
    }
    return changed
  }

  /** Stores a screenshot copy saved by the IME; refreshes its position if it is already vaulted. */
  fun addImageClip(imagePath: String): Boolean {
    if (imagePath.isBlank()) return false
    val now = System.currentTimeMillis()
    val current = _clips.value
    val existing = current.firstOrNull { it.imagePath == imagePath }
    val next = mutableListOf<ClipItem>()
    if (existing != null) {
      next += existing.copy(createdAt = now)
    } else {
      val newId = (current.maxOfOrNull { it.id } ?: 0L) + 1L
      next += ClipItem(newId, "", pinned = false, createdAt = now, imagePath = imagePath)
    }
    current.filterTo(next) { it.imagePath != imagePath }
    val trimmed = next.toMutableList()
    while (trimmed.size > MAX_CLIPS) {
      val index = trimmed.indexOfLast { !it.pinned }
      if (index < 0) break
      deleteClipFile(trimmed.removeAt(index))
    }
    val changed = trimmed != current
    if (changed) {
      _clips.value = trimmed
      persistClips()
    }
    return changed
  }

  fun toggleClipPin(id: Long) {
    val next = _clips.value.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
    _clips.value = next
    persistClips()
  }

  fun removeClip(id: Long) {
    val removed = _clips.value.firstOrNull { it.id == id }
    val next = _clips.value.filterNot { it.id == id }
    if (next.size == _clips.value.size) return
    _clips.value = next
    persistClips()
    removed?.let(::deleteClipFile)
  }

  fun clearUnpinnedClips() {
    val removed = _clips.value.filter { !it.pinned }
    val next = _clips.value.filter { it.pinned }
    if (next.size == _clips.value.size) return
    _clips.value = next
    persistClips()
    removed.forEach(::deleteClipFile)
  }

  private fun deleteClipFile(clip: ClipItem) {
    val path = clip.imagePath ?: return
    val context = appContext ?: return
    runCatching { java.io.File(path).takeIf { it.parentFile?.absolutePath == java.io.File(context.filesDir, "clips").absolutePath }?.delete() }
  }

  fun sortedClips(): List<ClipItem> = _clips.value.sortedWith(compareByDescending<ClipItem> { it.pinned }.thenByDescending { it.createdAt })

  // ---- Recent emoji ---------------------------------------------------------------------------

  fun addRecentEmoji(emoji: String) {
    val next = (listOf(emoji) + _recentEmojis.value.filterNot { it == emoji }).take(MAX_RECENT_EMOJIS)
    _recentEmojis.value = next
    prefs.edit().putString(KEY_RECENT_EMOJI, JSONArray(next).toString()).apply()
  }

  // ---- Learned words --------------------------------------------------------------------------

  fun addUserWord(word: String) {
    val clean = word.lowercase().filter { it in 'a'..'z' || it == '\'' }
    if (clean.length < 2 || clean.length > 24) return
    val current = _userWords.value
    if (clean in current) return
    val next = (current + clean).takeLast(MAX_USER_WORDS)
    _userWords.value = next
    persistUserWords()
  }

  fun clearUserWords() {
    if (_userWords.value.isEmpty()) return
    _userWords.value = emptyList()
    persistUserWords()
  }

  // ---- Loading / saving -----------------------------------------------------------------------

  private fun loadSettings(): SettingsState {
    val defaults = SettingsState()
    val migrated = prefs.getInt(KEY_SCHEMA, 0) < SCHEMA_VERSION
    val loaded = SettingsState(
      theme = GbTheme.fromKey(prefs.getString(KEY_THEME, defaults.theme.key)),
      sceneMotion = prefs.getBoolean(KEY_SCENE, defaults.sceneMotion),
      animationLevel = prefs.getInt(KEY_ANIM, defaults.animationLevel),
      glassPercent = prefs.getInt(KEY_GLASS, defaults.glassPercent),
      cornerRadiusDp = prefs.getInt(KEY_RADIUS, defaults.cornerRadiusDp),
      keyShape = prefs.getInt(KEY_KEY_SHAPE, defaults.keyShape),
      keyTextPercent = prefs.getInt(KEY_KEY_TEXT, defaults.keyTextPercent),
      keyFont = prefs.getInt(KEY_KEY_FONT, defaults.keyFont),
      keyBox = prefs.getBoolean(KEY_KEY_BOX, defaults.keyBox),
      keyboardHeightDp = prefs.getInt(KEY_HEIGHT, defaults.keyboardHeightDp),
      keyboardWidthPercent = prefs.getInt(KEY_WIDTH, defaults.keyboardWidthPercent),
      horizontalPaddingDp = prefs.getInt(KEY_PAD_H, defaults.horizontalPaddingDp),
      verticalPaddingDp = prefs.getInt(KEY_PAD_V, defaults.verticalPaddingDp),
      keyGapDp = prefs.getInt(KEY_GAP, defaults.keyGapDp),
      resizeHandles = prefs.getBoolean(KEY_RESIZE_HANDLES, defaults.resizeHandles),
      mistouchGuard = prefs.getBoolean(KEY_MISTOUCH, defaults.mistouchGuard),
      typingEffect = prefs.getInt(KEY_TYPING_EFFECT, defaults.typingEffect),
      effectArea = prefs.getInt(KEY_EFFECT_AREA, defaults.effectArea),
      oneHand = prefs.getInt(KEY_ONE_HAND, defaults.oneHand),
      showSuggestionStrip = prefs.getBoolean(KEY_SUGGESTION_STRIP, defaults.showSuggestionStrip),
      emojiKey = prefs.getBoolean(KEY_EMOJI_KEY, defaults.emojiKey),
      adaptiveTheme = prefs.getBoolean(KEY_ADAPTIVE, defaults.adaptiveTheme),
      rgbMode = prefs.getInt(KEY_RGB_MODE, defaults.rgbMode),
      soundPack = prefs.getInt(KEY_SOUND_PACK, defaults.soundPack),
      backgroundKind = prefs.getInt(KEY_BG_KIND, defaults.backgroundKind),
      wallpaperUri = prefs.getString(KEY_WALLPAPER, defaults.wallpaperUri),
      videoUri = prefs.getString(KEY_VIDEO, defaults.videoUri),
      bgAnimation = prefs.getInt(KEY_BG_ANIM, defaults.bgAnimation),
      bgDim = prefs.getInt(KEY_BG_DIM, defaults.bgDim),
      customAccent = prefs.getInt(KEY_CUSTOM_ACCENT, defaults.customAccent),
      customAccent2 = prefs.getInt(KEY_CUSTOM_ACCENT2, defaults.customAccent2),
      customBg = prefs.getInt(KEY_CUSTOM_BG, defaults.customBg),
      suggestions = prefs.getBoolean(KEY_SUGGESTIONS, defaults.suggestions),
      autoCorrect = prefs.getBoolean(KEY_AUTOCORRECT, defaults.autoCorrect),
      autoCapitalize = prefs.getBoolean(KEY_AUTOCAP, defaults.autoCapitalize),
      doubleSpacePeriod = prefs.getBoolean(KEY_DOUBLE_SPACE, defaults.doubleSpacePeriod),
      keyPopups = prefs.getBoolean(KEY_POPUPS, defaults.keyPopups),
      haptics = prefs.getBoolean(KEY_HAPTICS, defaults.haptics),
      sound = prefs.getBoolean(KEY_SOUND, defaults.sound),
      clipboardHistory = prefs.getBoolean(KEY_CLIPBOARD, defaults.clipboardHistory),
      incognito = prefs.getBoolean(KEY_INCOGNITO, defaults.incognito),
      sticker = prefs.getBoolean(KEY_STICKER, defaults.sticker),
      language = prefs.getInt(KEY_LANGUAGE, defaults.language),
      floating = prefs.getBoolean(KEY_FLOATING, defaults.floating),
      floatingX = prefs.getInt(KEY_FLOATING_X, defaults.floatingX),
      floatingY = prefs.getInt(KEY_FLOATING_Y, defaults.floatingY),
    ).normalized()
    // Upgrade the inherited square/dotted default only. Explicit changes remain editable.
    if (loaded.theme.interactive && !prefs.getBoolean("lake_style_saved", false) &&
      loaded.keyShape == 0 && loaded.cornerRadiusDp == 0 && loaded.keyFont == 5 &&
      loaded.keyBox && loaded.backgroundKind == 0 && loaded.bgAnimation == 0) {
      val styled = loaded.withLakeTheme(loaded.theme)
      return styled.copy(
        keyGapDp = if (loaded.keyGapDp == defaults.keyGapDp) styled.keyGapDp else loaded.keyGapDp,
        horizontalPaddingDp = if (loaded.horizontalPaddingDp == defaults.horizontalPaddingDp) styled.horizontalPaddingDp else loaded.horizontalPaddingDp,
        verticalPaddingDp = if (loaded.verticalPaddingDp == defaults.verticalPaddingDp) styled.verticalPaddingDp else loaded.verticalPaddingDp,
      )
    }
    if (!migrated) return loaded
    prefs.edit().putInt(KEY_SCHEMA, SCHEMA_VERSION).apply()
    // One-time upgrade to the minimal Nothing look for installs still on the legacy default
    // (Abyss cyan): plain monochrome keys, dotted labels and no press animations. Users who
    // picked a different theme keep their choices.
    if (!loaded.theme.key.equals("ABYSS", ignoreCase = true)) return loaded
    val next =
      loaded.copy(
        theme = GbTheme.NOTHING,
        keyFont = 5,
        keyBox = false,
        typingEffect = 4,
        backgroundKind = 0,
        bgAnimation = 0,
        adaptiveTheme = false,
      )
    prefs.edit()
      .putString(KEY_THEME, next.theme.key)
      .putInt(KEY_KEY_FONT, next.keyFont)
      .putBoolean(KEY_KEY_BOX, next.keyBox)
      .putInt(KEY_TYPING_EFFECT, next.typingEffect)
      .putInt(KEY_BG_KIND, next.backgroundKind)
      .putInt(KEY_BG_ANIM, next.bgAnimation)
      .putBoolean(KEY_ADAPTIVE, next.adaptiveTheme)
      .apply()
    return next
  }

  private fun SettingsState.normalized(): SettingsState =
    copy(
      animationLevel = animationLevel.coerceIn(0, 2),
      glassPercent = glassPercent.coerceIn(30, 92),
      cornerRadiusDp = cornerRadiusDp.coerceIn(0, 28),
      keyShape = keyShape.coerceIn(0, 5),
      keyTextPercent = keyTextPercent.coerceIn(85, 125),
      keyFont = keyFont.coerceIn(0, 5),
      keyboardHeightDp = keyboardHeightDp.coerceIn(240, 460),
      keyboardWidthPercent = keyboardWidthPercent.coerceIn(60, 100),
      horizontalPaddingDp = horizontalPaddingDp.coerceIn(0, 24),
      verticalPaddingDp = verticalPaddingDp.coerceIn(0, 28),
      keyGapDp = keyGapDp.coerceIn(0, 12),
      typingEffect = typingEffect.coerceIn(0, 12),
      effectArea = effectArea.coerceIn(0, 2),
      oneHand = oneHand.coerceIn(0, 2),
      rgbMode = rgbMode.coerceIn(0, 3),
      soundPack = soundPack.coerceIn(0, com.aaryaninvincible.glassboard.ui.keyboard.KeySoundPlayer.PACK_COUNT - 1),
      backgroundKind = backgroundKind.coerceIn(0, 2),
      sticker = sticker,
      bgAnimation = bgAnimation.coerceIn(0, 13),
      bgDim = bgDim.coerceIn(0, 85),
      language = language.coerceIn(0, 9),
      floatingX = floatingX.coerceIn(0, 100),
      floatingY = floatingY.coerceIn(0, 100),
    )

  private fun loadSnippets(): List<Snippet> {
    val raw = prefs.getString(KEY_SNIPPETS, null)
    if (raw == null) return DEFAULT_SNIPPETS
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val trigger = obj.optString("trigger")
          val expansion = obj.optString("expansion")
          if (trigger.isNotBlank() && expansion.isNotBlank()) add(Snippet(trigger, expansion))
        }
      }
    }.getOrDefault(DEFAULT_SNIPPETS)
  }

  private fun persistSnippets() {
    val array = JSONArray()
    _snippets.value.forEach { array.put(JSONObject().put("trigger", it.trigger).put("expansion", it.expansion)) }
    prefs.edit().putString(KEY_SNIPPETS, array.toString()).apply()
  }

  private fun loadClips(): List<ClipItem> {
    val raw = prefs.getString(KEY_CLIPS, null) ?: return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val text = obj.optString("text")
          val image = obj.optString("image", null)?.takeIf { it.isNotBlank() }
          if (text.isNotBlank() || image != null) {
            add(
              ClipItem(
                id = obj.optLong("id", i + 1L),
                text = text,
                pinned = obj.optBoolean("pinned", false),
                createdAt = obj.optLong("createdAt", 0L),
                imagePath = image,
              )
            )
          }
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun persistClips() {
    val array = JSONArray()
    _clips.value.forEach {
      array.put(
        JSONObject()
          .put("id", it.id)
          .put("text", it.text)
          .put("pinned", it.pinned)
          .put("createdAt", it.createdAt)
          .apply { it.imagePath?.let { path -> put("image", path) } }
      )
    }
    prefs.edit().putString(KEY_CLIPS, array.toString()).apply()
  }

  private fun loadRecentEmojis(): List<String> {
    val raw = prefs.getString(KEY_RECENT_EMOJI, null) ?: return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList { for (i in 0 until array.length()) array.optString(i).takeIf { it.isNotBlank() }?.let(::add) }
    }.getOrDefault(emptyList())
  }

  private fun loadUserWords(): List<String> {
    val raw = prefs.getString(KEY_USER_WORDS, null) ?: return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList { for (i in 0 until array.length()) array.optString(i).takeIf { it.isNotBlank() }?.let(::add) }
    }.getOrDefault(emptyList())
  }

  private fun persistUserWords() {
    prefs.edit().putString(KEY_USER_WORDS, JSONArray(_userWords.value).toString()).apply()
  }

  companion object {
    private const val KEY_SCENE = "scene_motion"
    private const val KEY_THEME = "theme"
    private const val KEY_ANIM = "anim_level"
    private const val KEY_GLASS = "glass_percent"
    private const val KEY_RADIUS = "corner_radius"
    private const val KEY_KEY_SHAPE = "key_shape"
    private const val KEY_KEY_TEXT = "key_text_percent"
    private const val KEY_KEY_FONT = "key_font"
    private const val KEY_KEY_BOX = "key_box"
    private const val KEY_TYPING_EFFECT = "typing_effect"
    private const val KEY_EFFECT_AREA = "effect_area"
    private const val KEY_WIDTH = "keyboard_width"
    private const val KEY_HEIGHT = "keyboard_height"
    private const val KEY_PAD_H = "pad_h"
    private const val KEY_PAD_V = "pad_v"
    private const val KEY_GAP = "key_gap"
    private const val KEY_RESIZE_HANDLES = "resize_handles"
    private const val KEY_MISTOUCH = "mistouch_guard"
    private const val KEY_ONE_HAND = "one_hand"
    private const val KEY_SUGGESTION_STRIP = "suggestion_strip"
    private const val KEY_EMOJI_KEY = "emoji_key"
    private const val KEY_ADAPTIVE = "adaptive_theme"
    private const val KEY_RGB_MODE = "rgb_mode"
    private const val KEY_SOUND_PACK = "sound_pack"
    private const val KEY_BG_KIND = "bg_kind"
    private const val KEY_WALLPAPER = "wallpaper_uri"
    private const val KEY_VIDEO = "video_uri"
    private const val KEY_BG_ANIM = "bg_anim"
    private const val KEY_BG_DIM = "bg_dim"
    private const val KEY_CUSTOM_ACCENT = "custom_accent"
    private const val KEY_CUSTOM_ACCENT2 = "custom_accent2"
    private const val KEY_CUSTOM_BG = "custom_bg"
    private const val KEY_SUGGESTIONS = "suggestions"
    private const val KEY_AUTOCORRECT = "autocorrect"
    private const val KEY_AUTOCAP = "auto_cap"
    private const val KEY_DOUBLE_SPACE = "double_space_period"
    private const val KEY_POPUPS = "key_popups"
    private const val KEY_HAPTICS = "haptics"
    private const val KEY_SOUND = "sound"
    private const val KEY_STICKER = "sticker"
    private const val KEY_CLIPBOARD = "clipboard_history"
    private const val KEY_INCOGNITO = "incognito"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_FLOATING = "floating"
    private const val KEY_FLOATING_X = "floating_x"
    private const val KEY_FLOATING_Y = "floating_y"
    private const val KEY_SCHEMA = "prefs_schema"
    private const val SCHEMA_VERSION = 2
    private const val KEY_SNIPPETS = "snippets_v1"
    private const val KEY_CLIPS = "clips_v1"
    private const val KEY_RECENT_EMOJI = "recent_emoji_v1"
    private const val KEY_USER_WORDS = "user_words_v1"

    private const val MAX_CLIPS = 24
    private const val MAX_CLIP_CHARS = 6000
    private const val MAX_RECENT_EMOJIS = 24
    private const val MAX_USER_WORDS = 400

    private val DEFAULT_SNIPPETS =
      listOf(
        Snippet("omw", "On my way!"),
        Snippet("brb", "Be right back"),
        Snippet("ttyl", "Talk to you later"),
        Snippet("ty", "Thank you!"),
        Snippet("gm", "Good morning!"),
        Snippet("idk", "I don't know"),
      )

    @Volatile private var instance: SettingsStore? = null

    fun get(context: Context): SettingsStore {
      return instance
        ?: synchronized(this) {
          instance ?: SettingsStore(context.applicationContext).also { instance = it }
        }
    }
  }
}
