package com.aaryaninvincible.glassboard.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.isActive
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.aaryaninvincible.glassboard.data.SettingsState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * A Glassboard keyboard palette. Bundled themes cover dark glass, RGB gaming, a mechanical keycap
 * skin, light moods and a user-built custom theme. The app chrome always stays pure-black AMOLED;
 * the keyboard canvas follows [canvas] so light themes really are light.
 */
data class GbTheme(
  val key: String,
  val title: String,
  val note: String,
  val accent: Color,
  val accent2: Color,
  val accent3: Color,
  val deep: Color,
  val keyTint: Color,
  val canvas: Color = Color.Black,
  val isLight: Boolean = false,
  val isMechanical: Boolean = false,
  val isRgb: Boolean = false,
  val isCustom: Boolean = false,
  /** Nothing-style palette: pure black, monochrome ink, dotted labels and hairline surfaces. */
  val isNothing: Boolean = false,
) {
  /** True for the Harry Potter house and magic themes (bundled font, sounds and effects). */
  val isWizard: Boolean get() = key in WIZARD_KEYS

  /** App chrome always uses the minimal Nothing black/white/red palette, whatever the keyboard theme. */
  fun chrome(): GbTheme =
    copy(
      accent = Color.White,
      accent2 = Color(0xFF9A9A9A),
      accent3 = NOTHING_RED,
      deep = Color.Black,
      keyTint = Color.White,
      canvas = Color.Black,
      isLight = false,
      isMechanical = false,
      isRgb = false,
      isCustom = false,
      isNothing = true,
    )

  /** Text/icon colour for keyboard chrome, derived from the canvas so light themes stay legible. */
  fun ink(alpha: Float = 1f): Color =
    if (isLight) Color(0xFF0B1220).copy(alpha = alpha) else Color.White.copy(alpha = alpha)

  /** Cycles hues for RGB gaming themes. [phase] runs 0..1, [mode]: 0 cycle, 1 wave, 2 breathe, 3 static. */
  fun rgbVariant(phase: Float, mode: Int): GbTheme {
    if (!isRgb) return this
    val deg = phase * 360f
    return when (mode) {
      0 ->
        copy(
          accent = hsvColor(deg),
          accent2 = hsvColor((deg + 120f) % 360f),
          accent3 = hsvColor((deg + 240f) % 360f),
          keyTint = hsvColor((deg + 60f) % 360f, 0.35f, 1f),
        )
      1 -> {
        val fast = (phase * 720f) % 360f
        copy(
          accent = hsvColor(fast),
          accent2 = hsvColor((fast + 55f) % 360f),
          accent3 = hsvColor((fast + 110f) % 360f),
          keyTint = hsvColor((fast + 30f) % 360f, 0.4f, 1f),
        )
      }
      2 -> {
        val pulse = 0.5f + 0.5f * sin(phase * 2f * PI.toFloat())
        copy(
          accent = hsvColor(312f, 0.95f, 0.58f + 0.42f * pulse),
          accent2 = hsvColor(190f, 0.9f, 0.58f + 0.42f * (1f - pulse)),
          accent3 = hsvColor(265f, 0.9f, 0.58f + 0.42f * pulse),
        )
      }
      else -> this
    }
  }

  val interactive get() = key == "LIQUID" || key == "HANAMI" || key == "MOONCAT"

  companion object {
    val LIQUID = GbTheme(
      "LIQUID", "Liquid Glass", "Floating keys and water ripples",
      Color(0xFF9FFFF6), Color(0xFF60CEFF), Color(0xFFC2DEFF),
      Color(0xFF032039), Color(0xFFA7F5FF), Color(0xFF052039),
    )
    val HANAMI = GbTheme(
      "HANAMI", "Hanami", "Cherry blossoms and a little fox",
      Color(0xFFFFBADB), Color(0xFFFFCAAD), Color(0xFFEFA5FF),
      Color(0xFF391C3D), Color(0xFFFFCEE1), Color(0xFF321932),
    )
    val MOONCAT = GbTheme(
      "MOONCAT", "Mooncat", "Starlight and a lunar kitten",
      Color(0xFFD2BAFF), Color(0xFF8EDBFF), Color(0xFFFFC7F6),
      Color(0xFF181338), Color(0xFFD9CFFF), Color(0xFF15122E),
    )

    private val NOTHING_RED = Color(0xFFD71921)
    private val WIZARD_KEYS = setOf("GRYFFINDOR", "SLYTHERIN", "RAVENCLAW", "HUFFLEPUFF", "MOONRIDER", "NIMBUS")

    val NOTHING =
      GbTheme(
        key = "NOTHING",
        title = "Nothing",
        note = "Pure black · dot matrix · plain keys",
        accent = Color.White,
        accent2 = Color(0xFFBDBDBD),
        accent3 = NOTHING_RED,
        deep = Color.Black,
        keyTint = Color.White,
        isNothing = true,
      )
    val ABYSS =
      GbTheme(
        key = "ABYSS",
        title = "Abyss",
        note = "Glacier cyan + deep blue",
        accent = Color(0xFF62E8FF),
        accent2 = Color(0xFF3B82F6),
        accent3 = Color(0xFF8B5CF6),
        deep = Color(0xFF03101F),
        keyTint = Color(0xFF9BDCFF),
      )
    val GRYFFINDOR =
      GbTheme(
        key = "GRYFFINDOR",
        title = "Gryffindor",
        note = "Scarlet & gold · lion courage · floating candles",
        accent = Color(0xFFE63946),
        accent2 = Color(0xFFF4B942),
        accent3 = Color(0xFFD4A017),
        deep = Color(0xFF1A0608),
        keyTint = Color(0xFFFFD166),
        canvas = Color(0xFF140506),
        isNothing = false,
      )
    val SLYTHERIN =
      GbTheme(
        key = "SLYTHERIN",
        title = "Slytherin",
        note = "Emerald & silver · serpent ambition · slithering serpents",
        accent = Color(0xFF2ECC8F),
        accent2 = Color(0xFFC0C6D4),
        accent3 = Color(0xFF1A9E6E),
        deep = Color(0xFF03130C),
        keyTint = Color(0xFFBDEBD5),
        canvas = Color(0xFF03110A),
        isNothing = false,
      )
    val RAVENCLAW =
      GbTheme(
        key = "RAVENCLAW",
        title = "Ravenclaw",
        note = "Sapphire & bronze · eagle wisdom · thunderstorm",
        accent = Color(0xFF4E8FD9),
        accent2 = Color(0xFFC9A86A),
        accent3 = Color(0xFF8FB7E8),
        deep = Color(0xFF060C1A),
        keyTint = Color(0xFFD0E2F7),
        canvas = Color(0xFF070D18),
        isNothing = false,
      )
    val HUFFLEPUFF =
      GbTheme(
        key = "HUFFLEPUFF",
        title = "Hufflepuff",
        note = "Canary & charcoal · badger loyalty · golden bokeh",
        accent = Color(0xFFF2C230),
        accent2 = Color(0xFFF7E7A8),
        accent3 = Color(0xFFB68B1E),
        deep = Color(0xFF141003),
        keyTint = Color(0xFFF7E6A8),
        canvas = Color(0xFF100D03),
        isNothing = false,
      )
    val MOONRIDER =
      GbTheme(
        key = "MOONRIDER",
        title = "Moon Rider",
        note = "Silver moonglow · drifting stars",
        accent = Color(0xFF475569),
        accent2 = Color(0xFF64748B),
        accent3 = Color(0xFF94A3B8),
        deep = Color(0xFFE2E8F0),
        keyTint = Color(0xFF475569),
        canvas = Color(0xFFE9EEF5),
        isNothing = false,
        isLight = true,
      )
    val NIMBUS =
      GbTheme(
        key = "NIMBUS",
        title = "Nimbus",
        note = "Broomstick gold · storm flight · thunder",
        accent = Color(0xFFE8B64C),
        accent2 = Color(0xFFF6E7C1),
        accent3 = Color(0xFFC98A1B),
        deep = Color(0xFF141200),
        keyTint = Color(0xFFF7E6A8),
        canvas = Color(0xFF0F0D02),
        isNothing = false,
      )
    val NEBULA =
      GbTheme(
        key = "NEBULA",
        title = "Nebula",
        note = "Violet + rose + starlight",
        accent = Color(0xFFD0A2FF),
        accent2 = Color(0xFFF472B6),
        accent3 = Color(0xFF60A5FA),
        deep = Color(0xFF0B0518),
        keyTint = Color(0xFFE2CCFF),
      )
    val AURORA =
      GbTheme(
        key = "AURORA",
        title = "Aurora",
        note = "Emerald + teal + arctic sky",
        accent = Color(0xFF69F5D6),
        accent2 = Color(0xFF34D399),
        accent3 = Color(0xFF38BDF8),
        deep = Color(0xFF021310),
        keyTint = Color(0xFFA7F3D0),
      )
    val CHROME =
      GbTheme(
        key = "CHROME",
        title = "Chrome",
        note = "Liquid silver + ice blue",
        accent = Color(0xFFE6F4FF),
        accent2 = Color(0xFF94A3B8),
        accent3 = Color(0xFF7DD3FC),
        deep = Color(0xFF05080D),
        keyTint = Color(0xFFE2E8F0),
      )
    val VAPOR =
      GbTheme(
        key = "VAPOR",
        title = "Vapor",
        note = "Synthwave magenta + cyan",
        accent = Color(0xFFFF4FD8),
        accent2 = Color(0xFF22D3EE),
        accent3 = Color(0xFFA855F7),
        deep = Color(0xFF10041A),
        keyTint = Color(0xFFFFB8F1),
      )
    val CRIMSON =
      GbTheme(
        key = "CRIMSON",
        title = "Crimson",
        note = "Ruby red + ember orange",
        accent = Color(0xFFFF5A6E),
        accent2 = Color(0xFFFF9F43),
        accent3 = Color(0xFFFF2D55),
        deep = Color(0xFF180406),
        keyTint = Color(0xFFFFC2C9),
      )
    val GOLDLUX =
      GbTheme(
        key = "GOLDLUX",
        title = "Gold Lux",
        note = "Black tie + brushed gold",
        accent = Color(0xFFF6C453),
        accent2 = Color(0xFFFFE08A),
        accent3 = Color(0xFFC98A1B),
        deep = Color(0xFF151004),
        keyTint = Color(0xFFFFE7B0),
      )
    val MATRIX =
      GbTheme(
        key = "MATRIX",
        title = "Matrix",
        note = "Terminal green + lime",
        accent = Color(0xFF3DFF88),
        accent2 = Color(0xFF00D96B),
        accent3 = Color(0xFFB6FF5C),
        deep = Color(0xFF02140A),
        keyTint = Color(0xFFB9FFD1),
      )
    val ROYAL =
      GbTheme(
        key = "ROYAL",
        title = "Royal",
        note = "Cobalt + amethyst glow",
        accent = Color(0xFF6C8CFF),
        accent2 = Color(0xFFB388FF),
        accent3 = Color(0xFF4DD0FF),
        deep = Color(0xFF060A22),
        keyTint = Color(0xFFC7D4FF),
      )
    val RGB =
      GbTheme(
        key = "RGB",
        title = "RGB",
        note = "Gaming rainbow, 4 modes",
        accent = Color(0xFFFF2BD6),
        accent2 = Color(0xFF00E5FF),
        accent3 = Color(0xFF7CFF3A),
        deep = Color(0xFF05070C),
        keyTint = Color(0xFFFFD6FA),
        isRgb = true,
      )
    val KEYCAP =
      GbTheme(
        key = "KEYCAP",
        title = "Keycap",
        note = "Mechanical keycaps + amber",
        accent = Color(0xFFFF8A3D),
        accent2 = Color(0xFFFFC46B),
        accent3 = Color(0xFFFF5C35),
        deep = Color(0xFF0B0D11),
        keyTint = Color(0xFFFFE2C4),
        isMechanical = true,
      )
    val PEARL =
      GbTheme(
        key = "PEARL",
        title = "Pearl",
        note = "Light porcelain + violet",
        accent = Color(0xFF6D28D9),
        accent2 = Color(0xFF2563EB),
        accent3 = Color(0xFFDB2777),
        deep = Color(0xFFEDE9FE),
        keyTint = Color(0xFF7C3AED),
        canvas = Color(0xFFF3F4FA),
        isLight = true,
      )
    val SAKURA =
      GbTheme(
        key = "SAKURA",
        title = "Sakura",
        note = "Light blush + rose",
        accent = Color(0xFFDB2777),
        accent2 = Color(0xFFEC4899),
        accent3 = Color(0xFFA855F7),
        deep = Color(0xFFFCE7F3),
        keyTint = Color(0xFFF472B6),
        canvas = Color(0xFFFFF5FA),
        isLight = true,
      )
    val MINT =
      GbTheme(
        key = "MINT",
        title = "Mint",
        note = "Light mint + jade",
        accent = Color(0xFF059669),
        accent2 = Color(0xFF0D9488),
        accent3 = Color(0xFF0891B2),
        deep = Color(0xFFD1FAE5),
        keyTint = Color(0xFF34D399),
        canvas = Color(0xFFF2FBF7),
        isLight = true,
      )
    val DAYLIGHT =
      GbTheme(
        key = "DAYLIGHT",
        title = "Daylight",
        note = "Light sky + cobalt",
        accent = Color(0xFF0284C7),
        accent2 = Color(0xFF2563EB),
        accent3 = Color(0xFF7C3AED),
        deep = Color(0xFFDBEAFE),
        keyTint = Color(0xFF38BDF8),
        canvas = Color(0xFFF4F8FF),
        isLight = true,
      )
    val SOLAR =
      GbTheme(
        key = "SOLAR",
        title = "Solar",
        note = "Molten orange + flare pink",
        accent = Color(0xFFFFB347),
        accent2 = Color(0xFFFF5E62),
        accent3 = Color(0xFFFFD86B),
        deep = Color(0xFF1A0B02),
        keyTint = Color(0xFFFFD9A8),
      )
    val OCEAN =
      GbTheme(
        key = "OCEAN",
        title = "Ocean",
        note = "Deep sea cyan + cobalt",
        accent = Color(0xFF38E1FF),
        accent2 = Color(0xFF2E7CF6),
        accent3 = Color(0xFF6BE6C8),
        deep = Color(0xFF021625),
        keyTint = Color(0xFFA5ECFF),
      )
    val TERMINAL =
      GbTheme(
        key = "TERMINAL",
        title = "Terminal",
        note = "Retro CRT amber phosphor",
        accent = Color(0xFFFFB000),
        accent2 = Color(0xFFFFD166),
        accent3 = Color(0xFFC97A00),
        deep = Color(0xFF0D0900),
        keyTint = Color(0xFFFFD27A),
      )
    val CANDY =
      GbTheme(
        key = "CANDY",
        title = "Candy",
        note = "Bubblegum pink + mint",
        accent = Color(0xFFFF6AC1),
        accent2 = Color(0xFF6EF3D6),
        accent3 = Color(0xFFFFE066),
        deep = Color(0xFF1A0620),
        keyTint = Color(0xFFFFC2E6),
      )
    val STEALTH =
      GbTheme(
        key = "STEALTH",
        title = "Stealth",
        note = "Monochrome graphite + white",
        accent = Color(0xFFE5E7EB),
        accent2 = Color(0xFF9CA3AF),
        accent3 = Color(0xFF6B7280),
        deep = Color(0xFF0A0A0B),
        keyTint = Color(0xFFF3F4F6),
      )
    val LAVENDER =
      GbTheme(
        key = "LAVENDER",
        title = "Lavender",
        note = "Light lilac + violet",
        accent = Color(0xFF7C3AED),
        accent2 = Color(0xFFA78BFA),
        accent3 = Color(0xFFEC4899),
        deep = Color(0xFFEDE9FE),
        keyTint = Color(0xFFA78BFA),
        canvas = Color(0xFFF7F4FF),
        isLight = true,
      )
    val COCOA =
      GbTheme(
        key = "COCOA",
        title = "Cocoa",
        note = "Warm cream + caramel",
        accent = Color(0xFFA16207),
        accent2 = Color(0xFFD97706),
        accent3 = Color(0xFFB45309),
        deep = Color(0xFFF5EBDA),
        keyTint = Color(0xFFD4A373),
        canvas = Color(0xFFFBF6EE),
        isLight = true,
      )
    val FROST =
      GbTheme(
        key = "FROST",
        title = "Frost",
        note = "Icy sky + indigo",
        accent = Color(0xFF0369A1),
        accent2 = Color(0xFF38BDF8),
        accent3 = Color(0xFF6366F1),
        deep = Color(0xFFE0F2FE),
        keyTint = Color(0xFF7DD3FC),
        canvas = Color(0xFFF0F9FF),
        isLight = true,
      )
    val CUSTOM =
      GbTheme(
        key = "CUSTOM",
        title = "Custom",
        note = "Your own accent colours",
        accent = Color(0xFF62E8FF),
        accent2 = Color(0xFF8B5CF6),
        accent3 = Color(0xFF3B82F6),
        deep = Color(0xFF05070C),
        keyTint = Color(0xFFB7F3FF),
        isCustom = true,
      )

    /** All selectable themes, grouped roughly: dark glass, gaming, mechanical, light, custom, Harry Potter. */
    val ALL: List<GbTheme> =
      listOf(
        NOTHING, LIQUID, HANAMI, MOONCAT, ABYSS, NEBULA, AURORA, CHROME, VAPOR, CRIMSON, GOLDLUX, MATRIX, ROYAL,
        SOLAR, OCEAN, TERMINAL, CANDY, STEALTH,
        RGB, KEYCAP,
        PEARL, SAKURA, MINT, DAYLIGHT, LAVENDER, COCOA, FROST,
        CUSTOM,
        // Harry Potter house themes
        GRYFFINDOR, SLYTHERIN, RAVENCLAW, HUFFLEPUFF,
        // Harry Potter background animation themes
        MOONRIDER, NIMBUS,
      )

    val DARK_GLASS = listOf(NOTHING, ABYSS, NEBULA, AURORA, CHROME, VAPOR, CRIMSON, GOLDLUX, MATRIX, ROYAL, SOLAR, OCEAN, TERMINAL, CANDY, STEALTH)
    val LIGHT = listOf(PEARL, SAKURA, MINT, DAYLIGHT, LAVENDER, COCOA, FROST)

    fun fromKey(key: String?): GbTheme = ALL.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: NOTHING
  }
}

