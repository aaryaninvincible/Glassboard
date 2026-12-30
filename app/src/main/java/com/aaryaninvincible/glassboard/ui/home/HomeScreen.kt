package com.aaryaninvincible.glassboard.ui.home

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aaryaninvincible.glassboard.data.SettingsState
import com.aaryaninvincible.glassboard.data.SettingsStore
import com.aaryaninvincible.glassboard.data.Snippet
import com.aaryaninvincible.glassboard.ui.keyboard.AnimatedBackdropPreview
import com.aaryaninvincible.glassboard.ui.keyboard.GbIcon
import com.aaryaninvincible.glassboard.ui.keyboard.GbIconView
import com.aaryaninvincible.glassboard.ui.keyboard.GlassDropLogo
import com.aaryaninvincible.glassboard.ui.keyboard.KeyGlassPreview
import com.aaryaninvincible.glassboard.ui.keyboard.Languages
import com.aaryaninvincible.glassboard.ui.keyboard.KeySoundPlayer
import com.aaryaninvincible.glassboard.ui.keyboard.glassCard
import com.aaryaninvincible.glassboard.ui.theme.GbFonts
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import com.aaryaninvincible.glassboard.ui.theme.GlassboardTheme
import com.aaryaninvincible.glassboard.ui.theme.resolvedBaseTheme
import com.aaryaninvincible.glassboard.update.UpdateManager
import com.aaryaninvincible.glassboard.update.UpdatePhase
import com.aaryaninvincible.glassboard.update.UpdateState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

data class ImeStatus(val enabled: Boolean, val selected: Boolean)

private val Sans = FontFamily.SansSerif
private const val APP_VERSION = "1.4.1"
private const val PORTFOLIO_URL = "https://aaryaninvincible-portfolio.vercel.app"
private const val PORTFOLIO_LABEL = "aaryaninvincible-portfolio.vercel.app"

private val SHAPE_NAMES = listOf("Rounded", "Square", "Pill", "Bevel", "Arch", "Leaf")
private val FONT_NAMES = listOf("Sans", "Serif", "Mono", "Cursive", "Classic", "Dot matrix")
private val FX_NAMES =
  listOf("Ripple", "Bubbles", "Glow", "Spark", "Off", "Pulse", "Stars", "Laser", "RGB Wave", "Comet", "Glitch", "Thunder", "Hex")
private val AREA_NAMES = listOf("Both sides", "Inside key", "Outside key")
private val BG_ANIM_NAMES =
  listOf(
    "Off", "RGB flow", "Stars", "Neon grid", "Waves", "Aurora", "Embers", "Ripples", "Matrix rain", "Bokeh drift",
    "Floating candles", "Serpents", "Thunderstorm", "Haunted",
  )

private val TAB_THEME = 0
private val TAB_KEYS = 1
private val TAB_LAYOUT = 2
private val TAB_FX = 3
private val TAB_BACKDROP = 4
private val TAB_SOUND = 5
private val TAB_TYPING = 6
private val TAB_SHORTCUTS = 7
private val TAB_PRIVACY = 8
private val TAB_ABOUT = 9

private val STUDIO_TABS =
  listOf(
    "Theme" to GbIcon.PALETTE,
    "Keys" to GbIcon.KEYCAP,
    "Layout" to GbIcon.RESIZE,
    "FX" to GbIcon.SPARKLE,
    "Backdrop" to GbIcon.EXPAND,
    "Sound" to GbIcon.SOUND,
    "Typing" to GbIcon.ONE_HAND,
    "Shortcuts" to GbIcon.CLIPBOARD,
    "Privacy" to GbIcon.SHIELD,
    "About" to GbIcon.DROP,
  )

/**
 * Glassboard's control room. The overview is a grid of setting cards, each with a live preview,
 * and Studio opens any card for full control. A sticky live keyboard dock is pinned to the bottom
 * at all times, so every tweak is visible immediately without scrolling.
 */
@Composable
fun HomeScreen(
  imeStatus: ImeStatus,
  onEnableKeyboard: () -> Unit,
  onChooseKeyboard: () -> Unit,
  onRefreshStatus: () -> Unit,
) {
  val context = LocalContext.current
  val store = remember { SettingsStore.get(context) }
  val settings by store.settings.collectAsState()
  val snippets by store.snippets.collectAsState()
  val clips by store.clips.collectAsState()
  val userWords by store.userWords.collectAsState()
  // App chrome is always the same pure-black AMOLED design with fixed cyan accents — picking a
  // keyboard theme only restyles the keyboard itself, never the app around it.
  val theme = remember { GbTheme.ABYSS.chrome() }
  var page by rememberSaveable { mutableIntStateOf(0) }
  var tab by rememberSaveable { mutableIntStateOf(0) }
  val soundPreview = remember(context) { KeySoundPlayer(context) }
  DisposableEffect(soundPreview) { onDispose { soundPreview.release() } }
  val playPack: (Int) -> Unit = { pack ->
    soundPreview.play(pack, settings.theme.isMechanical, wizardTheme = settings.theme.isWizard)
  }

  // Derived so IME inset animation frames don't recompose all of Home — only the boolean flip does.
  val imeInsetDensity = LocalDensity.current
  val imeInsets = WindowInsets.ime
  val imeVisible by remember(imeInsets) { derivedStateOf { imeInsets.getBottom(imeInsetDensity) > 0 } }
  val update: ((SettingsState) -> SettingsState) -> Unit = { transform -> store.update(transform) }
  val openStudio: (Int) -> Unit = { target ->
    tab = target
    page = 1
  }
  val updateState by UpdateManager.state.collectAsState()
  var showUpdate by rememberSaveable { mutableStateOf(false) }

  BackHandler(enabled = page == 1 && !showUpdate) { page = 0 }
  val overviewState = rememberLazyListState()
  GlassboardTheme(theme = theme) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().background(Color.Black)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
      contentAlignment = Alignment.TopCenter,
    ) {
      val wide = maxWidth >= 640.dp
      val compact = !wide && maxHeight < 540.dp
      var dockCollapsed by rememberSaveable(page, compact) { mutableStateOf(page == 0 || compact) }
      val split = wide && !dockCollapsed && !imeVisible
      val dock: @Composable () -> Unit = {
        LiveKeyboardDock(
          collapsed = dockCollapsed,
          onToggleCollapsed = { dockCollapsed = !dockCollapsed },
          onOpenStudio = { openStudio(TAB_THEME) },
          soundPlayer = soundPreview,
          maxPreviewHeight = if (wide) maxHeight - 112.dp else maxHeight * 0.39f,
        )
      }
      Row(Modifier.widthIn(max = if (split) 1200.dp else 680.dp).fillMaxSize().imePadding()) {
        Column(Modifier.weight(1f).then(if (split) Modifier.navigationBarsPadding() else Modifier)) {
          Box(Modifier.weight(1f).fillMaxWidth()) {
            if (page == 1) {
              StudioPage(
                tab = tab,
                settings = settings,
                snippets = snippets,
                clips = clips,
                userWords = userWords,
                theme = theme,
                onUpdate = update,
                onPlayPack = playPack,
                onTab = { tab = it },
                onBack = { page = 0 },
                onAddSnippet = { trigger, expansion -> store.addSnippet(trigger, expansion) },
                onDeleteSnippet = { store.removeSnippet(it) },
                onReset = {
                  store.resetSettings()
                  tab = TAB_THEME
                },
                onClearWords = { store.clearUserWords() },
                onClearClips = { store.clearUnpinnedClips() },
              )
            } else {
              OverviewPage(
                listState = overviewState,
                imeStatus = imeStatus,
                settings = settings,
                snippets = snippets,
                theme = theme,
                dockCollapsed = dockCollapsed,
                updateState = updateState,
                onEnableKeyboard = onEnableKeyboard,
                onChooseKeyboard = onChooseKeyboard,
                onRefreshStatus = onRefreshStatus,
                onOpenStudio = openStudio,
                onTogglePreview = { dockCollapsed = !dockCollapsed },
                onPlayPack = playPack,
                onOpenUpdate = { showUpdate = true },
              )
            }
          }
          if (!split && !imeVisible) dock()
        }
        if (split) {
          Box(Modifier.weight(1f).statusBarsPadding(), contentAlignment = Alignment.Center) { dock() }
        }
      }
      if (showUpdate) UpdateDialog(onDismiss = { showUpdate = false })
    }
  }
}

// ---- Overview page ------------------------------------------------------------------------------

@Composable
private fun OverviewPage(
  listState: androidx.compose.foundation.lazy.LazyListState,
  imeStatus: ImeStatus,
  settings: SettingsState,
  snippets: List<Snippet>,
  theme: GbTheme,
  dockCollapsed: Boolean,
  updateState: UpdateState,
  onEnableKeyboard: () -> Unit,
  onChooseKeyboard: () -> Unit,
  onRefreshStatus: () -> Unit,
  onOpenStudio: (Int) -> Unit,
  onTogglePreview: () -> Unit,
  onPlayPack: (Int) -> Unit,
  onOpenUpdate: () -> Unit,
) {
  val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val kbTheme = settings.resolvedBaseTheme()
  LazyColumn(
    state = listState,
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = statusTop + 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "topbar") {
      TopBar(imeStatus = imeStatus, theme = theme, updateState = updateState, onRefreshStatus = onRefreshStatus, onOpenUpdate = onOpenUpdate)
    }
    if (!imeStatus.selected) {
      item(key = "activate") {
        ActivateCard(
          imeStatus = imeStatus,
          theme = theme,
          onEnableKeyboard = onEnableKeyboard,
          onChooseKeyboard = onChooseKeyboard,
          onRefreshStatus = onRefreshStatus,
        )
      }
    }
    item(key = "hero") {
      Hero(
        theme = theme,
        kbTheme = kbTheme,
        dockCollapsed = dockCollapsed,
        onOpenStudio = { onOpenStudio(TAB_THEME) },
        onTogglePreview = onTogglePreview,
      )
    }
    item(key = "heading") { GridHeading(theme) }
    item(key = "grid") {
      SettingsGrid(
        settings = settings,
        kbTheme = kbTheme,
        snippets = snippets,
        theme = theme,
        updateVersion = if (updateState.hasUpdate) updateState.info?.versionName else null,
        onOpenStudio = onOpenStudio,
        onPlayPack = onPlayPack,
        onOpenUpdate = onOpenUpdate,
      )
    }
    if (imeStatus.selected) {
      item(key = "test") { TestCard(theme = theme, onRefreshStatus = onRefreshStatus) }
    }
    item(key = "credit") { CreditCard(theme) }
    item(key = "footer") {
      Text(
        text = "Glassboard $APP_VERSION · offline-first keyboard for Android\nDesigned & developed by aaryaninvincible · no accounts, no ads, no tracking",
        color = Color.White.copy(alpha = 0.38f),
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
        textAlign = TextAlign.Center,
        fontFamily = Sans,
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 6.dp),
      )
    }
  }
}

@Composable
private fun TopBar(
  imeStatus: ImeStatus,
  theme: GbTheme,
  updateState: UpdateState,
  onRefreshStatus: () -> Unit,
  onOpenUpdate: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .size(46.dp)
          .glassCard(theme, radiusDp = 16f, glassAlpha = 0.7f, selected = true, accentEdge = true),
      contentAlignment = Alignment.Center,
    ) {
      GlassDropLogo(34.dp, theme)
    }
    Spacer(Modifier.width(11.dp))
    Column(Modifier.weight(1f)) {
      Text(
        text = "Glassboard",
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.2.sp,
        fontFamily = GbFonts.Dot,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "Keyboard settings",
        color = Color.White.copy(alpha = 0.55f),
        fontSize = 11.5.sp,
        letterSpacing = 0.3.sp,
        fontFamily = Sans,
      )
    }
    UpdateButton(updateState, theme, onOpenUpdate)
    Spacer(Modifier.width(7.dp))
    StatusPill(imeStatus, theme, onRefreshStatus)
  }
}

