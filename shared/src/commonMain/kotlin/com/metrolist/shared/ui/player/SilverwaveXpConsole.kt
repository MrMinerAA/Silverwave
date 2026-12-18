/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.SilverwaveXpBlue
import com.metrolist.shared.ui.theme.SilverwaveXpDisplay
import com.metrolist.shared.ui.theme.SilverwaveXpInk
import com.metrolist.shared.ui.theme.SilverwaveXpSignal
import com.metrolist.shared.ui.theme.SilverwaveXpSilver
import com.metrolist.shared.ui.theme.silverwaveMetalPanel
import com.metrolist.shared.ui.theme.silverwaveXpConsoleShell
import com.metrolist.shared.ui.theme.silverwaveXpDeck
import com.metrolist.shared.ui.theme.silverwaveXpRecessedPanel
import org.jetbrains.compose.resources.stringResource

/** Portrait console has a flexible screen and a single dock, rather than a stack of floating controls. */
@Composable
internal fun SilverwaveXpPortraitConsole(
    bottomSpace: Dp,
    header: @Composable () -> Unit,
    artwork: @Composable () -> Unit,
    metadata: @Composable () -> Unit,
    progress: @Composable () -> Unit,
    transport: @Composable () -> Unit,
) {
    Column(
        Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = bottomSpace)
            .clip(RoundedCornerShape(14.dp))
            .silverwaveXpConsoleShell()
            .padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).silverwaveMetalPanel(SilverwaveXpBlue)) {
            header()
        }
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .silverwaveXpRecessedPanel()
                .padding(4.dp),
        ) {
            Box(
                Modifier.weight(1f).fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .silverwaveXpRecessedPanel(Color(0xFF050713))
                    .padding(2.dp),
                contentAlignment = Alignment.Center,
            ) {
                artwork()
            }
            SilverwaveXpVisualizerSelector()
        }
        Column(
            Modifier.fillMaxWidth().silverwaveXpRecessedPanel(SilverwaveXpDisplay).padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            metadata()
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            progress()
        }
        Column(
            Modifier.fillMaxWidth().silverwaveXpDeck().padding(4.dp),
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
            Modifier.size(36.dp).clip(RoundedCornerShape(5.dp))
                .silverwaveMetalPanel(if (active) SilverwaveXpBlue else SilverwaveXpSilver),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = description,
                modifier = Modifier.size(21.dp),
                tint = (if (active) Color.White else SilverwaveXpInk).copy(alpha = if (enabled) 1f else 0.45f),
            )
        }
    }
}

@Composable
private fun SilverwaveXpVolume() {
    val session = LocalPlayerSession.current
    val volume by session?.volume?.collectAsState() ?: remember { mutableFloatStateOf(1f) }
    val description = stringResource(Res.string.volume)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            MetrolistIcons.AutoMirrored.Filled.VolumeUp,
            contentDescription = null,
            tint = SilverwaveXpInk,
            modifier = Modifier.size(20.dp),
        )
        Slider(
            value = volume.coerceIn(0f, 1f),
            onValueChange = { session?.setVolume(it) },
            enabled = session != null,
            modifier = Modifier.weight(1f).semantics { contentDescription = description },
            colors = SliderDefaults.colors(
                thumbColor = SilverwaveXpSignal,
                activeTrackColor = SilverwaveXpSignal,
                inactiveTrackColor = SilverwaveXpDisplay,
            ),
        )
    }
}
