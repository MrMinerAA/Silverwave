/**
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.repeat_mode_all
import com.metrolist.shared.generated.resources.repeat_mode_off
import com.metrolist.shared.generated.resources.repeat_mode_one
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.LocalSilverwaveConsoleLayout
import com.metrolist.shared.ui.theme.consolePalette
import com.metrolist.shared.ui.theme.silverwaveMetalPanel
import com.metrolist.shared.ui.theme.silverwaveXpDeck
import com.metrolist.shared.ui.theme.silverwaveXpRecessedPanel
import com.metrolist.shared.ui.theme.silverwaveXpRoundButton
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun Modifier.silverwaveInsetDisplay(): Modifier {
    val palette = MaterialTheme.colorScheme
    val consoleLayout = LocalSilverwaveConsoleLayout.current
    val shape = RoundedCornerShape(if (consoleLayout) 2.dp else 5.dp)
    return clip(shape)
        .background(palette.surfaceContainerLowest)
        .border(if (consoleLayout) 2.dp else 1.dp, if (consoleLayout) consolePalette.edge else palette.outlineVariant, shape)
}

@Composable
internal fun Modifier.silverwaveArtworkBezel(shape: Shape): Modifier =
    if (LocalSilverwaveConsoleLayout.current) {
        border(4.dp, consolePalette.metal, shape).border(1.dp, consolePalette.edge, shape)
    } else {
        border(2.dp, MaterialTheme.colorScheme.outlineVariant, shape)
    }

@Composable
internal fun Modifier.silverwaveXpTimerDisplay(): Modifier {
    if (consolePalette.aeroColors) return silverwaveXpRecessedPanel()
    val shape = RoundedCornerShape(2.dp)
    return clip(shape).background(consolePalette.display).border(2.dp, consolePalette.edge, shape)
}

@Composable
internal fun SilverwaveTransportControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    showLoadingIndicator: Boolean,
    onSkipPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 64.dp,
    playPauseFocusRequester: FocusRequester? = null,
    repeatMode: Int = 0,
    onToggleRepeat: (() -> Unit)? = null,
    isLiked: Boolean = false,
    onToggleLike: (() -> Unit)? = null,
    favoriteModifier: Modifier = Modifier,
    integratedDeck: Boolean = false,
) {
    val haptics = rememberMetrolistHaptics()
    val palette = MaterialTheme.colorScheme
    val consoleLayout = LocalSilverwaveConsoleLayout.current
    val panelShape = RoundedCornerShape(if (consoleLayout) 12.dp else 8.dp)
    val panelColor = if (consoleLayout) consolePalette.metal else palette.surfaceContainer
    val buttonColor = if (consoleLayout) consolePalette.metal else palette.surfaceContainerHighest
    val buttonInk = if (consoleLayout) consolePalette.metalInk else palette.onSurface
    val selectedColor = if (consoleLayout) consolePalette.accent else palette.primaryContainer
    val selectedInk = if (consoleLayout) Color.White else palette.onPrimaryContainer
    val height = buttonHeight.coerceIn(48.dp, if (consoleLayout) 60.dp else 64.dp)
    val hasClassicActions = onToggleRepeat != null && onToggleLike != null
    val repeatButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        if (onToggleRepeat != null) {
            SilverwaveTransportButton(
                icon = if (repeatMode == 1) MetrolistIcons.Rounded.RepeatOne else MetrolistIcons.Rounded.Repeat,
                description = stringResource(Res.string.repeat),
                status =
                    stringResource(
                        when (repeatMode) {
                            1 -> Res.string.repeat_mode_one
                            2 -> Res.string.repeat_mode_all
                            else -> Res.string.repeat_mode_off
                        },
                    ),
                container = if (repeatMode != 0) selectedColor else buttonColor,
                foreground = if (repeatMode != 0) selectedInk else buttonInk,
                onClick = {
                    haptics.perform(HapticEvent.PRESS)
                    onToggleRepeat()
                },
                modifier = buttonModifier,
            )
        }
    }
    val favoriteButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        if (onToggleLike != null) {
            SilverwaveTransportButton(
                icon = if (isLiked) MetrolistIcons.Rounded.Favorite else MetrolistIcons.Rounded.FavoriteBorder,
                description = stringResource(if (isLiked) Res.string.unlike else Res.string.action_like),
                container = if (isLiked) selectedColor else buttonColor,
                foreground = if (isLiked) selectedInk else buttonInk,
                onClick = {
                    haptics.toggle(!isLiked)
                    onToggleLike()
                },
                modifier = buttonModifier.then(favoriteModifier),
            )
        }
    }

    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        BoxWithConstraints(
            Modifier
                .widthIn(max = if (consoleLayout) 350.dp else 440.dp)
                .fillMaxWidth()
                .then(
                    if (integratedDeck && consoleLayout) Modifier
                    else Modifier.clip(panelShape)
                        .then(if (consoleLayout) Modifier.silverwaveXpDeck() else Modifier.silverwaveMetalPanel(panelColor))
                        .border(1.dp, if (consoleLayout) consolePalette.edge else palette.outline, panelShape)
                        .padding(4.dp),
                ),
        ) {
            // Leave 48 dp for each side control even in narrow split-screen panes.
            val inlineActions = hasClassicActions && maxWidth >= 288.dp
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (inlineActions) repeatButton(Modifier.weight(1f).height(height))
                    SilverwaveTransportButton(
                        icon = MetrolistIcons.Rounded.SkipPrevious,
                        description = stringResource(Res.string.previous),
                        container = if (consoleLayout) consolePalette.accent else buttonColor,
                        foreground = if (consoleLayout) Color.White else buttonInk,
                        onClick = {
                            haptics.perform(HapticEvent.PRESS)
                            onSkipPrevious()
                        },
                        modifier = Modifier.weight(1f).height(height),
                    )
                    SilverwaveTransportButton(
                        icon = if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        description = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                        container = if (consoleLayout) consolePalette.accent else palette.primary,
                        foreground = if (consoleLayout) Color.White else palette.onPrimary,
                        loading = isLoading && showLoadingIndicator,
                        onClick = {
                            haptics.toggle(!isPlaying)
                            onTogglePlay()
                        },
                        modifier =
                            (if (consoleLayout) Modifier.size(height) else Modifier.weight(1.5f).height(height))
                                .then(
                                    if (playPauseFocusRequester != null) {
                                        Modifier.focusRequester(playPauseFocusRequester)
                                    } else {
                                        Modifier
                                    },
                                ),
                        iconSize = 32.dp,
                        prominent = true,
                    )
                    SilverwaveTransportButton(
                        icon = MetrolistIcons.Rounded.SkipNext,
                        description = stringResource(Res.string.next),
                        container = if (consoleLayout) consolePalette.accent else buttonColor,
                        foreground = if (consoleLayout) Color.White else buttonInk,
                        onClick = {
                            haptics.perform(HapticEvent.PRESS)
                            onSkipNext()
                        },
                        modifier = Modifier.weight(1f).height(height),
                    )
                    if (inlineActions) favoriteButton(Modifier.weight(1f).height(height))
                }
                if (hasClassicActions && !inlineActions) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        repeatButton(Modifier.weight(1f).height(48.dp))
                        favoriteButton(Modifier.weight(1f).height(48.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SilverwaveTransportButton(
    icon: ImageVector,
    description: String,
    container: Color,
    foreground: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    loading: Boolean = false,
    status: String? = null,
    prominent: Boolean = false,
) {
    val consoleLayout = LocalSilverwaveConsoleLayout.current
    val shape = if (consoleLayout) RoundedCornerShape(percent = 50) else RoundedCornerShape(5.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val loadingLabel = stringResource(Res.string.loading)
    Box(
        modifier =
            modifier
                .focusOutline(shape, foreground)
                .clip(shape)
                .then(
                    if (consoleLayout) {
                        Modifier
                    } else {
                        (if (pressed) Modifier.background(container) else Modifier.silverwaveMetalPanel(container))
                            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                    },
                )
                .semantics {
                    contentDescription = description
                    if (loading) {
                        stateDescription = loadingLabel
                    } else if (status != null) {
                        stateDescription = status
                    }
                }.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                if (consoleLayout) {
                    Modifier
                        .size(if (prominent) 58.dp else 46.dp)
                        .silverwaveXpRoundButton(active = container == consolePalette.accent)
                        .then(if (pressed) Modifier.border(2.dp, consolePalette.edge, shape) else Modifier)
                } else {
                    Modifier
                },
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                LoadingIndicator(color = foreground, modifier = Modifier.size(24.dp))
            } else {
                Icon(icon, contentDescription = null, tint = foreground, modifier = Modifier.size(iconSize))
            }
        }
    }
}