/** Header update indicator: a subtle round button, turning into an accented version pill when a release is known. */
@Composable
private fun UpdateButton(state: UpdateState, theme: GbTheme, onClick: () -> Unit) {
  val version = state.info?.versionName
  val available = state.hasUpdate && version != null
  val checking = state.phase == UpdatePhase.CHECKING
  Row(
    modifier =
      Modifier
        .height(30.dp)
        .glassCard(theme, radiusDp = 15f, glassAlpha = 0.6f, selected = available, accentEdge = available)
        .clip(RoundedCornerShape(15.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = if (available && version != null) 9.dp else 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      GbIconView(
        icon = GbIcon.UPDATE,
        tint = if (available) theme.accent else Color.White.copy(alpha = if (checking) 0.4f else 0.72f),
        modifier = Modifier.size(14.dp),
        strokeScale = 1.15f,
      )
      if (available && !checking) {
        Box(
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .size(5.dp)
              .clip(CircleShape)
              .background(theme.accent3)
        )
      }
    }
    if (available && version != null) {
      Text(
        text = "v$version",
        color = theme.accent,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = Sans,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun StatusPill(status: ImeStatus, theme: GbTheme, onClick: () -> Unit) {
  val (label, dot) =
    when {
      status.selected -> "Active" to theme.accent
      status.enabled -> "Enabled" to Color(0xFFBDBDBD)
      else -> "Setup" to Color.White.copy(alpha = 0.55f)
    }
  Row(
    modifier =
      Modifier
        .height(30.dp)
        .glassCard(theme, radiusDp = 15f, glassAlpha = 0.6f, selected = status.selected, accentEdge = status.selected)
        .clip(RoundedCornerShape(15.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier =
        Modifier
          .size(7.dp)
          .clip(CircleShape)
          .background(dot),
    )
    Text(
      text = label,
      color = if (status.selected) theme.accent else Color.White.copy(alpha = 0.86f),
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      letterSpacing = 0.3.sp,
      fontFamily = Sans,
    )
  }
}

@Composable
private fun Hero(
  theme: GbTheme,
  kbTheme: GbTheme,
  dockCollapsed: Boolean,
  onOpenStudio: () -> Unit,
  onTogglePreview: () -> Unit,
) {
  val shape = RoundedCornerShape(24.dp)
  Column(
    Modifier.fillMaxWidth().clip(shape)
      .background(Brush.linearGradient(listOf(Color(0xFF12151D), Color(0xFF06080D))))
      .background(Brush.horizontalGradient(listOf(Color.Transparent, kbTheme.accent.copy(alpha = 0.18f))))
      .border(1.dp, kbTheme.accent.copy(alpha = 0.32f), shape)
      .padding(16.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "CURRENT THEME",
        color = Color.White.copy(alpha = 0.72f),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        fontFamily = GbFonts.Mono,
        modifier = Modifier.weight(1f),
      )
      listOf(kbTheme.accent, kbTheme.accent2, kbTheme.accent3).forEach { color ->
        Box(Modifier.size(16.dp).clip(CircleShape).background(color).border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape))
      }
    }
    Text(
      text = kbTheme.title,
      color = Color.White,
      fontSize = 30.sp,
      lineHeight = 34.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = (-0.8).sp,
      fontFamily = Sans,
      modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
    Text(
      text = kbTheme.note,
      color = Color.White.copy(alpha = 0.74f),
      fontSize = 13.sp,
      fontFamily = Sans,
    )
    Spacer(Modifier.height(16.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      GlassButton(
        text = "Themes",
        icon = GbIcon.PALETTE,
        primary = true,
        theme = theme,
        onClick = onOpenStudio,
        modifier = Modifier.weight(1f),
        height = 48,
      )
      GlassButton(
        text = if (dockCollapsed) "Preview" else "Hide preview",
        icon = GbIcon.EXPAND,
        primary = false,
        theme = theme,
        onClick = onTogglePreview,
        modifier = Modifier.weight(1f),
        height = 48,
      )
    }
  }
}

@Composable
private fun GridHeading(theme: GbTheme) {
  Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
    Text("Customize", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
    Text("${GbTheme.ALL.size} themes", color = theme.accent, fontFamily = GbFonts.Mono, fontSize = 11.sp)
  }
}

// ---- Setup cards ---------------------------------------------------------------------------------

@Composable
private fun ActivateCard(
  imeStatus: ImeStatus,
  theme: GbTheme,
  onEnableKeyboard: () -> Unit,
  onChooseKeyboard: () -> Unit,
  onRefreshStatus: () -> Unit,
) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.DROP,
      title = "Activate Glassboard",
      subtitle = "Two quick steps in Android settings. Takes about ten seconds.",
      theme = theme,
    )
    Spacer(Modifier.height(12.dp))
    SetupStep(
      number = "1",
      title = "Enable the keyboard",
      description = if (imeStatus.enabled) "Glassboard is enabled in Android's keyboard list." else "Allow Glassboard in Settings → System → Keyboards.",
      done = imeStatus.enabled,
      buttonText = if (imeStatus.enabled) "Keyboard settings" else "Open keyboard settings",
      primary = !imeStatus.enabled,
      icon = GbIcon.SETTINGS,
      theme = theme,
      onClick = onEnableKeyboard,
    )
    Spacer(Modifier.height(8.dp))
    SetupStep(
      number = "2",
      title = "Choose Glassboard",
      description = if (imeStatus.selected) "Glassboard is your active keyboard. You're all set." else "Pick Glassboard from the system keyboard switcher.",
      done = imeStatus.selected,
      buttonText = if (imeStatus.selected) "Switch keyboard" else "Choose keyboard",
      primary = imeStatus.enabled && !imeStatus.selected,
      icon = GbIcon.GLOBE,
      theme = theme,
      onClick = onChooseKeyboard,
    )
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text =
          if (imeStatus.selected) "Some phones hide the keys until you tap a text field."
          else "Android may show a privacy notice — Glassboard never collects what you type.",
        color = Color.White.copy(alpha = 0.45f),
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontFamily = Sans,
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = "Refresh",
        color = theme.accent,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = Sans,
        modifier =
          Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onRefreshStatus)
            .padding(horizontal = 6.dp, vertical = 4.dp),
      )
    }
    Spacer(Modifier.height(10.dp))
    TestField(theme)
  }
}

@Composable
private fun TestCard(theme: GbTheme, onRefreshStatus: () -> Unit) {
  GlassSection(theme) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(theme.accent, theme.accent2))),
        contentAlignment = Alignment.Center,
      ) {
        GbIconView(GbIcon.CHECK, Color(0xFF021018), Modifier.size(14.dp), strokeScale = 1.2f)
      }
      Spacer(Modifier.width(9.dp))
      Column(Modifier.weight(1f)) {
        Text(text = "Glassboard is your active keyboard", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
        Text(
          text = "Tap the field below and type on the real keyboard to try every setting.",
          color = Color.White.copy(alpha = 0.52f),
          fontSize = 11.sp,
          lineHeight = 15.sp,
          fontFamily = Sans,
        )
      }
      Text(
        text = "Refresh",
        color = theme.accent,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = Sans,
        modifier =
          Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onRefreshStatus)
            .padding(horizontal = 6.dp, vertical = 4.dp),
      )
    }
    Spacer(Modifier.height(10.dp))
    TestField(theme)
  }
}

@Composable
private fun TestField(theme: GbTheme) {
  var testText by rememberSaveable { mutableStateOf("") }
  GlassInput(
    value = testText,
    onValueChange = { testText = it },
    placeholder = "Tap here and type with Glassboard…",
    theme = theme,
    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp, max = 120.dp),
    singleLine = false,
    maxLines = 4,
    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Default),
    textSize = 14.5f,
  )
}

@Composable
private fun SetupStep(
  number: String,
  title: String,
  description: String,
  done: Boolean,
  buttonText: String,
  primary: Boolean,
  icon: GbIcon,
  theme: GbTheme,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .glassCard(theme, radiusDp = 20f, glassAlpha = 0.45f, selected = done, accentEdge = done)
        .padding(11.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(
              if (done) Brush.linearGradient(listOf(theme.accent, theme.accent2))
              else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.05f)))
            ),
        contentAlignment = Alignment.Center,
      ) {
        if (done) {
          GbIconView(GbIcon.CHECK, Color(0xFF031018), Modifier.size(14.dp), strokeScale = 1.15f)
        } else {
          Text(text = number, color = Color.White.copy(alpha = 0.82f), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = Sans)
        }
      }
      Spacer(Modifier.width(9.dp))
      Column(Modifier.weight(1f)) {
        Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
        Text(text = description, color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp, lineHeight = 15.sp, fontFamily = Sans)
      }
    }
    Spacer(Modifier.height(9.dp))
    GlassButton(
      text = buttonText,
      icon = if (done) GbIcon.CHECK else icon,
      primary = primary,
      theme = theme,
      onClick = onClick,
      modifier = Modifier.fillMaxWidth(),
      height = 40,
    )
  }
}

// ---- Settings grid -------------------------------------------------------------------------------

