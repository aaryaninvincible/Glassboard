package com.aaryaninvincible.glassboard.ui.home

import android.view.HapticFeedbackConstants
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aaryaninvincible.glassboard.data.SettingsStore
import com.aaryaninvincible.glassboard.ui.keyboard.EditorSession
import com.aaryaninvincible.glassboard.ui.keyboard.GbIcon
import com.aaryaninvincible.glassboard.ui.keyboard.GbIconView
import com.aaryaninvincible.glassboard.ui.keyboard.GlassboardKeyboard
import com.aaryaninvincible.glassboard.ui.keyboard.KeySoundPlayer
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardEngine
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardFeedback
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardUiModel
import com.aaryaninvincible.glassboard.ui.theme.GbFonts
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import com.aaryaninvincible.glassboard.update.UpdateManager
import com.aaryaninvincible.glassboard.update.toBanner

/** In-memory editor that behaves like a small InputConnection, used only by the in-app preview. */
internal class DemoEditorSession : EditorSession {
  var text by mutableStateOf("")
    private set
  var cursor by mutableIntStateOf(0)
    private set

  private var composingStart = -1
  private var composingEnd = -1

  val hasComposing: Boolean get() = composingStart >= 0

  override fun commitText(text: String) {
    val start = if (composingStart >= 0) composingStart else cursor
    val end = if (composingStart >= 0) composingEnd else cursor
    val next = this.text.substring(0, start) + text + this.text.substring(end)
    this.text = next.take(MAX_CHARS)
    cursor = (start + text.length).coerceAtMost(this.text.length)
    composingStart = -1
    composingEnd = -1
  }

  override fun setComposingText(text: String) {
    val start = if (composingStart >= 0) composingStart else cursor
    val end = if (composingStart >= 0) composingEnd else cursor
    val next = (this.text.substring(0, start) + text + this.text.substring(end)).take(MAX_CHARS)
    this.text = next
    if (text.isEmpty()) {
      cursor = start.coerceAtMost(next.length)
      composingStart = -1
      composingEnd = -1
    } else {
      composingStart = start
      composingEnd = (start + text.length).coerceAtMost(next.length)
      cursor = composingEnd
    }
  }

  override fun finishComposingText() {
    composingStart = -1
    composingEnd = -1
  }

  override fun deleteBackwardCodePoint() {
    if (composingStart >= 0) {
      text = text.removeRange(composingStart.coerceAtMost(text.length), composingEnd.coerceAtMost(text.length))
      cursor = composingStart.coerceAtMost(text.length)
      composingStart = -1
      composingEnd = -1
      return
    }
    if (cursor <= 0 || text.isEmpty()) return
    var start = cursor - 1
    if (start > 0 && Character.isLowSurrogate(text[start]) && Character.isHighSurrogate(text[start - 1])) start--
    text = text.removeRange(start, cursor)
    cursor = start
  }

  override fun moveCursor(direction: Int) {
    composeIfNeeded()
    cursor = (cursor + direction).coerceIn(0, text.length)
  }

  override fun performEnter() {
    composeIfNeeded()
    commitText("\n")
  }

  override fun textBeforeCursor(maxChars: Int): String {
    if (maxChars <= 0) return ""
    val end = cursor.coerceIn(0, text.length)
    val start = (end - maxChars).coerceAtLeast(0)
    return text.substring(start, end)
  }

  fun clear() {
    text = ""
    cursor = 0
    composingStart = -1
    composingEnd = -1
  }

  /** The demo field is plain text, so screenshots paste as a small marker instead of an image. */
  override fun pasteImage(path: String) {
    composeIfNeeded()
    commitText(if (path.endsWith(".gif", ignoreCase = true)) "[Sticker]" else "[Screenshot]")
  }

  private fun composeIfNeeded() {
    if (composingStart >= 0) {
      composingStart = -1
      composingEnd = -1
    }
  }

  private companion object {
    const val MAX_CHARS = 1200
  }
}

