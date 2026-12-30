package com.aaryaninvincible.glassboard.ui.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aaryaninvincible.glassboard.ui.theme.GbTheme

/** Tiny hand-drawn line icons (no icon library dependency, no network fonts). */
@Composable
fun GbIconView(
  icon: GbIcon,
  tint: Color,
  modifier: Modifier = Modifier,
  strokeScale: Float = 1f,
) {
  Canvas(modifier) {
    if (icon == GbIcon.NONE) return@Canvas
    val w = size.width
    val h = size.height
    val minDim = size.minDimension
    val stroke = Stroke(width = minDim * 0.095f * strokeScale, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thin = Stroke(width = minDim * 0.075f * strokeScale, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, s: Stroke = stroke) =
      drawLine(tint, Offset(x1 * w, y1 * h), Offset(x2 * w, y2 * h), strokeWidth = s.width, cap = StrokeCap.Round)

    when (icon) {
      GbIcon.SHIFT -> {
        val path =
          Path().apply {
            moveTo(0.5f * w, 0.15f * h)
            lineTo(0.87f * w, 0.54f * h)
            lineTo(0.65f * w, 0.54f * h)
            lineTo(0.65f * w, 0.85f * h)
            lineTo(0.35f * w, 0.85f * h)
            lineTo(0.35f * w, 0.54f * h)
            lineTo(0.13f * w, 0.54f * h)
            close()
          }
        drawPath(path, tint, style = stroke)
      }
      GbIcon.CAPS -> {
        drawArc(
          color = tint,
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(0.31f * w, 0.16f * h),
          size = Size(0.38f * w, 0.42f * h),
          style = stroke,
        )
        drawRoundRect(
          color = tint,
          topLeft = Offset(0.24f * w, 0.45f * h),
          size = Size(0.52f * w, 0.38f * h),
          cornerRadius = CornerRadius(0.08f * w, 0.08f * h),
        )
      }
      GbIcon.BACKSPACE -> {
        val path =
          Path().apply {
            moveTo(0.37f * w, 0.25f * h)
            lineTo(0.86f * w, 0.25f * h)
            lineTo(0.86f * w, 0.75f * h)
            lineTo(0.37f * w, 0.75f * h)
            lineTo(0.12f * w, 0.5f * h)
            close()
          }
        drawPath(path, tint, style = thin)
        line(0.47f, 0.4f, 0.69f, 0.6f, thin)
        line(0.69f, 0.4f, 0.47f, 0.6f, thin)
      }
      GbIcon.ENTER -> {
        val path =
          Path().apply {
            moveTo(0.78f * w, 0.24f * h)
            lineTo(0.78f * w, 0.53f * h)
            lineTo(0.28f * w, 0.53f * h)
            moveTo(0.44f * w, 0.36f * h)
            lineTo(0.27f * w, 0.53f * h)
            lineTo(0.44f * w, 0.70f * h)
          }
        drawPath(path, tint, style = stroke)
      }
      GbIcon.GLOBE -> {
        drawCircle(tint, radius = 0.32f * minDim, center = Offset(0.5f * w, 0.5f * h), style = stroke)
        drawOval(
          tint,
          topLeft = Offset(0.34f * w, 0.18f * h),
          size = Size(0.32f * w, 0.64f * h),
          style = thin,
        )
        line(0.18f, 0.5f, 0.82f, 0.5f, thin)
        line(0.24f, 0.33f, 0.76f, 0.33f, thin)
        line(0.24f, 0.67f, 0.76f, 0.67f, thin)
      }
      GbIcon.SETTINGS -> {
        drawCircle(tint, radius = 0.19f * minDim, center = Offset(0.5f * w, 0.5f * h), style = stroke)
        drawCircle(tint, radius = 0.065f * minDim, center = Offset(0.5f * w, 0.5f * h))
        for (i in 0 until 8) {
          val angle = i * Math.PI.toFloat() / 4f
          val cx = 0.5f + kotlin.math.cos(angle) * 0.29f
          val cy = 0.5f + kotlin.math.sin(angle) * 0.29f
          val ex = 0.5f + kotlin.math.cos(angle) * 0.40f
          val ey = 0.5f + kotlin.math.sin(angle) * 0.40f
          line(cx, cy, ex, ey, thin)
        }
      }
      GbIcon.CLIPBOARD -> {
        drawRoundRect(
          tint,
          topLeft = Offset(0.25f * w, 0.22f * h),
          size = Size(0.5f * w, 0.62f * h),
          cornerRadius = CornerRadius(0.08f * w, 0.08f * h),
          style = thin,
        )
        drawRoundRect(
          tint,
          topLeft = Offset(0.37f * w, 0.14f * h),
          size = Size(0.26f * w, 0.15f * h),
          cornerRadius = CornerRadius(0.06f * w, 0.06f * h),
        )
        line(0.37f, 0.44f, 0.63f, 0.44f, thin)
        line(0.37f, 0.57f, 0.63f, 0.57f, thin)
        line(0.37f, 0.70f, 0.54f, 0.70f, thin)
      }
      GbIcon.EMOJI -> {
        drawCircle(tint, radius = 0.32f * minDim, center = Offset(0.5f * w, 0.5f * h), style = thin)
        drawCircle(tint, radius = 0.04f * minDim, center = Offset(0.38f * w, 0.42f * h))
        drawCircle(tint, radius = 0.04f * minDim, center = Offset(0.62f * w, 0.42f * h))
        drawArc(
          color = tint,
          startAngle = 20f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(0.33f * w, 0.34f * h),
          size = Size(0.34f * w, 0.34f * h),
          style = thin,
        )
      }
      GbIcon.SPARKLE -> {
        val path =
          Path().apply {
            moveTo(0.46f * w, 0.10f * h)
            cubicTo(0.50f * w, 0.34f * h, 0.62f * w, 0.46f * h, 0.86f * w, 0.50f * h)
            cubicTo(0.62f * w, 0.54f * h, 0.50f * w, 0.66f * h, 0.46f * w, 0.90f * h)
            cubicTo(0.42f * w, 0.66f * h, 0.30f * w, 0.54f * h, 0.10f * w, 0.50f * h)
            cubicTo(0.30f * w, 0.46f * h, 0.42f * w, 0.34f * h, 0.46f * w, 0.10f * h)
            close()
          }
        drawPath(path, tint)
        drawCircle(tint.copy(alpha = 0.8f), radius = 0.055f * minDim, center = Offset(0.79f * w, 0.21f * h))
      }
      GbIcon.PIN -> {
        line(0.27f, 0.29f, 0.73f, 0.29f)
        val path =
          Path().apply {
            moveTo(0.36f * w, 0.29f * h)
            lineTo(0.39f * w, 0.56f * h)
            lineTo(0.61f * w, 0.56f * h)
            lineTo(0.64f * w, 0.29f * h)
          }
        drawPath(path, tint, style = thin)
        line(0.5f, 0.56f, 0.5f, 0.86f)
      }
      GbIcon.TRASH -> {
        line(0.25f, 0.3f, 0.75f, 0.3f)
        line(0.41f, 0.3f, 0.41f, 0.2f)
        line(0.41f, 0.2f, 0.59f, 0.2f)
        line(0.59f, 0.2f, 0.59f, 0.3f)
        val path =
          Path().apply {
            moveTo(0.32f * w, 0.3f * h)
            lineTo(0.36f * w, 0.82f * h)
            lineTo(0.64f * w, 0.82f * h)
            lineTo(0.68f * w, 0.3f * h)
          }
        drawPath(path, tint, style = thin)
        line(0.44f, 0.43f, 0.46f, 0.69f, thin)
        line(0.56f, 0.43f, 0.54f, 0.69f, thin)
      }
      GbIcon.CLOSE -> {
        line(0.28f, 0.28f, 0.72f, 0.72f)
        line(0.72f, 0.28f, 0.28f, 0.72f)
      }
      GbIcon.CHECK -> {
        val path =
          Path().apply {
            moveTo(0.22f * w, 0.52f * h)
            lineTo(0.42f * w, 0.72f * h)
            lineTo(0.79f * w, 0.29f * h)
          }
        drawPath(path, tint, style = stroke)
      }
      GbIcon.DROP -> {
        drawPath(teardropPath(Offset(0.5f * w, 0.5f * h), minDim * 0.34f), tint)
      }
      GbIcon.SHIELD -> {
        val path =
          Path().apply {
            moveTo(0.5f * w, 0.12f * h)
            lineTo(0.82f * w, 0.24f * h)
            lineTo(0.82f * w, 0.50f * h)
            cubicTo(0.82f * w, 0.70f * h, 0.64f * w, 0.83f * h, 0.5f * w, 0.9f * h)
            cubicTo(0.36f * w, 0.83f * h, 0.18f * w, 0.70f * h, 0.18f * w, 0.50f * h)
            lineTo(0.18f * w, 0.24f * h)
            close()
          }
        drawPath(path, tint, style = thin)
        val check =
          Path().apply {
            moveTo(0.34f * w, 0.5f * h)
            lineTo(0.46f * w, 0.62f * h)
            lineTo(0.67f * w, 0.4f * h)
          }
        drawPath(check, tint, style = thin)
      }
      GbIcon.ARROW_LEFT -> {
        line(0.72f, 0.5f, 0.28f, 0.5f)
        line(0.44f, 0.34f, 0.28f, 0.5f)
        line(0.28f, 0.5f, 0.44f, 0.66f)
      }
      GbIcon.ONE_HAND -> {
        drawRoundRect(
          tint,
          topLeft = Offset(0.34f * w, 0.15f * h),
          size = Size(0.32f * w, 0.70f * h),
          cornerRadius = CornerRadius(0.07f * w, 0.07f * h),
          style = thin,
        )
        line(0.45f, 0.75f, 0.55f, 0.75f, thin)
      }
      GbIcon.EYE -> {
        val path =
          Path().apply {
            moveTo(0.12f * w, 0.5f * h)
            quadraticBezierTo(0.5f * w, 0.16f * h, 0.88f * w, 0.5f * h)
            quadraticBezierTo(0.5f * w, 0.84f * h, 0.12f * w, 0.5f * h)
            close()
          }
        drawPath(path, tint, style = thin)
        drawCircle(tint, radius = 0.11f * minDim, center = Offset(0.5f * w, 0.5f * h))
      }
      GbIcon.EYE_OFF -> {
        val path =
          Path().apply {
            moveTo(0.12f * w, 0.5f * h)
            quadraticBezierTo(0.5f * w, 0.16f * h, 0.88f * w, 0.5f * h)
            quadraticBezierTo(0.5f * w, 0.84f * h, 0.12f * w, 0.5f * h)
            close()
          }
        drawPath(path, tint, style = thin)
        drawCircle(tint, radius = 0.09f * minDim, center = Offset(0.5f * w, 0.5f * h), style = thin)
        line(0.18f, 0.84f, 0.82f, 0.16f)
      }
      GbIcon.RESIZE -> {
        line(0.5f, 0.2f, 0.5f, 0.8f)
        line(0.36f, 0.34f, 0.5f, 0.2f)
        line(0.5f, 0.2f, 0.64f, 0.34f)
        line(0.36f, 0.66f, 0.5f, 0.8f)
        line(0.5f, 0.8f, 0.64f, 0.66f)
        line(0.16f, 0.5f, 0.34f, 0.5f, thin)
        line(0.66f, 0.5f, 0.84f, 0.5f, thin)
      }
      GbIcon.SOUND -> {
        val path =
          Path().apply {
            moveTo(0.14f * w, 0.4f * h)
            lineTo(0.32f * w, 0.4f * h)
            lineTo(0.52f * w, 0.22f * h)
            lineTo(0.52f * w, 0.78f * h)
            lineTo(0.32f * w, 0.6f * h)
            lineTo(0.14f * w, 0.6f * h)
            close()
          }
        drawPath(path, tint, style = thin)
        drawArc(tint, startAngle = -52f, sweepAngle = 104f, useCenter = false, topLeft = Offset(0.46f * w, 0.28f * h), size = Size(0.3f * w, 0.44f * h), style = thin)
        drawArc(tint, startAngle = -46f, sweepAngle = 92f, useCenter = false, topLeft = Offset(0.5f * w, 0.16f * h), size = Size(0.36f * w, 0.68f * h), style = thin)
      }
      GbIcon.PALETTE -> {
        drawCircle(tint, radius = 0.34f * minDim, center = Offset(0.5f * w, 0.5f * h), style = thin)
        drawCircle(tint, radius = 0.055f * minDim, center = Offset(0.37f * w, 0.38f * h))
        drawCircle(tint, radius = 0.055f * minDim, center = Offset(0.6f * w, 0.34f * h))
        drawCircle(tint, radius = 0.055f * minDim, center = Offset(0.66f * w, 0.56f * h))
        drawCircle(tint.copy(alpha = 0.75f), radius = 0.085f * minDim, center = Offset(0.43f * w, 0.62f * h), style = thin)
      }
      GbIcon.KEYCAP -> {
        drawRoundRect(tint, topLeft = Offset(0.16f * w, 0.24f * h), size = Size(0.68f * w, 0.58f * h), cornerRadius = CornerRadius(0.15f * w, 0.15f * h), style = thin)
        val arrow =
          Path().apply {
            moveTo(0.64f * w, 0.4f * h)
            lineTo(0.64f * w, 0.52f * h)
            lineTo(0.38f * w, 0.52f * h)
            moveTo(0.46f * w, 0.43f * h)
            lineTo(0.37f * w, 0.52f * h)
            lineTo(0.46f * w, 0.61f * h)
          }
        drawPath(arrow, tint, style = thin)
      }
      GbIcon.EXPAND -> {
        line(0.26f, 0.62f, 0.5f, 0.38f)
        line(0.5f, 0.38f, 0.74f, 0.62f)
      }
      GbIcon.BOOK -> {
        val path =
          Path().apply {
            moveTo(0.14f * w, 0.26f * h)
            lineTo(0.5f * w, 0.34f * h)
            lineTo(0.86f * w, 0.26f * h)
            lineTo(0.86f * w, 0.76f * h)
            lineTo(0.5f * w, 0.84f * h)
            lineTo(0.14f * w, 0.76f * h)
            close()
          }
        drawPath(path, tint, style = thin)
        line(0.5f, 0.34f, 0.5f, 0.84f, thin)
        line(0.24f, 0.42f, 0.40f, 0.46f, thin)
        line(0.60f, 0.46f, 0.76f, 0.42f, thin)
        line(0.24f, 0.56f, 0.40f, 0.60f, thin)
        line(0.60f, 0.60f, 0.76f, 0.56f, thin)
      }
      GbIcon.TRANSLATE -> {
        val a =
          Path().apply {
            moveTo(0.12f * w, 0.72f * h)
            lineTo(0.28f * w, 0.24f * h)
            lineTo(0.44f * w, 0.72f * h)
            moveTo(0.18f * w, 0.56f * h)
            lineTo(0.38f * w, 0.56f * h)
          }
        drawPath(a, tint, style = thin)
        line(0.56f, 0.32f, 0.86f, 0.32f, thin)
        line(0.76f, 0.21f, 0.86f, 0.32f, thin)
        line(0.86f, 0.32f, 0.76f, 0.43f, thin)
        line(0.86f, 0.68f, 0.56f, 0.68f, thin)
        line(0.66f, 0.57f, 0.56f, 0.68f, thin)
        line(0.56f, 0.68f, 0.66f, 0.79f, thin)
      }
      GbIcon.GRID -> {
        val r = CornerRadius(0.05f * w, 0.05f * w)
        drawRoundRect(tint, topLeft = Offset(0.16f * w, 0.16f * h), size = Size(0.28f * w, 0.28f * h), cornerRadius = r, style = thin)
        drawRoundRect(tint, topLeft = Offset(0.56f * w, 0.16f * h), size = Size(0.28f * w, 0.28f * h), cornerRadius = r, style = thin)
        drawRoundRect(tint, topLeft = Offset(0.16f * w, 0.56f * h), size = Size(0.28f * w, 0.28f * h), cornerRadius = r, style = thin)
        drawRoundRect(tint, topLeft = Offset(0.56f * w, 0.56f * h), size = Size(0.28f * w, 0.28f * h), cornerRadius = r, style = thin)
      }
      GbIcon.MORE -> {
        repeat(3) { i ->
          drawCircle(tint, radius = 0.075f * minDim, center = Offset((0.26f + i * 0.24f) * w, 0.5f * h))
        }
      }
      GbIcon.FLOAT -> {
        drawRoundRect(tint, topLeft = Offset(0.36f * w, 0.16f * h), size = Size(0.48f * w, 0.36f * h), cornerRadius = CornerRadius(0.07f * w, 0.07f * w), style = stroke)
        drawRoundRect(tint, topLeft = Offset(0.14f * w, 0.50f * h), size = Size(0.54f * w, 0.34f * h), cornerRadius = CornerRadius(0.07f * w, 0.07f * w), style = thin)
        line(0.27f, 0.62f, 0.55f, 0.62f, thin)
        line(0.27f, 0.72f, 0.45f, 0.72f, thin)
      }
      GbIcon.UPDATE -> {
        line(0.5f, 0.16f, 0.5f, 0.62f, stroke)
        line(0.31f, 0.45f, 0.5f, 0.63f, stroke)
        line(0.69f, 0.45f, 0.5f, 0.63f, stroke)
        val tray =
          Path().apply {
            moveTo(0.18f * w, 0.66f * h)
            lineTo(0.18f * w, 0.82f * h)
            lineTo(0.82f * w, 0.82f * h)
            lineTo(0.82f * w, 0.66f * h)
          }
        drawPath(tray, tint, style = stroke)
      }
      GbIcon.SEARCH -> {
        drawCircle(tint, radius = 0.25f * minDim, center = Offset(0.42f * w, 0.42f * h), style = stroke)
        line(0.60f, 0.60f, 0.84f, 0.84f, stroke)
      }
      GbIcon.NONE -> Unit
    }
  }
}

internal fun teardropPath(center: Offset, radius: Float): Path =
  Path().apply {
    moveTo(center.x, center.y - radius * 1.55f)
    cubicTo(center.x + radius * 0.30f, center.y - radius * 0.88f, center.x + radius, center.y - radius * 0.36f, center.x + radius, center.y + radius * 0.20f)
    cubicTo(center.x + radius, center.y + radius * 0.92f, center.x + radius * 0.52f, center.y + radius * 1.14f, center.x, center.y + radius * 1.14f)
    cubicTo(center.x - radius * 0.52f, center.y + radius * 1.14f, center.x - radius, center.y + radius * 0.92f, center.x - radius, center.y + radius * 0.20f)
    cubicTo(center.x - radius, center.y - radius * 0.36f, center.x - radius * 0.30f, center.y - radius * 0.88f, center.x, center.y - radius * 1.55f)
    close()
  }

/**
 * Glassboard's mark: a sculpted mechanical keycap with an Enter (↵) glyph. Used in the toolbar,
 * the home header, credit card and preview so the brand matches the launcher icon.
 */
@Composable
fun GlassDropLogo(size: Dp, theme: GbTheme, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.then(Modifier.size(size))) {
    drawGlassLogo(theme)
  }
}