@Composable
private fun SettingsGrid(
  settings: SettingsState,
  kbTheme: GbTheme,
  snippets: List<Snippet>,
  theme: GbTheme,
  updateVersion: String?,
  onOpenStudio: (Int) -> Unit,
  onPlayPack: (Int) -> Unit,
  onOpenUpdate: () -> Unit,
) {
  val packName = KeySoundPlayer.PACKS.getOrNull(settings.soundPack)?.name ?: "System"
  val rowGap = Arrangement.spacedBy(10.dp)
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = rowGap) {
      SettingTile("Theme", settings.theme.title, GbIcon.PALETTE, theme, Modifier.weight(1f), onClick = { onOpenStudio(TAB_THEME) }, magicValue = settings.theme.isWizard) {
        PreviewCanvas(kbTheme, Modifier.matchParentSize()) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            KeyGlassPreview(settings, "A", Modifier.width(32.dp).height(36.dp))
            KeyGlassPreview(settings, "S", Modifier.width(32.dp).height(36.dp))
            KeyGlassPreview(settings, "D", Modifier.width(32.dp).height(36.dp))
          }
        }
      }
      SettingTile(
        "Keys & shape",
        "${SHAPE_NAMES[settings.keyShape]} · ${settings.glassPercent}% glass",
        GbIcon.KEYCAP,
        theme,
        Modifier.weight(1f),
        onClick = { onOpenStudio(TAB_KEYS) },
      ) {
        PreviewCanvas(kbTheme, Modifier.matchParentSize()) {
          KeyGlassPreview(settings, "Aa", Modifier.width(78.dp).height(46.dp))
        }
      }
    }
    Row(horizontalArrangement = rowGap) {
      SettingTile(
        "Layout & size",
        "${settings.keyboardHeightDp} dp · ${settings.keyboardWidthPercent}% wide",
        GbIcon.RESIZE,
        theme,
        Modifier.weight(1f),
        onClick = { onOpenStudio(TAB_LAYOUT) },
      ) {
        LayoutPreview(settings, kbTheme, Modifier.matchParentSize().padding(9.dp))
      }
      SettingTile(
        "Typing FX",
        FX_NAMES[settings.typingEffect.coerceIn(0, FX_NAMES.lastIndex)],
        GbIcon.SPARKLE,
        theme,
        Modifier.weight(1f),
        onClick = { onOpenStudio(TAB_FX) },
      ) {
        PreviewCanvas(kbTheme, Modifier.matchParentSize()) {
          // Static mid-effect frame: no 60 fps loop on the home grid (keeps the phone cool and idle).
          KeyGlassPreview(settings, "A", Modifier.width(66.dp).height(44.dp), previewProgress = 0.38f)
        }
      }
    }
    Row(horizontalArrangement = rowGap) {
      val bgValue =
        when {
          settings.bgAnimation != 0 -> BG_ANIM_NAMES[settings.bgAnimation.coerceIn(0, BG_ANIM_NAMES.lastIndex)]
          settings.backgroundKind == 1 -> "Your image"
          settings.backgroundKind == 2 -> "Your video"
          kbTheme.interactive -> kbTheme.title
          else -> "Theme default"
        }
      SettingTile("Backdrop", bgValue, GbIcon.EXPAND, theme, Modifier.weight(1f), onClick = { onOpenStudio(TAB_BACKDROP) }) {
        Box(Modifier.matchParentSize()) {
          AnimatedBackdropPreview(settings.bgAnimation, kbTheme, Modifier.matchParentSize(), animate = true)
          if (settings.bgAnimation == 0) {
            Canvas(Modifier.matchParentSize().padding(horizontal = 18.dp, vertical = 14.dp)) {
              val rows = 3
              val cols = 4
              val gap = 4.dp.toPx()
              val kw = (size.width - gap * (cols - 1)) / cols
              val kh = (size.height - gap * (rows - 1)) / rows
              for (r in 0 until rows) {
                for (c in 0 until cols) {
                  drawRoundRect(
                    color = if ((r + c) % 5 == 0) kbTheme.accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f),
                    topLeft = Offset(c * (kw + gap), r * (kh + gap)),
                    size = Size(kw, kh),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                  )
                }
              }
            }
          }
        }
      }
      SettingTile(
        "Sound & touch",
        if (settings.sound) "$packName · on" else "Sound off · $packName",
        GbIcon.SOUND,
        theme,
        Modifier.weight(1f),
        onClick = { onOpenStudio(TAB_SOUND) },
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier =
              Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                  if (settings.sound) Brush.linearGradient(listOf(theme.accent, theme.accent2))
                  else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.05f)))
                )
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onPlayPack(settings.soundPack) },
            contentAlignment = Alignment.Center,
          ) {
            GbIconView(GbIcon.SOUND, if (settings.sound) Color(0xFF021018) else theme.accent, Modifier.size(15.dp))
          }
          SoundWave(active = settings.sound, accent = theme.accent, modifier = Modifier.width(66.dp).height(26.dp))
        }
      }
    }
    Row(horizontalArrangement = rowGap) {
      val hand = when (settings.oneHand) { 1 -> "Left hand"; 2 -> "Right hand"; else -> "Two hands" }
      val mode = when { settings.incognito -> "Incognito"; settings.suggestions -> "Suggestions on"; else -> "Suggestions off" }
      SettingTile("Typing & behaviour", "$hand · $mode", GbIcon.ONE_HAND, theme, Modifier.weight(1f), onClick = { onOpenStudio(TAB_TYPING) }) {
        TypingTilePreview(settings, theme, Modifier.matchParentSize())
      }
      SettingTile(
        "Shortcuts",
        if (snippets.isEmpty()) "No shortcuts yet" else "${snippets.size} saved · type + space",
        GbIcon.CLIPBOARD,
        theme,
        Modifier.weight(1f),
        onClick = { onOpenStudio(TAB_SHORTCUTS) },
      ) {
        ShortcutTilePreview(snippets.firstOrNull(), theme)
      }
    }
    Row(horizontalArrangement = rowGap) {
      SettingTile("Privacy", "offline typing · GitHub updates only", GbIcon.SHIELD, theme, Modifier.weight(1f), onClick = { onOpenStudio(TAB_PRIVACY) }) {
        PrivacyTilePreview(theme)
      }
      SettingTile(
        "About Glassboard",
        if (updateVersion != null) "Update v$updateVersion available" else "v$APP_VERSION · by aaryaninvincible",
        if (updateVersion != null) GbIcon.UPDATE else GbIcon.DROP,
        theme,
        Modifier.weight(1f),
        onClick = { if (updateVersion != null) onOpenUpdate() else onOpenStudio(TAB_ABOUT) },
      ) {
        Box(
          modifier =
            Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(
                  listOf(theme.accent.copy(alpha = 0.32f), theme.accent2.copy(alpha = 0.10f), Color.Transparent)
                )
              ),
          contentAlignment = Alignment.Center,
        ) {
          GlassDropLogo(38.dp, theme)
        }
      }
    }
  }
}

@Composable
private fun SettingTile(
  title: String,
  value: String,
  icon: GbIcon,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  magicValue: Boolean = false,
  preview: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(22.dp)
  Column(
    modifier =
      modifier
        .glassCard(theme, radiusDp = 22f, glassAlpha = 0.62f)
        .clip(shape)
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(8.dp),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(72.dp)
          .clip(RoundedCornerShape(15.dp))
          .background(Color(0xFF070707))
          .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(15.dp)),
      contentAlignment = Alignment.Center,
      content = preview,
    )
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
      GbIconView(icon, theme.accent, Modifier.size(13.dp))
      Spacer(Modifier.width(5.dp))
      Text(
        text = title,
        color = Color.White.copy(alpha = 0.94f),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = Sans,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Text(text = "›", color = theme.accent.copy(alpha = 0.85f), fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, lineHeight = 15.sp)
    }
    Spacer(Modifier.height(1.dp))
    Text(
      text = value,
      color = if (magicValue) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.66f),
      fontSize = if (magicValue) 14.sp else 12.sp,
      fontFamily = if (magicValue) GbFonts.Magic else Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(start = 18.dp, end = 4.dp, bottom = 2.dp),
    )
  }
}

@Composable
private fun PreviewCanvas(kbTheme: GbTheme, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
  Box(
    modifier = modifier.background(Brush.verticalGradient(listOf(kbTheme.canvas, kbTheme.deep))),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

@Composable
private fun SoundWave(active: Boolean, accent: Color, modifier: Modifier = Modifier) {
  Canvas(modifier) {
    val bars = 11
    val gap = 3.dp.toPx()
    val bw = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(1.5f)
    for (i in 0 until bars) {
      val frac = 0.25f + 0.75f * ((sin(i * 1.05f + 0.5f) + 1f) / 2f)
      val bh = size.height * frac
      drawRoundRect(
        color = if (active) accent.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.26f),
        topLeft = Offset(i * (bw + gap), (size.height - bh) / 2f),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(bw / 2f),
      )
    }
  }
}

@Composable
private fun TypingTilePreview(settings: SettingsState, theme: GbTheme, modifier: Modifier = Modifier) {
  Canvas(modifier) {
    val pad = 12.dp.toPx()
    val gap = 5.dp.toPx()
    val chipW = (size.width - pad * 2 - gap * 2) / 3f
    val chipH = 21.dp.toPx()
    val top = size.height / 2f - chipH - 2.dp.toPx()
    for (i in 0..2) {
      val left = pad + i * (chipW + gap)
      drawRoundRect(
        color = if (i == 0) theme.accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.08f),
        topLeft = Offset(left, top),
        size = Size(chipW, chipH),
        cornerRadius = CornerRadius(chipH / 2f),
      )
      drawRoundRect(
        color = if (i == 0) Color(0xFF021018).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.34f),
        topLeft = Offset(left + chipW * 0.22f, top + chipH / 2f - 1.2.dp.toPx()),
        size = Size(chipW * (0.56f - i * 0.08f), 2.4.dp.toPx()),
        cornerRadius = CornerRadius(1.2.dp.toPx()),
      )
    }
    val ty = top + chipH + 9.dp.toPx()
    val tw = 28.dp.toPx()
    val th = 13.dp.toPx()
    val tgap = 10.dp.toPx()
    val total = tw * 3 + tgap * 2
    val startX = (size.width - total) / 2f
    val states = listOf(settings.showSuggestionStrip, settings.suggestions, settings.autoCorrect)
    for (i in 0..2) {
      val x = startX + i * (tw + tgap)
      val on = states[i]
      drawRoundRect(
        color = if (on) theme.accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.12f),
        topLeft = Offset(x, ty),
        size = Size(tw, th),
        cornerRadius = CornerRadius(th / 2f),
      )
      drawCircle(
        color = if (on) Color(0xFF021018) else Color.White.copy(alpha = 0.5f),
        radius = th / 2f - 2.dp.toPx(),
        center = Offset(if (on) x + tw - th / 2f else x + th / 2f, ty + th / 2f),
      )
    }
  }
}

@Composable
private fun ShortcutTilePreview(snippet: Snippet?, theme: GbTheme) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
    modifier = Modifier.padding(horizontal = 8.dp),
  ) {
    Box(
      modifier =
        Modifier
          .height(24.dp)
          .clip(RoundedCornerShape(9.dp))
          .background(theme.accent.copy(alpha = 0.18f))
          .border(1.dp, theme.accent.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
          .padding(horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = snippet?.trigger ?: "addr",
        color = theme.accent,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = Sans,
        maxLines = 1,
      )
    }
    Text(text = "→", color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp, fontFamily = Sans)
    Text(
      text = snippet?.expansion?.replace('\n', ' ')?.take(12) ?: "address",
      color = Color.White.copy(alpha = 0.85f),
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      fontFamily = Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun PrivacyTilePreview(theme: GbTheme) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier = Modifier.size(32.dp).clip(CircleShape).background(theme.accent.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      GbIconView(GbIcon.SHIELD, theme.accent, Modifier.size(17.dp))
    }
    Column {
      Text(text = "0", color = theme.accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, lineHeight = 17.sp)
      Text(text = "trackers", color = Color.White.copy(alpha = 0.46f), fontSize = 8.5.sp, fontFamily = Sans)
    }
    Column {
      Text(text = "100%", color = Color.White.copy(alpha = 0.92f), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, lineHeight = 17.sp)
      Text(text = "on-device", color = Color.White.copy(alpha = 0.46f), fontSize = 8.5.sp, fontFamily = Sans)
    }
  }
}

/** Miniature keyboard diagram for the Layout tile and tab: reflects width %, height, padding and gaps. */
@Composable
private fun LayoutPreview(settings: SettingsState, kbTheme: GbTheme, modifier: Modifier = Modifier) {
  Canvas(modifier) {
    val w = size.width
    val h = size.height
    val screenShape = CornerRadius(12.dp.toPx())
    drawRoundRect(color = Color.White.copy(alpha = 0.035f), cornerRadius = screenShape)
    drawRoundRect(color = Color.White.copy(alpha = 0.10f), cornerRadius = screenShape, style = Stroke(1.dp.toPx()))
    val kbW = (w * settings.keyboardWidthPercent / 100f * (if (settings.oneHand == 0) 1f else 0.9f)).coerceAtMost(w - 4.dp.toPx())
    val kbH = (h * (settings.keyboardHeightDp / 460f)).coerceIn(20.dp.toPx(), h - 2.dp.toPx())
    val shift = when (settings.oneHand) { 1 -> -w * 0.03f; 2 -> w * 0.03f; else -> 0f }
    val left = (w - kbW) / 2f + shift
    val top = h - kbH
    drawRoundRect(color = kbTheme.canvas, topLeft = Offset(left, top), size = Size(kbW, kbH), cornerRadius = CornerRadius(7.dp.toPx()))
    drawRoundRect(
      brush = Brush.linearGradient(listOf(kbTheme.accent, kbTheme.accent2)),
      topLeft = Offset(left, top),
      size = Size(kbW, kbH),
      cornerRadius = CornerRadius(7.dp.toPx()),
      style = Stroke(1.2.dp.toPx()),
      alpha = 0.75f,
    )
    val padH = (settings.horizontalPaddingDp.dp.toPx()).coerceAtMost(kbW * 0.07f)
    val padV = (settings.verticalPaddingDp.dp.toPx()).coerceAtMost(kbH * 0.09f)
    val gap = (settings.keyGapDp.dp.toPx()).coerceAtMost(kbW * 0.03f)
    val gridLeft = left + padH
    val gridW = kbW - padH * 2
    val gridTop = top + kbH * 0.14f
    val gridH = kbH * 0.86f - padV
    val rows =
      listOf(
        FloatArray(10) { 1f },
        FloatArray(10) { 1f },
        floatArrayOf(1.4f, 1f, 1f, 1f, 1f, 1f, 1f, 1.4f),
        floatArrayOf(1.2f, 1f, 1f, 1f, 1f, 3.2f, 1f, 1.3f),
      )
    val rowH = ((gridH - gap * (rows.size - 1)) / rows.size).coerceAtLeast(1.5f)
    rows.forEachIndexed { r, weights ->
      val total = weights.sum()
      var x = gridLeft
      val y = gridTop + r * (rowH + gap)
      weights.forEachIndexed { c, wt ->
        val kw = ((gridW - gap * (weights.size - 1)) * wt / total).coerceAtLeast(1f)
        val isAccent = (r == 3 && c == 5) || (r == 3 && c == 7)
        drawRoundRect(
          color = if (isAccent) kbTheme.accent.copy(alpha = 0.80f) else kbTheme.keyTint.copy(alpha = if (kbTheme.isLight) 0.34f else 0.24f),
          topLeft = Offset(x, y),
          size = Size(kw, rowH),
          cornerRadius = CornerRadius(2.5.dp.toPx()),
        )
        x += kw + gap
      }
    }
  }
}

// ---- Studio page ---------------------------------------------------------------------------------

@Composable
private fun StudioPage(
  tab: Int,
  settings: SettingsState,
  snippets: List<Snippet>,
  clips: List<com.aaryaninvincible.glassboard.data.ClipItem>,
  userWords: List<String>,
  theme: GbTheme,
  onUpdate: ((SettingsState) -> SettingsState) -> Unit,
  onPlayPack: (Int) -> Unit,
  onTab: (Int) -> Unit,
  onBack: () -> Unit,
  onAddSnippet: (String, String) -> String?,
  onDeleteSnippet: (String) -> Unit,
  onReset: () -> Unit,
  onClearWords: () -> Unit,
  onClearClips: () -> Unit,
) {
  val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val kbTheme = settings.resolvedBaseTheme()
  Column(modifier = Modifier.fillMaxSize()) {
    StudioHeader(theme, statusTop, onBack, onReset)
    StudioTabs(tab, theme, onTab)
    // Fresh scroll state per tab so opening a new tab always starts at the top.
    key(tab) {
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item(key = "tab_$tab") {
          when (tab) {
            TAB_THEME -> ThemeTab(settings, theme, onUpdate)
            TAB_KEYS -> KeysTab(settings, kbTheme, theme, onUpdate)
            TAB_LAYOUT -> LayoutTab(settings, kbTheme, theme, onUpdate)
            TAB_FX -> FxTab(settings, kbTheme, theme, onUpdate)
            TAB_BACKDROP -> BackdropTab(settings, kbTheme, theme, onUpdate)
            TAB_SOUND -> SoundTab(settings, kbTheme, theme, onUpdate, onPlayPack)
            TAB_TYPING -> TypingTab(settings, theme, onUpdate)
            TAB_SHORTCUTS -> ShortcutsTab(snippets, theme, onAddSnippet, onDeleteSnippet)
            TAB_PRIVACY -> PrivacyTab(theme, clips.size, userWords.size, onClearWords, onClearClips)
            else -> AboutTab(theme, onBack)
          }
        }
      }
    }
  }
}

