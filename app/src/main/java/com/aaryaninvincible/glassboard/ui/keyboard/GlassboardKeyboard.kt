package com.aaryaninvincible.glassboard.ui.keyboard

import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.graphics.Movie
import android.net.Uri
import android.os.SystemClock
import android.widget.VideoView
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.aaryaninvincible.glassboard.data.ClipItem
import com.aaryaninvincible.glassboard.data.SettingsState
import com.aaryaninvincible.glassboard.data.Snippet
import com.aaryaninvincible.glassboard.ime.DefineStore
import com.aaryaninvincible.glassboard.ime.WordSense
import com.aaryaninvincible.glassboard.ui.theme.GbFonts
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import com.aaryaninvincible.glassboard.ui.theme.hsvColor
import com.aaryaninvincible.glassboard.ui.theme.rememberResolvedTheme
import com.aaryaninvincible.glassboard.update.UpdateBanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import java.io.File

private val GlassShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
internal const val TYPING_EFFECT_OFF = 4
private val Sans = GbFonts.Mono

internal fun fontFor(style: Int): FontFamily =
  when (style) {
    1 -> FontFamily.Serif
    2 -> FontFamily.Monospace
    3 -> FontFamily.Cursive
    4 -> FontFamily.Default
    5 -> GbFonts.Dot
    else -> FontFamily.SansSerif
  }

/**
 * Keycap typography. Harry Potter themes use the bundled Harry P wizard face for Latin labels;
 * the dotted Doto face only covers Latin; other scripts keep the system fallback.
 */
private fun keyFontFor(theme: GbTheme, style: Int, text: String): FontFamily =
  when {
    theme.isWizard && text.any { it.isLetter() } && text.all { it.code < 128 } -> GbFonts.Magic
    style == 5 -> GbFonts.dotOrFallback(text, FontFamily.SansSerif)
    else -> fontFor(style)
  }

/** Press effect bundled with a Harry Potter theme when the user hasn't picked one (4 = Off). */
private fun themeBuiltInEffect(key: String): Int =
  when (key) {
    "GRYFFINDOR" -> 3
    "SLYTHERIN" -> 12
    "RAVENCLAW" -> 11
    "HUFFLEPUFF" -> 3
    "MOONRIDER" -> 11
    "NIMBUS" -> 11
    else -> TYPING_EFFECT_OFF
  }

/** Root coordinates of the current keyboard instance, so overlays use its local space in any host. */
internal val LocalKeyboardRoot = staticCompositionLocalOf<LayoutCoordinates?> { null }

/** Hit rectangles of every visible key, used by the slide-to-correct mistouch guard. */
internal data class KeyHit(val spec: KeySpec, val rect: Rect, val centerX: Float, val topY: Float)

internal class KeyRegistry {
  private val entries = LinkedHashMap<Any, KeyHit>()

  fun put(token: Any, hit: KeyHit) {
    entries[token] = hit
  }

  fun remove(token: Any) {
    entries.remove(token)
  }

  fun get(token: Any): KeyHit? = entries[token]

  fun findAt(point: Offset, excludeKeyId: String): KeyHit? =
    entries.values.firstOrNull { it.spec.id != excludeKeyId && it.rect.contains(point) }

  fun clear() = entries.clear()
}

internal val LocalKeyRegistry = staticCompositionLocalOf<KeyRegistry?> { null }

/**
 * The complete Glassboard keyboard surface. Pure UI: all behaviour arrives through [actions] and
 * all render state through [model], so this exact composable powers both the IME and the in-app
 * interactive preview.
 */
@Composable
fun GlassboardKeyboard(
  model: KeyboardUiModel,
  actions: KeyboardActions,
  modifier: Modifier = Modifier,
  bottomInset: Dp = 0.dp,
  floatingSupported: Boolean = false,
  onFloatingChanged: (Boolean) -> Unit = {},
  onFloatingBounds: (Int, Int, Int, Int) -> Unit = { _, _, _, _ -> },
  updateBanner: UpdateBanner? = null,
  onUpdateClick: (() -> Unit)? = null,
) {
  val rawSettings = model.settings
  val resolvedTheme = rememberResolvedTheme(rawSettings)
  // Keep every child on the resolved palette (RGB hue cycling, custom theme colours).
  val paletteSettings = if (resolvedTheme == rawSettings.theme) rawSettings else rawSettings.copy(theme = resolvedTheme)
  // Nothing is a plain typographic board: no key boxes even if another theme left them enabled.
  val plainSettings = if (resolvedTheme.isNothing && paletteSettings.keyBox) paletteSettings.copy(keyBox = false) else paletteSettings
  val configuration = LocalConfiguration.current
  val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
  val isFloating = plainSettings.floating && floatingSupported
  val activeUpdateBanner = if (onUpdateClick != null) updateBanner else null
  // In phone landscape the vertical budget is tiny: tighten gaps and lettering so every row fits.
  val settings =
    if (landscape) {
      plainSettings.copy(
        keyTextPercent = minOf(plainSettings.keyTextPercent, 88),
        keyGapDp = minOf(plainSettings.keyGapDp, 3),
        verticalPaddingDp = minOf(plainSettings.verticalPaddingDp, 2),
        horizontalPaddingDp = plainSettings.horizontalPaddingDp.coerceIn(5, 12),
      )
    } else {
      plainSettings
    }
  val effectiveModel = remember(model, settings) { model.withSettings(settings) }
  val theme = resolvedTheme
  // Read only the panel slice here (via derivedStateOf) so keystrokes never recompose the root.
  val panel by remember(effectiveModel) { derivedStateOf { effectiveModel.state.panel } }
  var rootWidthPx by remember { mutableIntStateOf(0) }
  var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
  var toolbarExpanded by rememberSaveable(landscape) { mutableStateOf(!landscape) }
  val stripVisible = settings.showSuggestionStrip
  // Hiding the suggestion strip also tucks the Clip / Emoji / Tools bar away; the small expand
  // icon in the collapsed bar brings the full toolbar back with one tap.
  LaunchedEffect(stripVisible) { if (!stripVisible) toolbarExpanded = false }
  val scene = remember(theme.key, settings.sceneMotion) { SceneTouch() }
  val keyRegistry = remember { KeyRegistry() }
  DisposableEffect(keyRegistry) { onDispose { keyRegistry.clear() } }
  val oneHand = settings.oneHand
  val widthFraction = ((settings.keyboardWidthPercent / 100f) * (if (oneHand == 0) 1f else 0.9f)).coerceIn(0.5f, 1f)
  LaunchedEffect(isFloating) { onFloatingChanged(isFloating) }
  // In phone landscape a fixed 240-460dp keyboard would swallow the whole 360-400dp screen.
  // Cap the docked board there and keep every row usable instead of going full-screen.
  val dockedHeightDp =
    if (landscape) {
      minOf(settings.keyboardHeightDp.toFloat(), (configuration.screenHeightDp * 0.60f).coerceIn(182f, 300f))
    } else {
      settings.keyboardHeightDp.toFloat()
    }
  var dragDx by remember(isFloating) { mutableFloatStateOf(0f) }
  var dragDy by remember(isFloating) { mutableFloatStateOf(0f) }

  BoxWithConstraints(
    modifier =
      modifier.then(
        if (isFloating) Modifier.fillMaxSize()
        else
          Modifier
            .fillMaxWidth()
            .height(dockedHeightDp.dp + bottomInset + if (activeUpdateBanner != null) UpdateBannerHeight else 0.dp)
      )
  ) {
    val density = LocalDensity.current
    val maxWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
    val maxHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
    val containerWidthPx = maxWidthPx
    val surfaceAlignment =
      when (oneHand) {
        1 -> Alignment.BottomStart
        2 -> Alignment.BottomEnd
        else -> Alignment.BottomCenter
      }
    val navPx = with(density) { bottomInset.toPx() }
    val usableHeightPx = (maxHeightPx - (if (isFloating) navPx else 0f)).coerceAtLeast(1f)
    val cardWidthPx =
      if (isFloating) minOf(maxWidthPx * 0.92f, with(density) { 440.dp.toPx() }) else maxWidthPx
    val cardHeightPx =
      when {
        !isFloating -> 0f
        landscape ->
          (usableHeightPx * 0.64f).coerceIn(
            with(density) { 176.dp.toPx() },
            with(density) { 270.dp.toPx() },
          )
        else ->
          (usableHeightPx * 0.46f).coerceIn(
            with(density) { 282.dp.toPx() },
            with(density) { 360.dp.toPx() },
          )
      }
    val baseLeft =
      (maxWidthPx * (settings.floatingX / 100f) - cardWidthPx / 2f)
        .coerceIn(0f, (maxWidthPx - cardWidthPx).coerceAtLeast(0f))
    val baseTop =
      (usableHeightPx * (settings.floatingY / 100f) - cardHeightPx / 2f)
        .coerceIn(0f, (usableHeightPx - cardHeightPx).coerceAtLeast(0f))
    val cardLeft = (baseLeft + dragDx).coerceIn(0f, (maxWidthPx - cardWidthPx).coerceAtLeast(0f))
    val cardTop = (baseTop + dragDy).coerceIn(0f, (usableHeightPx - cardHeightPx).coerceAtLeast(0f))
    val innerBottomInset = if (isFloating) 0.dp else bottomInset
    val surfaceShape = if (isFloating) RoundedCornerShape(22.dp) else GlassShape
    val floatingModifier =
      Modifier
        .offset { IntOffset(cardLeft.roundToInt(), cardTop.roundToInt()) }
        .size(with(density) { cardWidthPx.toDp() }, with(density) { cardHeightPx.toDp() })
        .clip(RoundedCornerShape(22.dp))
        .then(
          if (theme.isNothing) Modifier.border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(22.dp))
          else Modifier.border(1.dp, theme.accent.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
        )
    Box(
      modifier =
        (if (isFloating) floatingModifier else Modifier.align(surfaceAlignment).fillMaxHeight().fillMaxWidth(widthFraction))
          .onSizeChanged {
            rootWidthPx = it.width
            actions.onKeyboardSize(it.width, it.height)
          }
          .onGloballyPositioned {
            rootCoordinates = it
            if (isFloating) {
              val bounds = it.boundsInWindow()
              onFloatingBounds(
                bounds.left.roundToInt(),
                bounds.top.roundToInt(),
                bounds.right.roundToInt(),
                bounds.bottom.roundToInt(),
              )
            }
          }
    ) {
      // Backdrop: canvas colour, user wallpaper / looping muted video, and optional motion overlay.
      Box(modifier = Modifier.matchParentSize().clip(surfaceShape)
          .then(if (theme.interactive) Modifier.border(0.8.dp, Color.White.copy(0.64f), surfaceShape) else Modifier)) {
        KeyboardBackdrop(settings, theme, scene)
      }

      CompositionLocalProvider(LocalSceneTouch provides scene, LocalKeyboardRoot provides rootCoordinates, LocalKeyRegistry provides keyRegistry) {
        Box(
          modifier = Modifier.fillMaxSize()
            .then(if (landscape && !isFloating) Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)) else Modifier)
            .padding(bottom = innerBottomInset),
          contentAlignment = surfaceAlignment,
        ) {
          Column(modifier = Modifier.fillMaxHeight().fillMaxWidth()) {
            if (isFloating) {
              FloatingHandle(
                theme = theme,
                updateBanner = activeUpdateBanner,
                onUpdateClick = onUpdateClick,
                onDrag = { dx, dy ->
                  dragDx += dx
                  dragDy += dy
                },
                onDragEnd = {
                  val newX =
                    (((baseLeft + dragDx + cardWidthPx / 2f) / maxWidthPx) * 100f)
                      .roundToInt()
                      .coerceIn(0, 100)
                  val newY =
                    (((baseTop + dragDy + cardHeightPx / 2f) / usableHeightPx) * 100f)
                      .roundToInt()
                      .coerceIn(0, 100)
                  dragDx = 0f
                  dragDy = 0f
                  actions.setFloatingPosition(newX, newY)
                },
                onDock = { actions.toggleOption(QuickOption.FLOATING) },
              )
            }
            if (!isFloating && activeUpdateBanner != null && onUpdateClick != null) {
              KeyboardUpdateBar(activeUpdateBanner, theme, onUpdateClick)
            }
            KeyboardToolbar(effectiveModel, actions, expanded = toolbarExpanded, onToggleExpanded = { toolbarExpanded = !toolbarExpanded })
            Crossfade(
              targetState = panel,
              modifier = Modifier.weight(1f).fillMaxWidth(),
              animationSpec = tween(durationMillis = 150),
              label = "keyboard_panel",
            ) { shown ->
              when (shown) {
                Panel.EMOJI -> EmojiPanel(effectiveModel, actions)
                Panel.STICKERS -> StickerPanel(effectiveModel, actions)
                Panel.CLIPBOARD -> ClipboardPanel(effectiveModel, actions)
                Panel.TOOLS -> ToolsPanel(effectiveModel, actions)
                Panel.DICTIONARY -> DictionaryPanel(effectiveModel, actions)
                Panel.TRANSLATE -> TranslatorPanel(effectiveModel, actions)
                else -> KeysPanel(shown, effectiveModel, actions)
              }
            }
          }
        }
      }

      if (oneHand != 0 && !isFloating) {
        val alignment = if (oneHand == 1) Alignment.BottomEnd else Alignment.BottomStart
        Box(
          modifier =
            Modifier
              .align(alignment)
              .padding(start = 5.dp, end = 5.dp, bottom = innerBottomInset + 10.dp)
              .size(width = 30.dp, height = 46.dp)
              .glassCard(theme, radiusDp = 15f, glassAlpha = 0.75f, selected = true, accentEdge = true)
              .clip(RoundedCornerShape(15.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = actions::cycleOneHand,
              ),
          contentAlignment = Alignment.Center,
        ) {
          GbIconView(GbIcon.ONE_HAND, theme.accent, Modifier.size(17.dp))
        }
      }

      if (settings.resizeHandles && !isFloating) {
        ResizeHandles(theme, settings, actions, containerWidthPx)
      }

      // Overlays read their own slices of the keyboard state in their own tiny scopes, so a
      // key popup or accent strip appearing never recomposes the key grid behind it.
      KeyboardOverlays(effectiveModel, rootWidthPx, theme, innerBottomInset)
    }
  }
}

private val UpdateBannerHeight = 24.dp

@Composable
private fun FloatingHandle(
  theme: GbTheme,
  updateBanner: UpdateBanner?,
  onUpdateClick: (() -> Unit)?,
  onDrag: (Float, Float) -> Unit,
  onDragEnd: () -> Unit,
  onDock: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(22.dp).padding(start = 4.dp, end = 4.dp, top = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxHeight()
          .pointerInput(Unit) {
            detectDragGestures(
              onDragEnd = { onDragEnd() },
              onDragCancel = { onDragEnd() },
            ) { change, amount ->
              change.consume()
              onDrag(amount.x, amount.y)
            }
          },
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier
            .size(width = 36.dp, height = 4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(theme.ink(0.38f))
      )
    }
    if (updateBanner != null && onUpdateClick != null) {
      Spacer(Modifier.width(4.dp))
      FloatingUpdateChip(updateBanner, theme, onUpdateClick)
    }
    Box(
      modifier =
        Modifier
          .size(22.dp)
          .clip(RoundedCornerShape(11.dp))
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDock),
      contentAlignment = Alignment.Center,
    ) {
      GbIconView(GbIcon.CLOSE, theme.ink(0.68f), Modifier.size(9.dp), strokeScale = 1.35f)
    }
  }
}

/** Slim update notice across the top of the docked keyboard; hidden when no update is known. */
@Composable
private fun KeyboardUpdateBar(banner: UpdateBanner, theme: GbTheme, onClick: () -> Unit) {
  val ink = theme.ink()
  Box(modifier = Modifier.fillMaxWidth().height(UpdateBannerHeight)) {
    Row(
      modifier =
        Modifier
          .fillMaxSize()
          .background(ink.copy(alpha = 0.055f))
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
          .padding(horizontal = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(Modifier.size(5.dp).clip(CircleShape).background(if (theme.isNothing) theme.accent3 else theme.accent))
      GbIconView(GbIcon.UPDATE, theme.accent, Modifier.size(12.dp), strokeScale = 1.15f)
      Text(
        text = banner.title.uppercase(),
        color = ink.copy(alpha = 0.92f),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.7.sp,
        maxLines = 1,
        fontFamily = Sans,
      )
      Spacer(Modifier.weight(1f))
      Text(
        text = banner.subtitle,
        color = ink.copy(alpha = 0.52f),
        fontSize = 8.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontFamily = Sans,
      )
    }
    if (banner.busy && banner.progress in 0..100) {
      Box(
        modifier =
          Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth(banner.progress / 100f)
            .height(1.5.dp)
            .background(theme.accent.copy(alpha = 0.85f))
      )
    }
  }
}

@Composable
private fun FloatingUpdateChip(banner: UpdateBanner, theme: GbTheme, onClick: () -> Unit) {
  Row(
    modifier =
      Modifier
        .height(18.dp)
        .glassCard(theme, radiusDp = 9f, glassAlpha = 0.55f, selected = true, accentEdge = true)
        .clip(RoundedCornerShape(9.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    GbIconView(GbIcon.UPDATE, theme.accent, Modifier.size(10.dp), strokeScale = 1.15f)
    Text(
      text =
        when {
          banner.busy && banner.progress in 0..100 -> "${banner.progress}%"
          banner.busy -> "…"
          banner.progress >= 100 -> "Install"
          else -> "Update"
        },
      color = theme.accent,
      fontSize = 8.5.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      fontFamily = Sans,
    )
  }
}

@Composable
private fun BoxScope.KeyboardOverlays(model: KeyboardUiModel, rootWidthPx: Int, theme: GbTheme, bottomInset: Dp) {
  val popup by remember(model) { derivedStateOf { model.state.popup } }
  val accent by remember(model) { derivedStateOf { model.state.accent } }
  val cursorMode by remember(model) { derivedStateOf { model.state.cursorMode } }
  popup?.let { KeyPopupOverlay(it, rootWidthPx, theme) }
  accent?.let { AccentPopupOverlay(it, rootWidthPx, theme) }
  if (cursorMode) {
    CursorModeHint(theme, Modifier.align(Alignment.BottomCenter).padding(bottom = bottomInset + 84.dp))
  }
}

// ---- Resize handles ----------------------------------------------------------------------------

@Composable
private fun ResizeHandles(theme: GbTheme, settings: SettingsState, actions: KeyboardActions, containerWidthPx: Float) {
  val density = LocalDensity.current.density
  var dragMode by remember { mutableIntStateOf(0) }
  Box(modifier = Modifier.fillMaxSize()) {
    // Top edge: drag up/down to change keyboard height.
    Box(
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .width(132.dp)
          .height(12.dp)
          .pointerInput(Unit) {
            detectDragGestures(
              onDragStart = { dragMode = 1 },
              onDragEnd = { dragMode = 0 },
              onDragCancel = { dragMode = 0 },
            ) { change, dragAmount ->
              change.consume()
              actions.adjustHeight(-dragAmount.y / density)
            }
          },
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier
            .size(width = if (dragMode == 1) 70.dp else 42.dp, height = 4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (dragMode == 1) theme.accent else theme.ink(0.34f))
      )
    }
    // Left edge: drag left to widen.
    EdgeGrip(
      modifier = Modifier.align(Alignment.CenterStart),
      theme = theme,
      dragging = dragMode == 2,
      onStart = { dragMode = 2 },
      onEnd = { dragMode = 0 },
      onDrag = { dx -> actions.adjustWidth(-dx / containerWidthPx * 100f) },
    )
    // Right edge: drag right to widen.
    EdgeGrip(
      modifier = Modifier.align(Alignment.CenterEnd),
      theme = theme,
      dragging = dragMode == 2,
      onStart = { dragMode = 2 },
      onEnd = { dragMode = 0 },
      onDrag = { dx -> actions.adjustWidth(dx / containerWidthPx * 100f) },
    )
    when (dragMode) {
      1 ->
        ResizeBadge(
          text = "Height ${settings.keyboardHeightDp} dp",
          theme = theme,
          modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
        )
      2 ->
        ResizeBadge(
          text = "Width ${settings.keyboardWidthPercent}%",
          theme = theme,
          modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
        )
    }
  }
}

@Composable
private fun EdgeGrip(
  modifier: Modifier,
  theme: GbTheme,
  dragging: Boolean,
  onStart: () -> Unit,
  onEnd: () -> Unit,
  onDrag: (Float) -> Unit,
) {
  Box(modifier = modifier.size(width = 9.dp, height = 44.dp), contentAlignment = Alignment.Center) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .glassCard(theme, radiusDp = 5f, glassAlpha = if (dragging) 0.88f else 0.52f, selected = dragging, accentEdge = dragging)
          .clip(RoundedCornerShape(5.dp))
          .pointerInput(Unit) {
            detectDragGestures(
              onDragStart = { onStart() },
              onDragEnd = { onEnd() },
              onDragCancel = { onEnd() },
            ) { change, drag ->
              change.consume()
              onDrag(drag.x)
            }
          },
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier
            .width(2.dp)
            .height(20.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(if (dragging) theme.accent else theme.ink(0.55f))
      )
    }
  }
}