private fun DrawScope.drawGlassLogo(theme: GbTheme) {
  val w = size.width
  val h = size.height
  val minDim = size.minDimension
  val center = Offset(w * 0.5f, h * 0.5f)
  val accent = if (theme.isLight) theme.accent else theme.accent
  val halo =
    Brush.radialGradient(
      colors = listOf(accent.copy(alpha = 0.30f), Color.Transparent),
      center = center,
      radius = minDim * 0.60f,
    )
  drawCircle(halo, radius = minDim * 0.60f, center = center)

  // Keycap skirt / base (gives the three-dimensional switch-housing depth).
  val base =
    Path().apply {
      addRoundRect(
        androidx.compose.ui.geometry.RoundRect(
          left = w * 0.15f,
          top = h * 0.23f,
          right = w * 0.85f,
          bottom = h * 0.88f,
          cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
        )
      )
    }
  drawPath(
    path = base,
    brush =
      Brush.verticalGradient(
        colors = listOf(theme.accent2, lerpColor(theme.deep, Color.Black, 0.35f), Color(0xFF020306)),
        startY = h * 0.22f,
        endY = h * 0.9f,
      ),
  )

  // Raised keycap top face.
  val top =
    Path().apply {
      addRoundRect(
        androidx.compose.ui.geometry.RoundRect(
          left = w * 0.20f,
          top = h * 0.16f,
          right = w * 0.80f,
          bottom = h * 0.73f,
          cornerRadius = CornerRadius(w * 0.15f, w * 0.15f),
        )
      )
    }
  drawPath(
    path = top,
    brush =
      Brush.verticalGradient(
        colors = listOf(Color.White, theme.keyTint, theme.accent, theme.accent2),
        startY = h * 0.15f,
        endY = h * 0.76f,
      ),
  )
  // Glossy sheen across the upper half.
  drawPath(
    path = top,
    brush =
      Brush.verticalGradient(
        colors = listOf(Color.White.copy(alpha = 0.52f), Color.Transparent),
        startY = h * 0.16f,
        endY = h * 0.5f,
      ),
  )
  drawPath(
    path = top,
    brush =
      Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.15f), theme.accent.copy(alpha = 0.6f)),
        start = Offset(w * 0.2f, h * 0.16f),
        end = Offset(w * 0.8f, h * 0.73f),
      ),
    style = Stroke(width = minDim * 0.035f, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
  // Keycap inner lip shadow.
  drawLine(
    color = Color.Black.copy(alpha = 0.26f),
    start = Offset(w * 0.31f, h * 0.675f),
    end = Offset(w * 0.69f, h * 0.675f),
    strokeWidth = minDim * 0.045f,
    cap = StrokeCap.Round,
  )

  // Enter glyph (↵): down then left with an arrowhead.
  val ink = Color(0xFF071018)
  val arrow =
    Path().apply {
      moveTo(w * 0.63f, h * 0.31f)
      lineTo(w * 0.63f, h * 0.45f)
      quadraticBezierTo(w * 0.63f, h * 0.515f, w * 0.565f, h * 0.515f)
      lineTo(w * 0.37f, h * 0.515f)
      moveTo(w * 0.45f, h * 0.42f)
      lineTo(w * 0.355f, h * 0.515f)
      lineTo(w * 0.45f, h * 0.61f)
    }
  drawPath(
    path = arrow,
    color = ink,
    style = Stroke(width = minDim * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
}

private fun lerpColor(a: Color, b: Color, t: Float): Color =
  Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t,
  )