@Composable
private fun StudioHeader(theme: GbTheme, statusTop: androidx.compose.ui.unit.Dp, onBack: () -> Unit, onReset: () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = statusTop + 8.dp, bottom = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .size(44.dp)
          .glassCard(theme, radiusDp = 12f, glassAlpha = 0.6f)
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClickLabel = "Back to settings", onClick = onBack),
      contentAlignment = Alignment.Center,
    ) {
      GbIconView(GbIcon.ARROW_LEFT, Color.White.copy(alpha = 0.9f), Modifier.size(17.dp))
    }
    Spacer(Modifier.width(10.dp))
    Column(Modifier.weight(1f)) {
      Text(
        text = "Studio",
        color = Color.White,
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        fontFamily = Sans,
      )
      Text(
        text = "Changes save automatically",
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 10.5.sp,
        fontFamily = Sans,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    ResetPill(theme, onReset)
  }
}

@Composable
private fun ResetPill(theme: GbTheme, onReset: () -> Unit) {
  var armed by remember { mutableStateOf(false) }
  LaunchedEffect(armed) {
    if (armed) {
      delay(2600L)
      armed = false
    }
  }
  val shape = RoundedCornerShape(16.dp)
  Row(
    modifier =
      Modifier
        .height(32.dp)
        .clip(shape)
        .background(if (armed) Color(0xFFFF4D67).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
        .border(1.dp, if (armed) Color(0xFFFF6B81) else Color.White.copy(alpha = 0.14f), shape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {
            if (armed) {
              armed = false
              onReset()
            } else {
              armed = true
            }
          },
        )
        .padding(horizontal = 11.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (armed) {
      GbIconView(GbIcon.ARROW_LEFT, Color(0xFFFF8FA3), Modifier.size(11.dp))
    }
    Text(
      text = if (armed) "Tap to reset" else "Reset",
      color = if (armed) Color(0xFFFF8FA3) else Color.White.copy(alpha = 0.75f),
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = Sans,
      maxLines = 1,
    )
  }
}

@Composable
private fun StudioTabs(tab: Int, theme: GbTheme, onTab: (Int) -> Unit) {
  val rowState = rememberLazyListState()
  LaunchedEffect(tab) {
    runCatching { rowState.animateScrollToItem(tab.coerceIn(0, STUDIO_TABS.lastIndex)) }
  }
  LazyRow(
    state = rowState,
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    items(STUDIO_TABS.size, key = { it }) { index ->
      val (title, icon) = STUDIO_TABS[index]
      val selected = index == tab
      Row(
        modifier =
          Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(17.dp))
            .then(
              if (selected) Modifier.background(Brush.horizontalGradient(listOf(theme.accent, theme.accent2)))
              else Modifier.glassCard(theme, radiusDp = 17f, glassAlpha = 0.5f)
            )
            .selectable(selected = selected, role = Role.Tab) { onTab(index) }
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        GbIconView(
          icon = icon,
          tint = if (selected) Color(0xFF021018) else theme.accent.copy(alpha = 0.9f),
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = title,
          color = if (selected) Color(0xFF021018) else Color.White.copy(alpha = 0.80f),
          fontSize = 11.5.sp,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          fontFamily = Sans,
          maxLines = 1,
        )
      }
    }
  }
}

// ---- Studio tab: Theme --------------------------------------------------------------------------

private data class ThemeGroup(val title: String, val themes: List<GbTheme>)

private val THEME_GROUPS =
  listOf(
    ThemeGroup("INTERACTIVE", GbTheme.ALL.filter { it.interactive }),
    ThemeGroup(
      "DARK GLASS",
      listOf(
        GbTheme.NOTHING, GbTheme.ABYSS, GbTheme.NEBULA, GbTheme.AURORA, GbTheme.CHROME, GbTheme.VAPOR, GbTheme.CRIMSON, GbTheme.GOLDLUX,
        GbTheme.MATRIX, GbTheme.ROYAL, GbTheme.SOLAR, GbTheme.OCEAN, GbTheme.TERMINAL, GbTheme.CANDY, GbTheme.STEALTH,
      ),
    ),
    ThemeGroup("RGB GAMING", listOf(GbTheme.RGB)),
    ThemeGroup("MECHANICAL", listOf(GbTheme.KEYCAP)),
    ThemeGroup(
      "HARRY POTTER HOUSES",
      listOf(GbTheme.GRYFFINDOR, GbTheme.SLYTHERIN, GbTheme.RAVENCLAW, GbTheme.HUFFLEPUFF),
    ),
    ThemeGroup(
      "HARRY POTTER MAGIC",
      listOf(GbTheme.MOONRIDER, GbTheme.NIMBUS),
    ),
    ThemeGroup("LIGHT MODE", GbTheme.LIGHT),
    ThemeGroup("YOUR THEME", listOf(GbTheme.CUSTOM)),
  )

@Composable
private fun ThemeTab(settings: SettingsState, theme: GbTheme, onUpdate: ((SettingsState) -> SettingsState) -> Unit) {
  val customPreview = remember(settings.customAccent, settings.customAccent2, settings.customBg) {
    settings.copy(theme = GbTheme.CUSTOM).resolvedBaseTheme()
  }
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.PALETTE,
      title = "Themes",
      subtitle = "Tap a palette to apply it. Interactive themes use glass keys and their own backdrop.",
      theme = theme,
    )
    ToggleRow(
      title = "Scene motion",
      description = "Animate water and characters in interactive themes.",
      checked = settings.sceneMotion,
      theme = theme,
    ) { enabled -> onUpdate { it.copy(sceneMotion = enabled) } }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      val tileWidth = 88.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
      val columns = ((maxWidth + 8.dp) / (tileWidth + 8.dp)).toInt().coerceIn(2, 6)
      Column {
        THEME_GROUPS.forEach { group ->
          GroupLabel("${group.title} · ${group.themes.size}")
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            group.themes.chunked(columns).forEach { row ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { candidate ->
                  val display = if (candidate.isCustom) customPreview else candidate
                  ThemeTile(
                    candidate = display,
                    selected = candidate.key == settings.theme.key,
                    theme = theme,
                    modifier = Modifier.weight(1f),
                    onClick = {
                      onUpdate {
                        if (candidate.interactive) {
                          it.withLakeTheme(candidate)
                        } else it.copy(theme = candidate)
                      }
                    },
                  )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
              }
            }
          }
        }
      }
    }

    if (settings.theme.isRgb) {
      GroupLabel("RGB MODE")
      SegmentedControl(
        options = listOf("Cycle" to "360°", "Wave" to "fast", "Breathe" to "pulse", "Static" to "fixed"),
        selectedIndex = settings.rgbMode,
        theme = theme,
        onSelect = { index -> onUpdate { it.copy(rgbMode = index) } },
        showCaption = true,
      )
    }

    GroupLabel("CUSTOM THEME COLOURS")
    Text(
      text =
        if (settings.theme.isCustom) "Tap any swatch to repaint the Custom theme live."
        else "Tap a swatch to start your own palette — Custom applies automatically.",
      color = Color.White.copy(alpha = 0.48f),
      fontSize = 11.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(bottom = 4.dp),
    )
    ColorPaletteRow("Accent", ACCENT_SWATCHES, settings.customAccent, theme) { color ->
      onUpdate { it.copy(customAccent = color, theme = GbTheme.CUSTOM) }
    }
    ColorPaletteRow("Secondary accent", ACCENT_SWATCHES, settings.customAccent2, theme) { color ->
      onUpdate { it.copy(customAccent2 = color, theme = GbTheme.CUSTOM) }
    }
    ColorPaletteRow("Canvas (dark or light)", CANVAS_SWATCHES, settings.customBg, theme) { color ->
      onUpdate { it.copy(customBg = color, theme = GbTheme.CUSTOM) }
    }

    ToggleRow(
      title = "Adaptive app themes",
      description = "Match the palette to the app you're typing in — chats violet, browsers cyan, video crimson, games RGB, docs aurora, music gold. Purely offline package-name matching, no extra permissions.",
      checked = settings.adaptiveTheme,
      theme = theme,
    ) { checked -> onUpdate { it.copy(adaptiveTheme = checked) } }
  }
}

// ---- Studio tab: Keys ---------------------------------------------------------------------------

