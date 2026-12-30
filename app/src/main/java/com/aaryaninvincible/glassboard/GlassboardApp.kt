package com.aaryaninvincible.glassboard

import android.app.Application
import com.aaryaninvincible.glassboard.update.UpdateManager

/** Application entry point so the integrity check runs before any activity or IME service. */
class GlassboardApp : Application() {
  override fun onCreate() {
    super.onCreate()
    IntegrityGuard.enforce(this)
    UpdateManager.checkIfStale(this)
  }
}
