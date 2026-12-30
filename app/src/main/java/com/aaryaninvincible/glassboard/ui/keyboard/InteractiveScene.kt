package com.aaryaninvincible.glassboard.ui.keyboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.aaryaninvincible.glassboard.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import kotlin.math.PI
import kotlin.math.sin

internal class SceneTouch {
  var origin by mutableStateOf(Offset.Zero)
  var count by mutableIntStateOf(0)
  fun tap(position: Offset) {
    origin = position
    count++
  }
}

internal val LocalSceneTouch = staticCompositionLocalOf { SceneTouch() }

@Composable
private fun rememberPulse(scene: SceneTouch, enabled: Boolean): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
  val pulse = remember(scene) { Animatable(1f) }
  LaunchedEffect(scene.count, enabled) {
    if (enabled && scene.count > 0) {
      pulse.snapTo(0f)
      pulse.animateTo(1f, tween(580))
    }
  }
  return pulse
}

// Static panel exported from the website with the keys hidden. No live blur needed.
@Composable
internal fun LakePanel(theme: GbTheme) {
  val lake = when (theme.key) {
    "HANAMI" -> R.drawable.lake_hanami
    "MOONCAT" -> R.drawable.lake_mooncat
    else -> R.drawable.lake_liquid
  }
  Image(painterResource(lake), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
}

@Composable
internal fun InteractiveScene(theme: GbTheme, scene: SceneTouch, motion: Boolean, level: Int) {
  val pulse = rememberPulse(scene, motion)
  var seconds by remember { mutableFloatStateOf(0f) }
  LaunchedEffect(motion) {
    if (motion) {
      val start = withFrameMillis { it }
      var last = start
      while (true) withFrameMillis { now ->
        if (now - last >= 32) {
          seconds = ((now - start) % 120000L) / 1000f
          last = now
        }
      }
    }
  }
  val water = theme.key == "LIQUID"
  val petals = theme.key == "HANAMI"
  LakePanel(theme)
  if (!motion) return
  Canvas(Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val t = seconds * (2 * PI / 120).toFloat()
    repeat(5 + level * 3) { i ->
      val x = w * ((i * 0.618f) % 1f + 0.047f * sin(t * 12 + i))
      val y = h * ((i * 0.373f + seconds * (4 + i % 5) / 120f) % 1f)
      val p = Offset(x, if (petals) y else h - y)
      val r = (1 + i % 4).dp.toPx()
      val color = theme.accent.copy(0.18f + 0.12f * sin(i + t * 20))
      when {
        water -> drawCircle(color, r, p, style = Stroke(0.8.dp.toPx()))
        petals -> rotate(180f * sin(t * 12 + i), p) {
          drawOval(color, p - Offset(r, r * 2), Size(r * 2, r * 4))
        }
        else -> {
          drawLine(color, p - Offset(r, 0f), p + Offset(r, 0f), 1.dp.toPx())
          drawLine(color, p - Offset(0f, r), p + Offset(0f, r), 1.dp.toPx())
        }
      }
    }
    val progress = pulse.value
    if (progress < 1f) {
      val radius = (8 + progress * 92).dp.toPx()
      drawCircle(theme.accent.copy((1 - progress) * 0.85f), radius, scene.origin, style = Stroke(2.dp.toPx()))
      drawCircle(theme.accent2.copy((1 - progress) * 0.6f), radius * 0.68f, scene.origin, style = Stroke(1.dp.toPx()))
    }
  }
}

@Composable
internal fun CompanionFace(theme: GbTheme, scene: SceneTouch, motion: Boolean) {
  val pulse = rememberPulse(scene, motion)
  val fox = theme.key == "HANAMI"
  Canvas(Modifier.size(23.dp)) {
    val s = size.minDimension
    val fur = if (fox) Color(0xFFFFB370) else theme.accent
    val jump = sin(PI.toFloat() * pulse.value)
    translate(0f, -jump * s * 0.13f) {
      for (x in listOf(0.24f, 0.76f)) {
        drawPath(Path().apply {
          moveTo(s * (x - 0.16f), s * 0.52f)
          lineTo(s * (if (x < 0.5f) 0.08f else 0.92f), s * 0.06f)
          lineTo(s * (x + 0.16f), s * 0.52f)
          close()
        }, fur)
      }
      drawOval(fur, Offset(0.05f * s, 0.25f * s), Size(0.9f * s, 0.68f * s))
      for (x in listOf(0.32f, 0.68f)) {
        val eye = Offset(s * x, s * 0.54f)
        if (jump > 0.65f) {
          drawLine(theme.deep, eye - Offset(0.07f*s, 0f), eye + Offset(0.07f*s, 0f), s * 0.06f)
        } else {
          drawCircle(theme.deep, s * 0.085f, eye)
          drawCircle(Color.White, s * 0.031f, eye - Offset(s * 0.025f, s * 0.03f))
        }
        drawCircle(Color(0xFFFF749C), s * 0.06f, Offset(s * (x * 1.5f - 0.25f), s * 0.69f))
      }
      drawCircle(theme.deep, s * 0.047f, Offset(s * 0.5f, s * 0.67f))
    }
  }
}