@Composable
private fun KeysTab(settings: SettingsState, kbTheme: GbTheme, theme: GbTheme, onUpdate: ((SettingsState) -> SettingsState) -> Unit) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.KEYCAP,
      title = "Keys & shape",
      subtitle = "Sculpt the keycaps — shape, radius, glass opacity, label size, font and boxes. Watch the sample keys update as you drag.",
      theme = theme,
    )
    Spacer(Modifier.height(12.dp))
    KeyPreviewRow(settings, kbTheme, Modifier.fillMaxWidth())
    GroupLabel("KEY SHAPE")
    ChoicePills(options = SHAPE_NAMES, selectedIndex = settings.keyShape, theme = theme) { index -> onUpdate { it.copy(keyShape = index) } }
    Spacer(Modifier.height(8.dp))
    SettingsSlider(
      label = "Corner radius (Rounded shape)",
      valueText = if (settings.cornerRadiusDp == 0) "Square · 0 dp" else "${settings.cornerRadiusDp} dp",
      value = settings.cornerRadiusDp.toFloat(),
      valueRange = 0f..28f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(cornerRadiusDp = v.roundToInt()) } },
    )
    SettingsSlider(
      label = "Glass opacity",
      valueText = "${settings.glassPercent}%",
      value = settings.glassPercent.toFloat(),
      valueRange = 30f..92f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(glassPercent = v.roundToInt()) } },
    )
    SettingsSlider(
      label = "Key label size",
      valueText = "${settings.keyTextPercent}%",
      value = settings.keyTextPercent.toFloat(),
      valueRange = 85f..125f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(keyTextPercent = v.roundToInt()) } },
    )
    GroupLabel("KEY FONT")
    ChoicePills(options = FONT_NAMES, selectedIndex = settings.keyFont, theme = theme) { index -> onUpdate { it.copy(keyFont = index) } }
    Spacer(Modifier.height(4.dp))
    ToggleRow(
      title = "Key boxes",
      description = "Glass keycaps behind every glyph. Turn off for floating labels on the canvas.",
      checked = settings.keyBox,
      theme = theme,
    ) { checked -> onUpdate { it.copy(keyBox = checked) } }
  }
}

@Composable
private fun KeyPreviewRow(settings: SettingsState, kbTheme: GbTheme, modifier: Modifier = Modifier) {
  val shape = RoundedCornerShape(18.dp)
  Row(
    modifier =
      modifier
        .clip(shape)
        .background(Brush.verticalGradient(listOf(kbTheme.canvas, kbTheme.deep)))
        .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
        .padding(horizontal = 8.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    KeyGlassPreview(settings, "A", Modifier.weight(1f).height(52.dp))
    KeyGlassPreview(settings, "B", Modifier.weight(1f).height(52.dp), active = true)
    KeyGlassPreview(settings, "123", Modifier.weight(1f).height(52.dp), function = true)
    KeyGlassPreview(settings, icon = GbIcon.BACKSPACE, modifier = Modifier.weight(1f).height(52.dp), function = true)
    KeyGlassPreview(settings, icon = GbIcon.ENTER, modifier = Modifier.weight(0.9f).height(52.dp), enter = true)
  }
}

// ---- Studio tab: Layout -------------------------------------------------------------------------

@Composable
private fun LayoutTab(settings: SettingsState, kbTheme: GbTheme, theme: GbTheme, onUpdate: ((SettingsState) -> SettingsState) -> Unit) {
  GlassSection(theme) {
    val shape = RoundedCornerShape(18.dp)
    SectionHeading(
      icon = GbIcon.RESIZE,
      title = "Layout & size",
      subtitle = "Height, width, padding and key spacing — or drag the top bar and side grips right on the keyboard.",
      theme = theme,
    )
    Spacer(Modifier.height(12.dp))
    LayoutPreview(
      settings = settings,
      kbTheme = kbTheme,
      modifier =
        Modifier
          .fillMaxWidth()
          .height(96.dp)
          .clip(shape)
          .background(Brush.verticalGradient(listOf(kbTheme.canvas, kbTheme.deep)))
          .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
          .padding(8.dp),
    )
    GroupLabel("SIZE")
    SettingsSlider(
      label = "Keyboard height",
      valueText = "${settings.keyboardHeightDp} dp",
      value = settings.keyboardHeightDp.toFloat(),
      valueRange = 240f..460f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(keyboardHeightDp = v.roundToInt()) } },
    )
    SettingsSlider(
      label = "Keyboard width",
      valueText = "${settings.keyboardWidthPercent}% of screen",
      value = settings.keyboardWidthPercent.toFloat(),
      valueRange = 60f..100f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(keyboardWidthPercent = v.roundToInt()) } },
    )
    GroupLabel("SPACING")
    SettingsSlider(
      label = "Side padding",
      valueText = "${settings.horizontalPaddingDp} dp",
      value = settings.horizontalPaddingDp.toFloat(),
      valueRange = 0f..24f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(horizontalPaddingDp = v.roundToInt()) } },
    )
    SettingsSlider(
      label = "Bottom padding",
      valueText = "${settings.verticalPaddingDp} dp",
      value = settings.verticalPaddingDp.toFloat(),
      valueRange = 0f..28f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(verticalPaddingDp = v.roundToInt()) } },
    )
    SettingsSlider(
      label = "Key gap",
      valueText = "${settings.keyGapDp} dp",
      value = settings.keyGapDp.toFloat(),
      valueRange = 0f..12f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(keyGapDp = v.roundToInt()) } },
    )
    GroupLabel("ONE-HANDED MODE")
    SegmentedControl(
      options = listOf("Off" to "full width", "Left" to "compact", "Right" to "compact"),
      selectedIndex = settings.oneHand,
      theme = theme,
      onSelect = { index -> onUpdate { it.copy(oneHand = index) } },
      showCaption = true,
    )
    ToggleRow(
      title = "Edge resize handles",
      description = "Drag the top handle for height or either side grip for width right on the keyboard.",
      checked = settings.resizeHandles,
      theme = theme,
    ) { checked -> onUpdate { it.copy(resizeHandles = checked) } }
    ToggleRow(
      title = "Mistouch guard",
      description = "If a finger drifts across a neighbouring key before lifting, cancel instead of typing it.",
      checked = settings.mistouchGuard,
      theme = theme,
    ) { checked -> onUpdate { it.copy(mistouchGuard = checked) } }
  }
}

// ---- Studio tab: Typing FX ----------------------------------------------------------------------

@Composable
private fun FxTab(settings: SettingsState, kbTheme: GbTheme, theme: GbTheme, onUpdate: ((SettingsState) -> SettingsState) -> Unit) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.SPARKLE,
      title = "Typing effects",
      subtitle = "${FX_NAMES.size - 1} press animations drawn on every key — the selected effect loops below and fires live on the keyboard.",
      theme = theme,
    )
    GroupLabel("EFFECT")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      FX_NAMES.indices.toList().chunked(3).forEach { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          row.forEach { index ->
            val selected = index == settings.typingEffect
            val previewSettings = settings.copy(typingEffect = index)
            Column(
              modifier =
                Modifier
                  .weight(1f)
                  .glassCard(theme, radiusDp = 16f, glassAlpha = 0.5f, selected = selected, accentEdge = selected)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    onUpdate { it.copy(typingEffect = index) }
                  }
                  .padding(6.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.verticalGradient(listOf(kbTheme.canvas, kbTheme.deep))),
                contentAlignment = Alignment.Center,
              ) {
                KeyGlassPreview(
                  settings = previewSettings,
                  label = "A",
                  modifier = Modifier.width(58.dp).height(38.dp),
                  loopFx = selected,
                  previewProgress = 0.42f,
                )
              }
              Spacer(Modifier.height(5.dp))
              Text(
                text = FX_NAMES[index],
                color = if (selected) theme.accent else Color.White.copy(alpha = 0.82f),
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = Sans,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
          repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
      }
    }
    GroupLabel("EFFECT AREA")
    SegmentedControl(
      options = listOf("Both" to "in + out", "Inside key" to "clipped", "Outside key" to "spill"),
      selectedIndex = settings.effectArea,
      theme = theme,
      onSelect = { index -> onUpdate { it.copy(effectArea = index) } },
      showCaption = true,
    )
    Text(
      text = "Effects draw around the key by default. Choose Inside to clip them to the keycap, or Outside to let rings, sparks and bubbles spill onto the canvas.",
      color = Color.White.copy(alpha = 0.42f),
      fontSize = 10.5.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(top = 6.dp),
    )
    GroupLabel("FX INTENSITY & MOTION")
    SegmentedControl(
      options = listOf("Subtle" to "soft", "Balanced" to "lively", "Full" to "max"),
      selectedIndex = settings.animationLevel,
      theme = theme,
      onSelect = { index -> onUpdate { it.copy(animationLevel = index) } },
      showCaption = true,
    )
    Text(
      text = "Intensity also scales background animations and press feedback so low-end phones stay smooth.",
      color = Color.White.copy(alpha = 0.42f),
      fontSize = 10.5.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(top = 6.dp),
    )
  }
}

// ---- Studio tab: Backdrop -----------------------------------------------------------------------

@Composable
private fun BackdropTab(settings: SettingsState, kbTheme: GbTheme, theme: GbTheme, onUpdate: ((SettingsState) -> SettingsState) -> Unit) {
  val context = LocalContext.current
  val imagePicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        onUpdate { it.copy(wallpaperUri = uri.toString(), backgroundKind = 1) }
      }
    }
  val videoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        onUpdate { it.copy(videoUri = uri.toString(), backgroundKind = 2) }
      }
    }
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.EXPAND,
      title = "Backdrop",
      subtitle = "AMOLED black, your own photo, a looping muted video, and ${BG_ANIM_NAMES.size - 1} ambient animations layered behind the keys.",
      theme = theme,
    )
    GroupLabel("CANVAS")
    SegmentedControl(
      options = listOf("Black" to "AMOLED", "Image" to "photo", "Video" to "loop"),
      selectedIndex = settings.backgroundKind,
      theme = theme,
      onSelect = { index ->
        when (index) {
          1 -> if (settings.wallpaperUri == null) imagePicker.launch(arrayOf("image/*")) else onUpdate { it.copy(backgroundKind = 1) }
          2 -> if (settings.videoUri == null) videoPicker.launch(arrayOf("video/*")) else onUpdate { it.copy(backgroundKind = 2) }
          else -> onUpdate { it.copy(backgroundKind = 0) }
        }
      },
      showCaption = true,
    )
    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      GlassButton(
        text = if (settings.wallpaperUri == null) "Pick image" else "Change image",
        icon = GbIcon.PALETTE,
        primary = settings.backgroundKind == 1,
        theme = theme,
        onClick = { imagePicker.launch(arrayOf("image/*")) },
        modifier = Modifier.weight(1f),
        height = 38,
      )
      GlassButton(
        text = if (settings.videoUri == null) "Pick video" else "Change video",
        icon = GbIcon.KEYCAP,
        primary = settings.backgroundKind == 2,
        theme = theme,
        onClick = { videoPicker.launch(arrayOf("video/*")) },
        modifier = Modifier.weight(1f),
        height = 38,
      )
    }
    if (settings.wallpaperUri != null || settings.videoUri != null) {
      Row(modifier = Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Image ${if (settings.wallpaperUri != null) "ready" else "not set"} · Video ${if (settings.videoUri != null) "ready" else "not set"} · stored offline on this phone",
          color = Color.White.copy(alpha = 0.46f),
          fontSize = 10.sp,
          lineHeight = 14.sp,
          fontFamily = Sans,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "Clear",
          color = theme.accent,
          fontSize = 10.5.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = Sans,
          modifier =
            Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                onUpdate { it.copy(wallpaperUri = null, videoUri = null, backgroundKind = 0) }
              }
              .padding(horizontal = 6.dp, vertical = 4.dp),
        )
      }
    }
    SettingsSlider(
      label = "Backdrop dim / legibility scrim",
      valueText = "${settings.bgDim}%",
      value = settings.bgDim.toFloat(),
      valueRange = 0f..85f,
      theme = theme,
      onChange = { v -> onUpdate { it.copy(bgDim = v.roundToInt()) } },
    )
    GroupLabel("BACKGROUND ANIMATION")
    Text(
      text = "The selected tile animates below; the rest show a still frame. Tap one to apply it instantly.",
      color = Color.White.copy(alpha = 0.46f),
      fontSize = 10.5.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(bottom = 7.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      BG_ANIM_NAMES.indices.toList().chunked(3).forEach { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          row.forEach { index ->
            val selected = index == settings.bgAnimation
            Column(
              modifier =
                Modifier
                  .weight(1f)
                  .glassCard(theme, radiusDp = 16f, glassAlpha = 0.5f, selected = selected, accentEdge = selected)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    onUpdate { it.copy(bgAnimation = index) }
                  }
                  .padding(5.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(kbTheme.canvas),
              ) {
                AnimatedBackdropPreview(index, kbTheme, Modifier.matchParentSize(), animate = selected)
                if (index == 0) {
                  Canvas(Modifier.matchParentSize().padding(12.dp)) {
                    val cols = 4
                    val rows = 2
                    val gap = 4.dp.toPx()
                    val kw = (size.width - gap * (cols - 1)) / cols
                    val kh = (size.height - gap * (rows - 1)) / rows
                    for (r in 0 until rows) {
                      for (c in 0 until cols) {
                        drawRoundRect(
                          color = if (c == 0 && r == 1) kbTheme.accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.12f),
                          topLeft = Offset(c * (kw + gap), r * (kh + gap)),
                          size = Size(kw, kh),
                          cornerRadius = CornerRadius(3.dp.toPx()),
                        )
                      }
                    }
                  }
                }
                if (selected) {
                  Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(17.dp).clip(CircleShape).background(theme.accent),
                    contentAlignment = Alignment.Center,
                  ) {
                    GbIconView(GbIcon.CHECK, Color(0xFF021018), Modifier.size(10.dp), strokeScale = 1.35f)
                  }
                }
              }
              Spacer(Modifier.height(5.dp))
              Text(
                text = BG_ANIM_NAMES[index],
                color = if (selected) theme.accent else Color.White.copy(alpha = 0.82f),
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = Sans,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
              )
            }
          }
          repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
      }
    }
  }
}

