package com.aaryaninvincible.glassboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aaryaninvincible.glassboard.ui.home.HomeScreen
import com.aaryaninvincible.glassboard.ui.home.ImeStatus
import com.aaryaninvincible.glassboard.update.UpdateManager

/**
 * Setup, customisation and interactive preview host for Glassboard. The real typing surface is
 * hosted by the IME service; this activity only configures it and lets people try it in-app.
 */
class MainActivity : ComponentActivity() {

  private var imeStatus by mutableStateOf(ImeStatus(enabled = false, selected = false))

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    IntegrityGuard.enforce(this)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      HomeScreen(
        imeStatus = imeStatus,
        onEnableKeyboard = ::openKeyboardSettings,
        onChooseKeyboard = ::showKeyboardPicker,
        onRefreshStatus = ::refreshImeStatus,
      )
    }
    refreshImeStatus()
  }

  override fun onResume() {
    super.onResume()
    refreshImeStatus()
    UpdateManager.resumePending(this)
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) refreshImeStatus()
  }

  private fun refreshImeStatus() {
    val imm = getSystemService(InputMethodManager::class.java)
    val enabled =
      runCatching { imm?.enabledInputMethodList?.any { it.packageName == packageName } == true }
        .getOrDefault(false)
    val selectedId =
      runCatching { Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) }
        .getOrNull()
    val selected = selectedId?.startsWith("$packageName/") == true
    val next = ImeStatus(enabled = enabled, selected = selected)
    if (next != imeStatus) imeStatus = next
  }

  private fun openKeyboardSettings() {
    runCatching { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
  }

  private fun showKeyboardPicker() {
    runCatching {
      getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
    }
  }
}