/**
 * Sticky live-preview dock. It hosts the real [GlassboardKeyboard] wired to [DemoEditorSession]
 * instead of an InputConnection and stays anchored at the bottom of the screen, so every change
 * made in the Studio or overview grid shows up instantly without scrolling to find a preview.
 * [onOpenStudio] is fired by the keyboard's own settings key.
 */
@Composable
fun LiveKeyboardDock(
  collapsed: Boolean,
  onToggleCollapsed: () -> Unit,
  onOpenStudio: () -> Unit,
  soundPlayer: KeySoundPlayer,
  onOpenUpdates: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val density = LocalDensity.current.density
  val store = remember { SettingsStore.get(context) }
  val settings by store.settings.collectAsState()
  val snippets by store.snippets.collectAsState()
  val clips by store.clips.collectAsState()
  val recentEmojis by store.recentEmojis.collectAsState()
  val updateState by UpdateManager.state.collectAsState()
  val editor = remember { DemoEditorSession() }
  val previewSound = soundPlayer
  val openStudioState = rememberUpdatedState(onOpenStudio)

  val feedback =
    remember(view, context, previewSound) {
      object : KeyboardFeedback {
        override fun tap(heavy: Boolean, enter: Boolean) {
          val current = store.settings.value
          if (current.haptics) {
            runCatching { view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
          }
          if (current.sound) {
            previewSound.play(current.soundPack, current.theme.isMechanical, heavy, enter, current.theme.isWizard)
          }
        }

        override fun longPress() {
          if (store.settings.value.haptics) {
            runCatching { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
          }
        }

        override fun openSettings() = openStudioState.value()

        override fun switchKeyboard() {
          runCatching {
            context.getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
          }
        }

        override fun requestClipboardCapture() {
          // The in-app preview cannot listen in the background, so it grabs the current clipboard
          // on demand when the Clip panel opens: text and screenshots both land in the vault.
          // Runs on a worker thread so a slow clipboard provider never stalls the panel animation.
          val appContext = context.applicationContext
          Thread({
            val current = store.settings.value
            if (!current.clipboardHistory || current.incognito) return@Thread
            val cm = appContext.getSystemService(android.content.ClipboardManager::class.java) ?: return@Thread
            val clip = runCatching { cm.primaryClip }.getOrNull() ?: return@Thread
            if (clip.itemCount == 0) return@Thread
            val sensitive = clip.description.extras?.getBoolean("android.content.extra.IS_SENSITIVE", false) == true
            if (sensitive) return@Thread
            val item = clip.getItemAt(0)
            val uri = item.uri
            val mime = clip.description.getMimeType(0) ?: uri?.let { runCatching { appContext.contentResolver.getType(it) }.getOrNull() }
            if (uri != null && com.aaryaninvincible.glassboard.data.ClipImageSaver.isImageClip(appContext, mime, clip.description, uri)) {
              val savedPath = com.aaryaninvincible.glassboard.data.ClipImageSaver.save(appContext, uri)
              savedPath?.let { store.addImageClip(it) }
              return@Thread
            }
            val text = runCatching { item.coerceToText(appContext)?.toString() }.getOrNull()?.trim().orEmpty()
            if (text.isNotEmpty() && (uri == null || text != uri.toString())) store.addClip(text)
          }, "glassboard-clip-host").start()
        }
      }
    }

  val engine = remember { KeyboardEngine(store, editor, feedback, density) }

  LaunchedEffect(engine) {
    engine.startInput(password = false, autoCaps = true, startOnSymbols = false, restarting = false)
  }
  LaunchedEffect(engine, settings.suggestions, settings.incognito, settings.autoCorrect, settings.autoCapitalize) {
    engine.refreshSettings()
  }

  // The dock header stays on the fixed AMOLED chrome too, so only the keyboard itself follows the
  // selected theme.
  val chromeTheme = remember { GbTheme.NOTHING.chrome() }
  // The keyboard state is read lazily by the keyboard itself, so typing never recomposes this dock.
  val model =
    remember(engine, settings, clips, recentEmojis, snippets) {
      KeyboardUiModel({ engine.state }, settings, clips, recentEmojis, snippets)
    }
  val dockShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(dockShape)
        .background(Brush.verticalGradient(listOf(Color(0xFF0C0C0C), Color(0xFF050505), Color.Black)))
        .drawBehind {
          drawLine(
            brush =
              Brush.horizontalGradient(
                listOf(Color.Transparent, chromeTheme.accent.copy(alpha = 0.55f), chromeTheme.accent2.copy(alpha = 0.55f), Color.Transparent)
              ),
            start = Offset(size.width * 0.06f, 0.6.dp.toPx()),
            end = Offset(size.width * 0.94f, 0.6.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
          )
        }
        .navigationBarsPadding(),
  ) {
    // ---- Dock header: live indicator, typed output, quick actions -------------------------------
    Column(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 6.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(width = 22.dp, height = 3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.22f)))
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(chromeTheme.accent))
        Spacer(Modifier.width(5.dp))
        Text(
          text = "LIVE PREVIEW",
          color = chromeTheme.accent,
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.3.sp,
          fontFamily = GbFonts.Mono,
          maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        if (editor.text.isNotEmpty()) {
          DockChip(text = "Clear", accent = false, theme = chromeTheme) {
            engine.resetComposition()
            editor.clear()
          }
          Spacer(Modifier.width(5.dp))
        }
        DockChip(text = "Studio", accent = true, theme = chromeTheme, icon = GbIcon.SPARKLE, onClick = onOpenStudio)
        Spacer(Modifier.width(4.dp))
        Box(
          modifier =
            Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.06f))
              .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleCollapsed),
          contentAlignment = Alignment.Center,
        ) {
          GbIconView(
            icon = GbIcon.EXPAND,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(13.dp).rotate(if (collapsed) 0f else 180f),
            strokeScale = 1.15f,
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      // Mini editor output: what the demo keys have typed so far.
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(30.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(Color.Black)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(11.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (editor.text.isEmpty()) {
          Text(
            text = if (collapsed) "Preview hidden — tap the chevron to show the keyboard." else "Tap the keys to test · every setting edits this keyboard live",
            color = Color.White.copy(alpha = 0.40f),
            fontSize = 11.5.sp,
            fontFamily = GbFonts.Mono,
            maxLines = 1,
          )
        } else {
          val annotated: AnnotatedString =
            buildAnnotatedString {
              val cursorIndex = editor.cursor.coerceIn(0, editor.text.length)
              val shown = editor.text.replace('\n', '⏎')
              val safeCursor = cursorIndex.coerceIn(0, shown.length)
              append(shown.substring(0, safeCursor))
              withStyle(SpanStyle(color = chromeTheme.accent, fontWeight = FontWeight.Bold)) { append("▏") }
              append(shown.substring(safeCursor))
            }
          Text(
            text = annotated,
            color = Color.White.copy(alpha = 0.94f),
            fontSize = 13.sp,
            fontFamily = GbFonts.Mono,
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    }

    if (!collapsed) {
      Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))) {
        GlassboardKeyboard(
          model = model,
          actions = engine,
          modifier = Modifier.fillMaxWidth(),
          updateBanner = updateState.toBanner(),
          onUpdateClick = onOpenUpdates,
        )
      }
    } else {
      Spacer(Modifier.height(2.dp))
    }
  }
}

@Composable
private fun DockChip(
  text: String,
  accent: Boolean,
  theme: com.aaryaninvincible.glassboard.ui.theme.GbTheme,
  icon: GbIcon = GbIcon.NONE,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .height(28.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(if (accent) Brush.horizontalGradient(listOf(theme.accent, theme.accent2)) else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.08f))))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (icon != GbIcon.NONE) {
      GbIconView(icon = icon, tint = if (accent) Color(0xFF021018) else Color.White.copy(alpha = 0.82f), modifier = Modifier.size(11.dp), strokeScale = 1.15f)
    }
    Text(
      text = text,
      color = if (accent) Color(0xFF021018) else Color.White.copy(alpha = 0.82f),
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = GbFonts.Mono,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
