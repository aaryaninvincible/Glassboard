package com.aaryaninvincible.glassboard.ui.keyboard

import kotlin.math.floor

/** Shared geometry for overlays so the engine's drag selection and the Canvas popup agree. */
object KeyboardGeometry {
  const val ACCENT_ITEM_DP = 46f
  const val ACCENT_MARGIN_DP = 6f
  const val ACCENT_HEIGHT_DP = 50f
  const val POPUP_WIDTH_DP = 56f
  const val POPUP_HEIGHT_DP = 62f

  fun accentLeftPx(anchorX: Float, count: Int, widthPx: Int, density: Float): Float {
    if (count <= 0) return 0f
    val total = count * ACCENT_ITEM_DP * density
    val margin = ACCENT_MARGIN_DP * density
    val maxLeft = (widthPx - total - margin).coerceAtLeast(margin)
    return (anchorX - total / 2f).coerceIn(margin, maxLeft)
  }

  fun accentIndexAt(anchorX: Float, dragDx: Float, count: Int, widthPx: Int, density: Float): Int {
    if (count <= 0) return 0
    val item = ACCENT_ITEM_DP * density
    val left = accentLeftPx(anchorX, count, widthPx, density)
    val index = floor((anchorX + dragDx - left) / item).toInt()
    return index.coerceIn(0, count - 1)
  }
}
