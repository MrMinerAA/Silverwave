package com.metrolist.shared.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.theme.LocalSilverwaveConsoleLayout
import com.metrolist.shared.ui.theme.consolePalette
import com.metrolist.shared.ui.theme.silverwaveMetalPanel
import com.metrolist.shared.utils.isDesktop

@Composable
internal fun useSilverwaveSearchConsole(): Boolean =
    LocalSilverwaveConsoleLayout.current && !LocalIsTv.current && !isDesktop

@Composable
internal fun searchConsoleWellColor(): Color =
    if (MaterialTheme.colorScheme.onSurface.luminance() > 0.5f) {
        consolePalette.display
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }

@Composable
internal fun Modifier.searchConsoleCommand(selected: Boolean = false): Modifier {
    val shape = RoundedCornerShape(5.dp)
    return clip(shape)
        .silverwaveMetalPanel(if (selected) consolePalette.accent else consolePalette.metal)
        .border(1.dp, consolePalette.edge, shape)
}