/** Builds the active palette from settings, applying the user's custom colours when needed. */
fun SettingsState.resolvedBaseTheme(): GbTheme {
  val picked = theme
  if (!picked.isCustom) return picked
  val bg = Color(customBg)
  val light = bg.luminance() > 0.42f
  val accent = Color(customAccent)
  val accent2 = Color(customAccent2)
  return GbTheme.CUSTOM.copy(
    accent = accent,
    accent2 = accent2,
    accent3 = lerp(accent, Color.White, 0.35f),
    deep = bg,
    keyTint = lerp(accent, Color.White, 0.45f),
    canvas = bg,
    isLight = light,
  )
}

/**
 * Resolves the current keyboard palette, animating RGB themes. Non-RGB themes short-circuit without
 * starting an animation clock. RGB hues advance at ~15 fps instead of 60 so the animated palette
 * never pins the whole keyboard at full frame rate — it reads as a smooth flowing hue while keeping
 * key presses responsive.
 */
@Composable
fun rememberResolvedTheme(settings: SettingsState): GbTheme {
  val base = settings.resolvedBaseTheme()
  if (!base.isRgb) return base
  val mode = settings.rgbMode
  var phase by remember { mutableFloatStateOf(0f) }
  LaunchedEffect(mode) {
    val startNanos = withFrameNanos { it }
    var lastTick = 0L
    while (isActive) {
      withFrameNanos { now ->
        if (now - lastTick >= RGB_TICK_NANOS) {
          lastTick = now
          phase = (((now - startNanos) % RGB_CYCLE_NANOS) / RGB_CYCLE_NANOS.toFloat()) % 1f
        }
      }
    }
  }
  return base.rgbVariant(phase, mode)
}