@Composable
private fun ResizeBadge(text: String, theme: GbTheme, modifier: Modifier = Modifier) {
  Box(
    modifier =
      modifier
        .height(22.dp)
        .glassCard(theme, radiusDp = 11f, glassAlpha = 0.85f, selected = true, accentEdge = true)
        .padding(horizontal = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(text, color = theme.ink(0.94f), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, fontFamily = Sans)
  }
}

// ---- Backdrop: wallpaper, video and background animations --------------------------------------

@Composable
private fun KeyboardBackdrop(settings: SettingsState, theme: GbTheme, scene: SceneTouch) {
  Box(modifier = Modifier.fillMaxSize().background(theme.canvas)) {
    val hasVideo = settings.backgroundKind == 2 && settings.videoUri != null
    val hasImage = settings.backgroundKind == 1 && settings.wallpaperUri != null
    when {
      hasVideo -> {
        VideoBackdrop(settings.videoUri!!, theme, settings.bgDim)
      }
      hasImage -> {
        WallpaperBackdrop(settings.wallpaperUri!!, theme, settings.bgDim)
      }
      else -> {
        if (theme.isLight) {
          // Soft light canvas wash so light themes feel airy rather than flat.
          Canvas(Modifier.fillMaxSize()) {
            drawRect(
              Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.55f), Color.Transparent, theme.accent.copy(alpha = 0.06f)),
              )
            )
          }
        }
      }
    }
    // Harry Potter themes carry their own ambient motion (floating candles, serpents, thunderstorm,
    // golden bokeh, stars) even when the user hasn't picked a backdrop animation explicitly.
    val ambientStyle = settings.bgAnimation.takeIf { it != 0 } ?: themeBuiltInAmbient(theme.key)
    if (theme.interactive && !hasVideo && !hasImage && ambientStyle == 0) {
      InteractiveScene(theme, scene, settings.sceneMotion, settings.animationLevel)
    } else if (ambientStyle != 0) {
      AnimatedBackdrop(ambientStyle, theme, settings.animationLevel)
    }
  }
}

/** Ambient animation style bundled with a theme (0 = none). Matches BG_ANIM_NAMES indices. */
private fun themeBuiltInAmbient(key: String): Int =
  when (key) {
    "GRYFFINDOR" -> 10 // floating candles in the Great Hall
    "SLYTHERIN" -> 11 // serpents in black-green
    "RAVENCLAW" -> 12 // thunderstorm
    "HUFFLEPUFF" -> 9 // golden bokeh
    "MOONRIDER" -> 2 // drifting stars
    "NIMBUS" -> 12 // storm flight
    else -> 0
  }

@Composable
private fun WallpaperBackdrop(uriString: String, theme: GbTheme, dim: Int) {
  val context = LocalContext.current
  val bitmap by
    produceState<ImageBitmap?>(initialValue = null, uriString) {
      value = withContext(Dispatchers.IO) { loadWallpaperBitmap(context, uriString) }
    }
  val scrim = if (theme.isLight) Color.White else Color.Black
  Box(modifier = Modifier.fillMaxSize().background(scrim.copy(alpha = 0.10f + (dim / 100f) * 0.55f))) {
    bitmap?.let { image ->
      Canvas(Modifier.fillMaxSize()) {
        val scale = maxOf(size.width / image.width, size.height / image.height)
        val dw = image.width * scale
        val dh = image.height * scale
        drawImage(
          image = image,
          dstOffset = IntOffset(((size.width - dw) / 2f).roundToInt(), ((size.height - dh) / 2f).roundToInt()),
          dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
        )
      }
    }
    Box(modifier = Modifier.fillMaxSize().background(scrim.copy(alpha = (dim / 100f) * 0.72f)))
  }
}

private fun loadWallpaperBitmap(context: android.content.Context, uriString: String): ImageBitmap? =
  runCatching {
    val uri = Uri.parse(uriString)
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
    while (maxSide / sample > 1600) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }?.asImageBitmap()
  }.getOrNull()

@Composable
private fun VideoBackdrop(uriString: String, theme: GbTheme, dim: Int) {
  val scrim = if (theme.isLight) Color.White else Color.Black
  Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { ctx ->
        VideoView(ctx).apply {
          setBackgroundColor(android.graphics.Color.TRANSPARENT)
          setOnPreparedListener { mp ->
            mp.isLooping = true
            mp.setVolume(0f, 0f)
          }
          setOnErrorListener { _, _, _ -> true }
        }
      },
      update = { view ->
        if (view.tag != uriString) {
          view.tag = uriString
          runCatching {
            view.setVideoURI(Uri.parse(uriString))
            view.setOnPreparedListener { mp ->
              mp.isLooping = true
              mp.setVolume(0f, 0f)
              view.start()
            }
            view.start()
          }
        }
      },
      onRelease = { view -> runCatching { view.stopPlayback() } },
    )
    // Subtle scrim so key labels stay legible over busy footage.
    Box(modifier = Modifier.fillMaxSize().background(scrim.copy(alpha = (dim / 100f) * 0.72f)))
  }
}

@Composable
private fun AnimatedBackdrop(style: Int, theme: GbTheme, level: Int) {
  val strength =
    when (level) {
      0 -> 0.55f
      1 -> 0.8f
      else -> 1f
    }
  AnimatedBackdropCanvas(style, theme, strength, Modifier.fillMaxSize())
}

/**
 * Shared ambient-motion surface used by the real keyboard backdrop and by Studio previews. A light
 * ~30 fps clock updates a single float that is read in the draw phase only, so the motion repaints
 * this canvas without recomposing anything.
 */
@Composable
internal fun AnimatedBackdropCanvas(style: Int, theme: GbTheme, strength: Float, modifier: Modifier = Modifier) {
  val periodSeconds =
    when (style) {
      3, 6, 8 -> 5.2f
      10 -> 11f
      11 -> 10f
      12 -> 4.6f
      13 -> 12f
      else -> 8f
    }
  var t by remember(style) { mutableFloatStateOf(0f) }
  LaunchedEffect(style) {
    // Style 0 is "off": keep the static frame and never start a frame clock.
    if (style <= 0) return@LaunchedEffect
    val cycle = (periodSeconds * 1_000_000_000.0).toLong()
    val start = withFrameNanos { it }
    var lastTick = 0L
    while (isActive) {
      withFrameNanos { now ->
        if (now - lastTick >= 33_000_000L) {
          lastTick = now
          t = (((now - start) % cycle) / cycle.toFloat()).coerceIn(0f, 0.9999f)
        }
      }
    }
  }
  Canvas(modifier) { drawAmbientMotion(style, t, theme, strength) }
}