// ---- Studio tab: Sound --------------------------------------------------------------------------

@Composable
private fun SoundTab(
  settings: SettingsState,
  kbTheme: GbTheme,
  theme: GbTheme,
  onUpdate: ((SettingsState) -> SettingsState) -> Unit,
  onPlayPack: (Int) -> Unit,
) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.SOUND,
      title = "Sound & touch",
      subtitle = "Choose a switch recording or a sound effect. All packs work offline.",
      theme = theme,
    )
    ToggleRow(
      title = "Key sounds",
      description = "Play a sound when you tap a key. System follows the theme.",
      checked = settings.sound,
      theme = theme,
    ) { checked -> onUpdate { it.copy(sound = checked) } }
    ToggleRow(title = "Haptic feedback", description = "Gentle vibration tick on every key press.", checked = settings.haptics, theme = theme) { checked ->
      onUpdate { it.copy(haptics = checked) }
    }
    ToggleRow(
      title = "Key popups",
      description = "Show a magnified glass bubble above the key while pressing.",
      checked = settings.keyPopups,
      theme = theme,
    ) { checked -> onUpdate { it.copy(keyPopups = checked) } }

    GroupLabel("SOUND PACKS · ${KeySoundPlayer.PACK_COUNT}")
    Text(
      text = "Tap a pack to hear it and turn on key sounds.",
      color = Color.White.copy(alpha = 0.46f),
      fontSize = 10.5.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(bottom = 8.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      KeySoundPlayer.PACKS.chunked(2).forEach { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          row.forEach { pack ->
            val selected = settings.soundPack == pack.id
            Row(
              modifier =
                Modifier
                  .weight(1f)
                  .height(52.dp)
                  .glassCard(theme, radiusDp = 16f, glassAlpha = 0.5f, selected = selected && settings.sound, accentEdge = selected && settings.sound)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    onUpdate { it.copy(soundPack = pack.id, sound = true) }
                    onPlayPack(pack.id)
                  }
                  .padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                      if (selected) Brush.linearGradient(listOf(theme.accent, theme.accent2))
                      else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.05f)))
                    ),
                contentAlignment = Alignment.Center,
              ) {
                GbIconView(GbIcon.SOUND, if (selected) Color(0xFF021018) else theme.accent, Modifier.size(13.dp))
              }
              Spacer(Modifier.width(8.dp))
              Column(Modifier.weight(1f)) {
                Text(
                  text = pack.name,
                  color = if (selected) Color.White else Color.White.copy(alpha = 0.86f),
                  fontSize = 11.5.sp,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                  fontFamily = Sans,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = pack.note,
                  color = Color.White.copy(alpha = 0.46f),
                  fontSize = 9.sp,
                  fontFamily = Sans,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (selected) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(theme.accent))
              }
            }
          }
          if (row.size == 1) Spacer(Modifier.weight(1f))
        }
      }
    }
    Text(
      text = "Switch sounds are real recordings from casper.tw/sound-effects/keyboard-typing (free to use), shipped offline inside the app. Playing them never touches the network.",
      color = Color.White.copy(alpha = 0.42f),
      fontSize = 10.sp,
      lineHeight = 14.5.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(top = 8.dp),
    )
  }
}

// ---- Studio tab: Typing & behaviour -------------------------------------------------------------

@Composable
private fun TypingTab(settings: SettingsState, theme: GbTheme, onUpdate: ((SettingsState) -> SettingsState) -> Unit) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.ONE_HAND,
      title = "Typing & behaviour",
      subtitle = "One-handed layout, the suggestion strip, emoji key, offline prediction and privacy switches.",
      theme = theme,
    )
    GroupLabel("LANGUAGE")
    ChoicePills(
      options = Languages.ALL.map { "${it.name} · ${it.nativeName}" },
      selectedIndex = settings.language,
      theme = theme,
      onSelect = { index -> onUpdate { it.copy(language = index) } },
    )
    Text(
      text = "Switches the keyboard layout, accents and offline suggestions. English keeps the full prediction engine; every language works with the Dictionary and Translator tools.",
      color = Color.White.copy(alpha = 0.45f),
      fontSize = 10.sp,
      lineHeight = 14.sp,
      fontFamily = Sans,
      modifier = Modifier.padding(top = 6.dp),
    )

    GroupLabel("ONE-HANDED MODE")
    SegmentedControl(
      options = listOf("Off" to "full width", "Left" to "compact", "Right" to "compact"),
      selectedIndex = settings.oneHand,
      theme = theme,
      onSelect = { index -> onUpdate { it.copy(oneHand = index) } },
      showCaption = true,
    )

    GroupLabel("SUGGESTION STRIP & EMOJI")
    ToggleRow(
      title = "Suggestion strip",
      description = "Predictions above the keys, with a hide button. When hidden, the Clip / Emoji / Tools bar is hidden too — only a small expand icon remains at the bottom.",
      checked = settings.showSuggestionStrip,
      theme = theme,
    ) { checked -> onUpdate { it.copy(showSuggestionStrip = checked) } }
    ToggleRow(
      title = "Emoji key",
      description = "Adds a dedicated Emoji key to the bottom row beside the space bar.",
      checked = settings.emojiKey,
      theme = theme,
    ) { checked -> onUpdate { it.copy(emojiKey = checked) } }

    GroupLabel("TYPING INTELLIGENCE")
    ToggleRow("Offline suggestions", "Word predictions from the bundled dictionary and your learned words.", settings.suggestions, theme) { checked ->
      onUpdate { it.copy(suggestions = checked) }
    }
    ToggleRow("Auto-correct typos", "Fix common misspellings and transpositions when you press space.", settings.autoCorrect, theme) { checked ->
      onUpdate { it.copy(autoCorrect = checked) }
    }
    ToggleRow("Auto-capitalise", "Start sentences with a capital letter.", settings.autoCapitalize, theme) { checked ->
      onUpdate { it.copy(autoCapitalize = checked) }
    }
    ToggleRow("Double-space period", "Press space twice to insert a period and a space.", settings.doubleSpacePeriod, theme) { checked ->
      onUpdate { it.copy(doubleSpacePeriod = checked) }
    }

    GroupLabel("PRIVACY")
    ToggleRow("Clipboard history", "Remember copied text and screenshots in the local clipboard vault while the keyboard is visible.", settings.clipboardHistory, theme) { checked ->
      onUpdate { it.copy(clipboardHistory = checked) }
    }
    ToggleRow("Incognito mode", "Pause suggestions, shortcuts and learning until you turn it off.", settings.incognito, theme) { checked ->
      onUpdate { it.copy(incognito = checked) }
    }
  }
}

// ---- Studio tab: Shortcuts ----------------------------------------------------------------------

@Composable
private fun ShortcutsTab(snippets: List<Snippet>, theme: GbTheme, onAdd: (String, String) -> String?, onDelete: (String) -> Unit) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.CLIPBOARD,
      title = "Shortcuts & text expansion",
      subtitle = "Type a trigger then press space, or tap it in the keyboard's Tools panel. Everything stays on this phone.",
      theme = theme,
    )
    Spacer(Modifier.height(14.dp))
    ShortcutsBody(snippets, theme, onAdd, onDelete)
  }
}

@Composable
private fun ShortcutsBody(snippets: List<Snippet>, theme: GbTheme, onAdd: (String, String) -> String?, onDelete: (String) -> Unit) {
  var trigger by remember { mutableStateOf("") }
  var expansion by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var feedbackIsError by remember { mutableStateOf(false) }

  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
    GlassInput(
      value = trigger,
      onValueChange = { value ->
        trigger = value.lowercase().filter { it.isLetterOrDigit() && it.code < 128 }.take(14)
        feedback = null
      },
      placeholder = "trigger",
      theme = theme,
      modifier = Modifier.weight(0.9f),
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
    )
    GlassInput(
      value = expansion,
      onValueChange = { value ->
        expansion = value.take(280)
        feedback = null
      },
      placeholder = "expansion text",
      theme = theme,
      modifier = Modifier.weight(1.9f),
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
    )
  }
  Spacer(Modifier.height(8.dp))
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(
      text = "e.g. trigger \"addr\" → your address",
      color = Color.White.copy(alpha = 0.42f),
      fontSize = 10.5.sp,
      fontFamily = Sans,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    GlassButton(
      text = "Add shortcut",
      icon = GbIcon.CHECK,
      primary = trigger.isNotBlank() && expansion.isNotBlank(),
      theme = theme,
      height = 38,
      onClick = {
        val error = onAdd(trigger, expansion)
        if (error == null) {
          val added = trigger.lowercase()
          trigger = ""
          expansion = ""
          feedback = "Saved \"$added\" — try it in the preview."
          feedbackIsError = false
        } else {
          feedback = error
          feedbackIsError = true
        }
      },
      modifier = Modifier.widthIn(min = 128.dp),
    )
  }
  feedback?.let { message ->
    Spacer(Modifier.height(6.dp))
    Text(
      text = message,
      color = if (feedbackIsError) Color(0xFFFF8FA3) else theme.accent,
      fontSize = 11.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
    )
  }

  Spacer(Modifier.height(12.dp))
  if (snippets.isEmpty()) {
    Text(
      text = "No shortcuts yet — add your first one above.",
      color = Color.White.copy(alpha = 0.5f),
      fontSize = 12.sp,
      fontFamily = Sans,
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
      textAlign = TextAlign.Center,
    )
  } else {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      snippets.forEach { snippet ->
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .glassCard(theme, radiusDp = 15f, glassAlpha = 0.45f)
              .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier
                .height(26.dp)
                .glassCard(theme, radiusDp = 10f, glassAlpha = 0.7f, selected = true, accentEdge = true)
                .padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = snippet.trigger, color = theme.accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, maxLines = 1)
          }
          Spacer(Modifier.width(9.dp))
          Text(
            text = snippet.expansion.replace('\n', ' '),
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 12.5.sp,
            fontFamily = Sans,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(6.dp))
          Box(
            modifier =
              Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = {
                    onDelete(snippet.trigger)
                    feedback = "Removed \"${snippet.trigger}\"."
                    feedbackIsError = false
                  },
                ),
            contentAlignment = Alignment.Center,
          ) {
            GbIconView(GbIcon.TRASH, Color.White.copy(alpha = 0.62f), Modifier.size(15.dp))
          }
        }
      }
    }
  }
}

