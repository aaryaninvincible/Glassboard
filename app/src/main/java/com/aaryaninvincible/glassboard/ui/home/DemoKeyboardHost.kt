package com.aaryaninvincible.glassboard.ui.home

import android.view.HapticFeedbackConstants
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aaryaninvincible.glassboard.data.SettingsStore
import com.aaryaninvincible.glassboard.ui.keyboard.EditorSession
import com.aaryaninvincible.glassboard.ui.keyboard.GlassboardKeyboard
import com.aaryaninvincible.glassboard.ui.keyboard.KeySoundPlayer
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardEngine
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardFeedback
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardUiModel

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
  maxPreviewHeight: androidx.compose.ui.unit.Dp,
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

  // The keyboard state is read lazily by the keyboard itself, so typing never recomposes this dock.
  val model =
    remember(engine, settings, clips, recentEmojis, snippets) {
      KeyboardUiModel({ engine.state }, settings, clips, recentEmojis, snippets)
    }
  val accent = settings.theme.accent
  val scroll = rememberScrollState()
  LaunchedEffect(editor.text, editor.cursor, scroll.maxValue) {
    if (editor.cursor == editor.text.length) scroll.scrollTo(scroll.maxValue)
  }
  Column(modifier.fillMaxWidth().background(Color(0xFF101116)).navigationBarsPadding()) {
    Row(
      Modifier.fillMaxWidth()
        .then(if (collapsed) Modifier.clickable(onClick = onToggleCollapsed) else Modifier)
        .padding(horizontal = 14.dp).height(50.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(Modifier.size(10.dp).clip(CircleShape).background(accent))
      if (collapsed) {
        Text("Preview · " + settings.theme.title, Modifier.weight(1f), color = Color.White,
          fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
      } else {
        Box(Modifier.weight(1f).horizontalScroll(scroll)) {
          if (editor.text.isEmpty()) {
            Text("Try typing here", color = Color(0xFFBAC0CE), fontSize = 15.sp)
          } else {
            val text = editor.text.replace('\n', '⏎')
            val cursor = editor.cursor.coerceIn(0, text.length)
            Text(buildAnnotatedString {
              append(text.take(cursor))
              withStyle(SpanStyle(color = accent)) { append("▏") }
              append(text.drop(cursor))
            }, color = Color.White, fontSize = 15.sp, maxLines = 1)
          }
        }
        if (editor.text.isNotEmpty()) {
          Box(Modifier.height(48.dp).clickable {
            engine.resetComposition()
            editor.clear()
          }.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
            Text("Clear", color = Color.White, fontSize = 13.sp)
          }
        }
      }
      Box(Modifier.height(48.dp).then(if (collapsed) Modifier else Modifier.clickable(onClick = onToggleCollapsed))
        .padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        Text(if (collapsed) "Show" else "Hide", color = Color(0xFFD6E7FF), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
      }
    }
    if (!collapsed) {
      GlassboardKeyboard(
        model = model,
        actions = engine,
        modifier = Modifier.fillMaxWidth().heightIn(max = maxPreviewHeight.coerceAtLeast(170.dp)),
      )
    }
  }
}
