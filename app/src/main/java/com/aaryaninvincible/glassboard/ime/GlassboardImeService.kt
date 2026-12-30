package com.aaryaninvincible.glassboard.ime

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.SystemClock
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.aaryaninvincible.glassboard.IntegrityGuard
import com.aaryaninvincible.glassboard.MainActivity
import com.aaryaninvincible.glassboard.data.ClipImageSaver
import com.aaryaninvincible.glassboard.data.SettingsStore
import com.aaryaninvincible.glassboard.ui.keyboard.GlassboardKeyboard
import com.aaryaninvincible.glassboard.ui.keyboard.KeySoundPlayer
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardEngine
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardFeedback
import com.aaryaninvincible.glassboard.ui.keyboard.KeyboardUiModel
import com.aaryaninvincible.glassboard.ui.theme.GlassboardTheme
import com.aaryaninvincible.glassboard.update.UpdateManager
import com.aaryaninvincible.glassboard.update.toBanner
import java.io.File

/**
 * Glassboard's InputMethodService. It hosts the shared Compose keyboard, bridges it to the focused
 * editor through [InputConnection], captures clipboard history only while visible, and exposes the
 * small update strip. Typing data never leaves the device; the only network traffic is the in-app
 * GitHub release check owned by [UpdateManager].
 */