private const val RGB_TICK_NANOS = 66_000_000L
private const val RGB_CYCLE_NANOS = 6_000_000_000L

internal fun hsvColor(hue: Float, saturation: Float = 1f, value: Float = 1f, alpha: Float = 1f): Color {
  val h = (((hue % 360f) + 360f) % 360f) / 60f
  val c = value * saturation
  val x = c * (1f - abs(h % 2f - 1f))
  val m = value - c
  val (r, g, b) =
    when (h.toInt()) {
      0 -> Triple(c, x, 0f)
      1 -> Triple(x, c, 0f)
      2 -> Triple(0f, c, x)
      3 -> Triple(0f, x, c)
      4 -> Triple(x, 0f, c)
      else -> Triple(c, 0f, x)
    }
  return Color(r + m, g + m, b + m, alpha)
}

/**
 * Offline, permission-free per-app themes: the IME already receives the target app's package name
 * in EditorInfo, so the keyboard can pick a matching palette without any network or accessibility
 * access. Unknown apps keep the user's chosen theme.
 */
object AdaptiveThemes {
  fun themeFor(packageName: String?): GbTheme? {
    val pkg = packageName?.lowercase() ?: return null
    return when {
      matches(pkg, "whatsapp", "telegram", "messenger", "instagram", "snapchat", "discord", "signal", "mms", "messaging", "sms", "slack", "chatapp") -> GbTheme.NEBULA
      matches(pkg, "chrome", "firefox", "brave", "microsoft.edge", "opera", "browser", "duckduckgo", "vivaldi") -> GbTheme.ABYSS
      matches(pkg, "youtube", "netflix", "primevideo", "hotstar", "disney", "vlc", "twitch", "mxtech", "sonyliv") -> GbTheme.CRIMSON
      matches(pkg, "game", "pubg", "bgmi", "freefire", "minecraft", "roblox", "genshin", "clash", "amongus", "supercell", "epicgames", "riot") -> GbTheme.RGB
      matches(pkg, "gmail", "docs", "drive", "keep", "notion", "outlook", "office", "word", "excel", "calendar", "teams", "meet", "notes") -> GbTheme.AURORA
      matches(pkg, "spotify", "gaana", "saavn", "music", "soundcloud", "audible") -> GbTheme.GOLDLUX
      else -> null
    }
  }

  private fun matches(pkg: String, vararg needles: String): Boolean = needles.any { pkg.contains(it) }
}
