package com.aaryaninvincible.glassboard.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aaryaninvincible.glassboard.ui.keyboard.GbIcon
import com.aaryaninvincible.glassboard.ui.keyboard.GbIconView
import com.aaryaninvincible.glassboard.ui.keyboard.glassCard
import com.aaryaninvincible.glassboard.ui.theme.GbFonts
import com.aaryaninvincible.glassboard.ui.theme.GbTheme
import com.aaryaninvincible.glassboard.update.UpdateManager
import com.aaryaninvincible.glassboard.update.UpdatePhase
import com.aaryaninvincible.glassboard.update.UpdatePolicy
import java.util.Locale

private val DialogMono = GbFonts.Mono
private val DialogDot = GbFonts.Dot

/**
 * Monochrome Nothing-style update sheet. Shows the available GitHub release, live download /
 * verification progress and lets the user install with one tap (or re-check manually).
 */
@Composable
fun UpdateDialog(onDismiss: () -> Unit) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  val state by UpdateManager.state.collectAsState()
  val theme = remember { GbTheme.NOTHING.chrome() }
  val currentVersion = remember(context) { UpdateManager.currentVersionName(context) }
  val info = state.info
  val hasUpdate = state.hasUpdate && info != null
  val updateInfo = if (hasUpdate) info else null
  val busy =
    state.phase == UpdatePhase.DOWNLOADING ||
      state.phase == UpdatePhase.VERIFYING ||
      state.phase == UpdatePhase.CHECKING
  val checking = state.phase == UpdatePhase.CHECKING

  // Returning from the install-permission settings screen should pick the update back up.
  LaunchedEffect(Unit) { UpdateManager.resumePending(context) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .glassCard(theme, radiusDp = 26f, glassAlpha = 0.94f, selected = true, accentEdge = true)
            .clip(RoundedCornerShape(26.dp))
            .padding(18.dp),
      ) {
        // ---- Header ---------------------------------------------------------------------------
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier.size(34.dp).glassCard(theme, radiusDp = 17f, glassAlpha = 0.7f, selected = updateInfo != null),
            contentAlignment = Alignment.Center,
          ) {
            GbIconView(GbIcon.UPDATE, theme.accent, Modifier.size(16.dp))
            if (updateInfo != null) {
              Box(
                modifier =
                  Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 3.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(theme.accent3)
              )
            }
          }
          Spacer(Modifier.width(10.dp))
          Column(Modifier.weight(1f)) {
            Text(
              text = "Software update",
              color = Color.White,
              fontSize = 23.sp,
              lineHeight = 25.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = DialogDot,
            )
            Text(
              text = "github.com/${UpdatePolicy.REPO}",
              color = Color.White.copy(alpha = 0.46f),
              fontSize = 9.5.sp,
              fontFamily = DialogMono,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Box(
            modifier =
              Modifier
                .size(30.dp)
                .glassCard(theme, radiusDp = 15f, glassAlpha = 0.55f)
                .clip(CircleShape)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.Center,
          ) {
            GbIconView(GbIcon.CLOSE, Color.White.copy(alpha = 0.82f), Modifier.size(11.dp), strokeScale = 1.3f)
          }
        }

        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))
        Spacer(Modifier.height(14.dp))

        if (updateInfo != null) {
          // ---- Update available ---------------------------------------------------------------
          Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
              Text(
                text = "v${updateInfo.versionName}",
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = DialogDot,
              )
              Spacer(Modifier.height(3.dp))
              Text(
                text = "You're on v$currentVersion" + if (updateInfo.apkSize > 0L) " · ${formatBytes(updateInfo.apkSize)}" else "",
                color = Color.White.copy(alpha = 0.52f),
                fontSize = 10.5.sp,
                fontFamily = DialogMono,
              )
            }
            Box(
              modifier =
                Modifier
                  .height(24.dp)
                  .glassCard(theme, radiusDp = 12f, glassAlpha = 0.6f, selected = true, accentEdge = true)
                  .padding(horizontal = 9.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "NEW RELEASE",
                color = theme.accent,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
                fontFamily = DialogMono,
              )
            }
          }

          if (updateInfo.notes.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .heightIn(max = 150.dp)
                  .glassCard(theme, radiusDp = 14f, glassAlpha = 0.4f)
                  .clip(RoundedCornerShape(14.dp))
                  .verticalScroll(rememberScrollState())
                  .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Text(
                text = "WHAT'S NEW",
                color = Color.White.copy(alpha = 0.42f),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                fontFamily = DialogMono,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = updateInfo.notes,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                fontFamily = DialogMono,
              )
            }
            Spacer(Modifier.height(7.dp))
            Text(
              text = "View release on GitHub ↗",
              color = theme.accent.copy(alpha = 0.9f),
              fontSize = 10.sp,
              fontFamily = DialogMono,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    runCatching { uriHandler.openUri(updateInfo.releaseUrl) }
                  }
                  .padding(vertical = 3.dp),
            )
          }

          Spacer(Modifier.height(12.dp))
          UpdateStatusBlock(state = state, theme = theme)
          Spacer(Modifier.height(14.dp))

          val primaryLabel =
            when (state.phase) {
              UpdatePhase.DOWNLOADING ->
                if (state.progress in 0..100) "Downloading… ${state.progress}%" else "Downloading…"
              UpdatePhase.VERIFYING -> "Verifying signature…"
              UpdatePhase.NEEDS_PERMISSION -> "Open install settings"
              UpdatePhase.READY_TO_INSTALL -> "Open installer"
              UpdatePhase.ERROR -> "Retry update"
              else -> "Update to v${updateInfo.versionName}"
            }
          DialogButton(
            text = primaryLabel,
            icon = if (state.phase == UpdatePhase.READY_TO_INSTALL) GbIcon.CHECK else GbIcon.UPDATE,
            primary = true,
            enabled = state.phase != UpdatePhase.DOWNLOADING && state.phase != UpdatePhase.VERIFYING,
            modifier = Modifier.fillMaxWidth(),
          ) { UpdateManager.startUpdate(context) }
          Spacer(Modifier.height(8.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DialogButton(
              text = if (checking) "Checking…" else "Check again",
              icon = GbIcon.EXPAND,
              primary = false,
              enabled = !busy,
              modifier = Modifier.weight(1f),
            ) { UpdateManager.checkNow(context) }
            DialogButton(
              text = "Later",
              primary = false,
              modifier = Modifier.weight(1f),
              onClick = onDismiss,
            )
          }
          Spacer(Modifier.height(11.dp))
          Text(
            text = "Signed APK · verified with Glassboard's release certificate before the installer opens",
            color = Color.White.copy(alpha = 0.34f),
            fontSize = 8.5.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            fontFamily = DialogMono,
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          // ---- No known update yet ------------------------------------------------------------
          Text(
            text = "v$currentVersion",
            color = Color.White,
            fontSize = 30.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = DialogDot,
          )
          Spacer(Modifier.height(5.dp))
          val status =
            when (state.phase) {
              UpdatePhase.CHECKING -> "Checking GitHub for the latest release…"
              UpdatePhase.ERROR -> state.message ?: "Couldn't check GitHub. Try again."
              UpdatePhase.UP_TO_DATE -> state.message ?: "You're on the latest release."
              else -> "Check GitHub for a new Glassboard release."
            }
          Text(
            text = status,
            color = if (state.phase == UpdatePhase.ERROR) theme.accent3 else Color.White.copy(alpha = 0.78f),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontFamily = DialogMono,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text =
              "Glassboard looks up the latest published release on GitHub. Updates are downloaded only " +
                "from github.com/${UpdatePolicy.REPO}/releases and are refused unless signed with the same release key.",
            color = Color.White.copy(alpha = 0.46f),
            fontSize = 10.sp,
            lineHeight = 15.sp,
            fontFamily = DialogMono,
          )
          Spacer(Modifier.height(16.dp))
          DialogButton(
            text = if (checking) "Checking…" else "Check for updates",
            icon = GbIcon.UPDATE,
            primary = true,
            enabled = !checking,
            modifier = Modifier.fillMaxWidth(),
          ) { UpdateManager.checkNow(context) }
          Spacer(Modifier.height(8.dp))
          DialogButton(
            text = "Close",
            primary = false,
            modifier = Modifier.fillMaxWidth(),
            onClick = onDismiss,
          )
          Spacer(Modifier.height(11.dp))
          Text(
            text = lastCheckedLabel(state.lastCheckedAt),
            color = Color.White.copy(alpha = 0.34f),
            fontSize = 8.5.sp,
            textAlign = TextAlign.Center,
            fontFamily = DialogMono,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun UpdateStatusBlock(state: com.aaryaninvincible.glassboard.update.UpdateState, theme: GbTheme) {
  when (state.phase) {
    UpdatePhase.DOWNLOADING -> {
      UpdateProgressBar(theme, state.progress)
      Spacer(Modifier.height(7.dp))
      Text(
        text = if (state.progress in 0..100) "Downloading from GitHub… ${state.progress}%" else "Starting download…",
        color = Color.White.copy(alpha = 0.66f),
        fontSize = 10.5.sp,
        fontFamily = DialogMono,
      )
    }
    UpdatePhase.VERIFYING -> {
      UpdateProgressBar(theme, 100)
      Spacer(Modifier.height(7.dp))
      Text(
        text = "Verifying package signature and version…",
        color = Color.White.copy(alpha = 0.66f),
        fontSize = 10.5.sp,
        fontFamily = DialogMono,
      )
    }
    UpdatePhase.READY_TO_INSTALL ->
      Text(
        text = state.message ?: "Installer opened. Confirm to finish updating.",
        color = Color.White.copy(alpha = 0.72f),
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
        fontFamily = DialogMono,
      )
    UpdatePhase.NEEDS_PERMISSION ->
      Text(
        text = "Android needs permission to install updates from Glassboard. Allow it in the next screen, then come back.",
        color = theme.accent3,
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
        fontFamily = DialogMono,
      )
    UpdatePhase.ERROR ->
      Text(
        text = state.message ?: "Update failed. Try again.",
        color = theme.accent3,
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
        fontFamily = DialogMono,
      )
    UpdatePhase.CHECKING ->
      Text(
        text = "Checking GitHub for a newer release…",
        color = Color.White.copy(alpha = 0.54f),
        fontSize = 10.5.sp,
        fontFamily = DialogMono,
      )
    else ->
      Text(
        text = "Tap update to download this release and open Android's installer.",
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 10.5.sp,
        lineHeight = 15.sp,
        fontFamily = DialogMono,
      )
  }
}

@Composable
private fun UpdateProgressBar(theme: GbTheme, progress: Int) {
  val fraction = if (progress in 0..100) progress / 100f else 0.35f
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(4.dp)
        .clip(RoundedCornerShape(2.dp))
        .background(Color.White.copy(alpha = 0.12f))
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth(fraction.coerceIn(0f, 1f))
          .height(4.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(theme.accent)
    )
  }
}

@Composable
internal fun DialogButton(
  text: String,
  icon: GbIcon = GbIcon.NONE,
  primary: Boolean,
  enabled: Boolean = true,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(14.dp)
  val foreground =
    if (primary) Color(0xFF080808).copy(alpha = if (enabled) 1f else 0.65f)
    else Color.White.copy(alpha = if (enabled) 0.88f else 0.34f)
  Row(
    modifier =
      modifier
        .height(44.dp)
        .clip(shape)
        .background(if (primary) Color.White.copy(alpha = if (enabled) 1f else 0.32f) else Color.Transparent)
        .then(if (primary) Modifier else Modifier.border(1.dp, Color.White.copy(alpha = if (enabled) 0.18f else 0.08f), shape))
        .clickable(
          enabled = enabled,
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
        )
        .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (icon != GbIcon.NONE) {
      GbIconView(icon, foreground, Modifier.size(14.dp), strokeScale = 1.15f)
      Spacer(Modifier.width(7.dp))
    }
    Text(
      text = text,
      color = foreground,
      fontSize = 11.5.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.35.sp,
      fontFamily = DialogMono,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun formatBytes(bytes: Long): String =
  if (bytes <= 0L) ""
  else if (bytes < 1024L * 1024L) String.format(Locale.US, "%.0f KB", bytes / 1024f)
  else String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))

private fun lastCheckedLabel(at: Long): String {
  if (at <= 0L) return "Not checked yet"
  val minutes = ((System.currentTimeMillis() - at) / 60_000L).coerceAtLeast(0L)
  return when {
    minutes < 1L -> "Checked just now"
    minutes < 60L -> "Checked $minutes min ago"
    minutes < 1440L -> "Checked ${minutes / 60L} h ago"
    else -> "Checked ${minutes / 1440L} d ago"
  }
}
