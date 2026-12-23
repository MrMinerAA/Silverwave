/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.video
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.ui.components.sliders.PlaybackProgressSlider
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.consolePalette
import com.metrolist.shared.ui.theme.silverwaveMetalPanel
import com.metrolist.shared.ui.theme.silverwaveXpConsoleShell
import com.metrolist.shared.ui.theme.silverwaveXpLamp
import com.metrolist.shared.ui.theme.silverwaveXpRecessedPanel
import com.metrolist.shared.ui.theme.silverwaveXpRoundButton
import com.metrolist.shared.ui.theme.silverwaveXpSculptedDeck
import org.jetbrains.compose.resources.stringResource

/** Portrait console has a flexible screen and a single dock, rather than a stack of floating controls. */
@Composable
internal fun SilverwaveXpPortraitConsole(
    bottomSpace: Dp,
    videoMode: Boolean,
    lyricsControls: (@Composable () -> Unit)? = null,
    header: @Composable () -> Unit,
    artwork: @Composable () -> Unit,
    tabs: @Composable () -> Unit,
    progress: @Composable () -> Unit,
    transport: @Composable () -> Unit,
) {
    val aero = consolePalette.aeroColors
    Column(
        Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = bottomSpace)
            .clip(RoundedCornerShape(if (aero) 8.dp else 14.dp))
            .silverwaveXpConsoleShell()
            .padding(if (aero) 4.dp else 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).silverwaveMetalPanel(consolePalette.accent)) {
            header()
        }
        if (!aero) tabs()
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .silverwaveXpRecessedPanel()
                .padding(4.dp),
        ) {
            Box(
                Modifier.weight(1f).fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .silverwaveXpRecessedPanel(consolePalette.displayShade(Color(0xFF050713)))
                    .padding(2.dp),
                contentAlignment = Alignment.Center,
            ) {
                artwork()
            }
            if (lyricsControls != null) {
                lyricsControls()
            } else if (videoMode) {
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(Res.string.video),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                SilverwaveXpVisualizerSelector()
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            progress()
        }
        Column(
            Modifier.fillMaxWidth().silverwaveXpSculptedDeck().padding(horizontal = 12.dp, vertical = if (aero) 4.dp else 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            transport()
            SilverwaveXpVolume()
        }
    }
}

@Composable
internal fun XpConsoleIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    round: Boolean = false,
) {
    val haptics = rememberMetrolistHaptics()
    IconButton(
        onClick = {
            haptics.perform(HapticEvent.PRESS)
            onClick()
        },
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp).semantics { selected = active },
    ) {
        Box(
            Modifier.size(if (round) 34.dp else 30.dp).then(
                if (round) Modifier.silverwaveXpRoundButton(active)
                else Modifier.clip(RoundedCornerShape(5.dp)).silverwaveMetalPanel(if (active) consolePalette.accent else consolePalette.metal),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = description,
                modifier = Modifier.size(if (round) 19.dp else 20.dp),
                tint = (if (active) Color.White else consolePalette.metalInk).copy(alpha = if (enabled) 1f else 0.45f),
            )
        }
    }
}

@Composable
fun SilverwaveXpTab(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier.heightIn(min = if (onClick != null) 44.dp else 38.dp)
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
            .silverwaveMetalPanel(consolePalette.metal)
            .then(if (onClick != null) Modifier.clickable(role = Role.Tab, onClick = onClick) else Modifier)
            .semantics { selected = active }
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(10.dp).silverwaveXpLamp(active))
        Spacer(Modifier.width(6.dp))
        Text(label, color = consolePalette.metalInk, style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Original two-ribbon Silverwave logotype shared by the main and playback title bars. */
@Composable
fun SilverwaveXpWordmark(title: String, modifier: Modifier = Modifier, ink: Color = Color(0xFFF2F5FF)) {
    val chrome = consolePalette
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Canvas(Modifier.size(34.dp, 24.dp)) {
            repeat(2) { index ->
                val y = size.height * (0.31f + index * 0.32f)
                val ribbon = Path().apply {
                    moveTo(0f, y + size.height * 0.12f)
                    cubicTo(size.width * 0.32f, y - size.height * 0.50f, size.width * 0.62f, y + size.height * 0.45f, size.width, y - size.height * 0.08f)
                }
                drawPath(ribbon, chrome.accentShade(Color(0xFF41578E)), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                val ribbonColors = if (chrome.aeroColors) {
                    listOf(Color(0xFFD8FFFF), chrome.signal, Color(0xFF92EFFF))
                } else {
                    listOf(Color.White, chrome.metalShade(Color(0xFFC1D7FF)), Color.White)
                }
                drawPath(ribbon, Brush.verticalGradient(ribbonColors), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Spacer(Modifier.width(5.dp))
        Text(
            if (chrome.aeroColors) title else title.uppercase(), color = ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 22.sp),
            fontWeight = if (chrome.aeroColors) FontWeight.Medium else FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SilverwaveXpVolume() {
    val session = LocalPlayerSession.current
    val volume by session?.volume?.collectAsState() ?: remember { mutableFloatStateOf(1f) }
    val description = stringResource(Res.string.volume)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            MetrolistIcons.AutoMirrored.Filled.VolumeUp,
            contentDescription = null,
            tint = consolePalette.metalInk,
            modifier = Modifier.size(24.dp),
        )
        PlaybackProgressSlider(
            value = volume.coerceIn(0f, 1f),
            onValueChange = { session?.setVolume(it) },
            onValueChangeFinished = {},
            isPlaying = false,
            enabled = session != null,
            style = SliderStyle.LINEAR,
            classicChrome = true,
            modifier = Modifier.weight(1f).semantics { contentDescription = description },
            colors = SliderDefaults.colors(
                thumbColor = consolePalette.signal,
                activeTrackColor = consolePalette.signal,
                inactiveTrackColor = consolePalette.display,
            ),
        )
    }
}