class GlassboardImeService :
  InputMethodService(),
  LifecycleOwner,
  ViewModelStoreOwner,
  SavedStateRegistryOwner {

  private val lifecycleRegistry = LifecycleRegistry(this)
  private val savedStateRegistryController = SavedStateRegistryController.create(this)
  private val store = ViewModelStore()

  override val lifecycle: Lifecycle get() = lifecycleRegistry
  override val viewModelStore: ViewModelStore get() = store
  override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

  private lateinit var prefs: SettingsStore
  private lateinit var engine: KeyboardEngine
  private lateinit var clipboardManager: ClipboardManager
  private lateinit var keySound: KeySoundPlayer
  private var rootView: View? = null
  private var clipboardListening = false
  private var suppressNextClipCapture = false
  private var floatingActive = false
  private val floatingBounds = Rect()

  /** Single worker so clipboard reads and screenshot decoding never block the keyboard UI thread. */
  private val clipWorker = java.util.concurrent.Executors.newSingleThreadExecutor { r ->
    Thread(r, "glassboard-clip").apply { isDaemon = true }
  }

  private val clipListener = ClipboardManager.OnPrimaryClipChangedListener { clipWorker.execute { capturePrimaryClip() } }

  private val editor =
    object : com.aaryaninvincible.glassboard.ui.keyboard.EditorSession {
      override fun commitText(text: String) {
        currentInputConnection?.commitText(text, 1)
      }

      override fun setComposingText(text: String) {
        val ic = currentInputConnection ?: return
        ic.setComposingText(text, 1)
      }

      override fun finishComposingText() {
        currentInputConnection?.finishComposingText()
      }

      override fun deleteBackwardCodePoint() {
        val ic = currentInputConnection ?: return
        val deleted = ic.deleteSurroundingTextInCodePoints(1, 0)
        if (!deleted) {
          val ok = ic.deleteSurroundingText(1, 0)
          if (!ok) sendKey(ic, KeyEvent.KEYCODE_DEL)
        }
      }

      override fun moveCursor(direction: Int) {
        val ic = currentInputConnection ?: return
        val extracted = runCatching { ic.getExtractedText(ExtractedTextRequest(), 0) }.getOrNull()
        val length = extracted?.text?.length
        if (extracted != null && length != null && extracted.selectionStart >= 0) {
          val target = (extracted.selectionStart + direction).coerceIn(0, length)
          ic.setSelection(target, target)
        } else {
          sendKey(ic, if (direction < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT)
        }
      }

      override fun performEnter() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val inputType = info?.inputType ?: 0
        val imeOptions = info?.imeOptions ?: 0
        val action = imeOptions and EditorInfo.IME_MASK_ACTION
        val isText = (inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
        val multiLine = isText && (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        val handled =
          if (!noEnterAction && !multiLine && action != EditorInfo.IME_ACTION_NONE) {
            runCatching { ic.performEditorAction(action) }.getOrDefault(false)
          } else {
            false
          }
        if (!handled) sendKey(ic, KeyEvent.KEYCODE_ENTER)
      }

      override fun textBeforeCursor(maxChars: Int): String =
        currentInputConnection?.getTextBeforeCursor(maxChars, 0)?.toString() ?: ""

      override fun pasteImage(path: String) {
        val ic = currentInputConnection ?: return
        val file = File(path)
        if (!file.exists()) return
        val uri =
          runCatching { FileProvider.getUriForFile(this@GlassboardImeService, "$packageName.files", file) }.getOrNull()
            ?: return
        // 1. Rich editors that advertise image MIME support receive the screenshot directly.
        //    commitContent() returns false when the editor does not accept image content.
        val info = currentInputEditorInfo
        if (info != null) {
          val committed =
            runCatching {
              val mime =
                when {
                  file.name.endsWith(".gif", ignoreCase = true) -> "image/gif"
                  file.name.endsWith(".png", ignoreCase = true) -> "image/png"
                  else -> "image/jpeg"
                }
              val description = ClipDescription("Glassboard image", arrayOf(mime))
              val contentInfo = InputContentInfoCompat(uri, description, null)
              InputConnectionCompat.commitContent(
                ic,
                info,
                contentInfo,
                InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                null,
              )
            }.getOrDefault(false)
          if (committed) return
        }
        // 2. Fallback: put the screenshot on the system clipboard as a content URI so the user can
        //    paste it into apps that do not accept rich input content directly.
        runCatching {
          suppressNextClipCapture = true
          clipboardManager.setPrimaryClip(ClipData.newUri(contentResolver, "Glassboard screenshot", uri))
        }
      }
    }

  private val feedback =
    object : KeyboardFeedback {
      override fun tap(heavy: Boolean, enter: Boolean) {
        val settings = prefs.settings.value
        if (settings.haptics) {
          runCatching { rootView?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
        }
        if (settings.sound) {
          keySound.play(settings.soundPack, settings.theme.isMechanical, heavy, enter, settings.theme.isWizard)
        }
      }

      override fun longPress() {
        if (prefs.settings.value.haptics) {
          runCatching { rootView?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }
        }
      }

      override fun openSettings() {
        val intent =
          Intent(this@GlassboardImeService, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        runCatching { startActivity(intent) }
      }

      override fun switchKeyboard() {
        runCatching { getSystemService(InputMethodManager::class.java).showInputMethodPicker() }
      }

      override fun requestClipboardCapture() {
        // Pick up whatever is already on the clipboard when the vault is opened, in case it was
        // copied before the keyboard became visible. Runs off the main thread because a slow
        // clipboard provider must never freeze the panel animation.
        if (!clipWorker.isShutdown) clipWorker.execute { capturePrimaryClip() }
      }
    }

  override fun onCreate() {
    super.onCreate()
    IntegrityGuard.enforce(this)
    prefs = SettingsStore.get(this)
    clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    keySound = KeySoundPlayer(this)
    engine = KeyboardEngine(prefs, editor, feedback, resources.displayMetrics.density)
    savedStateRegistryController.performRestore(null)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    window?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
  }

  override fun onCreateInputView(): View {
    val navBottomPx = mutableIntStateOf(0)
    val view =
      ComposeView(this).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
        setViewTreeLifecycleOwner(this@GlassboardImeService)
        setViewTreeViewModelStoreOwner(this@GlassboardImeService)
        setViewTreeSavedStateRegistryOwner(this@GlassboardImeService)
        setBackgroundColor(Color.TRANSPARENT)
        setContent {
          val settings by prefs.settings.collectAsState()
          val snippets by prefs.snippets.collectAsState()
          val clips by prefs.clips.collectAsState()
          val recentEmojis by prefs.recentEmojis.collectAsState()
          val updateState by UpdateManager.state.collectAsState()
          val adaptiveTheme by remember(engine) { derivedStateOf { engine.state.adaptiveTheme } }
          val adaptive = adaptiveTheme
          val effectiveSettings = if (settings.adaptiveTheme && adaptive != null) settings.copy(theme = adaptive) else settings
          val bottomInset = (navBottomPx.intValue / resources.displayMetrics.density).dp
          val model =
            remember(engine, effectiveSettings, clips, recentEmojis, snippets) {
              KeyboardUiModel({ engine.state }, effectiveSettings, clips, recentEmojis, snippets)
            }
          LaunchedEffect(settings.adaptiveTheme) { engine.refreshSettings() }
          GlassboardTheme(theme = effectiveSettings.theme) {
            GlassboardKeyboard(
              model = model,
              actions = engine,
              bottomInset = bottomInset,
              floatingSupported = true,
              onFloatingChanged = { floating -> setFloatingMode(floating) },
              onFloatingBounds = { left, top, right, bottom ->
                floatingBounds.set(left, top, right, bottom)
                if (floatingActive) refreshFloatingInsets()
              },
              updateBanner = updateState.toBanner(),
              onUpdateClick = { UpdateManager.startUpdate(this@GlassboardImeService) },
            )
          }
        }
      }
    // Compose installs its window recomposer on the IME window's content view and resolves the
    // lifecycle owner from that subtree, so the window decor (not just this ComposeView) has to
    // carry the view-tree owners or composition crashes as soon as the window attaches.
    val decor = window?.window?.decorView
    decor?.let { decorView ->
      decorView.setViewTreeLifecycleOwner(this@GlassboardImeService)
      decorView.setViewTreeViewModelStoreOwner(this@GlassboardImeService)
      decorView.setViewTreeSavedStateRegistryOwner(this@GlassboardImeService)
      // The IME window's DecorView receives WindowInsets first; listening on the ComposeView is
      // too late because the dialog decor consumes system-bar insets before they reach children.
      ViewCompat.setOnApplyWindowInsetsListener(decorView) { v, insets ->
        // Keep the navigation-bar inset as bottom padding so keys clear the gesture pill.
        navBottomPx.intValue =
          maxOf(
            insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom,
            insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom,
          )
        ViewCompat.onApplyWindowInsets(v, insets)
      }
      ViewCompat.requestApplyInsets(decorView)
    }
    rootView = view
    view.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    return view
  }

  override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(info, restarting)
    val editorInfo = info ?: currentInputEditorInfo
    // Re-apply the window mode on every show: a previous session may have left the other layout.
    setFloatingMode(prefs.settings.value.floating, force = true)
    engine.startInput(
      password = isPrivateEditor(editorInfo),
      autoCaps = editorInfo?.initialCapsMode != 0,
      // OTP boxes, phone-unlock PINs and other numeric fields open straight on the number tray.
      startOnSymbols = wantsNumberTray(editorInfo),
      restarting = restarting,
      packageName = editorInfo?.packageName,
    )
    if (!clipboardListening) {
      clipboardManager.addPrimaryClipChangedListener(clipListener)
      clipboardListening = true
    }
    lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    // Pick up the latest release check (throttled), and auto-resume an update that was waiting
    // for the install-permission screen.
    UpdateManager.checkIfStale(this)
    UpdateManager.resumePending(this)
  }

  override fun onFinishInputView(finishingInput: Boolean) {
    engine.finishInput()
    unregisterClipListener()
    // Drop below STARTED while hidden so key press effects stop running in the background.
    if (lifecycleRegistry.currentState != Lifecycle.State.CREATED && lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
      lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }
    super.onFinishInputView(finishingInput)
  }

  override fun onUpdateSelection(
    oldSelStart: Int,
    oldSelEnd: Int,
    newSelStart: Int,
    newSelEnd: Int,
    candidatesStart: Int,
    candidatesEnd: Int,
  ) {
    super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
    engine.onUpdateSelection(candidatesStart, candidatesEnd, newSelStart, newSelEnd)
  }

  override fun onEvaluateFullscreenMode(): Boolean = false

  private fun setFloatingMode(floating: Boolean, force: Boolean = false) {
    if (!force && floatingActive == floating) return
    floatingActive = floating
    val win = window?.window ?: return
    if (floating) {
      // A floating card needs a full-screen IME window so it can be dragged anywhere on screen;
      // onComputeInsets below confines touch delivery to the card itself.
      win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
    } else {
      win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
      floatingBounds.setEmpty()
      refreshFloatingInsets()
    }
  }

  private fun refreshFloatingInsets() {
    val decor = window?.window?.decorView ?: return
    decor.requestLayout()
    ViewCompat.requestApplyInsets(decor)
  }

  override fun onComputeInsets(outInsets: Insets) {
    super.onComputeInsets(outInsets)
    if (!floatingActive || floatingBounds.isEmpty) return
    val fullHeight = window?.window?.decorView?.height?.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
    // The app keeps its full height (nothing is "covered") and only the card rectangle receives
    // touches; everywhere else the IME window is transparent to the app underneath.
    outInsets.contentTopInsets = fullHeight
    outInsets.visibleTopInsets = floatingBounds.top.coerceIn(0, fullHeight)
    outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_REGION
    outInsets.touchableRegion.set(floatingBounds)
  }

  /**
   * Always allow the soft keyboard to appear when an editor asks for it, even if a physical
   * keyboard is attached (tablets, Chromebooks, emulators). The stock heuristic hides the IME
   * in that case and made the keyboard never show.
   */
  override fun onEvaluateInputViewShown(): Boolean = true

  override fun onDestroy() {
    unregisterClipListener()
    clipWorker.shutdownNow()
    if (::keySound.isInitialized) runCatching { keySound.release() }
    if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
      lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
    }
    store.clear()
    super.onDestroy()
  }

  private fun isPrivateEditor(info: EditorInfo?): Boolean {
    if (info == null) return false
    val inputType = info.inputType
    val cls = inputType and InputType.TYPE_MASK_CLASS
    val variation = inputType and InputType.TYPE_MASK_VARIATION
    if (cls == InputType.TYPE_CLASS_TEXT) {
      if (
        variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
          variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
          variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
      ) {
        return true
      }
    }
    if (cls == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) return true
    val noLearning = (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
    return noLearning
  }

  /** True for fields where the first thing the user needs is digits: OTP, PIN, phone, amount. */
  private fun wantsNumberTray(info: EditorInfo?): Boolean {
    if (info == null) return false
    val inputType = info.inputType
    val cls = inputType and InputType.TYPE_MASK_CLASS
    if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) return true
    if (cls == InputType.TYPE_CLASS_DATETIME) return false
    // Some apps use a text field with OTP/PIN hints or private options instead of a numeric type.
    val hint =
      buildString {
        info.hintText?.let { append(it).append(' ') }
        info.privateImeOptions?.let { append(it).append(' ') }
      }.lowercase()
    if (hint.isEmpty()) return false
    val keywords =
      listOf("otp", "one-time", "one time", "passcode", "pass code", "pin code", "pincode", "verification code", "2fa", "cvv", "phone number", "mobile number")
    return keywords.any { hint.contains(it) }
  }

  private fun capturePrimaryClip() {
    if (suppressNextClipCapture) {
      suppressNextClipCapture = false
      return
    }
    if (!::engine.isInitialized || !engine.isClipboardCaptureAllowed()) return
    val clip = runCatching { clipboardManager.primaryClip }.getOrNull() ?: return
    if (clip.itemCount == 0) return
    // Respect apps that mark a clip as sensitive (password managers etc.).
    val sensitive = clip.description.extras?.getBoolean("android.content.extra.IS_SENSITIVE", false) == true
    if (sensitive) return
    val item = clip.getItemAt(0)
    val uri = item.uri
    val mimeType = clip.description.getMimeType(0) ?: uri?.let { runCatching { contentResolver.getType(it) }.getOrNull() }
    if (uri != null && ClipImageSaver.isImageClip(this, mimeType, clip.description, uri)) {
      val saved = ClipImageSaver.save(this, uri)
      if (saved != null) {
        prefs.addImageClip(saved)
        return
      }
    }
    val text = runCatching { item.coerceToText(this)?.toString() }.getOrNull()?.trim().orEmpty()
    // A URI-only clip (unsupported file type) coerces to its own URI string; don't vault that.
    if (text.isEmpty() || (uri != null && text == uri.toString())) return
    prefs.addClip(text)
  }

  private fun unregisterClipListener() {
    if (clipboardListening) {
      runCatching { clipboardManager.removePrimaryClipChangedListener(clipListener) }
      clipboardListening = false
    }
  }

  private fun sendKey(ic: InputConnection, keyCode: Int) {
    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
  }
}