/** Draws one frame of a background animation. [t] runs 0..1 across the loop. */
internal fun DrawScope.drawAmbientMotion(style: Int, t: Float, theme: GbTheme, strength: Float) {
  val w = size.width
  val h = size.height
  when (style) {
    // 1 — RGB flow: drifting colour clouds.
    1 -> {
      for (i in 0 until 3) {
        val angle = t * 2f * PI.toFloat() + i * 2.094f
        val cx = w * (0.5f + 0.34f * cos(angle + i))
        val cy = h * (0.50f + 0.30f * sin(angle * 0.8f + i * 1.7f))
        val radius = w * (0.46f + 0.08f * i)
        val color = hsvColor(i * 120f + t * 360f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(color.copy(alpha = 0.34f * strength), color.copy(alpha = 0.10f * strength), Color.Transparent),
              center = Offset(cx, cy),
              radius = radius,
            ),
          radius = radius,
          center = Offset(cx, cy),
        )
      }
    }
    // 2 — Starfield: slow drifting, twinkling stars.
    2 -> {
      val tints = listOf(theme.accent, theme.accent2, theme.accent3, Color.White)
      for (i in 0 until 46) {
        val seedX = ((i * 73) % 100) / 100f
        val seedY = ((i * 37) % 100) / 100f
        val speed = 0.35f + ((i * 13) % 10) / 14f
        val x = (seedX + 0.02f * sin((t + i * 0.07f) * 4f * PI.toFloat())) * w
        val y = (((seedY - t * speed) % 1f) + 1f) % 1f * h
        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin((t * 4f + i * 0.31f) * 2f * PI.toFloat()))
        val radius = (1.2f + (i % 4) * 0.75f).dp.toPx() * (0.7f + 0.3f * strength)
        drawCircle(tints[i % tints.size].copy(alpha = 0.72f * twinkle * strength), radius = radius, center = Offset(x, y))
      }
    }
    // 3 — Neon grid with a travelling scanline.
    3 -> {
      val line = theme.accent.copy(alpha = 0.18f * strength)
      val count = 9
      for (i in 1 until count) {
        val x = w * i / count
        drawLine(line, Offset(x, 0f), Offset(x, h), strokeWidth = 1.dp.toPx())
      }
      val rows = 7
      val shift = (t * 2f) % 1f
      for (i in 0..rows) {
        val y = h * (((i + shift) % (rows + 1)) / (rows + 1f))
        drawLine(theme.accent2.copy(alpha = 0.16f * strength), Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
      }
      val sweepY = h * ((t * 1.6f) % 1f)
      val band = 90.dp.toPx()
      val top = (sweepY - band).coerceAtLeast(0f)
      val bottom = (sweepY + band).coerceAtMost(h)
      if (bottom > top) {
        drawRect(
          brush =
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, theme.accent.copy(alpha = 0.20f * strength), Color.Transparent),
              startY = top,
              endY = bottom,
            ),
          topLeft = Offset(0f, top),
          size = Size(w, bottom - top),
        )
      }
    }
    // 4 — Liquid waves along the bottom edge.
    4 -> {
      val waveColors = listOf(theme.accent, theme.accent2, theme.accent3)
      for (i in 0 until 3) {
        val path = Path()
        val baseY = h * (0.64f + i * 0.10f)
        val amp = 16.dp.toPx() * (1f - i * 0.2f) * strength
        path.moveTo(0f, h)
        var x = 0f
        while (x <= w + 12f) {
          val y = baseY + amp * sin((x / w) * (2f + i) * 2f * PI.toFloat() + t * 2f * PI.toFloat() * (1f + i * 0.25f) + i * 1.3f)
          path.lineTo(x, y)
          x += 12f
        }
        path.lineTo(w, h)
        path.close()
        drawPath(
          path = path,
          brush =
            Brush.verticalGradient(
              colors = listOf(waveColors[i].copy(alpha = 0.22f * strength), waveColors[i].copy(alpha = 0.02f)),
              startY = baseY - amp,
              endY = h,
            ),
        )
      }
    }
    // 5 — Aurora veil: soft vertical light curtains swaying slowly.
    5 -> {
      val cols = listOf(theme.accent, theme.accent2, theme.accent3)
      for (i in 0 until 3) {
        val sway = sin((t + i * 0.31f) * 2f * PI.toFloat()) * w * 0.11f
        val cx = w * (0.22f + i * 0.28f) + sway
        val cy = h * (0.30f + 0.10f * i)
        val rx = w * (0.34f - i * 0.04f)
        val ry = h * (0.52f + 0.06f * i)
        val topLeft = Offset(cx - rx, cy - ry)
        drawOval(
          brush =
            Brush.radialGradient(
              colors = listOf(cols[i].copy(alpha = 0.26f * strength), cols[i].copy(alpha = 0.08f * strength), Color.Transparent),
              center = Offset(cx, cy),
              radius = rx,
            ),
          topLeft = topLeft,
          size = Size(rx * 2f, ry * 2f),
        )
      }
    }
    // 6 — Embers: glowing sparks drifting upward.
    6 -> {
      for (i in 0 until 26) {
        val seedX = ((i * 53) % 100) / 100f
        val speed = 0.55f + ((i * 7) % 10) / 10f
        val yFrac = (((((i * 29) % 100) / 100f) - t * speed) % 1f + 1f) % 1f
        val x = (seedX + 0.04f * sin((t * 3f + i * 0.21f) * 2f * PI.toFloat())) * w
        val y = yFrac * h
        val life = sin(PI.toFloat() * yFrac)
        val tint = when (i % 3) {
          0 -> theme.accent2
          1 -> theme.accent
          else -> theme.accent3
        }
        val r = (1.5f + (i % 4) * 0.8f).dp.toPx()
        drawCircle(
          brush = Brush.radialGradient(listOf(tint.copy(alpha = 0.45f * strength * life), Color.Transparent), center = Offset(x, y), radius = r * 3.6f),
          radius = r * 3.6f,
          center = Offset(x, y),
        )
        drawCircle(color = tint.copy(alpha = 0.85f * strength * life), radius = r * 0.72f, center = Offset(x, y))
      }
    }
    // 7 — Ripples: slow sonar rings spreading from the space bar.
    7 -> {
      val cx = w * 0.5f
      val cy = h * 1.02f
      val maxR = kotlin.math.sqrt(w * w * 0.36f + h * h)
      for (i in 0 until 4) {
        val rp = (t + i * 0.25f) % 1f
        val r = maxR * rp
        val a = (1f - rp) * 0.30f * strength
        drawCircle(
          color = (if (i % 2 == 0) theme.accent else theme.accent2).copy(alpha = a),
          radius = r,
          center = Offset(cx, cy),
          style = Stroke(width = (2.4f - rp * 1.4f).dp.toPx()),
        )
      }
    }
    // 8 — Matrix rain: columns of falling glass dashes.
    8 -> {
      val cols = 18
      val colW = w / cols
      val tints = listOf(theme.accent, theme.accent2, theme.accent3, Color.White)
      for (i in 0 until cols) {
        val speed = 0.6f + ((i * 37) % 10) / 10f
        val head = (((((i * 61) % 100) / 100f) + t * speed * 2f) % 1f + 1f) % 1f
        val x = colW * (i + 0.5f)
        val dash = 10.dp.toPx()
        for (k in 0 until 5) {
          val yFrac = head - k * 0.042f
          if (yFrac < 0f) continue
          val y = yFrac * h
          val alpha = ((1f - k / 5f) * strength).coerceIn(0f, 1f)
          drawLine(
            color = tints[i % tints.size].copy(alpha = if (k == 0) 0.9f * strength else 0.55f * alpha),
            start = Offset(x, y - dash),
            end = Offset(x, y),
            strokeWidth = if (k == 0) 2.4.dp.toPx() else 1.5.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
    }
    // 9 — Bokeh drift: slow floating pools of light.
    9 -> {
      for (i in 0 until 14) {
        val sx = ((i * 47) % 100) / 100f
        val sy = ((i * 71) % 100) / 100f
        val speed = 0.3f + ((i * 13) % 8) / 10f
        val x = ((sx + 0.08f * sin((t * speed + i * 0.17f) * 2f * PI.toFloat()) + 1f) % 1f) * w
        val y = ((sy + t * speed * 0.6f + 0.06f * cos((t * speed + i) * 2f * PI.toFloat()) + 1f) % 1f) * h
        val r = (28f + (i % 5) * 15f).dp.toPx() * (0.7f + 0.3f * strength)
        val tint = when (i % 3) {
          0 -> theme.accent
          1 -> theme.accent2
          else -> theme.accent3
        }
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(tint.copy(alpha = 0.17f * strength), tint.copy(alpha = 0.05f * strength), Color.Transparent),
              center = Offset(x, y),
              radius = r,
            ),
          radius = r,
          center = Offset(x, y),
        )
      }
    }
    // 10 — Floating candles: enchanted candles bobbing in a dark hall with flickering flames.
    10 -> {
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFFFFC56B).copy(alpha = 0.14f * strength), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.4f),
            radius = maxOf(w, h) * 0.7f,
          )
      )
      val count = if (strength < 0.65f) 12 else 18
      for (i in 0 until count) {
        val seedX = ((i * 37 + 11) % 100) / 100f
        val seedY = ((i * 53 + 7) % 100) / 100f
        val depth = 0.55f + ((i * 19) % 7) / 10f
        val phase = i * 1.37f
        val x = (seedX * 1.08f - 0.04f + 0.025f * sin((t + phase * 0.11f) * 2f * PI.toFloat())) * w
        val y = (0.08f + seedY * 0.82f + 0.018f * sin((t * 1.4f + phase) * 2f * PI.toFloat())) * h
        val flicker = 0.82f + 0.18f * sin((t * 11f + phase) * 2f * PI.toFloat())
        val cw = 4.2.dp.toPx() * depth
        val ch = 15.dp.toPx() * depth
        val haloR = 18.dp.toPx() * depth * flicker
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  Color(0xFFFFC56B).copy(alpha = 0.20f * strength),
                  Color(0xFFFF9B3D).copy(alpha = 0.08f * strength),
                  Color.Transparent,
                ),
              center = Offset(x, y + ch * 0.5f),
              radius = haloR,
            ),
          radius = haloR,
          center = Offset(x, y + ch * 0.5f),
        )
        drawRoundRect(
          color = Color(0xFFFFF0D2).copy(alpha = (0.72f * strength).coerceIn(0f, 1f)),
          topLeft = Offset(x - cw / 2f, y),
          size = Size(cw, ch),
          cornerRadius = CornerRadius(cw / 2f, cw / 2f),
        )
        drawRoundRect(
          color = Color(0xFFFFE1AE).copy(alpha = 0.55f * strength),
          topLeft = Offset(x - cw / 4f, y),
          size = Size(cw * 0.35f, ch * 0.86f),
          cornerRadius = CornerRadius(cw / 4f, cw / 4f),
        )
        drawLine(
          Color(0xFF4A2B12).copy(alpha = 0.8f),
          Offset(x, y),
          Offset(x, y - 2.2.dp.toPx() * depth),
          strokeWidth = 1.dp.toPx() * depth,
        )
        val flameCenter = Offset(x, y - 4.6.dp.toPx() * depth)
        val flameR = 2.5.dp.toPx() * depth * flicker
        drawPath(teardropPath(flameCenter, flameR * 1.5f), color = Color(0xFFFF8A1E).copy(alpha = 0.9f * strength))
        drawPath(teardropPath(flameCenter + Offset(0f, flameR * 0.25f), flameR), color = Color(0xFFFFE79A).copy(alpha = 0.95f * strength))
        drawCircle(
          Color.White.copy(alpha = 0.9f * strength),
          radius = flameR * 0.42f,
          center = flameCenter + Offset(0f, flameR * 0.28f),
        )
      }
    }
    // 11 — Serpents: emerald snakes slithering through black-green mist.
    11 -> {
      drawRect(
        brush =
          Brush.verticalGradient(
            colors =
              listOf(
                Color(0xFF02140C).copy(alpha = 0.55f * strength),
                Color(0xFF031F12).copy(alpha = 0.25f * strength),
                Color.Transparent,
              )
          )
      )
      for (i in 0 until 3) {
        val cx = w * (0.25f + i * 0.3f) + sin((t + i * 0.3f) * 2f * PI.toFloat()) * w * 0.08f
        val cy = h * (0.35f + i * 0.18f)
        val rr = w * (0.32f + i * 0.06f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  Color(0xFF1FAF6E).copy(alpha = 0.16f * strength),
                  Color(0xFF0A4A2D).copy(alpha = 0.06f * strength),
                  Color.Transparent,
                ),
              center = Offset(cx, cy),
              radius = rr,
            ),
          radius = rr,
          center = Offset(cx, cy),
        )
      }
      val segs = 26
      val segStep = 4.6.dp.toPx()
      val span = 1.7f
      for (s in 0 until 5) {
        val dir = if (s % 2 == 0) 1f else -1f
        val speed = 1.05f + (s % 3) * 0.22f
        val baseX = (((s * 0.23f + 0.15f + t * speed * dir) % span) + span) % span - 0.35f
        val headX = baseX * w
        val yBase = h * (0.18f + ((s * 37 + 13) % 70) / 100f)
        val amp = h * (0.07f + (s % 3) * 0.022f)
        val bodyColor = if (s % 2 == 0) Color(0xFF2ECC8F) else Color(0xFF1A9E6E)
        var headY = yBase
        for (k in segs downTo 0) {
          val x = headX - dir * k * segStep
          val wave = sin((x / w) * 7.5f * dir + t * 16f * PI.toFloat() + s * 1.7f)
          val y = yBase + wave * amp + sin(t * 2f * PI.toFloat() + s) * 4.dp.toPx()
          val f = k / segs.toFloat()
          val r = (5.4f - 4.2f * f).dp.toPx() * (0.85f + 0.15f * strength)
          drawCircle(
            color = bodyColor.copy(alpha = ((0.82f - 0.35f * f) * strength).coerceIn(0f, 1f)),
            radius = r,
            center = Offset(x, y),
          )
          drawCircle(
            color = Color(0xFFB8FFE0).copy(alpha = (0.35f * (1f - f) * strength).coerceIn(0f, 1f)),
            radius = r * 0.36f,
            center = Offset(x, y - r * 0.35f),
          )
          if (k == 0) headY = y
        }
        val flick = 0.5f + 0.5f * sin(t * 60f * PI.toFloat() + s)
        if (flick > 0.45f) {
          val tongueLen = 5.dp.toPx() * ((flick - 0.45f) / 0.55f)
          val rootX = headX + dir * 4.dp.toPx()
          drawLine(
            Color(0xFFFF4D6D).copy(alpha = 0.9f * strength),
            Offset(rootX, headY),
            Offset(rootX + dir * tongueLen, headY - 1.1.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            Color(0xFFFF4D6D).copy(alpha = 0.9f * strength),
            Offset(rootX, headY),
            Offset(rootX + dir * tongueLen, headY + 1.1.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
        val ex = headX + dir * 1.4.dp.toPx()
        for (side in listOf(-1f, 1f)) {
          val ey = headY + side * 1.7.dp.toPx()
          drawCircle(Color(0xFFFFD84D).copy(alpha = 0.95f * strength), radius = 1.25.dp.toPx(), center = Offset(ex, ey))
          drawCircle(Color(0xFF06130C).copy(alpha = 0.9f * strength), radius = 0.55.dp.toPx(), center = Offset(ex + dir * 0.35.dp.toPx(), ey))
        }
      }
    }
    // 12 — Thunderstorm: rain, rolling clouds and jagged lightning flashes.
    12 -> {
      drawRect(
        brush =
          Brush.verticalGradient(
            listOf(
              Color(0xFF0A1220).copy(alpha = 0.72f * strength),
              Color(0xFF0C1A2E).copy(alpha = 0.45f * strength),
              Color(0xFF050A12).copy(alpha = 0.65f * strength),
            )
          )
      )
      for (i in 0 until 5) {
        val cx = w * (0.1f + i * 0.22f) + sin((t + i * 0.17f) * 2f * PI.toFloat()) * w * 0.05f
        val cy = h * (0.12f + (i % 2) * 0.08f)
        val r = w * (0.34f + (i % 3) * 0.06f)
        drawCircle(
          brush =
            Brush.radialGradient(
              listOf(
                Color(0xFF4B5E7A).copy(alpha = 0.28f * strength),
                Color(0xFF1E2A3D).copy(alpha = 0.10f * strength),
                Color.Transparent,
              ),
              center = Offset(cx, cy),
              radius = r,
            ),
          radius = r,
          center = Offset(cx, cy),
        )
      }
      val drops = if (strength < 0.65f) 40 else 64
      for (i in 0 until drops) {
        val sx = ((i * 73 + 5) % 100) / 100f
        val sy = ((i * 41 + 9) % 100) / 100f
        val speed = 2.6f + (i % 4) * 0.45f
        val y = ((((sy + t * speed) % 1f) + 1f) % 1f) * h
        val x = sx * w
        val len = (14f + (i % 3) * 5f).dp.toPx()
        drawLine(
          Color(0xFFBDD7FF).copy(alpha = 0.24f * strength),
          Offset(x, y),
          Offset(x - len * 0.28f, y + len),
          strokeWidth = 1.1.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
      fun strike(at: Float): Float {
        var d = t - at
        if (d < 0f) d += 1f
        // A lightning flash lasts ~0.2s of real time and flickers twice as it fades.
        if (d > 0.045f) return 0f
        val base = 1f - d / 0.045f
        return base * base * (0.7f + 0.3f * sin(d * 260f))
      }
      val f1 = strike(0.18f)
      val f2 = strike(0.72f)
      val flashA = maxOf(f1, f2)
      if (flashA > 0.01f) {
        drawRect(Color(0xFFDCEBFF).copy(alpha = (0.30f * flashA * strength).coerceIn(0f, 1f)))
        val boltOrigin = if (f1 >= f2) 0.28f else 0.72f
        val boltPath = Path()
        val steps = 11
        val topY = -h * 0.02f
        val bottomY = h * 0.78f
        var bx = w * boltOrigin
        boltPath.moveTo(bx, topY)
        for (step in 1..steps) {
          val yy = topY + (bottomY - topY) * step / steps
          val jitter = (((step * 53 + (boltOrigin * 100).toInt()) % 7) - 3) * w * 0.022f
          bx += jitter * (if (step % 2 == 0) 1f else -1f)
          boltPath.lineTo(bx, yy)
        }
        drawPath(
          boltPath,
          Color(0xFF9FD8FF).copy(alpha = (0.35f * flashA * strength).coerceIn(0f, 1f)),
          style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
        )
        drawPath(
          boltPath,
          Color.White.copy(alpha = (0.95f * flashA * strength).coerceIn(0f, 1f)),
          style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
        )
        val branch = Path()
        branch.moveTo(w * boltOrigin + w * 0.03f, h * 0.30f)
        branch.lineTo(w * boltOrigin + w * 0.10f, h * 0.42f)
        branch.lineTo(w * boltOrigin + w * 0.06f, h * 0.52f)
        drawPath(
          branch,
          Color(0xFFD6F0FF).copy(alpha = (0.8f * flashA * strength).coerceIn(0f, 1f)),
          style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }
    // 13 — Haunted: creeping fog, pale wraiths and blinking eyes in the dark.
    13 -> {
      drawRect(
        brush =
          Brush.verticalGradient(
            listOf(
              Color(0xFF060A09).copy(alpha = 0.6f * strength),
              Color(0xFF0B1512).copy(alpha = 0.3f * strength),
              Color.Black.copy(alpha = 0.55f * strength),
            )
          )
      )
      for (i in 0 until 4) {
        val sway = sin((t + i * 0.23f) * 2f * PI.toFloat()) * w * 0.12f
        val cx = (i * 0.3f + 0.08f) * w + sway + ((t * 0.06f * (i + 1)) % 1f) * w * 0.12f
        val cy = h * (0.55f + (i % 3) * 0.13f)
        val rx = w * 0.42f
        val ry = h * 0.16f
        drawOval(
          brush =
            Brush.radialGradient(
              listOf(
                Color(0xFFA9D6C6).copy(alpha = 0.10f * strength),
                Color(0xFF6FA590).copy(alpha = 0.04f * strength),
                Color.Transparent,
              ),
              center = Offset(cx, cy),
              radius = rx,
            ),
          topLeft = Offset(cx - rx, cy - ry),
          size = Size(rx * 2f, ry * 2f),
        )
      }
      for (g in 0 until 2) {
        val gx = (((0.15f + g * 0.5f + t * (0.16f + g * 0.05f)) % 1.2f) - 0.1f) * w
        val gy = h * (0.32f + g * 0.22f + 0.04f * sin((t * 2f + g) * 2f * PI.toFloat()))
        val gr = 16.dp.toPx() * (0.9f + g * 0.25f)
        val alpha = (0.20f + 0.08f * sin((t * 3f + g * 0.4f) * 2f * PI.toFloat())) * strength
        drawCircle(
          brush =
            Brush.radialGradient(
              listOf(Color(0xFFD9FFF2).copy(alpha = alpha), Color(0xFF7CC7B0).copy(alpha = alpha * 0.4f), Color.Transparent),
              center = Offset(gx, gy),
              radius = gr * 2f,
            ),
          radius = gr * 2f,
          center = Offset(gx, gy),
        )
        for (k in 0 until 4) {
          val tx = gx - (k + 1) * gr * 0.55f
          val ty = gy + sin((t * 4f + k * 0.5f + g) * 2f * PI.toFloat()) * gr * 0.35f + k * gr * 0.15f
          drawCircle(Color(0xFFBFF3E4).copy(alpha = (alpha * (0.55f - k * 0.1f)).coerceIn(0f, 1f)), radius = gr * (0.55f - k * 0.08f), center = Offset(tx, ty))
        }
        drawCircle(Color(0xFF0A0F0D).copy(alpha = 0.8f * strength), radius = gr * 0.14f, center = Offset(gx - gr * 0.26f, gy - gr * 0.12f))
        drawCircle(Color(0xFF0A0F0D).copy(alpha = 0.8f * strength), radius = gr * 0.14f, center = Offset(gx + gr * 0.26f, gy - gr * 0.12f))
      }
      for (e in 0 until 6) {
        val ex = (((e * 29 + 13) % 100) / 100f) * w
        val ey = h * (0.22f + (((e * 47 + 7) % 100) / 100f) * 0.62f)
        val cycle = sin((t * 2f + e * 0.31f) * 2f * PI.toFloat())
        if (cycle > 0.15f) {
          val open = ((cycle - 0.15f) / 0.85f).coerceIn(0f, 1f)
          val eyeR = 2.1.dp.toPx()
          val gap = 4.6.dp.toPx()
          val tint = if (e % 3 == 0) Color(0xFFFF5A4A) else Color(0xFFD8FF9E)
          for (side in listOf(-1f, 1f)) {
            val cx = ex + side * gap * 0.5f
            drawCircle(
              brush =
                Brush.radialGradient(
                  listOf(tint.copy(alpha = 0.5f * open * strength), Color.Transparent),
                  center = Offset(cx, ey),
                  radius = eyeR * 3.6f,
                ),
              radius = eyeR * 3.6f,
              center = Offset(cx, ey),
            )
            drawOval(
              color = tint.copy(alpha = 0.95f * open * strength),
              topLeft = Offset(cx - eyeR, ey - eyeR * 0.62f * open),
              size = Size(eyeR * 2f, eyeR * 1.24f * open),
            )
            drawOval(
              color = Color.Black.copy(alpha = 0.9f * open),
              topLeft = Offset(cx - eyeR * 0.22f, ey - eyeR * 0.5f * open),
              size = Size(eyeR * 0.44f, eyeR * 1.0f * open),
            )
          }
        }
      }
    }
    else -> Unit
  }
}

/** Small live tile used by Studio to preview a background animation on the current theme canvas. */
@Composable
internal fun AnimatedBackdropPreview(
  style: Int,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  /** When false the tile renders one representative frame — used by unselected picker tiles to save frames. */
  animate: Boolean = true,
) {
  Box(modifier = modifier.background(theme.canvas)) {
    if (style != 0) {
      if (animate) {
        AnimatedBackdropCanvas(style, theme, 0.95f, Modifier.matchParentSize())
      } else {
        Canvas(Modifier.matchParentSize()) { drawAmbientMotion(style, 0.35f, theme, 0.95f) }
      }
    }
  }
}

// ---- Toolbar -----------------------------------------------------------------------------------

@Composable
private fun KeyboardToolbar(
  model: KeyboardUiModel,
  actions: KeyboardActions,
  expanded: Boolean = true,
  onToggleExpanded: () -> Unit = {},
) {
  val theme = model.settings.theme
  val settings = model.settings
  val panel by remember(model) { derivedStateOf { model.state.panel } }
  if (!expanded) {
    // Collapsed bar: Clip / Emoji / Tools are completely hidden; only a small expand icon stays.
    Row(
      modifier = Modifier.fillMaxWidth().height(24.dp).padding(end = 6.dp, top = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.End,
    ) {
      Box(
        modifier =
          Modifier
            .size(24.dp)
            .glassCard(theme, radiusDp = 12f, glassAlpha = 0.58f, selected = panel != Panel.LETTERS, accentEdge = panel != Panel.LETTERS)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleExpanded),
        contentAlignment = Alignment.Center,
      ) {
        GbIconView(GbIcon.EXPAND, theme.accent, Modifier.size(12.dp).rotate(180f), strokeScale = 1.35f)
      }
    }
    return
  }
  Row(
    modifier = Modifier.fillMaxWidth().height(38.dp).padding(start = 5.dp, end = 5.dp, top = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier =
        Modifier
          .size(width = 34.dp, height = 29.dp)
          .glassCard(theme, radiusDp = 11f, glassAlpha = settings.glassAlpha)
          .clip(RoundedCornerShape(11.dp))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { actions.openPanel(Panel.LETTERS) },
          ),
      contentAlignment = Alignment.Center,
    ) {
      GlassDropLogo(21.dp, theme)
    }

    ToolbarTab("Clip", GbIcon.CLIPBOARD, panel == Panel.CLIPBOARD, theme, settings) { actions.openPanel(Panel.CLIPBOARD) }
    ToolbarTab("Emoji", GbIcon.EMOJI, panel == Panel.EMOJI, theme, settings) { actions.openPanel(Panel.EMOJI) }
    ToolbarTab("Tools", GbIcon.SPARKLE, panel == Panel.TOOLS, theme, settings) { actions.openPanel(Panel.TOOLS) }

    Spacer(Modifier.weight(1f))

    ToolbarIconButton(GbIcon.GLOBE, theme, settings, onClick = actions::switchIme)
    ToolbarIconButton(GbIcon.SETTINGS, theme, settings, onClick = actions::openSettings)
    // Little chevron that collapses the Clip / Emoji / Tools tabs into the slim bar above.
    Box(
      modifier =
        Modifier
          .size(29.dp)
          .glassCard(theme, radiusDp = 11f, glassAlpha = settings.glassAlpha)
          .clip(RoundedCornerShape(11.dp))
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleExpanded),
      contentAlignment = Alignment.Center,
    ) {
      GbIconView(GbIcon.EXPAND, theme.ink(0.7f), Modifier.size(13.dp), strokeScale = 1.2f)
    }
  }
}

@Composable
private fun ToolbarTab(
  label: String,
  icon: GbIcon,
  selected: Boolean,
  theme: GbTheme,
  settings: SettingsState,
  onClick: () -> Unit,
) {
  val ink = theme.ink()
  Row(
    modifier =
      Modifier
        .height(29.dp)
        .glassCard(theme, radiusDp = 11f, glassAlpha = settings.glassAlpha, selected = selected, accentEdge = selected)
        .clip(RoundedCornerShape(11.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    GbIconView(icon, if (selected) theme.accent else ink.copy(alpha = 0.78f), Modifier.size(14.dp))
    Text(
      text = label,
      color = if (selected) theme.accent else ink.copy(alpha = 0.84f),
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      letterSpacing = 0.2.sp,
      maxLines = 1,
      fontFamily = Sans,
    )
  }
}

@Composable
private fun ToolbarIconButton(icon: GbIcon, theme: GbTheme, settings: SettingsState, onClick: () -> Unit) {
  Box(
    modifier =
      Modifier
        .size(29.dp)
        .glassCard(theme, radiusDp = 11f, glassAlpha = settings.glassAlpha)
        .clip(RoundedCornerShape(11.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    GbIconView(icon, theme.ink(0.86f), Modifier.size(16.dp))
  }
}

// ---- Letter / symbol panel ---------------------------------------------------------------------

@Composable
private fun KeysPanel(panel: Panel, model: KeyboardUiModel, actions: KeyboardActions) {
  val settings = model.settings
  Column(Modifier.fillMaxSize()) {
    // Hiding the suggestion strip removes the strip completely — no ribbon or tabs are left behind.
    // Clip / Emoji / Tools stay in the top toolbar (collapsible with its little chevron).
    if (settings.showSuggestionStrip) {
      SuggestionStrip(model, actions)
    }
    val hPad = settings.horizontalPaddingDp.dp
    val vPad = settings.verticalPaddingDp.dp
    val gap = settings.keyGapDp.dp
    Column(
      modifier = Modifier.weight(1f).fillMaxWidth().padding(start = hPad, end = hPad, top = 2.dp, bottom = vPad),
      verticalArrangement = Arrangement.spacedBy(gap),
    ) {
      KeyboardLayouts.rowsFor(
        panel,
        includeEmojiKey = settings.emojiKey && panel == Panel.LETTERS,
        language = settings.language,
      ).forEach { row ->
        val dense = row.keys.size > 10
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = row.horizontalInsetDp.dp),
          horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
          row.keys.forEach { spec ->
            GlassKey(spec, model, actions, Modifier.weight(spec.weight), dense = dense)
          }
        }
      }
    }
  }
}

@Composable
private fun SuggestionStrip(model: KeyboardUiModel, actions: KeyboardActions) {
  val settings = model.settings
  val theme = settings.theme
  // Only the slices that actually shape the strip: popups and other key state leave it untouched.
  val suggestions by remember(model) { derivedStateOf { model.state.suggestions } }
  val composing by remember(model) { derivedStateOf { model.state.composing } }
  val shortcutPreview by remember(model) { derivedStateOf { model.state.shortcutPreview } }
  val privateField by remember(model) { derivedStateOf { model.state.privateField } }
  val privateMode = privateField || settings.incognito
  val ink = theme.ink()
  Row(
    modifier = Modifier.fillMaxWidth().height(34.dp).padding(start = 6.dp, end = 6.dp, top = 1.dp, bottom = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    when {
      privateMode ->
        HintChip(
          icon = GbIcon.SHIELD,
          text = if (privateField) "Private field · nothing learned, nothing saved" else "Incognito · suggestions paused, nothing learned",
          theme = theme,
          modifier = Modifier.weight(1f),
        )
      !settings.suggestions ->
        HintChip(
          icon = GbIcon.DROP,
          text = "Glassboard · offline predictions are off",
          theme = theme,
          modifier = Modifier.weight(1f),
        )
      suggestions.isEmpty() ->
        HintChip(
          icon = GbIcon.DROP,
          text = "Glassboard · offline typing · no tracking",
          theme = theme,
          modifier = Modifier.weight(1f),
        )
      else ->
        suggestions.take(3).forEachIndexed { index, suggestion ->
          SuggestionChip(
            text = suggestion,
            composing = composing,
            shortcut = index == 0 && shortcutPreview,
            theme = theme,
            modifier = Modifier.weight(1f),
            onClick = { actions.onSuggestion(index) },
          )
        }
    }
    // Collapses the whole strip; the close pill is also a translucent glass chip like the rest.
    Box(
      modifier =
        Modifier
          .size(24.dp)
          .glassCard(theme, radiusDp = 12f, glassAlpha = 0.5f)
          .clip(RoundedCornerShape(12.dp))
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            actions.setSuggestionStrip(false)
          },
      contentAlignment = Alignment.Center,
    ) {
      GbIconView(GbIcon.CLOSE, ink.copy(alpha = 0.62f), Modifier.size(10.dp), strokeScale = 1.3f)
    }
  }
}

@Composable
private fun HintChip(icon: GbIcon, text: String, theme: GbTheme, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.height(27.dp).glassCard(theme, radiusDp = 14f, glassAlpha = 0.45f).padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    GbIconView(icon, theme.accent.copy(alpha = 0.85f), Modifier.size(12.dp))
    Spacer(Modifier.width(6.dp))
    Text(
      text = text,
      color = theme.ink(0.62f),
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.25.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      fontFamily = Sans,
    )
  }
}

@Composable
private fun SuggestionChip(
  text: String,
  composing: String,
  shortcut: Boolean,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val ink = theme.ink()
  // Every suggestion pill is the same translucent glass; only the completion segment gets the
  // accent colour, so no single pill looks "selected" or changes fill colour.
  val annotated: AnnotatedString =
    remember(text, composing, shortcut, theme) {
      buildAnnotatedString {
        val baseColor = ink.copy(alpha = 0.92f)
        val matchColor = theme.accent
        if (shortcut) {
          withStyle(SpanStyle(color = theme.accent, fontWeight = FontWeight.Bold)) { append("⚡ ") }
          withStyle(SpanStyle(color = baseColor, fontWeight = FontWeight.SemiBold)) { append(text) }
        } else if (composing.isNotEmpty() && text.length > composing.length && text.startsWith(composing, ignoreCase = true)) {
          withStyle(SpanStyle(color = matchColor, fontWeight = FontWeight.SemiBold)) { append(text.substring(0, composing.length)) }
          withStyle(SpanStyle(color = baseColor, fontWeight = FontWeight.Medium)) { append(text.substring(composing.length)) }
        } else {
          withStyle(SpanStyle(color = baseColor, fontWeight = FontWeight.SemiBold)) { append(text) }
        }
      }
    }
  Box(
    modifier =
      modifier
        .height(28.dp)
        .glassCard(theme, radiusDp = 15f, glassAlpha = 0.62f)
        .clip(RoundedCornerShape(15.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 9.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = annotated,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      fontSize = 13.sp,
      fontFamily = Sans,
      textAlign = TextAlign.Center,
    )
  }
}

// ---- Glass key ---------------------------------------------------------------------------------

@Composable
private fun GlassKey(
  spec: KeySpec,
  model: KeyboardUiModel,
  actions: KeyboardActions,
  modifier: Modifier = Modifier,
  dense: Boolean = false,
) {
  val settings = model.settings
  val theme = settings.theme
  // Read only this key's slices of keyboard state via derivedStateOf: unrelated state writes
  // (popups, suggestions, other keys' accents/highlights) leave this key un-recomposed.
  val shiftState by remember(model) { derivedStateOf { model.state.shift } }
  val shifted = shiftState != ShiftState.OFF
  val showAccent by remember(model, spec.id) { derivedStateOf { model.state.accent?.keyId == spec.id } }
  val isLetter = spec.kind == KeyKind.LETTER
  val label =
    when {
      isLetter && shifted -> spec.label.uppercase()
      else -> spec.label
    }
  val shiftActive = spec.special == SpecialKey.SHIFT && shifted
  val enter = spec.kind == KeyKind.ENTER
  val function = spec.kind == KeyKind.FUNCTION || spec.kind == KeyKind.SHIFT || spec.kind == KeyKind.BACKSPACE
  val space = spec.special == SpecialKey.SPACE
  val labelScale = settings.keyTextPercent / 100f
  val keyFont = keyFontFor(theme, settings.keyFont, label)
  var pressed by remember(spec.id) { mutableStateOf(false) }
  // Each press bumps pressTick, which restarts the burst animation from 0 -> 1. Keeping the
  // animation independent of `pressed` lets fast taps finish their effect on release.
  val effect = remember { Animatable(1f) }
  var pressTick by remember { mutableIntStateOf(0) }
  val effectStyle = settings.typingEffect.takeIf { it != TYPING_EFFECT_OFF } ?: themeBuiltInEffect(theme.key)
  val effectDuration =
    when (settings.animationLevel) {
      0 -> 260
      1 -> 340
      else -> 440
    }
  LaunchedEffect(pressTick) {
    if (pressTick > 0 && effectStyle != TYPING_EFFECT_OFF) {
      effect.snapTo(0f)
      effect.animateTo(1f, animationSpec = tween(durationMillis = effectDuration, easing = LinearOutSlowInEasing))
    }
  }
  val scale by
    animateFloatAsState(
      targetValue = if (pressed) 0.90f else 1f,
      animationSpec = spring(dampingRatio = 0.42f, stiffness = 1100f),
      label = "glass_key_scale",
    )
  var centerX by remember { mutableFloatStateOf(0f) }
  var topY by remember { mutableFloatStateOf(0f) }
  val activeFill = shiftActive
  val keyboardRoot = LocalKeyboardRoot.current
  val scene = LocalSceneTouch.current

  Box(
    modifier =
      modifier
        .fillMaxHeight()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
          if (theme.key == "LIQUID" && settings.sceneMotion) {
            translationY = (1f - scale) * 30.dp.toPx()
          }
        }
        .onGloballyPositioned { coordinates ->
          val root = keyboardRoot
          if (root != null && root.isAttached && coordinates.isAttached) {
            val position = root.localPositionOf(coordinates, Offset.Zero)
            centerX = position.x + coordinates.size.width / 2f
            topY = position.y
          }
        }
        .pointerInput(spec.id, actions, settings.mistouchGuard, scene) {
          coroutineScope {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              down.consume()
              pressed = true
              pressTick++
              if (theme.interactive && settings.sceneMotion) {
                scene.tap(Offset(centerX, topY + size.height / 2f))
              }
              actions.keys.onDown(spec, centerX, topY)
              var finished = false
              var longPressed = false
              var cancelled = false
              // Finger drifting well off this key before a deliberate long-press becomes a cancel,
              // so a glance on a neighbour never commits the wrong key while normal thumb roll and
              // slight slides still type reliably (the old 3dp slop swallowed real taps).
              val slopPx = 10.dp.toPx()
              val hitBounds = Rect(-slopPx, -slopPx, size.width + slopPx, size.height + slopPx)
              val holdJob =
                launch {
                  delay(390L)
                  if (pressed && !finished) {
                    val holdMeaningful =
                      spec.special == SpecialKey.SHIFT ||
                        spec.special == SpecialKey.BACKSPACE ||
                        spec.special == SpecialKey.SPACE ||
                        (spec.isLetter && spec.altLabels.isNotEmpty())
                    if (holdMeaningful) longPressed = true
                    actions.keys.onLongPress(spec, centerX, topY)
                    if (spec.special == SpecialKey.BACKSPACE) {
                      while (isActive && pressed && !finished) {
                        delay(60L)
                        if (pressed && !finished) actions.keys.onRepeat(spec)
                      }
                    }
                  }
                }
              try {
                while (true) {
                  val event = awaitPointerEvent()
                  val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                  if (!change.pressed) {
                    change.consume()
                    break
                  }
                  change.consume()
                  if (settings.mistouchGuard && !longPressed && !hitBounds.contains(change.position)) {
                    cancelled = true
                    break
                  }
                  actions.keys.onDrag(spec, change.position.x - down.position.x)
                }
                finished = true
                holdJob.cancel()
                pressed = false
                if (cancelled) actions.keys.onCancel(spec) else actions.keys.onRelease(spec)
              } catch (t: Throwable) {
                finished = true
                holdJob.cancel()
                pressed = false
                actions.keys.onCancel(spec)
                throw t
              }
            }
          }
        }
        .drawBehind {
          drawKeyGlass(
            theme = theme,
            radiusPx = settings.cornerRadiusDp.dp.toPx(),
            keyShape = settings.keyShape,
            keyBox = settings.keyBox,
            glassAlpha = settings.glassAlpha,
            pressed = pressed,
            active = activeFill || showAccent,
            enter = enter || (theme.interactive && spec.kind == KeyKind.BACKSPACE),
            function = function,
            space = space,
            typingEffect = effectStyle,
            effectLevel = settings.animationLevel,
            effectProgress = effect.value,
            effectArea = settings.effectArea,
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    val enterInk = if (theme.interactive) Color(0xFF102444) else if (theme.isNothing) Color.White else Color(0xFF06131C)
    val ink = if (theme.isLight) Color(0xFF0B1220) else Color.White
    // On sculpted keycaps the face sits slightly above the cell centre (the front wall is taller).
    Box(
      modifier = Modifier.offset(y = if (theme.isMechanical) (-1.5).dp else 0.dp),
      contentAlignment = Alignment.Center,
    ) {
    when {
      spec.icon != GbIcon.NONE -> {
        val icon =
          when {
            spec.special == SpecialKey.SHIFT && shiftState == ShiftState.CAPS -> GbIcon.CAPS
            else -> spec.icon
          }
        val tint =
          when {
            theme.interactive && (pressed || spec.kind == KeyKind.BACKSPACE) -> enterInk
            theme.interactive && !enter && !activeFill -> Color.White
            enter -> enterInk
            activeFill -> enterInk
            function -> theme.accent
            else -> ink.copy(alpha = 0.90f)
          }
        GbIconView(
          icon = icon,
          tint = tint,
          modifier = Modifier.size(if (spec.kind == KeyKind.BACKSPACE) 24.dp else 22.dp),
          strokeScale = 1.05f,
        )
      }
      space -> {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
          if (theme.key == "MOONCAT" || theme.key == "HANAMI") {
            CompanionFace(theme, scene, settings.sceneMotion)
          } else if (!theme.interactive) GlassDropLogo(16.dp, theme)
          Spacer(Modifier.width(5.dp))
          Text(
            text = if (theme.interactive) "space" else "Glassboard",
            color = if (theme.interactive) (if (pressed) enterInk else Color.White) else ink.copy(alpha = 0.58f),
            fontSize = (11f * labelScale).sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            fontFamily = keyFont,
            maxLines = 1,
          )
        }
      }
      else -> {
        val tint =
          when {
            theme.interactive && (pressed || spec.kind == KeyKind.BACKSPACE) -> enterInk
            theme.interactive && !enter && !activeFill -> Color.White
            enter -> enterInk
            activeFill -> enterInk
            function -> theme.accent
            else -> ink.copy(alpha = 0.96f)
          }
        val fontSize =
          when {
            theme.interactive && isLetter -> ((if (dense) 14f else 16.5f) * labelScale).sp
            dense && spec.kind == KeyKind.LETTER -> ((if (theme.isMechanical) 17f else 18f) * labelScale).sp
            spec.kind == KeyKind.LETTER -> ((if (theme.isMechanical) 22f else 24f) * labelScale).sp
            spec.kind == KeyKind.NUMBER || spec.kind == KeyKind.SYMBOL -> (20f * labelScale).sp
            spec.special == SpecialKey.COMMA || spec.special == SpecialKey.PERIOD -> (21f * labelScale).sp
            spec.label.length <= 3 -> (12.5f * labelScale).sp
            else -> (11f * labelScale).sp
          }
        Text(
          text = label,
          color = tint,
          fontSize = fontSize,
          fontWeight = if (theme.interactive) FontWeight.Normal else if (theme.isMechanical) FontWeight.SemiBold else if (isLetter) FontWeight.Medium else FontWeight.SemiBold,
          letterSpacing = if (spec.kind == KeyKind.LETTER) 0.sp else 0.1.sp,
          fontFamily = keyFont,
          maxLines = 1,
          style =
            TextStyle(
              shadow =
                if (theme.isMechanical) {
                  Shadow(color = Color.Black.copy(alpha = 0.38f), offset = Offset(0f, 0.9f), blurRadius = 1.8f)
                } else if (!theme.isLight && (isLetter || spec.kind == KeyKind.NUMBER || spec.kind == KeyKind.SYMBOL)) {
                  Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(0f, 1.4f), blurRadius = 5f)
                } else {
                  null
                }
            ),
        )
      }
    }
    }
  }
}

/** Shape outline for a single key, inset from the key's cell bounds. */
private fun DrawScope.keyPath(w: Float, h: Float, inset: Float, radiusPx: Float, shape: Int): Path =
  buildKeyPath(inset, inset, w - inset, h - inset, radiusPx, shape)

/** Builds a key silhouette inside [l]..[r] x [t]..[b]; used for key glass, sculpted keycap faces and press FX. */
private fun DrawScope.buildKeyPath(l: Float, t: Float, rIn: Float, bIn: Float, radiusPx: Float, shape: Int): Path {
  val r = rIn.coerceAtLeast(l)
  val b = bIn.coerceAtLeast(t)
  val cw = r - l
  val ch = b - t
  val path = Path()
  if (shape == 1 || (cw <= 0.5f || ch <= 0.5f)) {
    path.addRect(Rect(l, t, r, b))
    return path
  }
  if (shape == 3) {
    val cut = minOf(9.dp.toPx(), cw * 0.28f, ch * 0.28f)
    path.moveTo(l + cut, t)
    path.lineTo(r - cut, t)
    path.lineTo(r, t + cut)
    path.lineTo(r, b - cut)
    path.lineTo(r - cut, b)
    path.lineTo(l + cut, b)
    path.lineTo(l, b - cut)
    path.lineTo(l, t + cut)
    path.close()
    return path
  }
  val tl: Float
  val tr: Float
  val br: Float
  val bl: Float
  when (shape) {
    2 -> {
      val rr = minOf(cw, ch) / 2f
      tl = rr
      tr = rr
      br = rr
      bl = rr
    }
    4 -> {
      val top = minOf(16.dp.toPx(), ch * 0.5f, cw * 0.5f)
      val bottom = minOf(3.dp.toPx(), ch * 0.25f, cw * 0.25f)
      tl = top
      tr = top
      br = bottom
      bl = bottom
    }
    5 -> {
      val big = minOf(20.dp.toPx(), ch * 0.48f, cw * 0.48f)
      val small = minOf(4.dp.toPx(), ch * 0.16f, cw * 0.16f)
      tl = big
      tr = small
      br = big
      bl = small
    }
    else -> {
      val rr = radiusPx.coerceAtMost(minOf(cw, ch) / 2f)
      tl = rr
      tr = rr
      br = rr
      bl = rr
    }
  }
  path.moveTo(l + tl, t)
  path.lineTo(r - tr, t)
  if (tr > 0f) path.quadraticBezierTo(r, t, r, t + tr) else path.lineTo(r, t)
  path.lineTo(r, b - br)
  if (br > 0f) path.quadraticBezierTo(r, b, r - br, b) else path.lineTo(r, b)
  path.lineTo(l + bl, b)
  if (bl > 0f) path.quadraticBezierTo(l, b, l, b - bl) else path.lineTo(l, b)
  path.lineTo(l, t + tl)
  if (tl > 0f) path.quadraticBezierTo(l, t, l + tl, t) else path.lineTo(l, t)
  path.close()
  return path
}

/**
 * Real sculpted mechanical keycap. The silhouette is a rounded switch-housing body; chamfered side
 * walls slope up to a raised matte top face. The front wall is taller than the back so the cap has
 * the classic OEM / Cherry perspective. Alpha keys are charcoal double-shot caps, modifiers sit on a
 * slightly darker plastic, and Enter / locked Shift / active toggles are full amber accent caps.
 */
private fun DrawScope.drawMechanicalKeycap(
  theme: GbTheme,
  w: Float,
  h: Float,
  radiusPx: Float,
  keyShape: Int,
  pressed: Boolean,
  active: Boolean,
  enter: Boolean,
  function: Boolean,
  space: Boolean,
) {
  val inset = 1.6.dp.toPx()
  // Real keycaps always keep softened corners, even when the "Square" shape is selected.
  val capShape = if (keyShape == 1) 0 else keyShape
  val capRadius = if (capShape == 0) maxOf(radiusPx, 8.6.dp.toPx()) else radiusPx
  val accentCap = enter || active
  val accent = theme.accent
  val amber = theme.accent2
  val orange = theme.accent3

  val sideBevel = 5.0.dp.toPx()
  val topBevel = 4.2.dp.toPx()
  val frontWall = 7.4.dp.toPx()
  val faceTop = inset + topBevel
  val faceBottom = h - inset - frontWall

  val outer = buildKeyPath(inset, inset, w - inset, h - inset, capRadius, capShape)
  val face =
    buildKeyPath(
      inset + sideBevel,
      faceTop,
      w - inset - sideBevel,
      faceBottom,
      (capRadius - 2.7.dp.toPx()).coerceAtLeast(2.2.dp.toPx()),
      capShape,
    )

  // Switch LED underglow when the cap is held down or a lock is active.
  if (pressed || active) {
    val pad = 2.6.dp.toPx()
    translate(-pad, -pad) {
      drawPath(
        path = buildKeyPath(0f, 0f, w + pad * 2f, h + pad * 2f, maxOf(capRadius, 9.dp.toPx()), capShape),
        color = (if (accentCap) amber else accent).copy(alpha = if (pressed) 0.34f else 0.22f),
      )
    }
  }

  // 1. Outer body / side walls of the keycap.
  val wallBrush =
    if (accentCap) {
      Brush.verticalGradient(
        colorStops =
          arrayOf(
            0.00f to Color(0xFFFFD08A),
            0.16f to amber,
            0.46f to accent,
            0.80f to Color(0xFFB4431B),
            0.93f to Color(0xFF7E2C10),
            1.00f to orange.copy(alpha = 0.92f),
          ),
        startY = inset,
        endY = h - inset,
      )
    } else {
      Brush.verticalGradient(
        colorStops =
          arrayOf(
            0.00f to if (function || space) Color(0xFF505866) else Color(0xFF5B6372),
            0.14f to Color(0xFF343B47),
            0.42f to if (function || space) Color(0xFF232831) else Color(0xFF282E39),
            0.82f to Color(0xFF13161C),
            0.93f to Color(0xFF0C0F14),
            1.00f to if (function || space) Color(0xFF232833) else Color(0xFF272D37),
          ),
        startY = inset,
        endY = h - inset,
      )
    }
  drawPath(path = outer, brush = wallBrush)

  // Light catches the upper-left wall; the lower-right falls into shade.
  drawPath(
    path = outer,
    brush =
      Brush.linearGradient(
        colorStops =
          arrayOf(
            0.00f to Color.White.copy(alpha = if (accentCap) 0.34f else 0.20f),
            0.34f to Color.Transparent,
            0.68f to Color.Transparent,
            1.00f to Color.Black.copy(alpha = if (accentCap) 0.24f else 0.34f),
          ),
        start = Offset(inset, inset),
        end = Offset(w - inset, h - inset),
      ),
  )

  // Crisp outer lip highlight, then a soft glint along the front wall.
  drawPath(
    path = outer,
    brush =
      Brush.linearGradient(
        colors =
          listOf(
            Color.White.copy(alpha = if (accentCap) 0.62f else 0.42f),
            Color.Transparent,
            Color.Black.copy(alpha = 0.45f),
          ),
        start = Offset(0f, inset),
        end = Offset(w, h - inset),
      ),
    style = Stroke(width = 1.2.dp.toPx()),
  )
  drawLine(
    brush =
      Brush.horizontalGradient(
        listOf(
          Color.Transparent,
          Color.White.copy(alpha = if (accentCap) 0.42f else 0.20f),
          Color.Transparent,
        ),
        startX = w * 0.16f,
        endX = w * 0.84f,
      ),
    start = Offset(w * 0.16f, h - inset - 2.0.dp.toPx()),
    end = Offset(w * 0.84f, h - inset - 2.0.dp.toPx()),
    strokeWidth = 1.2.dp.toPx(),
    cap = StrokeCap.Round,
  )

  // 2. Raised top face: matte double-shot plastic on dark caps, glossy amber on accent caps.
  if (accentCap) {
    drawPath(
      path = face,
      brush =
        Brush.verticalGradient(
          colorStops =
            arrayOf(
              0.00f to Color(0xFFFFE0AE),
              0.22f to amber,
              0.58f to accent,
              0.86f to orange,
              1.00f to Color(0xFFC33F1E),
            ),
          startY = faceTop,
          endY = faceBottom,
        ),
    )
    drawPath(
      path = face,
      brush =
        Brush.linearGradient(
          colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent, Color.Black.copy(alpha = 0.16f)),
          start = Offset(inset + sideBevel, faceTop),
          end = Offset(w - inset - sideBevel, faceBottom),
        ),
    )
  } else {
    val topLight = if (function || space) Color(0xFF3A414E) else Color(0xFF444B59)
    val topMid = if (function || space) Color(0xFF2A303B) else Color(0xFF2F3642)
    val topDark = if (function || space) Color(0xFF191D24) else Color(0xFF1C2029)
    drawPath(
      path = face,
      brush =
        Brush.verticalGradient(
          colorStops =
            arrayOf(
              0.00f to topLight,
              0.16f to topMid,
              0.62f to topDark,
              1.00f to Color(0xFF13171D),
            ),
          startY = faceTop,
          endY = faceBottom,
        ),
    )
    // Satin light falloff sweeping from the top-left corner across the cap.
    drawPath(
      path = face,
      brush =
        Brush.linearGradient(
          colorStops =
            arrayOf(
              0.00f to Color.White.copy(alpha = if (pressed) 0.04f else 0.12f),
              0.38f to Color.White.copy(alpha = 0.03f),
              0.70f to Color.Transparent,
              1.00f to Color.Black.copy(alpha = 0.18f),
            ),
          start = Offset(inset + sideBevel, faceTop),
          end = Offset(w - inset, faceBottom + frontWall * 0.4f),
        ),
    )
  }

  // Hairline seam where the face meets the bevels, then the inner rim light / shadow.
  drawPath(
    path = face,
    color = Color.Black.copy(alpha = if (accentCap) 0.22f else 0.36f),
    style = Stroke(width = 2.4.dp.toPx()),
  )
  drawPath(
    path = face,
    brush =
      Brush.verticalGradient(
        colorStops =
          arrayOf(
            0.00f to Color.White.copy(alpha = if (accentCap) 0.70f else 0.46f),
            0.28f to Color.White.copy(alpha = if (accentCap) 0.16f else 0.10f),
            0.72f to Color.Transparent,
            1.00f to Color.Black.copy(alpha = if (accentCap) 0.26f else 0.40f),
          ),
        startY = faceTop,
        endY = faceBottom,
      ),
    style = Stroke(width = 1.05.dp.toPx()),
  )

  // 3. Pressed state: the face sinks into the back wall's shadow while the switch LED lights the skirt.
  if (pressed) {
    drawPath(path = outer, color = Color.Black.copy(alpha = 0.10f))
    drawPath(
      path = face,
      brush =
        Brush.verticalGradient(
          listOf(Color.Black.copy(alpha = 0.36f), Color.Black.copy(alpha = 0.10f), accent.copy(alpha = 0.08f)),
          startY = faceTop,
          endY = faceBottom,
        ),
    )
    drawLine(
      brush =
        Brush.horizontalGradient(
          listOf(Color.Transparent, (if (accentCap) Color.White else accent).copy(alpha = 0.88f), Color.Transparent),
          startX = w * 0.20f,
          endX = w * 0.80f,
        ),
      start = Offset(w * 0.20f, h - inset - 0.9.dp.toPx()),
      end = Offset(w * 0.80f, h - inset - 0.9.dp.toPx()),
      strokeWidth = 1.7.dp.toPx(),
      cap = StrokeCap.Round,
    )
  } else if (function || enter) {
    // Subtle per-key backlight for modifiers and Enter on the mechanical board.
    drawLine(
      brush =
        Brush.horizontalGradient(
          listOf(
            Color.Transparent,
            if (accentCap) Color.White.copy(alpha = 0.55f) else accent.copy(alpha = 0.62f),
            Color.Transparent,
          ),
          startX = w * 0.24f,
          endX = w * 0.76f,
        ),
      start = Offset(w * 0.24f, h - inset - 1.0.dp.toPx()),
      end = Offset(w * 0.76f, h - inset - 1.0.dp.toPx()),
      strokeWidth = 1.5.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawKeyGlass(
  theme: GbTheme,
  radiusPx: Float,
  keyShape: Int,
  keyBox: Boolean,
  glassAlpha: Float,
  pressed: Boolean,
  active: Boolean,
  enter: Boolean,
  function: Boolean,
  space: Boolean,
  typingEffect: Int,
  effectLevel: Int,
  effectProgress: Float,
  effectArea: Int,
) {
  val w = size.width
  val h = size.height
  val inset = 1.2.dp.toPx()
  val accent = if (theme.isRgb || theme.isMechanical) theme.accent else theme.accent

  if ((pressed || active) && !theme.isNothing) {
    val pad = 2.2.dp.toPx()
    translate(-pad, -pad) {
      drawPath(
        path = keyPath(w + pad * 2f, h + pad * 2f, 0f, radiusPx, keyShape),
        color = accent.copy(alpha = if (enter) 0.22f else 0.20f),
      )
    }
  }

  if (keyBox && theme.interactive) {
    // Website key gradient, white rim and cyan inner shadow.
    val face = keyPath(w, h, inset, radiusPx, keyShape)
    translate(0f, 1.6.dp.toPx()) { drawPath(face, Color(0x42081329)) }
    if (pressed || enter || active) {
      drawPath(face, accent)
    } else {
      drawPath(face, Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.115f + glassAlpha * 0.30f),
        0.65f to Color(0x2E131F45), 1f to Color(0x33FFFFFF),
        start = Offset.Zero, end = Offset(w * 0.8f, h),
      ))
      drawPath(face, Brush.verticalGradient(
        0f to Color.White.copy(0.32f), 0.12f to Color.Transparent,
        0.78f to Color.Transparent, 1f to Color(0x4574DDFF),
      ))
      drawPath(face, Brush.horizontalGradient(
        0f to Color.White.copy(0.16f), 0.13f to Color.Transparent,
        0.88f to Color.Transparent, 1f to Color.White.copy(0.12f),
      ))
    }
    drawPath(face, Color(0x99FFFFFF), style = Stroke(0.8.dp.toPx()))
  } else if (keyBox && theme.isMechanical) {
    drawMechanicalKeycap(theme, w, h, radiusPx, keyShape, pressed, active, enter, function, space)
  } else if (keyBox) {
    val outline = keyPath(w, h, inset, radiusPx, keyShape)
    when {
      enter -> {
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors = if (theme.isNothing) listOf(Color.White, Color(0xFFE6E6E6), Color(0xFFBDBDBD)) else listOf(accent, theme.accent2, theme.accent3.copy(alpha = 0.94f)),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
        )
        drawPath(
          path = outline,
          brush =
            Brush.verticalGradient(
              colors = listOf(Color.White.copy(alpha = if (pressed) 0.18f else 0.34f), Color.Transparent),
              startY = inset,
              endY = h * 0.66f,
            ),
        )
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.80f), Color.Transparent, Color.White.copy(alpha = 0.32f)),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
          style = Stroke(width = 1.1.dp.toPx()),
        )
        if (theme.isMechanical) {
          drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(w * 0.18f, h - 1.7.dp.toPx()),
            end = Offset(w * 0.82f, h - 1.7.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
      active -> {
        drawPath(
          path = outline,
          brush =
            Brush.verticalGradient(
              colors = listOf(theme.accent.copy(alpha = 0.86f), theme.accent2.copy(alpha = 0.74f)),
              startY = 0f,
              endY = h,
            ),
        )
        drawPath(
          path = outline,
          brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent), startY = 0f, endY = h * 0.6f),
        )
        drawPath(
          path = outline,
          brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), theme.accent.copy(alpha = 0.5f), Color.White.copy(alpha = 0.35f)), start = Offset(0f, 0f), end = Offset(w, h)),
          style = Stroke(width = 1.15.dp.toPx()),
        )
      }
      theme.isLight -> {
        drawPath(path = outline, color = Color.White.copy(alpha = 0.62f + 0.20f * glassAlpha))
        if (function || space) {
          drawPath(
            path = outline,
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.14f), theme.accent2.copy(alpha = 0.04f)), startY = 0f, endY = h),
          )
        }
        drawPath(
          path = outline,
          brush =
            Brush.verticalGradient(
              colorStops =
                arrayOf(
                  0.0f to Color.White.copy(alpha = 0.62f),
                  0.5f to Color.Transparent,
                  1.0f to Color.Black.copy(alpha = 0.05f),
                ),
              startY = 0f,
              endY = h,
            ),
        )
        if (pressed) drawPath(path = outline, color = accent.copy(alpha = 0.20f))
        drawLine(
          color = Color.White.copy(alpha = 0.86f),
          start = Offset(w * 0.16f, 1.9.dp.toPx()),
          end = Offset(w * 0.84f, 1.9.dp.toPx()),
          strokeWidth = 1.05.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  if (pressed) accent.copy(alpha = 0.90f) else accent.copy(alpha = 0.46f),
                  theme.accent2.copy(alpha = 0.22f),
                  theme.accent3.copy(alpha = if (function) 0.58f else 0.36f),
                ),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
          style = Stroke(width = if (pressed) 1.5.dp.toPx() else 1.05.dp.toPx()),
        )
      }
      else -> {
        // Dark translucent glass over the pure-black AMOLED canvas.
        drawPath(path = outline, color = Color(0xFF030811).copy(alpha = 0.34f + 0.24f * glassAlpha))
        if (function || space) {
          drawPath(
            path = outline,
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.13f), theme.accent2.copy(alpha = 0.05f)), startY = 0f, endY = h),
          )
        }
        drawPath(
          path = outline,
          brush =
            Brush.verticalGradient(
              colorStops =
                arrayOf(
                  0.00f to Color.White.copy(alpha = 0.16f + 0.11f * glassAlpha),
                  0.30f to theme.keyTint.copy(alpha = 0.07f + 0.04f * glassAlpha),
                  0.62f to Color.Transparent,
                  1.00f to Color.Black.copy(alpha = 0.16f),
                ),
              startY = inset,
              endY = h - inset,
            ),
        )
        if (pressed) drawPath(path = outline, color = accent.copy(alpha = 0.24f))
        drawLine(
          brush =
            Brush.horizontalGradient(
              listOf(Color.Transparent, Color.White.copy(alpha = 0.46f + 0.3f * glassAlpha), Color.Transparent),
              startX = w * 0.14f,
              endX = w * 0.86f,
            ),
          start = Offset(w * 0.14f, 1.7.dp.toPx()),
          end = Offset(w * 0.86f, 1.7.dp.toPx()),
          strokeWidth = 1.05.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  if (pressed) accent.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.44f),
                  theme.keyTint.copy(alpha = 0.14f),
                  accent.copy(alpha = if (function) 0.52f else 0.34f),
                  theme.accent3.copy(alpha = if (pressed) 0.9f else 0.36f),
                ),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
          style = Stroke(width = if (pressed) 1.4.dp.toPx() else 1.05.dp.toPx()),
        )
      }
    }
  } else if (theme.isNothing) {
    // Plain Nothing board: keys have no resting box at all. Touch feedback is a soft monochrome
    // wash, and active toggles get a quiet hairline so state stays legible without colour.
    val outline = keyPath(w, h, inset, radiusPx, keyShape)
    when {
      pressed -> drawPath(path = outline, color = Color.White.copy(alpha = if (enter) 0.22f else 0.15f))
      active -> {
        drawPath(path = outline, color = Color.White.copy(alpha = 0.12f))
        drawPath(
          path = outline,
          color = Color.White.copy(alpha = 0.32f),
          style = Stroke(width = 1.dp.toPx()),
        )
      }
    }
  } else {
    // Floating-label mode (key boxes hidden): ordinary keys draw only a soft press halo, but Enter
    // keeps its glowing accent plate and active toggles keep their accent fill so they never go
    // dark-on-dark and Enter still glows like on the boxed board.
    val outline = keyPath(w, h, inset, radiusPx, keyShape)
    when {
      enter -> {
        // Two soft accent halos behind the plate keep Enter visibly glowing even with key boxes off.
        val outer = 5.5.dp.toPx()
        translate(-outer, -outer) {
          drawPath(
            path = keyPath(w + outer * 2f, h + outer * 2f, 0f, radiusPx + outer * 0.4f, keyShape),
            color = accent.copy(alpha = if (pressed) 0.22f else 0.12f),
          )
        }
        val pad = 2.8.dp.toPx()
        translate(-pad, -pad) {
          drawPath(
            path = keyPath(w + pad * 2f, h + pad * 2f, 0f, radiusPx, keyShape),
            color = accent.copy(alpha = if (pressed) 0.42f else 0.26f),
          )
        }
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors = if (theme.isNothing) listOf(Color.White, Color(0xFFE6E6E6), Color(0xFFBDBDBD)) else listOf(accent, theme.accent2, theme.accent3.copy(alpha = 0.94f)),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
        )
        drawPath(
          path = outline,
          brush =
            Brush.verticalGradient(
              colors = listOf(Color.White.copy(alpha = if (pressed) 0.18f else 0.34f), Color.Transparent),
              startY = inset,
              endY = h * 0.66f,
            ),
        )
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.80f), Color.Transparent, Color.White.copy(alpha = 0.32f)),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
          style = Stroke(width = 1.1.dp.toPx()),
        )
      }
      active -> {
        drawPath(
          path = outline,
          brush = Brush.verticalGradient(listOf(theme.accent.copy(alpha = 0.86f), theme.accent2.copy(alpha = 0.74f)), startY = 0f, endY = h),
        )
        drawPath(
          path = outline,
          brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), theme.accent.copy(alpha = 0.5f), Color.White.copy(alpha = 0.35f)), start = Offset(0f, 0f), end = Offset(w, h)),
          style = Stroke(width = 1.15.dp.toPx()),
        )
      }
      pressed -> {
        val pad = 2.dp.toPx()
        drawPath(path = keyPath(w, h, pad, radiusPx, keyShape), color = accent.copy(alpha = 0.16f))
      }
    }
  }

  drawTypingEffect(
    theme = theme,
    style = typingEffect,
    progress = effectProgress,
    radiusPx = radiusPx,
    enter = enter,
    level = effectLevel,
    area = effectArea,
    shape = keyShape,
  )
}