// ---- Studio tab: Privacy & about ----------------------------------------------------------------

@Composable
private fun PrivacyTab(
  theme: GbTheme,
  clipCount: Int,
  learnedCount: Int,
  onClearWords: () -> Unit,
  onClearClips: () -> Unit,
) {
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.SHIELD,
      title = "Private by design",
      subtitle = "Typing never leaves your phone. Network access exists only for GitHub updates.",
      theme = theme,
    )
    Spacer(Modifier.height(12.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      StatTile("0", "ads or trackers", theme, Modifier.weight(1f))
      StatTile("$clipCount", "clips on device", theme, Modifier.weight(1f))
      StatTile("$learnedCount", "learned words", theme, Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      StatTile("100%", "typing on-device", theme, Modifier.weight(1f))
      StatTile("0 KB", "typing uploaded", theme, Modifier.weight(1f))
      StatTile("1", "update host (GitHub)", theme, Modifier.weight(1f))
    }
    Spacer(Modifier.height(14.dp))
    PrivacyPoint("Glassboard checks GitHub Releases for updates. The GIF and sticker panel connects to GIPHY for trending media and sends the search terms you enter in that panel to GIPHY.")
    PrivacyPoint("Updates are fetched only from github.com/aaryaninvincible/Glassboard over HTTPS, and an APK is refused unless its signature matches Glassboard's pinned release certificate.")
    PrivacyPoint("REQUEST_INSTALL_PACKAGES lets Glassboard hand a verified update to Android's installer; Android asks you to allow unknown app sources the first time.")
    PrivacyPoint("Dictionary, suggestions, typo fixes, next-word predictions, emoji, snippets, sounds, themes and clipboard history all live on this phone.")
    PrivacyPoint("Clipboard capture runs only while the keyboard is visible. It pauses in password fields and incognito mode, and ignores clips that apps mark as sensitive.")
    PrivacyPoint("Screenshots you copy are saved only in Glassboard's private app storage and never leave the phone. Attaching one shares just that single image with the app you are typing in.")
    PrivacyPoint("Passwords and incognito typing are never learned, suggested, saved to the vault or sent anywhere.")
    PrivacyPoint("Backups are disabled for Glassboard (allowBackup=false), so local data is not copied to cloud backup.")
    PrivacyPoint("Release builds are signed, shrunk and obfuscated with R8, and verify their signing certificate at startup so tampered or repackaged copies refuse to run.")

    if (learnedCount > 0 || clipCount > 0) {
      Spacer(Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (clipCount > 0) {
          GlassButton(
            text = "Clear unpinned clips",
            icon = GbIcon.TRASH,
            primary = false,
            theme = theme,
            onClick = onClearClips,
            modifier = Modifier.weight(1f),
            height = 38,
          )
        }
        if (learnedCount > 0) {
          GlassButton(
            text = "Clear learned words",
            icon = GbIcon.TRASH,
            primary = false,
            theme = theme,
            onClick = onClearWords,
            modifier = Modifier.weight(1f),
            height = 38,
          )
        }
      }
    }
  }
}

@Composable
private fun StatTile(value: String, label: String, theme: GbTheme, modifier: Modifier = Modifier) {
  Column(
    modifier =
      modifier
        .glassCard(theme, radiusDp = 14f, glassAlpha = 0.42f)
        .padding(horizontal = 8.dp, vertical = 9.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(text = value, color = theme.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = Sans, maxLines = 1)
    Text(
      text = label,
      color = Color.White.copy(alpha = 0.5f),
      fontSize = 9.5.sp,
      lineHeight = 12.sp,
      textAlign = TextAlign.Center,
      fontFamily = Sans,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun PrivacyPoint(text: String) {
  Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
    Box(modifier = Modifier.padding(top = 6.dp).size(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.45f)))
    Spacer(Modifier.width(9.dp))
    Text(text = text, color = Color.White.copy(alpha = 0.72f), fontSize = 12.5.sp, lineHeight = 18.sp, fontFamily = Sans)
  }
}

@Composable
private fun AboutTab(theme: GbTheme, onBack: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    CreditCard(theme)
    AboutUpdateCard(theme)
    GlassSection(theme) {
      SectionHeading(
        icon = GbIcon.DROP,
        title = "About Glassboard",
        subtitle = "A native, offline-first Android keyboard drawn entirely with Jetpack Compose canvas.",
        theme = theme,
      )
      Spacer(Modifier.height(10.dp))
      AboutRow("Version", APP_VERSION, theme)
      AboutRow("Package", "com.aaryaninvincible.glassboard", theme)
      AboutRow("Built with", "Kotlin · Jetpack Compose · Canvas", theme)
      AboutRow("Permissions", "GitHub updates, GIPHY media and Android installer handoff", theme)
      AboutRow("Updates", "GitHub Releases · APK signature verified before install", theme)
      AboutRow("Themes", "${GbTheme.ALL.size} palettes incl. RGB, Keycap, Custom and Harry Potter houses", theme)
      AboutRow("Press FX", "${FX_NAMES.size - 1} effects · inside / outside / both", theme)
      AboutRow("Backdrops", "${BG_ANIM_NAMES.size - 1} ambient animations + photo / video", theme)
      AboutRow("Sound packs", "${KeySoundPlayer.PACK_COUNT} packs · recordings and effects", theme)
      AboutRow("Attribution", "Switch samples from casper.tw/sound-effects/keyboard-typing (free to use)", theme)
      Spacer(Modifier.height(8.dp))
      GlassButton(
        text = "Back to overview",
        icon = GbIcon.ARROW_LEFT,
        primary = false,
        theme = theme,
        onClick = onBack,
        modifier = Modifier.fillMaxWidth(),
        height = 40,
      )
    }
  }
}

@Composable
private fun AboutUpdateCard(theme: GbTheme) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  val state by UpdateManager.state.collectAsState()
  val version = state.info?.versionName
  val available = state.hasUpdate && version != null
  val checking = state.phase == UpdatePhase.CHECKING
  val busy = checking || state.phase == UpdatePhase.DOWNLOADING || state.phase == UpdatePhase.VERIFYING
  val subtitle =
    when {
      available && state.phase == UpdatePhase.DOWNLOADING ->
        if (state.progress in 0..100) "Downloading v$version… ${state.progress}%" else "Downloading v$version…"
      available && state.phase == UpdatePhase.VERIFYING -> "Verifying v$version signature…"
      available && state.phase == UpdatePhase.READY_TO_INSTALL -> "v$version verified · installer opened"
      available && state.phase == UpdatePhase.NEEDS_PERMISSION -> "Allow installs from Glassboard to continue"
      available && state.phase == UpdatePhase.ERROR -> state.message ?: "Update v$version failed. Try again."
      available -> "v$version is available on GitHub · you're on v$APP_VERSION"
      checking -> "Checking GitHub for the latest release…"
      state.phase == UpdatePhase.ERROR -> state.message ?: "Couldn't check GitHub. Try again."
      state.phase == UpdatePhase.UP_TO_DATE -> state.message ?: "You're on the latest release (v$APP_VERSION)."
      else -> "Glassboard checks github.com/aaryaninvincible/Glassboard for new signed releases."
    }
  GlassSection(theme) {
    SectionHeading(
      icon = GbIcon.UPDATE,
      title = if (available) "Update available" else "Software updates",
      subtitle = subtitle,
      theme = theme,
    )
    if (available) {
      Spacer(Modifier.height(10.dp))
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White.copy(alpha = 0.1f))
      ) {
        if (state.phase == UpdatePhase.DOWNLOADING && state.progress in 0..100) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(state.progress / 100f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(theme.accent)
          )
        }
      }
    }
    Spacer(Modifier.height(12.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      GlassButton(
        text = if (checking) "Checking…" else "Check for updates",
        icon = GbIcon.UPDATE,
        primary = available,
        enabled = !busy,
        theme = theme,
        onClick = { UpdateManager.checkNow(context) },
        modifier = Modifier.weight(1f),
        height = 40,
      )
      if (available && version != null) {
        GlassButton(
          text =
            when (state.phase) {
              UpdatePhase.READY_TO_INSTALL -> "Installer"
              UpdatePhase.ERROR -> "Retry"
              else -> "Update"
            },
          icon = if (state.phase == UpdatePhase.READY_TO_INSTALL) GbIcon.CHECK else GbIcon.UPDATE,
          primary = false,
          enabled = !busy,
          theme = theme,
          onClick = { UpdateManager.startUpdate(context) },
          modifier = Modifier.weight(1f),
          height = 40,
        )
      } else if (state.info != null) {
        GlassButton(
          text = "Release notes",
          icon = GbIcon.ENTER,
          primary = false,
          theme = theme,
          onClick = { runCatching { uriHandler.openUri(UpdateManager.state.value.info?.releaseUrl ?: "https://github.com/aaryaninvincible/Glassboard/releases") } },
          modifier = Modifier.weight(1f),
          height = 40,
        )
      }
    }
  }
}

@Composable
private fun AboutRow(label: String, value: String, theme: GbTheme) {
  Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
    Text(
      text = label,
      color = Color.White.copy(alpha = 0.46f),
      fontSize = 11.sp,
      fontFamily = Sans,
      modifier = Modifier.width(92.dp),
    )
    Text(
      text = value,
      color = Color.White.copy(alpha = 0.88f),
      fontSize = 11.5.sp,
      lineHeight = 16.sp,
      fontWeight = FontWeight.Medium,
      fontFamily = Sans,
      modifier = Modifier.weight(1f),
    )
  }
}

// ---- Shared home primitives ---------------------------------------------------------------------

private fun argb(hex: Long): Int = hex.toInt()

private val ACCENT_SWATCHES =
  listOf(
    argb(0xFF62E8FF), argb(0xFF3B82F6), argb(0xFF8B5CF6), argb(0xFFD0A2FF),
    argb(0xFFF472B6), argb(0xFFFF4FD8), argb(0xFFFF5A6E), argb(0xFFFF8A3D),
    argb(0xFFF6C453), argb(0xFF3DFF88), argb(0xFF34D399), argb(0xFF69F5D6),
    argb(0xFFE6F4FF), argb(0xFF94A3B8), argb(0xFF22D3EE), argb(0xFFFFFFFF),
  )

private val CANVAS_SWATCHES =
  listOf(
    argb(0xFF000000), argb(0xFF05070C), argb(0xFF03101F), argb(0xFF0B0518),
    argb(0xFF10041A), argb(0xFF101418), argb(0xFF06140D), argb(0xFF1A0F08),
    argb(0xFF111827), argb(0xFFF4F8FF), argb(0xFFF8FAFC), argb(0xFFFFF5FA),
    argb(0xFFF2FBF7), argb(0xFFEDE9FE), argb(0xFFE0F2FE), argb(0xFFFEF3C7),
  )

@Composable
private fun GroupLabel(text: String) {
  Text(
    text = text,
    color = Color.White.copy(alpha = 0.46f),
    fontSize = 9.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 1.5.sp,
    fontFamily = Sans,
    modifier = Modifier.padding(top = 12.dp, bottom = 7.dp),
  )
}

@Composable
private fun SettingsSlider(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  theme: GbTheme,
  onChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(text = label, color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = Sans, modifier = Modifier.weight(1f))
      Text(text = valueText, color = theme.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
    }
    Slider(
      value = value,
      onValueChange = onChange,
      valueRange = valueRange,
      modifier = Modifier.fillMaxWidth().height(34.dp),
      colors =
        SliderDefaults.colors(
          thumbColor = theme.accent,
          activeTrackColor = theme.accent,
          inactiveTrackColor = Color.White.copy(alpha = 0.14f),
          activeTickColor = Color.Transparent,
          inactiveTickColor = Color.Transparent,
        ),
    )
  }
}

