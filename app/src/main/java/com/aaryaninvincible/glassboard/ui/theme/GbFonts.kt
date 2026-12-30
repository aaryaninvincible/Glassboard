package com.aaryaninvincible.glassboard.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.aaryaninvincible.glassboard.R

/** Bundled offline typography for the Nothing-style look. Licences live in assets/licenses. */
object GbFonts {
  /** Doto: open-source dot-matrix face, used for keycaps and Nothing headings. */
  val Dot: FontFamily = FontFamily(Font(R.font.doto))

  /** Space Mono: clean technical monospace for labels and secondary UI. */
  val Mono: FontFamily = FontFamily(Font(R.font.space_mono), Font(R.font.space_mono_bold, FontWeight.Bold))

  /** Harry P: rough wizard-book display face used by the Harry Potter themes (Latin-only). */
  val Magic: FontFamily = FontFamily(Font(R.font.harry_p))

  /** True for labels that can use the Latin-only dot font; other scripts keep system fallback. */
  fun dotOrFallback(text: String, fallback: FontFamily = FontFamily.SansSerif): FontFamily =
    if (text.all { it.code < 0x0250 }) Dot else fallback
}
