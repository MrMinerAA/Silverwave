/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */
package com.metrolist.shared.ui.theme

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.utils.isDesktop

val androidConsoleChrome: Boolean
    @Composable get() = LocalSilverwaveConsoleLayout.current && !isDesktop && !LocalIsTv.current

val consolePanelShape = RoundedCornerShape(6.dp)

@Composable
fun Modifier.consoleRim(shape: Shape = consolePanelShape): Modifier =
    if (androidConsoleChrome) border(1.dp, consolePalette.edge, shape) else this

/** A shared control with full-size touch and accessibility targets. */
@Composable
fun SilverwavePageAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = consolePalette
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(consolePanelShape)
            .alpha(if (enabled) 1f else 0.48f)
            .silverwaveMetalPanel(if (primary) palette.accent else palette.metal)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (primary) Color.White else palette.metalInk) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge, content = { content() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SilverwavePageBar(
    title: String?,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    // The compact bar never collapses, so its nested scroll connection must not consume a phantom height.
    SideEffect {
        scrollBehavior?.state?.let { state ->
            state.heightOffsetLimit = 0f
            state.heightOffset = 0f
        }
    }
    Row(
        modifier.fillMaxWidth()
            .clip(consolePanelShape)
            .silverwaveMetalPanel(consolePalette.accent)
            .windowInsetsPadding(TopAppBarDefaults.windowInsets)
            .heightIn(min = 48.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            navigationIcon()
            Text(
                text = title.orEmpty(),
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp).semantics { heading() },
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            actions()
        }
    }
}

/** Preserve the stock toolbar's measurement, scroll behavior and action slots. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SilverwaveAdaptiveTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    val console = androidConsoleChrome
    TopAppBar(
        title = title,
        modifier = if (console) modifier.clip(consolePanelShape).silverwaveMetalPanel(consolePalette.accent) else modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = if (console) TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            navigationIconContentColor = Color.White,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White,
        ) else colors,
        scrollBehavior = scrollBehavior,
        windowInsets = windowInsets,
    )
}