@Composable
private fun SegmentedControl(
  options: List<Pair<String, String>>,
  selectedIndex: Int,
  theme: GbTheme,
  onSelect: (Int) -> Unit,
  showCaption: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth().glassCard(theme, radiusDp = 15f, glassAlpha = 0.45f).padding(3.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEachIndexed { index, (title, caption) ->
      val selected = index == selectedIndex
      Box(
        modifier =
          Modifier
            .weight(1f)
            .height(if (showCaption) 44.dp else 36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              if (selected) Brush.verticalGradient(listOf(theme.accent, theme.accent2))
              else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(index) },
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
          Text(
            text = title,
            color = if (selected) Color(0xFF021018) else Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontFamily = Sans,
            maxLines = 1,
          )
          if (showCaption && caption.isNotEmpty()) {
            Text(
              text = caption,
              color = if (selected) Color(0xFF021018).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.42f),
              fontSize = 8.5.sp,
              fontFamily = Sans,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

/** Horizontally scrolling pill selector for lists that are too long for one row of equal segments. */
@Composable
private fun ChoicePills(
  options: List<String>,
  selectedIndex: Int,
  theme: GbTheme,
  onSelect: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    options.forEachIndexed { index, title ->
      val selected = index == selectedIndex
      Box(
        modifier =
          Modifier
            .height(32.dp)
            .glassCard(theme, radiusDp = 16f, glassAlpha = 0.52f, selected = selected, accentEdge = selected)
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(index) }
            .padding(horizontal = 13.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = title,
          color = if (selected) theme.accent else Color.White.copy(alpha = 0.78f),
          fontSize = 11.5.sp,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          fontFamily = Sans,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun ToggleRow(
  title: String,
  description: String,
  checked: Boolean,
  theme: GbTheme,
  onChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth()
      .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
      .heightIn(min = 56.dp).padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f)) {
      Text(text = title, color = Color.White.copy(alpha = 0.92f), fontSize = 13.5.sp, fontWeight = FontWeight.Medium, fontFamily = Sans)
      Text(text = description, color = Color.White.copy(alpha = 0.48f), fontSize = 11.sp, lineHeight = 15.sp, fontFamily = Sans)
    }
    Spacer(Modifier.width(10.dp))
    Switch(
      checked = checked,
      onCheckedChange = null,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color(0xFF021018),
          checkedTrackColor = theme.accent,
          checkedBorderColor = theme.accent,
          uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
          uncheckedTrackColor = Color.White.copy(alpha = 0.10f),
          uncheckedBorderColor = Color.White.copy(alpha = 0.24f),
        ),
    )
  }
}

@Composable
private fun ThemeTile(
  candidate: GbTheme,
  selected: Boolean,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      modifier
        .glassCard(theme, radiusDp = 16f, glassAlpha = 0.55f, selected = selected, accentEdge = selected)
        .clip(RoundedCornerShape(16.dp))
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
        .padding(6.dp),
  ) {
    // Miniature keycap scene so each palette is recognisable at a glance.
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(46.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(Brush.linearGradient(listOf(candidate.canvas, candidate.deep, candidate.accent.copy(alpha = 0.30f)))),
    ) {
      if (candidate.interactive) com.aaryaninvincible.glassboard.ui.keyboard.LakePanel(candidate)
      Row(
        modifier = Modifier.align(Alignment.BottomCenter).padding(start = 6.dp, end = 6.dp, bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        listOf(0.72f, 1f, 0.72f).forEachIndexed { index, height ->
          val kShape = RoundedCornerShape(4.5.dp)
          if (candidate.isMechanical) {
            val amberKey = index == 1
            Box(
              modifier =
                Modifier
                  .width(17.dp)
                  .height((17 * height).dp)
                  .clip(kShape)
                  .background(
                    Brush.verticalGradient(
                      if (amberKey) listOf(Color(0xFFFFD08A), candidate.accent, Color(0xFF7E2C10))
                      else listOf(Color(0xFF4A5260), Color(0xFF282E39), Color(0xFF0E1117))
                    )
                  )
                  .border(1.dp, Color.White.copy(alpha = 0.16f), kShape)
                  .padding(2.5.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                      Brush.verticalGradient(
                        if (amberKey) listOf(Color(0xFFFFE0AE), candidate.accent, candidate.accent3)
                        else listOf(Color(0xFF454C5A), Color(0xFF1B2029))
                      )
                    ),
              )
            }
          } else {
            Box(
              modifier =
                Modifier
                  .width(17.dp)
                  .height((17 * height).dp)
                  .clip(kShape)
                  .background(
                    if (index == 1 && candidate.isRgb) {
                      Brush.linearGradient(listOf(candidate.accent, candidate.accent2, candidate.accent3))
                    } else {
                      Brush.verticalGradient(
                        if (candidate.isLight) listOf(Color.White, Color.White.copy(alpha = 0.78f))
                        else listOf(candidate.keyTint.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.35f))
                      )
                    }
                  )
                  .border(1.dp, candidate.keyTint.copy(alpha = if (candidate.isLight) 0.25f else 0.42f), kShape),
            )
          }
        }
      }
      Box(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .padding(6.dp)
            .size(7.dp)
            .clip(CircleShape)
            .background(candidate.accent),
      )
      if (selected) {
        Box(
          modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(15.dp).clip(CircleShape).background(candidate.accent),
          contentAlignment = Alignment.Center,
        ) {
          GbIconView(GbIcon.CHECK, candidate.canvas, Modifier.size(9.dp), strokeScale = 1.4f)
        }
      }
    }
    Spacer(Modifier.height(5.dp))
    Text(
      text = candidate.title,
      color = if (selected) Color.White else Color.White.copy(alpha = 0.86f),
      fontSize = if (candidate.isWizard) 14.sp else 12.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
      fontFamily = if (candidate.isWizard) GbFonts.Magic else Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 2.dp),
    )
    Text(
      text = candidate.note,
      color = Color.White.copy(alpha = 0.66f),
      fontSize = 10.sp,
      lineHeight = 13.sp,
      fontFamily = Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 1.dp),
    )
  }
}

@Composable
private fun ColorPaletteRow(
  label: String,
  colors: List<Int>,
  selected: Int,
  theme: GbTheme,
  onPick: (Int) -> Unit,
) {
  Column(modifier = Modifier.padding(bottom = 8.dp)) {
    Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = Sans)
    Spacer(Modifier.height(5.dp))
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      colors.forEach { color ->
        val isSelected = color == selected
        Box(
          modifier =
            Modifier
              .size(31.dp)
              .clip(CircleShape)
              .background(Color(color))
              .border(if (isSelected) 2.dp else 1.dp, if (isSelected) Color.White else Color.White.copy(alpha = 0.20f), CircleShape)
              .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onPick(color) },
        )
      }
    }
  }
}

@Composable
private fun CreditCard(theme: GbTheme) {
  val uriHandler = LocalUriHandler.current
  GlassSection(theme) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier
            .size(48.dp)
            .glassCard(theme, radiusDp = 16f, glassAlpha = 0.65f, selected = true, accentEdge = true),
        contentAlignment = Alignment.Center,
      ) {
        GlassDropLogo(34.dp, theme)
      }
      Spacer(Modifier.width(12.dp))
      Column(Modifier.weight(1f)) {
        Text(text = "DESIGNED & DEVELOPED BY", color = Color.White.copy(alpha = 0.45f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, fontFamily = Sans)
        Spacer(Modifier.height(3.dp))
        Text(text = "aaryaninvincible", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp, fontFamily = Sans)
      }
    }
    Spacer(Modifier.height(14.dp))
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .glassCard(theme, radiusDp = 16f, glassAlpha = 0.45f)
          .clip(RoundedCornerShape(16.dp))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { runCatching { uriHandler.openUri(PORTFOLIO_URL) } },
          )
          .padding(horizontal = 12.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GbIconView(GbIcon.GLOBE, theme.accent, Modifier.size(18.dp))
      Spacer(Modifier.width(10.dp))
      Column(Modifier.weight(1f)) {
        Text(text = "Portfolio", color = Color.White.copy(alpha = 0.52f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, fontFamily = Sans)
        Text(
          text = PORTFOLIO_LABEL,
          color = theme.accent,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.SemiBold,
          fontFamily = Sans,
          textDecoration = TextDecoration.Underline,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(6.dp))
      GbIconView(GbIcon.ENTER, theme.accent.copy(alpha = 0.8f), Modifier.size(16.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(
      text = "The link opens in your external browser. Glassboard itself only contacts GitHub, and only to check for and download app updates.",
      color = Color.White.copy(alpha = 0.42f),
      fontSize = 10.5.sp,
      lineHeight = 15.sp,
      fontFamily = Sans,
    )
  }
}

@Composable
private fun GlassSection(theme: GbTheme, content: @Composable () -> Unit) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .glassCard(theme, radiusDp = 26f, glassAlpha = 0.72f)
        .padding(16.dp),
  ) {
    content()
  }
}

@Composable
private fun SectionHeading(icon: GbIcon, title: String, subtitle: String, theme: GbTheme) {
  Row(verticalAlignment = Alignment.Top) {
    Box(
      modifier =
        Modifier
          .size(34.dp)
          .glassCard(theme, radiusDp = 12f, glassAlpha = 0.6f, selected = true, accentEdge = true),
      contentAlignment = Alignment.Center,
    ) {
      GbIconView(icon, theme.accent, Modifier.size(18.dp))
    }
    Spacer(Modifier.width(10.dp))
    Column(Modifier.weight(1f)) {
      Text(text = title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp, fontFamily = Sans)
      Spacer(Modifier.height(2.dp))
      Text(text = subtitle, color = Color.White.copy(alpha = 0.54f), fontSize = 12.sp, lineHeight = 17.sp, fontFamily = Sans)
    }
  }
}

@Composable
private fun GlassButton(
  text: String,
  icon: GbIcon,
  primary: Boolean,
  theme: GbTheme,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  height: Int = 44,
  enabled: Boolean = true,
) {
  val shape = RoundedCornerShape(15.dp)
  val dim = if (enabled) 1f else 0.4f
  Row(
    modifier =
      modifier
        .height(height.dp)
        .clip(shape)
        .then(
          if (primary) {
            val fill =
              if (theme.isNothing) Brush.horizontalGradient(listOf(Color.White, Color(0xFFD6D6D6)))
              else Brush.horizontalGradient(listOf(theme.accent, theme.accent2, theme.accent3))
            Modifier.background(fill).border(1.dp, Color.White.copy(alpha = 0.35f * dim), shape)
          } else {
            Modifier.background(Color(0xFF070707).copy(alpha = 0.9f)).border(1.dp, theme.accent.copy(alpha = 0.32f * dim), shape)
          }
        )
        .clickable(enabled = enabled, interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
        .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (icon != GbIcon.NONE) {
      GbIconView(
        icon = icon,
        tint = (if (primary) Color(0xFF021018) else theme.accent).copy(alpha = dim),
        modifier = Modifier.size(15.dp),
        strokeScale = 1.05f,
      )
      Spacer(Modifier.width(7.dp))
    }
    Text(
      text = text,
      color = if (primary) Color(0xFF021018).copy(alpha = dim) else Color.White.copy(alpha = 0.92f * dim),
      fontSize = 12.5.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = Sans,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun GlassInput(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  theme: GbTheme,
  modifier: Modifier = Modifier,
  singleLine: Boolean = true,
  maxLines: Int = if (singleLine) 1 else 4,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  textSize: Float = 13f,
) {
  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    singleLine = singleLine,
    maxLines = maxLines,
    keyboardOptions = keyboardOptions,
    textStyle =
      TextStyle(
        color = Color.White.copy(alpha = 0.94f),
        fontSize = textSize.sp,
        lineHeight = (textSize + 6f).sp,
        fontFamily = Sans,
        fontWeight = FontWeight.Normal,
      ),
    cursorBrush = SolidColor(theme.accent),
    decorationBox = { innerTextField ->
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .glassCard(theme, radiusDp = 14f, glassAlpha = 0.55f)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
      ) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            color = Color.White.copy(alpha = 0.36f),
            fontSize = textSize.sp,
            fontFamily = Sans,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        innerTextField()
      }
    },
  )
}