private fun DrawScope.drawFourPointStar(center: Offset, radius: Float, color: Color) {
  if (radius <= 0f) return
  val path = Path()
  for (i in 0 until 8) {
    val angle = i * (PI.toFloat() / 4f) - PI.toFloat() / 2f
    val r = if (i % 2 == 0) radius else radius * 0.34f
    val x = center.x + cos(angle) * r
    val y = center.y + sin(angle) * r
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color)
}

/**
 * Per-key press effects, drawn on top of the key glass from the press animation progress
 * (0 = just pressed, 1 = finished). [area]: 0 both, 1 inside key only, 2 outside key only.
 */
private fun DrawScope.drawTypingEffect(
  theme: GbTheme,
  style: Int,
  progress: Float,
  radiusPx: Float,
  enter: Boolean,
  level: Int,
  area: Int,
  shape: Int,
) {
  if (style == TYPING_EFFECT_OFF || progress >= 1f) return
  val p = progress.coerceIn(0f, 1f)
  val remaining = 1f - p
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  val minDim = minOf(w, h)
  val accent = if (enter) theme.accent2 else theme.accent
  val strength = when (level) {
    0 -> 0.78f
    1 -> 0.9f
    else -> 1f
  }
  val inset = 1.2.dp.toPx()
  val insideOnly = area == 1
  val outsideOnly = area == 2
  val outline = keyPath(w, h, inset, radiusPx, shape)

  val block: DrawScope.() -> Unit = {
    when (style) {
      // 0 — Ripple: two glowing rings expand out of the key with an inner flash.
      0 -> {
        val maxGrow = 26.dp.toPx() * strength
        for (ring in 0..1) {
          val startOffset = ring * 0.16f
          val rp = ((p - startOffset) / (1f - startOffset)).coerceIn(0f, 1f)
          if (rp <= 0f || rp >= 1f) continue
          val eased = 1f - (1f - rp) * (1f - rp)
          val grow = maxGrow * eased * (if (ring == 0) 1f else 0.62f)
          val alpha = (1f - rp) * (if (ring == 0) 0.85f else 0.55f)
          translate(-grow, -grow) {
            drawPath(
              path = keyPath(w + grow * 2f, h + grow * 2f, 0f, radiusPx + grow, shape),
              color = (if (ring == 0) accent else theme.accent3).copy(alpha = alpha),
              style = Stroke(width = (2.4f - 1.4f * rp).dp.toPx()),
            )
          }
        }
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = remaining * remaining * 0.34f))
        }
      }

      // 1 — Bubbles: little glass bubbles rise from the key and pop.
      1 -> {
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = remaining * 0.24f))
        }
        val xs = floatArrayOf(0.26f, 0.50f, 0.76f, 0.38f, 0.62f)
        val radii = floatArrayOf(4.0f, 5.8f, 3.4f, 4.8f, 3.0f)
        val delays = floatArrayOf(0f, 0.10f, 0.20f, 0.06f, 0.30f)
        val count = when (level) {
          0 -> 3
          1 -> 4
          else -> 5
        }
        val rise = h * 0.55f + 36.dp.toPx() * strength
        for (i in 0 until count) {
          val bp = ((p - delays[i]) / (1f - delays[i])).coerceIn(0f, 1f)
          if (bp <= 0f || bp >= 1f) continue
          val eased = 1f - (1f - bp) * (1f - bp)
          val bx = w * xs[i] + sin(bp * 7.5f + i * 1.7f) * 4.dp.toPx()
          val by = h * 0.62f - eased * rise
          val r = radii[i].dp.toPx() * (0.55f + 0.65f * eased)
          val a = sin(PI.toFloat() * bp)
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.40f * a), Color.Transparent),
                center = Offset(bx, by),
                radius = r * 2.4f,
              ),
            radius = r * 2.4f,
            center = Offset(bx, by),
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.70f * a),
                    accent.copy(alpha = 0.38f * a),
                    theme.accent2.copy(alpha = 0.22f * a),
                  ),
                center = Offset(bx - r * 0.30f, by - r * 0.35f),
                radius = r * 1.5f,
              ),
            radius = r,
            center = Offset(bx, by),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.85f * a),
            radius = r,
            center = Offset(bx, by),
            style = Stroke(width = 1.25.dp.toPx()),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.9f * a),
            radius = r * 0.22f,
            center = Offset(bx - r * 0.32f, by - r * 0.34f),
          )
        }
      }

      // 2 — Glow: a soft radial bloom plus a bright inner light.
      2 -> {
        val bloom = remaining * remaining
        val r = maxOf(w, h) * 0.62f + 34.dp.toPx() * p * strength
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  accent.copy(alpha = 0.50f * bloom),
                  theme.accent2.copy(alpha = 0.24f * bloom),
                  Color.Transparent,
                ),
              center = Offset(cx, cy),
              radius = r,
            ),
          radius = r,
          center = Offset(cx, cy),
        )
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = bloom * 0.42f))
        }
        drawPath(
          path = outline,
          color = Color.White.copy(alpha = remaining * 0.5f),
          style = Stroke(width = 1.6.dp.toPx() * remaining + 0.4f),
        )
      }

      // 3 — Spark: bright rays burst outward around the key.
      3 -> {
        val bloom = remaining * remaining
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = bloom * 0.36f))
        }
        val rays = when (level) {
          0 -> 6
          1 -> 8
          else -> 10
        }
        val innerStart = minDim * 0.34f
        val travel = (minDim * 0.34f + 26.dp.toPx() * strength) * (1f - remaining * remaining)
        for (i in 0 until rays) {
          val angle = (i * (360f / rays) + 18f) * (PI.toFloat() / 180f)
          val dirX = cos(angle)
          val dirY = sin(angle)
          val r0 = innerStart + travel
          val len = (7.dp.toPx() + 12.dp.toPx() * remaining) * strength
          val start = Offset(cx + dirX * r0, cy + dirY * r0)
          val end = Offset(start.x + dirX * len, start.y + dirY * len)
          val color =
            when (i % 3) {
              0 -> accent
              1 -> Color.White
              else -> theme.accent3
            }
          drawLine(
            color = color.copy(alpha = (remaining * 0.92f).coerceIn(0f, 1f)),
            start = start,
            end = end,
            strokeWidth = (2.3f * remaining).coerceAtLeast(0.7f).dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }

      // 5 — Pulse: a heartbeat fill that pops two smooth accent halos.
      5 -> {
        val s = remaining * remaining
        if (!outsideOnly) {
          drawPath(
            path = outline,
            brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.50f * s), theme.accent2.copy(alpha = 0.14f * s)), center = Offset(cx, cy), radius = maxOf(w, h) * 0.62f),
          )
        }
        val grow = 20.dp.toPx() * strength * (1f - (1f - p) * (1f - p))
        translate(-grow, -grow) {
          drawPath(
            path = keyPath(w + grow * 2f, h + grow * 2f, 0f, radiusPx + grow, shape),
            color = accent.copy(alpha = remaining * 0.85f),
            style = Stroke(width = (2.8f * remaining + 0.7f).dp.toPx()),
          )
        }
        val grow2 = grow * 0.45f
        translate(-grow2, -grow2) {
          drawPath(
            path = keyPath(w + grow2 * 2f, h + grow2 * 2f, 0f, radiusPx + grow2, shape),
            color = theme.accent3.copy(alpha = remaining * 0.55f),
            style = Stroke(width = (1.9f * remaining + 0.5f).dp.toPx()),
          )
        }
      }

      // 6 — Stars: twinkling four-point sparkles fly out of the key.
      6 -> {
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = remaining * remaining * 0.28f))
        }
        val count = when (level) {
          0 -> 5
          1 -> 7
          else -> 9
        }
        val eased = 1f - (1f - p) * (1f - p)
        val travel = (minDim * 0.35f + 34.dp.toPx() * strength) * eased
        val tints = listOf(accent, Color.White, theme.accent2, theme.accent3)
        for (i in 0 until count) {
          val angle = i * (2f * PI.toFloat() / count) + 0.42f
          val wobble = sin(p * 6f + i * 1.4f) * 3.dp.toPx()
          val dist = minDim * 0.24f + travel + wobble
          val pos = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist * 0.82f)
          val r = (4.0f + (i % 3) * 1.3f).dp.toPx() * strength * (0.45f + 0.75f * remaining)
          drawFourPointStar(pos, r, tints[i % tints.size].copy(alpha = (remaining * 0.95f).coerceIn(0f, 1f)))
        }
        // One small sparkle that stays near the centre for inside-only mode.
        drawFourPointStar(Offset(cx, cy - 2.dp.toPx()), minDim * 0.20f * remaining, Color.White.copy(alpha = remaining * 0.85f))
      }

      // 7 — Laser: crisp diagonal light beams slash past the key.
      7 -> {
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = remaining * 0.34f))
        }
        val beam = if (theme.isRgb) hsvColor(p * 720f) else accent
        val ext = (10.dp.toPx() + 24.dp.toPx() * p) * strength
        val sw = (2.3f * remaining + 0.7f).dp.toPx()
        drawLine(
          color = beam.copy(alpha = remaining * 0.95f),
          start = Offset(-ext, h + ext * 0.6f),
          end = Offset(w + ext, -ext * 0.6f),
          strokeWidth = sw,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = theme.accent2.copy(alpha = remaining * 0.72f),
          start = Offset(-ext * 0.6f, -ext),
          end = Offset(w + ext * 0.6f, h + ext),
          strokeWidth = (sw * 0.7f).coerceAtLeast(0.6f),
          cap = StrokeCap.Round,
        )
        drawPath(
          path = outline,
          color = beam.copy(alpha = remaining * 0.78f),
          style = Stroke(width = 1.7.dp.toPx() * remaining + 0.4f),
        )
      }

      // 8 — RGB Wave: rainbow sweep + cycling neon rim.
      8 -> {
        val deg = p * 320f
        if (!outsideOnly) {
          drawPath(
            path = outline,
            brush =
              Brush.linearGradient(
                colors = listOf(hsvColor(deg), hsvColor(deg + 90f), hsvColor(deg + 180f), hsvColor(deg + 270f)),
                start = Offset(0f, 0f),
                end = Offset(w, h),
              ),
          )
          drawPath(
            path = outline,
            color = Color.White.copy(alpha = remaining * 0.35f),
          )
        }
        val grow = 18.dp.toPx() * strength * (1f - (1f - p) * (1f - p))
        translate(-grow, -grow) {
          drawPath(
            path = keyPath(w + grow * 2f, h + grow * 2f, 0f, radiusPx + grow, shape),
            brush =
              Brush.linearGradient(
                colors = listOf(hsvColor(deg), hsvColor(deg + 120f), hsvColor(deg + 240f)),
                start = Offset(0f, 0f),
                end = Offset(w + grow * 2f, h + grow * 2f),
              ),
            style = Stroke(width = (2.7f * remaining + 0.8f).dp.toPx()),
            alpha = (remaining * 0.9f).coerceIn(0f, 1f),
          )
        }
        drawPath(
          path = outline,
          brush =
            Brush.linearGradient(
              colors = listOf(hsvColor(deg + 60f), hsvColor(deg + 180f), hsvColor(deg + 300f)),
              start = Offset(0f, 0f),
              end = Offset(w, h),
            ),
          style = Stroke(width = 1.6.dp.toPx()),
          alpha = remaining.coerceIn(0f, 1f),
        )
      }

      // 9 — Comet: a glowing orb with a fading tail orbits the key.
      9 -> {
        val bloom = remaining * remaining
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = bloom * 0.30f))
        }
        val orbit = p * 1.45f * 2f * PI.toFloat() - PI.toFloat() / 2f
        val orbitR = minDim * 0.38f + 15.dp.toPx() * p * strength
        val headX = cx + cos(orbit) * orbitR * 1.12f
        val headY = cy + sin(orbit) * orbitR * 0.86f
        for (tail in 1..5) {
          val a2 = orbit - tail * 0.24f
          val tx = cx + cos(a2) * orbitR * 1.12f
          val ty = cy + sin(a2) * orbitR * 0.86f
          val trailAlpha = (remaining * (0.62f - tail * 0.10f)).coerceIn(0f, 1f)
          drawCircle(
            color = (if (tail % 2 == 0) accent else theme.accent2).copy(alpha = trailAlpha),
            radius = ((3.3f - tail * 0.46f).coerceAtLeast(0.7f)).dp.toPx() * strength,
            center = Offset(tx, ty),
          )
        }
        val glowR = 12.dp.toPx() * strength
        drawCircle(
          brush = Brush.radialGradient(listOf(Color.White.copy(alpha = remaining), accent.copy(alpha = remaining * 0.7f), Color.Transparent), center = Offset(headX, headY), radius = glowR),
          radius = glowR,
          center = Offset(headX, headY),
        )
        drawCircle(color = Color.White.copy(alpha = remaining), radius = 2.6.dp.toPx() * strength, center = Offset(headX, headY))
        drawPath(path = outline, color = accent.copy(alpha = remaining * 0.72f), style = Stroke(width = 1.5.dp.toPx() * remaining + 0.4f))
      }

      // 10 — Glitch: RGB-split outlines and jittering scan bars that settle on release.
      10 -> {
        val split = remaining * 7.dp.toPx()
        if (!outsideOnly) {
          drawPath(path = outline, color = accent.copy(alpha = remaining * 0.20f))
          translate(-split, 0f) {
            drawPath(path = outline, color = Color(0xFFFF2BD6).copy(alpha = remaining * 0.72f), style = Stroke(width = 1.6.dp.toPx()))
          }
          translate(split, 0f) {
            drawPath(path = outline, color = Color(0xFF00E5FF).copy(alpha = remaining * 0.72f), style = Stroke(width = 1.6.dp.toPx()))
          }
        }
        val bars = 4
        val jitter = sin(p * 42f) * 3.dp.toPx()
        val step = (p * 100f).toInt()
        for (i in 0 until bars) {
          val by = ((i + 0.5f) / bars) * h + jitter * (if (i % 2 == 0) 1f else -1f)
          val bw = w * (0.30f + 0.52f * ((((i * 37 + step * 13) % 50) + 50) % 50) / 50f)
          val bx = (w - bw) * ((((i * 53 + step * 7) % 100) + 100) % 100) / 100f
          val barH = 2.6.dp.toPx()
          drawRect(
            color = (if (i % 2 == 0) Color(0xFF00E5FF) else Color(0xFFFF2BD6)).copy(alpha = (remaining * 0.60f * strength).coerceIn(0f, 1f)),
            topLeft = Offset(bx, (by - barH / 2f).coerceIn(0f, (h - barH).coerceAtLeast(0f))),
            size = Size(bw, barH),
          )
        }
      }

      // 11 — Thunder: an electric flash and jagged lightning arcs crackling off the key.
      11 -> {
        val flash = remaining * remaining
        if (!outsideOnly) {
          drawPath(
            path = outline,
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    Color(0xFFE6F6FF).copy(alpha = 0.62f * flash),
                    Color(0xFF7CC8FF).copy(alpha = 0.26f * flash),
                    Color.Transparent,
                  ),
                center = Offset(cx, cy),
                radius = maxOf(w, h) * 0.62f,
              ),
          )
        }
        val glowR = maxOf(w, h) * (0.55f + 0.35f * p)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  Color(0xFF9AD8FF).copy(alpha = 0.42f * remaining * strength),
                  Color(0xFF4AA8FF).copy(alpha = 0.16f * remaining * strength),
                  Color.Transparent,
                ),
              center = Offset(cx, cy),
              radius = glowR,
            ),
          radius = glowR,
          center = Offset(cx, cy),
        )
        val arcs = if (level == 0) 2 else 3
        val reach = minDim * 0.5f + (10.dp.toPx() + 20.dp.toPx() * p) * strength
        val stepIdx = (p * 60f).toInt()
        for (a in 0 until arcs) {
          val angle = (a * (360f / arcs) + 24f + stepIdx * 7f) * (PI.toFloat() / 180f)
          val end = Offset(cx + cos(angle) * reach, cy + sin(angle) * reach)
          val bolt = Path()
          bolt.moveTo(cx, cy)
          val segs = 5
          val nx = -sin(angle)
          val ny = cos(angle)
          for (s in 1..segs) {
            val f = s / segs.toFloat()
            val off = (((a * 17 + s * 31 + stepIdx * 13) % 11) - 5) / 5f * 5.5.dp.toPx() * (1f - f * 0.35f)
            bolt.lineTo(cx + (end.x - cx) * f + nx * off, cy + (end.y - cy) * f + ny * off)
          }
          val alpha = (remaining * strength).coerceIn(0f, 1f)
          drawPath(
            bolt,
            Color(0xFF8FD4FF).copy(alpha = alpha * 0.55f),
            style = Stroke(width = 5.5.dp.toPx() * remaining + 1.2.dp.toPx(), cap = StrokeCap.Round),
          )
          drawPath(
            bolt,
            Color.White.copy(alpha = alpha),
            style = Stroke(width = (1.9f * remaining + 0.6f).dp.toPx(), cap = StrokeCap.Round),
          )
        }
        drawPath(
          outline,
          Color(0xFFDDF3FF).copy(alpha = 0.85f * remaining * strength),
          style = Stroke(width = (2.0f * remaining + 0.5f).dp.toPx()),
        )
        for (i in 0 until 5) {
          val ang = i * 1.256f + p * 2.4f
          val dist = reach * (0.55f + 0.45f * ((i * 37) % 10) / 10f)
          drawCircle(
            Color(0xFFEAF8FF).copy(alpha = (remaining * 0.9f).coerceIn(0f, 1f)),
            radius = 1.6.dp.toPx() * strength,
            center = Offset(cx + cos(ang) * dist, cy + sin(ang) * dist * 0.85f),
          )
        }
      }

      // 12 — Hex: emerald serpent-magic swirl and rising green sparks.
      else -> {
        val emerald = Color(0xFF2ECC8F)
        val bright = Color(0xFFB9FFE2)
        if (!outsideOnly) {
          drawPath(
            path = outline,
            brush =
              Brush.radialGradient(
                colors =
                  listOf(
                    bright.copy(alpha = 0.42f * remaining),
                    emerald.copy(alpha = 0.22f * remaining),
                    Color.Transparent,
                  ),
                center = Offset(cx, cy),
                radius = maxOf(w, h) * 0.65f,
              ),
          )
        }
        val grow = 14.dp.toPx() * strength * (1f - (1f - p) * (1f - p))
        translate(-grow, -grow) {
          drawPath(
            path = keyPath(w + grow * 2f, h + grow * 2f, 0f, radiusPx + grow, shape),
            color = emerald.copy(alpha = (remaining * 0.8f * strength).coerceIn(0f, 1f)),
            style = Stroke(width = (2.4f * remaining + 0.6f).dp.toPx()),
          )
        }
        val swirl = Path()
        val steps = 26
        for (i in 0..steps) {
          val f = i / steps.toFloat()
          val ang = (p * 2f * PI.toFloat() * 0.6f) + f * 1.6f * 2f * PI.toFloat() + 0.6f
          val rad = (minDim * 0.30f + 18.dp.toPx() * p * strength) * (0.55f + 0.45f * f)
          val x = cx + cos(ang) * rad * 1.15f
          val y = cy + sin(ang) * rad * 0.78f
          if (i == 0) swirl.moveTo(x, y) else swirl.lineTo(x, y)
        }
        drawPath(
          swirl,
          emerald.copy(alpha = (remaining * 0.55f * strength).coerceIn(0f, 1f)),
          style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round),
        )
        drawPath(
          swirl,
          bright.copy(alpha = (remaining * 0.9f * strength).coerceIn(0f, 1f)),
          style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        for (i in 0 until 6) {
          val fx = w * (0.14f + i * 0.145f) + sin(p * 7f + i) * 3.dp.toPx()
          val fy = h * (0.78f - p * 0.55f) - (i % 3) * 5.dp.toPx()
          drawCircle(
            bright.copy(alpha = (remaining * 0.9f * strength).coerceIn(0f, 1f)),
            radius = (1.2f + (i % 3) * 0.5f).dp.toPx(),
            center = Offset(fx, fy),
          )
        }
        drawPath(
          outline,
          bright.copy(alpha = (remaining * 0.7f * strength).coerceIn(0f, 1f)),
          style = Stroke(width = 1.6.dp.toPx() * remaining + 0.4f),
        )
      }
    }
  }

  if (insideOnly) {
    clipPath(keyPath(w, h, 0f, radiusPx, shape)) { block() }
  } else {
    block()
  }
}

// ---- Studio previews (reuse the real key renderer) --------------------------------------------

/**
 * A sample key rendered with the exact glass / mechanical keycap renderer the keyboard uses.
 * Studio tiles pass the user's live settings so shape, radius, opacity, box mode and label style
 * preview instantly. With [loopFx] the key loops the current typing effect in the draw phase, so
 * the animation never recomposes anything.
 */
@Composable
internal fun KeyGlassPreview(
  settings: SettingsState,
  label: String = "A",
  modifier: Modifier = Modifier,
  active: Boolean = false,
  enter: Boolean = false,
  function: Boolean = false,
  space: Boolean = false,
  icon: GbIcon = GbIcon.NONE,
  pressed: Boolean = false,
  loopFx: Boolean = false,
  /** Static effect frame (0..1) drawn when [loopFx] is off, so unselected FX tiles still show the effect. */
  previewProgress: Float = 0f,
) {
  val theme = settings.theme
  val style = settings.typingEffect.takeIf { it != TYPING_EFFECT_OFF } ?: themeBuiltInEffect(theme.key)
  var fx by remember { mutableFloatStateOf(1f) }
  LaunchedEffect(loopFx, style, settings.animationLevel) {
    if (!loopFx || style == TYPING_EFFECT_OFF) {
      fx = 1f
      return@LaunchedEffect
    }
    while (isActive) {
      val start = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val f = (now - start) / 560_000_000f
        fx = if (f >= 1f) 1f else f
        if (f >= 1f) break
      }
      delay(420L)
    }
  }
  Box(
    modifier =
      modifier.drawBehind {
        val frac = if (loopFx) fx else previewProgress
        drawKeyGlass(
          theme = theme,
          radiusPx = settings.cornerRadiusDp.dp.toPx(),
          keyShape = settings.keyShape,
          keyBox = settings.keyBox,
          glassAlpha = settings.glassAlpha,
          pressed = pressed || (loopFx && frac < 0.2f),
          active = active,
          enter = enter,
          function = function,
          space = space,
          typingEffect = style,
          effectLevel = settings.animationLevel,
          effectProgress = frac,
          effectArea = settings.effectArea,
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    val enterInk = if (theme.isNothing) Color.White else Color(0xFF06131C)
    val ink = if (theme.isLight) Color(0xFF0B1220) else Color.White
    val labelScale = settings.keyTextPercent / 100f
    val keyFont = keyFontFor(theme, settings.keyFont, label)
    val tint =
      when {
        enter || active -> enterInk
        function -> theme.accent
        else -> ink.copy(alpha = 0.96f)
      }
    Box(
      modifier = Modifier.offset(y = if (theme.isMechanical) (-1.5).dp else 0.dp),
      contentAlignment = Alignment.Center,
    ) {
      when {
        icon != GbIcon.NONE ->
          GbIconView(icon = icon, tint = tint, modifier = Modifier.size(18.dp), strokeScale = 1.05f)
        space -> GlassDropLogo(15.dp, theme)
        else ->
          Text(
            text = label,
            color = tint,
            fontSize = ((if (theme.isMechanical) 18f else 20f) * labelScale).sp,
            fontWeight = if (theme.isMechanical || label.firstOrNull()?.isLetter() != true) FontWeight.SemiBold else FontWeight.Medium,
            fontFamily = keyFont,
            maxLines = 1,
            style =
              TextStyle(
                shadow =
                  when {
                    theme.isMechanical -> Shadow(color = Color.Black.copy(alpha = 0.38f), offset = Offset(0f, 0.9f), blurRadius = 1.8f)
                    !theme.isLight -> Shadow(color = Color.Black.copy(alpha = 0.5f), offset = Offset(0f, 1.2f), blurRadius = 4f)
                    else -> null
                  }
              ),
          )
      }
    }
  }
}

// ---- Emoji panel -------------------------------------------------------------------------------

@Composable
private fun EmojiPanel(model: KeyboardUiModel, actions: KeyboardActions) {
  val theme = model.settings.theme
  val fallback = remember { EMOJI_CATEGORIES.first().emojis.take(24) }
  val categories =
    remember(model.recentEmojis) {
      val recent = (model.recentEmojis + fallback).distinct().take(32)
      listOf(EmojiCategory("Recent", recent)) + EMOJI_CATEGORIES
    }
  var selectedCategory by remember { mutableIntStateOf(0) }
  val category = categories.getOrElse(selectedCategory) { categories.first() }

  Column(Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().height(29.dp).horizontalScroll(rememberScrollState()),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      categories.forEachIndexed { index, cat ->
        val selected = index == selectedCategory
        Box(
          modifier =
            Modifier
              .height(26.dp)
              .glassCard(theme, radiusDp = 13f, glassAlpha = 0.58f, selected = selected, accentEdge = selected)
              .clip(RoundedCornerShape(13.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { selectedCategory = index },
              )
              .padding(horizontal = 11.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = cat.title,
            color = if (selected) theme.accent else theme.ink(0.72f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontFamily = Sans,
            maxLines = 1,
          )
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      val rows = category.emojis.take(32).chunked(8)
      for (rowIndex in 0 until 4) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          val row = rows.getOrNull(rowIndex).orEmpty()
          for (column in 0 until 8) {
            val emoji = row.getOrNull(column)
            if (emoji != null) {
              EmojiKey(emoji, theme, Modifier.weight(1f).fillMaxHeight()) { actions.insertEmoji(emoji) }
            } else {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      GlassKey(KeyboardLayouts.abcKey(1.3f), model, actions, Modifier.weight(1.3f).fillMaxHeight())
      GlassKey(KeyboardLayouts.backspace(1.45f), model, actions, Modifier.weight(1.45f).fillMaxHeight())
      GlassKey(KeyboardLayouts.space(3.7f), model, actions, Modifier.weight(3.7f).fillMaxHeight())
      GlassKey(KeyboardLayouts.enter(1.55f), model, actions, Modifier.weight(1.55f).fillMaxHeight())
    }
  }
}

@Composable
private fun EmojiKey(emoji: String, theme: GbTheme, modifier: Modifier = Modifier, onClick: () -> Unit) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed) 0.88f else 1f, animationSpec = tween(70), label = "emoji_scale")
  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .glassCard(theme, radiusDp = 13f, glassAlpha = 0.58f, selected = pressed, accentEdge = pressed)
        .clip(RoundedCornerShape(13.dp))
        .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = emoji, fontSize = 22.sp, fontFamily = FontFamily.Default, maxLines = 1)
  }
}

// ---- Sticker panel ------------------------------------------------------------------------------

private val QUICK_STICKERS =
  listOf(
    "✨", "⭐", "🔥", "💫", "❤️", "😍", "😂", "🥳",
    "😎", "🤩", "👍", "🙌", "🎉", "🎁", "🧙", "⚡",
    "🦁", "🐍", "🦅", "🦡", "🧹", "🪄", "🏰", "🦉",
    "🌟", "💥", "💯", "👑", "🪐", "🌙", "☄️", "🪶",
  )

private val STICKER_SEARCH_ROWS = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

@Composable
private fun StickerPanel(model: KeyboardUiModel, actions: KeyboardActions) {
  val theme = model.settings.theme
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var kind by rememberSaveable { mutableIntStateOf(GiphyStickers.KIND_STICKERS) }
  var query by rememberSaveable { mutableStateOf("") }
  var searchOpen by rememberSaveable { mutableStateOf(false) }
  var results by remember { mutableStateOf<List<GiphyStickers.Sticker>>(emptyList()) }
  var loading by remember { mutableStateOf(true) }
  var hint by remember { mutableStateOf("Loading trending…") }

  LaunchedEffect(kind, query) {
    loading = true
    hint = if (query.isBlank()) "Loading trending…" else "Searching “${query.trim()}”…"
    if (query.isNotBlank()) delay(350L)
    val list = GiphyStickers.fetch(kind, query)
    results = list
    loading = false
    hint =
      when {
        list.isNotEmpty() && query.isNotBlank() -> "${list.size} results for “${query.trim()}”"
        list.isNotEmpty() -> "Trending · ${list.size} · tap to send"
        query.isNotBlank() -> "No results for “${query.trim()}”"
        else -> "Giphy offline · quick stickers still work"
      }
  }

  Column(Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().height(24.dp).padding(horizontal = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      GbIconView(GbIcon.SPARKLE, theme.accent, Modifier.size(12.dp))
      Text(
        text = "STICKERS & GIFS",
        color = theme.ink(0.85f),
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        fontFamily = Sans,
      )
      Text(
        text = hint,
        color = theme.ink(0.45f),
        fontSize = 9.sp,
        fontFamily = Sans,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(Modifier.height(3.dp))
    Row(
      modifier = Modifier.fillMaxWidth().height(32.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      StickerTab("Stickers", kind == GiphyStickers.KIND_STICKERS, theme) { kind = GiphyStickers.KIND_STICKERS }
      StickerTab("GIFs", kind == GiphyStickers.KIND_GIFS, theme) { kind = GiphyStickers.KIND_GIFS }
      Row(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxHeight()
            .glassCard(theme, radiusDp = 12f, glassAlpha = 0.58f, selected = searchOpen, accentEdge = searchOpen)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { searchOpen = true }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        GbIconView(GbIcon.SEARCH, if (searchOpen) theme.accent else theme.ink(0.6f), Modifier.size(13.dp))
        Text(
          text =
            if (query.isBlank()) "Search ${if (kind == GiphyStickers.KIND_GIFS) "GIFs" else "stickers"}…" else query,
          color = if (query.isBlank()) theme.ink(0.45f) else theme.ink(0.92f),
          fontSize = 10.sp,
          fontFamily = Sans,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (query.isNotBlank() && !searchOpen) {
          StickerPadButton(
            theme = theme,
            modifier = Modifier.size(20.dp),
            onClick = { query = "" },
          ) {
            GbIconView(GbIcon.CLOSE, theme.ink(0.6f), Modifier.size(9.dp))
          }
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    if (searchOpen) {
      StickerSearchPad(
        query = query,
        theme = theme,
        onQuery = { query = it },
        onClose = { searchOpen = false },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    } else {
      if (query.isBlank()) {
        Row(
          modifier = Modifier.fillMaxWidth().height(42.dp).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          QUICK_STICKERS.forEach { sticker ->
            QuickStickerChip(sticker, theme) { actions.insertEmoji(sticker) }
          }
        }
        Spacer(Modifier.height(4.dp))
      }
      LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "sticker_results_header") {
          val label =
            if (query.isBlank()) {
              "GIPHY ${if (kind == GiphyStickers.KIND_GIFS) "GIFS" else "STICKERS"} · TRENDING"
            } else {
              "GIPHY ${if (kind == GiphyStickers.KIND_GIFS) "GIFS" else "STICKERS"} · “${query.trim()}”"
            }
          StickerSectionLabel(if (loading && results.isEmpty()) "$label · loading…" else "$label · ${results.size}", theme)
        }
        if (!loading && results.isEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }, key = "sticker_results_empty") {
            Text(
              text =
                if (query.isBlank()) "Couldn't reach Giphy. Check your connection and tap the Stickers tab again."
                else "No ${if (kind == GiphyStickers.KIND_GIFS) "GIFs" else "stickers"} found for “${query.trim()}”. Try another search.",
              color = theme.ink(0.5f),
              fontSize = 10.sp,
              lineHeight = 14.sp,
              fontFamily = Sans,
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
          }
        }
        gridItems(results, key = { "${kind}_${it.id}" }) { sticker ->
          GiphyStickerTile(sticker, theme) {
            scope.launch {
              hint = "Downloading ${if (kind == GiphyStickers.KIND_GIFS) "GIF" else "sticker"}…"
              val path = GiphyStickers.download(sticker, File(context.cacheDir, "stickers"))
              if (path != null) {
                hint = "Sent · Giphy ${if (query.isBlank()) "trending" else "search"}"
                actions.pasteImage(path)
              } else {
                hint = "Download failed · check connection"
              }
            }
          }
        }
      }
      Spacer(Modifier.height(4.dp))
      Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        GlassKey(KeyboardLayouts.abcKey(1.3f), model, actions, Modifier.weight(1.3f).fillMaxHeight())
        GlassKey(KeyboardLayouts.backspace(1.45f), model, actions, Modifier.weight(1.45f).fillMaxHeight())
        GlassKey(KeyboardLayouts.space(3.7f), model, actions, Modifier.weight(3.7f).fillMaxHeight())
        GlassKey(KeyboardLayouts.enter(1.55f), model, actions, Modifier.weight(1.55f).fillMaxHeight())
      }
    }
  }
}

@Composable
private fun StickerTab(label: String, selected: Boolean, theme: GbTheme, onClick: () -> Unit) {
  Box(
    modifier =
      Modifier
        .fillMaxHeight()
        .glassCard(theme, radiusDp = 12f, glassAlpha = 0.58f, selected = selected, accentEdge = selected)
        .clip(RoundedCornerShape(12.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 11.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) theme.accent else theme.ink(0.75f),
      fontSize = 10.5.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      fontFamily = Sans,
      maxLines = 1,
    )
  }
}

@Composable
private fun StickerSearchPad(
  query: String,
  theme: GbTheme,
  onQuery: (String) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    STICKER_SEARCH_ROWS.forEachIndexed { rowIndex, letters ->
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = if (rowIndex == 2) 12.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        letters.forEach { letter ->
          StickerPadButton(
            theme = theme,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = {
              if (query.length < 40) onQuery(query + letter.lowercase())
            },
          ) {
            Text(
              text = letter.toString(),
              color = theme.ink(0.9f),
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              fontFamily = Sans,
              maxLines = 1,
            )
          }
        }
        if (rowIndex == 2) {
          StickerPadButton(
            theme = theme,
            modifier = Modifier.weight(1.5f).fillMaxHeight(),
            onClick = { onQuery(query.dropLast(1)) },
          ) {
            GbIconView(GbIcon.BACKSPACE, theme.ink(0.86f), Modifier.size(17.dp))
          }
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      StickerPadButton(theme, Modifier.weight(1.3f).fillMaxHeight(), onClick = { onQuery("") }) {
        Text("Clear", color = theme.ink(0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans, maxLines = 1)
      }
      StickerPadButton(
        theme,
        Modifier.weight(2.2f).fillMaxHeight(),
        onClick = { if (query.length < 40) onQuery("$query ") },
      ) {
        Text("Space", color = theme.ink(0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans, maxLines = 1)
      }
      StickerPadButton(theme, Modifier.weight(1.5f).fillMaxHeight(), accent = true, onClick = onClose) {
        Text("Search", color = theme.ink(0.95f), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, maxLines = 1)
      }
    }
  }
}

@Composable
private fun StickerPadButton(
  theme: GbTheme,
  modifier: Modifier = Modifier,
  accent: Boolean = false,
  onClick: () -> Unit,
  content: @Composable BoxScope.() -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  Box(
    modifier =
      modifier
        .glassCard(theme, radiusDp = 10f, glassAlpha = if (accent) 0.82f else 0.55f, selected = accent || pressed, accentEdge = accent || pressed)
        .clip(RoundedCornerShape(10.dp))
        .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

@Composable
private fun StickerSectionLabel(text: String, theme: GbTheme) {
  Text(
    text = text,
    color = theme.ink(0.48f),
    fontSize = 9.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 1.2.sp,
    fontFamily = Sans,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    modifier = Modifier.padding(vertical = 2.dp),
  )
}

@Composable
private fun QuickStickerChip(emoji: String, theme: GbTheme, onClick: () -> Unit) {
  StickerPadButton(
    theme = theme,
    modifier = Modifier.width(42.dp).fillMaxHeight(),
    onClick = onClick,
  ) {
    Text(text = emoji, fontSize = 21.sp, fontFamily = FontFamily.Default, maxLines = 1)
  }
}

@Composable
private fun GiphyStickerTile(sticker: GiphyStickers.Sticker, theme: GbTheme, onClick: () -> Unit) {
  val movie by
    produceState<Movie?>(initialValue = null, sticker.previewUrl) {
      value = GiphyStickers.loadMovie(sticker.previewUrl)
    }
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(62.dp)
        .glassCard(theme, radiusDp = 13f, glassAlpha = 0.58f, selected = pressed, accentEdge = pressed)
        .clip(RoundedCornerShape(13.dp))
        .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    val loaded = movie
    if (loaded != null) {
      AnimatedGif(loaded, Modifier.fillMaxSize().padding(3.dp))
    } else {
      GbIconView(GbIcon.SPARKLE, theme.ink(0.4f), Modifier.size(18.dp))
    }
  }
}

/** Draws an animated GIF decoded with [Movie]; loops at its native frame timing. */
@Composable
private fun AnimatedGif(movie: Movie, modifier: Modifier = Modifier) {
  var frameTime by remember(movie) { mutableIntStateOf(0) }
  LaunchedEffect(movie) {
    val duration = movie.duration().coerceAtLeast(1)
    val start = withFrameNanos { it }
    var last = 0L
    while (isActive) {
      withFrameNanos { now ->
        if (now - last >= 50_000_000L) {
          last = now
          frameTime = (((now - start) / 1_000_000L) % duration).toInt()
        }
      }
    }
  }
  Canvas(modifier) {
    val mw = movie.width().toFloat()
    val mh = movie.height().toFloat()
    if (mw <= 0f || mh <= 0f) return@Canvas
    val s = minOf(size.width / mw, size.height / mh)
    if (s <= 0f) return@Canvas
    translate((size.width - mw * s) / 2f, (size.height - mh * s) / 2f) {
      scale(s, s, pivot = Offset.Zero) {
        movie.setTime(frameTime)
        movie.draw(drawContext.canvas.nativeCanvas, 0f, 0f)
      }
    }
  }
}

// ---- Clipboard panel ---------------------------------------------------------------------------

@Composable
private fun ClipboardPanel(model: KeyboardUiModel, actions: KeyboardActions) {
  val theme = model.settings.theme
  val settings = model.settings
  val clips =
    remember(model.clips) {
      model.clips.sortedWith(compareByDescending<ClipItem> { it.pinned }.thenByDescending { it.createdAt })
    }
  Column(Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 4.dp)) {
    Row(Modifier.fillMaxWidth().height(26.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
      GbIconView(GbIcon.CLIPBOARD, theme.accent, Modifier.size(13.dp))
      Spacer(Modifier.width(6.dp))
      Text(
        text = "Clipboard vault",
        color = theme.ink(0.9f),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
        fontFamily = Sans,
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = "offline · ${clips.size}/24",
        color = theme.ink(0.42f),
        fontSize = 9.5.sp,
        fontFamily = Sans,
      )
      Spacer(Modifier.weight(1f))
      if (clips.any { !it.pinned }) {
        Box(
          modifier =
            Modifier
              .height(23.dp)
              .glassCard(theme, radiusDp = 11f, glassAlpha = 0.5f)
              .clip(RoundedCornerShape(11.dp))
              .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = actions::clearUnpinnedClips)
              .padding(horizontal = 9.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text("Clear unpinned", color = theme.ink(0.68f), fontSize = 9.5.sp, fontWeight = FontWeight.Medium, fontFamily = Sans)
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    if (clips.isEmpty()) {
      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
          GlassDropLogo(38.dp, theme)
          Spacer(Modifier.height(6.dp))
          Text("Your clipboard, in a glass vault", color = theme.ink(0.88f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
          Spacer(Modifier.height(4.dp))
          Text(
            "Copy text or take a screenshot and it appears here. Pinned clips stay on this phone — nothing is uploaded.",
            color = theme.ink(0.52f),
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            fontFamily = Sans,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        items(clips, key = { it.id }) { clip ->
          ClipCard(
            clip = clip,
            theme = theme,
            onPaste = { actions.pasteClip(clip) },
            onPin = { actions.pinClip(clip.id) },
            onDelete = { actions.deleteClip(clip.id) },
          )
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      HintChip(GbIcon.SHIELD, "Tap a clip to paste text or attach a screenshot · stored on-device", theme, Modifier.weight(1f).fillMaxHeight().padding(vertical = 5.dp))
      GlassKey(KeyboardLayouts.abcKey(1f), model, actions, Modifier.width(82.dp).fillMaxHeight())
    }
  }
}

@Composable
private fun ClipCard(
  clip: ClipItem,
  theme: GbTheme,
  onPaste: () -> Unit,
  onPin: () -> Unit,
  onDelete: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .glassCard(theme, radiusDp = 15f, glassAlpha = 0.66f, selected = clip.pinned, accentEdge = clip.pinned)
        .clip(RoundedCornerShape(15.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onPaste)
        .padding(start = 11.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (clip.isImage) {
      val path = clip.imagePath.orEmpty()
      val thumb by
        produceState<ImageBitmap?>(initialValue = null, path) {
          value =
            withContext(Dispatchers.IO) {
              runCatching { BitmapFactory.decodeFile(path) }.getOrNull()?.asImageBitmap()
            }
        }
      Box(
        modifier =
          Modifier
            .size(width = 92.dp, height = 54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.38f)),
        contentAlignment = Alignment.Center,
      ) {
        val image = thumb
        if (image != null) {
          Image(
            bitmap = image,
            contentDescription = "Screenshot clip",
            contentScale = ContentScale.Crop,
            filterQuality = FilterQuality.Medium,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          GbIconView(GbIcon.DROP, theme.accent.copy(alpha = 0.72f), Modifier.size(20.dp))
        }
      }
      Spacer(Modifier.width(9.dp))
      Column(Modifier.weight(1f)) {
        Text(
          text = "Screenshot",
          color = theme.ink(0.92f),
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = Sans,
          maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = if (clip.pinned) "PINNED · tap to attach" else "tap to attach to the editor",
          color = if (clip.pinned) theme.accent else theme.ink(0.48f),
          fontSize = 9.sp,
          fontWeight = if (clip.pinned) FontWeight.Bold else FontWeight.Normal,
          letterSpacing = if (clip.pinned) 1.1.sp else 0.sp,
          fontFamily = Sans,
        )
      }
    } else {
      Column(Modifier.weight(1f)) {
        Text(
          text = clip.text.replace('\n', ' ').replace('\t', ' '),
          color = theme.ink(0.9f),
          fontSize = 13.sp,
          lineHeight = 17.sp,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          fontFamily = Sans,
        )
        if (clip.pinned) {
          Spacer(Modifier.height(2.dp))
          Text("PINNED", color = theme.accent, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, fontFamily = Sans)
        }
      }
    }
    Spacer(Modifier.width(4.dp))
    CircleIconButton(GbIcon.PIN, active = clip.pinned, theme = theme, onClick = onPin)
    Spacer(Modifier.width(3.dp))
    CircleIconButton(GbIcon.TRASH, active = false, theme = theme, onClick = onDelete)
  }
}

@Composable
private fun CircleIconButton(icon: GbIcon, active: Boolean, theme: GbTheme, onClick: () -> Unit) {
  Box(
    modifier =
      Modifier
        .size(30.dp)
        .clip(RoundedCornerShape(50))
        .drawBehind {
          drawCircle(color = if (theme.isLight) Color.White.copy(alpha = 0.45f) else Color(0xFF030811).copy(alpha = 0.45f))
          drawCircle(color = if (active) theme.accent.copy(alpha = 0.26f) else theme.ink(0.06f))
          drawCircle(
            brush =
              Brush.linearGradient(
                listOf(
                  if (active) theme.accent.copy(alpha = 0.9f) else theme.ink(0.34f),
                  theme.accent.copy(alpha = 0.24f),
                )
              ),
            style = Stroke(width = 1.dp.toPx()),
          )
        }
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    GbIconView(icon, if (active) theme.accent else theme.ink(0.68f), Modifier.size(14.dp))
  }
}

// ---- Offline dictionary ------------------------------------------------------------------------

@Composable
private fun DictionaryPanel(model: KeyboardUiModel, actions: KeyboardActions) {
  val theme = model.settings.theme
  val context = LocalContext.current
  val store = remember(context) { DefineStore.get(context) }
  val lookupWord by remember(model) { derivedStateOf { model.state.lookupWord } }
  val query = lookupWord.trim()
  val senses by
    produceState<List<WordSense>?>(initialValue = null, query, store) {
      value = if (query.isEmpty()) emptyList() else withContext(Dispatchers.IO) { store.lookup(query) }
    }
  Column(
    modifier = Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 4.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(Modifier.fillMaxWidth().height(26.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
      GbIconView(GbIcon.BOOK, theme.accent, Modifier.size(13.dp))
      Spacer(Modifier.width(6.dp))
      Text("Dictionary", color = theme.ink(0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp, fontFamily = Sans)
      Spacer(Modifier.width(6.dp))
      Text("offline · WordNet", color = theme.ink(0.42f), fontSize = 9.5.sp, fontFamily = Sans)
      Spacer(Modifier.weight(1f))
      Text(
        text = if (query.isEmpty()) "Type a word first" else "“$query”",
        color = theme.accent.copy(alpha = 0.9f),
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = Sans,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = 190.dp),
      )
    }
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .glassCard(theme, radiusDp = 16f, glassAlpha = 0.55f)
          .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
      val list = senses
      when {
        query.isEmpty() ->
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              "Type a word (for example “glass”), then open Dictionary from Tools to read its meaning — no internet needed.",
              color = theme.ink(0.55f),
              fontSize = 12.sp,
              lineHeight = 17.sp,
              textAlign = TextAlign.Center,
              fontFamily = Sans,
            )
          }
        list == null ->
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Looking up “$query”…", color = theme.ink(0.55f), fontSize = 12.sp, fontFamily = Sans)
          }
        list.isEmpty() ->
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              "No definition for “$query” in the offline dictionary. Try the base form of the word.",
              color = theme.ink(0.6f),
              fontSize = 12.sp,
              lineHeight = 17.sp,
              textAlign = TextAlign.Center,
              fontFamily = Sans,
            )
          }
        else ->
          LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(list, key = { "${it.partOfSpeech}_${it.definition.take(24)}_${it.definition.length}" }) { sense ->
              Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Box(
                  modifier =
                    Modifier
                      .height(20.dp)
                      .glassCard(theme, radiusDp = 8f, glassAlpha = 0.7f, selected = true, accentEdge = true)
                      .padding(horizontal = 7.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(sense.partOfSpeech, color = theme.accent, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, maxLines = 1)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                  text = sense.definition.replaceFirstChar { it.uppercase() },
                  color = theme.ink(0.9f),
                  fontSize = 12.5.sp,
                  lineHeight = 17.sp,
                  fontFamily = Sans,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
      }
    }
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      HintChip(
        icon = GbIcon.SHIELD,
        text = if (senses.isNullOrEmpty()) "Definitions stay on this phone" else "${senses!!.size} sense${if (senses!!.size == 1) "" else "s"} found · on-device",
        theme = theme,
        modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 5.dp),
      )
      GlassKey(KeyboardLayouts.abcKey(1f), model, actions, Modifier.width(82.dp).fillMaxHeight())
    }
  }
}

// ---- Offline translator ------------------------------------------------------------------------

@Composable
private fun TranslatorPanel(model: KeyboardUiModel, actions: KeyboardActions) {
  val settings = model.settings
  val theme = settings.theme
  val lookupWord by remember(model) { derivedStateOf { model.state.lookupWord } }
  val target by remember(model) { derivedStateOf { model.state.translateTarget } }
  // English keyboard: English -> chosen target. Other keyboard languages: that language -> English.
  val keyboardLang = settings.language
  val source = if (keyboardLang == 0) 0 else keyboardLang
  val dest = if (keyboardLang == 0) target.coerceIn(1, Languages.ALL.lastIndex) else 0
  val input = lookupWord.trim()
  val translated = remember(input, source, dest) { TranslatorData.translate(input, source, dest) }
  val fromName = Languages.get(source).nativeName
  val toName = Languages.get(dest).nativeName

  Column(
    modifier = Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 4.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(Modifier.fillMaxWidth().height(26.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
      GbIconView(GbIcon.TRANSLATE, theme.accent, Modifier.size(13.dp))
      Spacer(Modifier.width(6.dp))
      Text("Translator", color = theme.ink(0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp, fontFamily = Sans)
      Spacer(Modifier.width(6.dp))
      Text("offline phrasebook", color = theme.ink(0.42f), fontSize = 9.5.sp, fontFamily = Sans)
      Spacer(Modifier.weight(1f))
      Text("$fromName → $toName", color = theme.accent.copy(alpha = 0.9f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans, maxLines = 1)
    }
    // Target language chooser (English keyboard) — a horizontally scrolling row of glass chips.
    Row(
      modifier = Modifier.fillMaxWidth().height(27.dp).horizontalScroll(rememberScrollState()),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (keyboardLang == 0) {
        for (lang in 1 until Languages.ALL.size) {
          val selected = dest == lang
          val spec = Languages.get(lang)
          Box(
            modifier =
              Modifier
                .height(24.dp)
                .glassCard(theme, radiusDp = 12f, glassAlpha = 0.6f, selected = selected, accentEdge = selected)
                .clip(RoundedCornerShape(12.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { actions.setTranslateTarget(lang) }
                .padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(spec.nativeName, color = if (selected) theme.accent else theme.ink(0.78f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans, maxLines = 1)
          }
        }
      } else {
        HintChip(
          icon = GbIcon.GLOBE,
          text = "Typing in ${Languages.get(keyboardLang).nativeName} · translating to English",
          theme = theme,
          modifier = Modifier.fillMaxHeight().padding(vertical = 1.dp),
        )
      }
    }
    Column(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .glassCard(theme, radiusDp = 16f, glassAlpha = 0.55f)
          .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.Center,
    ) {
      if (input.isEmpty()) {
        Text(
          "Type a word or phrase (for example “thank you” or “good morning”), then open Translate from Tools to see it in $toName.",
          color = theme.ink(0.55f),
          fontSize = 12.sp,
          lineHeight = 17.sp,
          textAlign = TextAlign.Center,
          fontFamily = Sans,
          modifier = Modifier.fillMaxWidth(),
        )
      } else {
        Text("INPUT · $fromName", color = theme.ink(0.42f), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, fontFamily = Sans)
        Spacer(Modifier.height(2.dp))
        Text(input, color = theme.ink(0.9f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Text("TRANSLATION · $toName", color = theme.ink(0.42f), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, fontFamily = Sans)
        Spacer(Modifier.height(2.dp))
        Text(translated.ifEmpty { input }, color = theme.accent, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, maxLines = 2, overflow = TextOverflow.Ellipsis)
      }
    }
    Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      val canInsert = input.isNotEmpty() && translated.isNotEmpty()
      Row(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(vertical = 3.dp)
            .glassCard(theme, radiusDp = 14f, glassAlpha = 0.66f, selected = canInsert, accentEdge = canInsert)
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
              if (canInsert) actions.commitTranslation(translated)
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        GbIconView(GbIcon.CHECK, if (canInsert) theme.accent else theme.ink(0.4f), Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        Text(
          text = if (canInsert) "Insert translation" else "Type a word first",
          color = if (canInsert) theme.ink(0.92f) else theme.ink(0.45f),
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = Sans,
          maxLines = 1,
        )
      }
      GlassKey(KeyboardLayouts.abcKey(1f), model, actions, Modifier.width(74.dp).fillMaxHeight())
    }
  }
}

// ---- Tools panel -------------------------------------------------------------------------------

@Composable
private fun ToolsPanel(model: KeyboardUiModel, actions: KeyboardActions) {
  val settings = model.settings
  val theme = settings.theme
  var gridView by rememberSaveable { mutableStateOf(true) }
  Column(
    modifier = Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 2.dp, bottom = 4.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    // Header: grid / list switch on the left, "More" opens the full Glassboard Studio on the right.
    Row(Modifier.fillMaxWidth().height(26.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      GbIconView(GbIcon.SPARKLE, theme.accent, Modifier.size(12.dp))
      Text(
        text = "TOOLS",
        color = theme.ink(0.5f),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        fontFamily = Sans,
      )
      Spacer(Modifier.weight(1f))
      Row(
        modifier =
          Modifier
            .height(22.dp)
            .glassCard(theme, radiusDp = 11f, glassAlpha = 0.6f, selected = gridView, accentEdge = gridView)
            .clip(RoundedCornerShape(11.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { gridView = !gridView }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        GbIconView(if (gridView) GbIcon.GRID else GbIcon.CHECK, if (gridView) theme.accent else theme.ink(0.7f), Modifier.size(11.dp))
        Text(if (gridView) "Grid view" else "List view", color = theme.ink(0.8f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
      }
      Row(
        modifier =
          Modifier
            .height(22.dp)
            .glassCard(theme, radiusDp = 11f, glassAlpha = 0.6f)
            .clip(RoundedCornerShape(11.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = actions::openSettings)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        GbIconView(GbIcon.MORE, theme.ink(0.78f), Modifier.size(12.dp))
        Text("More options", color = theme.ink(0.8f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
      }
    }

    if (gridView) {
      val nextTheme = GbTheme.ALL.let { all ->
        val index = all.indexOfFirst { it.key == theme.key }
        all[(index + 1).mod(all.size)]
      }
      LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        item(key = "tool_sticker") {
          ToolGridTile("Stickers", GbIcon.SPARKLE, settings.sticker, theme) { actions.openPanel(Panel.STICKERS) }
        }
        gridItems(QuickOption.entries.filter { it != QuickOption.STICKER }, key = { it.name }) { option ->
          ToolGridTile(
            label = quickOptionLabel(option),
            icon = quickOptionIcon(option),
            active = quickOptionActive(settings, option),
            theme = theme,
          ) { actions.toggleOption(option) }
        }
        item(key = "tool_dict") {
          ToolGridTile("Dictionary", GbIcon.BOOK, false, theme) { actions.openPanel(Panel.DICTIONARY) }
        }
        item(key = "tool_translate") {
          ToolGridTile("Translate", GbIcon.TRANSLATE, false, theme) { actions.openPanel(Panel.TRANSLATE) }
        }
        item(key = "tool_language") {
          ToolGridTile(Languages.get(settings.language).nativeName, GbIcon.GLOBE, true, theme) { actions.cycleLanguage(1) }
        }
        item(key = "tool_theme") {
          ToolGridTile("Theme", GbIcon.PALETTE, false, theme) { actions.setTheme(nextTheme) }
        }
        item(key = "shortcuts_header", span = { GridItemSpan(maxLineSpan) }) {
          Row(Modifier.fillMaxWidth().height(18.dp).padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "SHORTCUTS",
              color = theme.ink(0.46f),
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.5.sp,
              fontFamily = Sans,
            )
            Spacer(Modifier.weight(1f))
            Text(
              text = "Tap to insert · trigger + space",
              color = theme.ink(0.4f),
              fontSize = 9.sp,
              fontFamily = Sans,
              maxLines = 1,
            )
          }
        }
        if (model.snippets.isEmpty()) {
          item(key = "shortcuts_empty", span = { GridItemSpan(maxLineSpan) }) {
            Text(
              "No shortcuts yet.\nAdd your own in Glassboard settings.",
              color = theme.ink(0.55f),
              fontSize = 12.sp,
              lineHeight = 17.sp,
              textAlign = TextAlign.Center,
              fontFamily = Sans,
              modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            )
          }
        } else {
          gridItems(model.snippets, key = { "s_${it.trigger}" }, span = { GridItemSpan(maxLineSpan) }) { snippet ->
            SnippetRow(snippet, theme) { actions.insertSnippet(snippet) }
          }
        }
      }
    } else {
      Row(Modifier.fillMaxWidth().height(34.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        QuickToggleChip("Incognito", GbIcon.SHIELD, settings.incognito, theme, Modifier.weight(1f)) { actions.toggleIncognito() }
        QuickToggleChip("One-hand", GbIcon.ONE_HAND, settings.oneHand != 0, theme, Modifier.weight(1f)) { actions.cycleOneHand() }
        QuickToggleChip("Square keys", GbIcon.KEYCAP, settings.keyShape == 1, theme, Modifier.weight(1f)) { actions.toggleSquareKeys() }
      }
      Row(
        modifier = Modifier.fillMaxWidth().height(46.dp).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        GbTheme.ALL.forEach { candidate ->
          ThemeSwatch(candidate, candidate.key == theme.key, Modifier.width(92.dp).fillMaxHeight()) { actions.setTheme(candidate) }
        }
      }
      Row(Modifier.fillMaxWidth().height(18.dp).padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "SHORTCUTS",
          color = theme.ink(0.46f),
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.5.sp,
          fontFamily = Sans,
        )
        Spacer(Modifier.weight(1f))
        Text(
          text = "Tap to insert · trigger + space",
          color = theme.ink(0.4f),
          fontSize = 9.sp,
          fontFamily = Sans,
          maxLines = 1,
        )
      }
      if (model.snippets.isEmpty()) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text(
            "No shortcuts yet.\nAdd your own in Glassboard settings.",
            color = theme.ink(0.55f),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            textAlign = TextAlign.Center,
            fontFamily = Sans,
          )
        }
      } else {
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
          items(model.snippets, key = { it.trigger }) { snippet ->
            SnippetRow(snippet, theme) { actions.insertSnippet(snippet) }
          }
        }
      }
    }
    Row(Modifier.fillMaxWidth().height(38.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
      Text(
        text = "Long-press letters for accents\nHold space, then drag to move the cursor",
        color = theme.ink(0.48f),
        fontSize = 9.5.sp,
        lineHeight = 12.5.sp,
        fontFamily = Sans,
        modifier = Modifier.weight(1f),
      )
      GlassKey(KeyboardLayouts.abcKey(1f), model, actions, Modifier.width(82.dp).fillMaxHeight())
    }
  }
}

@Composable
private fun ToolGridTile(
  label: String,
  icon: GbIcon,
  active: Boolean,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .height(50.dp)
        .glassCard(theme, radiusDp = 12f, glassAlpha = 0.62f, selected = active, accentEdge = active)
        .clip(RoundedCornerShape(12.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 3.dp, vertical = 5.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    GbIconView(icon, if (active) theme.accent else theme.ink(0.72f), Modifier.size(15.dp))
    Spacer(Modifier.height(3.dp))
    Text(
      text = label,
      color = if (active) theme.accent else theme.ink(0.8f),
      fontSize = 8.5.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun quickOptionLabel(option: QuickOption): String =
  when (option) {
    QuickOption.INCOGNITO -> "Incognito"
    QuickOption.ONE_HAND -> "1-hand"
    QuickOption.SQUARE_KEYS -> "Square"
    QuickOption.EMOJI_KEY -> "Emoji key"
    QuickOption.KEY_BOX -> "Key box"
    QuickOption.HAPTICS -> "Haptics"
    QuickOption.SOUND -> "Sound"
    QuickOption.KEY_POPUPS -> "Pop-ups"
    QuickOption.SUGGESTIONS -> "Suggest"
    QuickOption.AUTO_CORRECT -> "Auto-fix"
    QuickOption.AUTO_CAPS -> "Auto caps"
    QuickOption.RESIZE_HANDLES -> "Resize"
    QuickOption.SUGGESTION_STRIP -> "Strip"
    QuickOption.FLOATING -> "Float"
    QuickOption.STICKER -> "Sticker"
  }

private fun quickOptionIcon(option: QuickOption): GbIcon =
  when (option) {
    QuickOption.INCOGNITO -> GbIcon.SHIELD
    QuickOption.ONE_HAND -> GbIcon.ONE_HAND
    QuickOption.SQUARE_KEYS -> GbIcon.KEYCAP
    QuickOption.EMOJI_KEY -> GbIcon.EMOJI
    QuickOption.KEY_BOX -> GbIcon.GRID
    QuickOption.HAPTICS -> GbIcon.SPARKLE
    QuickOption.SOUND -> GbIcon.SOUND
    QuickOption.KEY_POPUPS -> GbIcon.EYE
    QuickOption.SUGGESTIONS -> GbIcon.DROP
    QuickOption.AUTO_CORRECT -> GbIcon.CHECK
    QuickOption.AUTO_CAPS -> GbIcon.SHIFT
    QuickOption.RESIZE_HANDLES -> GbIcon.RESIZE
    QuickOption.SUGGESTION_STRIP -> GbIcon.EXPAND
    QuickOption.FLOATING -> GbIcon.FLOAT
    QuickOption.STICKER -> GbIcon.SPARKLE
  }

private fun quickOptionActive(settings: SettingsState, option: QuickOption): Boolean =
  when (option) {
    QuickOption.INCOGNITO -> settings.incognito
    QuickOption.ONE_HAND -> settings.oneHand != 0
    QuickOption.SQUARE_KEYS -> settings.keyShape == 1
    QuickOption.EMOJI_KEY -> settings.emojiKey
    QuickOption.KEY_BOX -> settings.keyBox
    QuickOption.HAPTICS -> settings.haptics
    QuickOption.SOUND -> settings.sound
    QuickOption.KEY_POPUPS -> settings.keyPopups
    QuickOption.SUGGESTIONS -> settings.suggestions
    QuickOption.AUTO_CORRECT -> settings.autoCorrect
    QuickOption.AUTO_CAPS -> settings.autoCapitalize
    QuickOption.RESIZE_HANDLES -> settings.resizeHandles
    QuickOption.SUGGESTION_STRIP -> settings.showSuggestionStrip
    QuickOption.FLOATING -> settings.floating
    QuickOption.STICKER -> settings.sticker
  }

@Composable
private fun QuickToggleChip(
  label: String,
  icon: GbIcon,
  active: Boolean,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      modifier
        .fillMaxHeight()
        .glassCard(theme, radiusDp = 13f, glassAlpha = 0.62f, selected = active, accentEdge = active)
        .clip(RoundedCornerShape(13.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    GbIconView(icon, if (active) theme.accent else theme.ink(0.7f), Modifier.size(14.dp))
    Spacer(Modifier.width(4.dp))
    Text(
      text = label,
      color = if (active) theme.ink(0.95f) else theme.ink(0.76f),
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = Sans,
      maxLines = 1,
    )
  }
}

@Composable
private fun ThemeSwatch(theme: GbTheme, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
  Row(
    modifier =
      modifier
        .fillMaxHeight()
        .glassCard(theme, radiusDp = 14f, glassAlpha = 0.65f, selected = selected, accentEdge = selected)
        .clip(RoundedCornerShape(14.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(18.dp)
          .drawBehind {
            if (theme.isMechanical) {
              // Miniature sculpted keycap: dark housing walls with an amber top face and front bevel.
              val c = size.width
              val r = CornerRadius(c * 0.26f, c * 0.26f)
              drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFD08A), theme.accent, Color(0xFF7E2C10))),
                cornerRadius = r,
              )
              val ix = c * 0.22f
              val top = c * 0.16f
              val bottom = c * 0.34f
              drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE0AE), theme.accent, theme.accent3)),
                topLeft = Offset(ix, top),
                size = Size(c - ix * 2f, c - top - bottom),
                cornerRadius = CornerRadius(c * 0.16f, c * 0.16f),
              )
              drawRoundRect(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(ix + 0.8f, top + 0.8f),
                size = Size(c - ix * 2f - 1.6f, c * 0.16f),
                cornerRadius = CornerRadius(c * 0.12f, c * 0.12f),
              )
              drawLine(
                color = Color.White.copy(alpha = 0.5f),
                start = Offset(c * 0.3f, c * 0.95f),
                end = Offset(c * 0.7f, c * 0.95f),
                strokeWidth = 1.1.dp.toPx(),
                cap = StrokeCap.Round,
              )
            } else {
              drawCircle(
                brush =
                  Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.9f), theme.accent, theme.accent2, theme.accent3),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height),
                  ),
              )
              drawCircle(
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.9f), theme.accent.copy(alpha = 0.2f))),
                style = Stroke(width = 1.dp.toPx()),
              )
              drawCircle(Color.White.copy(alpha = 0.85f), radius = size.minDimension * 0.10f, center = Offset(size.width * 0.33f, size.height * 0.30f))
            }
          }
    )
    Spacer(Modifier.width(5.dp))
    Text(
      text = theme.title,
      color = if (selected) theme.ink() else theme.ink(0.76f),
      fontSize = 10.5.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
      fontFamily = Sans,
      maxLines = 1,
    )
  }
}

@Composable
private fun SnippetRow(snippet: Snippet, theme: GbTheme, onClick: () -> Unit) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(36.dp)
        .glassCard(theme, radiusDp = 14f, glassAlpha = 0.62f)
        .clip(RoundedCornerShape(14.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(start = 7.dp, end = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .height(24.dp)
          .glassCard(theme, radiusDp = 10f, glassAlpha = 0.7f, selected = true, accentEdge = true)
          .padding(horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(snippet.trigger, color = theme.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, maxLines = 1)
    }
    Spacer(Modifier.width(8.dp))
    Text(
      text = snippet.expansion.replace('\n', ' '),
      color = theme.ink(0.88f),
      fontSize = 12.sp,
      fontFamily = Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    GbIconView(GbIcon.ENTER, theme.accent.copy(alpha = 0.8f), Modifier.size(14.dp))
  }
}

// ---- Overlays ----------------------------------------------------------------------------------

@Composable
private fun KeyPopupOverlay(popup: KeyPopup, rootWidthPx: Int, theme: GbTheme) {
  val density = LocalDensity.current
  val widthPx = with(density) { KeyboardGeometry.POPUP_WIDTH_DP.dp.roundToPx() }
  val heightPx = with(density) { KeyboardGeometry.POPUP_HEIGHT_DP.dp.roundToPx() }
  val margin = with(density) { 4.dp.roundToPx() }
  val x = (popup.x - widthPx / 2f).roundToInt().coerceIn(margin, (rootWidthPx - widthPx - margin).coerceAtLeast(margin))
  val y = (popup.y - heightPx - with(density) { 5.dp.roundToPx() }).roundToInt().coerceAtLeast(margin)
  Box(
    modifier =
      Modifier
        .offset { IntOffset(x, y) }
        .size(KeyboardGeometry.POPUP_WIDTH_DP.dp, KeyboardGeometry.POPUP_HEIGHT_DP.dp)
        .glassCard(theme, radiusDp = 18f, glassAlpha = 0.85f, selected = true, accentEdge = true),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = popup.label,
      color = theme.ink(),
      fontSize = 26.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = Sans,
      style = TextStyle(shadow = Shadow(color = theme.accent.copy(alpha = 0.65f), offset = Offset.Zero, blurRadius = 12f)),
    )
  }
}

@Composable
private fun AccentPopupOverlay(accent: AccentPopup, rootWidthPx: Int, theme: GbTheme) {
  val density = LocalDensity.current
  val count = accent.alternatives.size
  if (count == 0) return
  val itemWidthDp = KeyboardGeometry.ACCENT_ITEM_DP.dp
  val totalWidthDp = itemWidthDp * count
  val heightPx = with(density) { KeyboardGeometry.ACCENT_HEIGHT_DP.dp.roundToPx() }
  val leftPx = KeyboardGeometry.accentLeftPx(accent.anchorX, count, rootWidthPx, density.density).roundToInt()
  val margin = with(density) { 4.dp.roundToPx() }
  val topPx = (accent.anchorY - heightPx - with(density) { 8.dp.roundToPx() }).roundToInt().coerceAtLeast(margin)
  Row(
    modifier =
      Modifier
        .offset { IntOffset(leftPx, topPx) }
        .height(KeyboardGeometry.ACCENT_HEIGHT_DP.dp)
        .width(totalWidthDp)
        .glassCard(theme, radiusDp = 19f, glassAlpha = 0.9f, selected = true, accentEdge = true)
        .padding(3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    accent.alternatives.forEachIndexed { index, alt ->
      val selected = index == accent.selectedIndex
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(
              if (selected) {
                Modifier.drawBehind {
                  drawRoundRect(
                    brush = Brush.verticalGradient(listOf(theme.accent, theme.accent2)),
                    cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx()),
                  )
                  drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f),
                    cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx()),
                  )
                }
              } else {
                Modifier
              }
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = alt,
          color = if (selected) Color(0xFF021018) else theme.ink(0.9f),
          fontSize = 21.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = Sans,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun CursorModeHint(theme: GbTheme, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.height(32.dp).glassCard(theme, radiusDp = 16f, glassAlpha = 0.86f, selected = true, accentEdge = true).padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    GbIconView(GbIcon.ARROW_LEFT, theme.accent, Modifier.size(14.dp))
    Spacer(Modifier.width(5.dp))
    Text("Drag to move cursor", color = theme.ink(0.92f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans, maxLines = 1)
    Spacer(Modifier.width(5.dp))
    GbIconView(GbIcon.ARROW_LEFT, theme.accent, Modifier.size(14.dp).rotate(180f))
  }
}

// ---- Shared glass drawing ----------------------------------------------------------------------

/**
 * Translucent dark glass card: dark tinted fill, top sheen and an iridescent hairline border.
 * Used for chips, cards, toolbar pills and overlays throughout the keyboard.
 */
internal fun Modifier.glassCard(
  theme: GbTheme,
  radiusDp: Float = 16f,
  glassAlpha: Float = 0.62f,
  selected: Boolean = false,
  accentEdge: Boolean = false,
): Modifier =
  drawBehind {
    val r = CornerRadius(radiusDp.dp.toPx(), radiusDp.dp.toPx())
    if (theme.isNothing) {
      // Nothing surfaces are flat: near-black fill with a hairline edge, no glass or gradients.
      drawRoundRect(
        color = if (selected) Color(0xFF181818) else Color(0xFF0A0A0A),
        cornerRadius = r,
      )
      drawRoundRect(
        color = if (selected || accentEdge) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f),
        cornerRadius = r,
        style = Stroke(width = 1.dp.toPx()),
      )
      return@drawBehind
    }
    val w = size.width
    val h = size.height
    val light = theme.isLight
    if (selected || accentEdge) {
      drawRoundRect(
        color = theme.accent.copy(alpha = if (selected) 0.17f else 0.10f),
        topLeft = Offset(-0.5.dp.toPx(), -0.5.dp.toPx()),
        size = Size(w + 1.dp.toPx(), h + 1.dp.toPx()),
        cornerRadius = CornerRadius(r.x + 1.dp.toPx(), r.y + 1.dp.toPx()),
      )
    }
    drawRoundRect(
      color = (if (light) Color.White else Color(0xFF040912)).copy(alpha = if (light) 0.48f + 0.32f * glassAlpha else 0.36f + 0.26f * glassAlpha),
      cornerRadius = r,
    )
    if (selected) {
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(theme.accent.copy(alpha = 0.20f), theme.accent2.copy(alpha = 0.08f))),
        cornerRadius = r,
      )
    }
    drawRoundRect(
      brush =
        Brush.verticalGradient(
          colorStops =
            if (light) {
              arrayOf(
                0.0f to Color.White.copy(alpha = 0.58f),
                0.42f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = 0.04f),
              )
            } else {
              arrayOf(
                0.0f to Color.White.copy(alpha = 0.15f + 0.10f * glassAlpha),
                0.38f to theme.keyTint.copy(alpha = 0.05f),
                1.0f to Color.Black.copy(alpha = 0.10f),
              )
            },
        ),
      cornerRadius = r,
    )
    drawRoundRect(
      brush =
        Brush.linearGradient(
          colors =
            listOf(
              if (selected || accentEdge) theme.accent.copy(alpha = 0.88f) else if (light) theme.accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.38f),
              theme.keyTint.copy(alpha = if (light) 0.20f else 0.10f),
              if (selected || accentEdge) theme.accent2.copy(alpha = 0.72f) else theme.accent.copy(alpha = if (light) 0.30f else 0.26f),
            ),
          start = Offset(0f, 0f),
          end = Offset(w, h),
        ),
      cornerRadius = r,
      style = Stroke(width = 1.dp.toPx()),
    )
  }
