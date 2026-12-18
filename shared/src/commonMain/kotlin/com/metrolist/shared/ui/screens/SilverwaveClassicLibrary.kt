/**
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.duration
import com.metrolist.shared.generated.resources.filter_all
import com.metrolist.shared.generated.resources.playlist_direction_ascending
import com.metrolist.shared.generated.resources.playlist_direction_descending
import com.metrolist.shared.generated.resources.silverwave_library_items_shown
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.SilverwaveXpTab
import com.metrolist.shared.ui.theme.LocalSilverwaveXpTheme
import com.metrolist.shared.ui.theme.SilverwaveXpBlue
import com.metrolist.shared.ui.theme.SilverwaveXpDisplay
import com.metrolist.shared.ui.theme.SilverwaveXpEdge
import com.metrolist.shared.ui.theme.SilverwaveXpInk
import com.metrolist.shared.ui.theme.SilverwaveXpSilver
import com.metrolist.shared.ui.theme.silverwaveMetalPanel
import com.metrolist.shared.ui.theme.silverwaveXpSculptedDeck
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private fun libraryCategoryIcon(filter: LibraryFilter?): ImageVector =
    when (filter) {
        null -> MetrolistIcons.Outlined.LibraryMusic
        LibraryFilter.TRACKS -> MetrolistIcons.Outlined.MusicNote
        LibraryFilter.PLAYLISTS -> MetrolistIcons.AutoMirrored.Outlined.List
        LibraryFilter.ARTISTS -> MetrolistIcons.Outlined.Person
        LibraryFilter.ALBUMS -> MetrolistIcons.Outlined.Album
        LibraryFilter.PODCASTS -> MetrolistIcons.Outlined.Podcasts
        LibraryFilter.DOWNLOADED -> MetrolistIcons.Outlined.Download
        LibraryFilter.LIKED -> MetrolistIcons.Outlined.FavoriteBorder
    }

/** Fixed catalog categories: no need to deselect Albums or Podcasts before browsing another category. */
@Composable
fun SilverwaveLibraryNavigation(
    text: LibraryContentText,
    selectedFilter: LibraryFilter?,
    onFilterChange: (LibraryFilter?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories =
        listOf(
            null,
            LibraryFilter.TRACKS,
            LibraryFilter.ARTISTS,
            LibraryFilter.ALBUMS,
            LibraryFilter.PLAYLISTS,
            LibraryFilter.LIKED,
            LibraryFilter.DOWNLOADED,
            LibraryFilter.PODCASTS,
        ).filterNot { it == LibraryFilter.PODCASTS && Settings.shared.hidePodcasts }
    val palette = MaterialTheme.colorScheme
    val xpTheme = LocalSilverwaveXpTheme.current
    val shape = RoundedCornerShape(5.dp)
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    if (xpTheme) {
        val ordered = listOf(null, LibraryFilter.TRACKS, LibraryFilter.ALBUMS, LibraryFilter.ARTISTS) +
            categories.filterNot { it == null || it in listOf(LibraryFilter.TRACKS, LibraryFilter.ALBUMS, LibraryFilter.ARTISTS) }
        Row(
            modifier.fillMaxWidth().silverwaveXpSculptedDeck().padding(horizontal = 6.dp, vertical = 4.dp)
                .horizontalScroll(rememberScrollState()).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ordered.forEach { category ->
                val label = category?.let { text.filterLabels.getValue(it) } ?: stringResource(Res.string.filter_all)
                SilverwaveXpTab(label, active = selectedFilter == category, modifier = Modifier.widthIn(min = 76.dp),
                    onClick = { onFilterChange(category) })
            }
        }
        return
    }
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape)
                .then(if (xpTheme) Modifier.silverwaveXpSculptedDeck() else Modifier.silverwaveMetalPanel(palette.surfaceContainer))
                .border(1.dp, palette.outlineVariant, shape)
                .padding(4.dp)
                .selectableGroup(),
    ) {
        val columns = (maxWidth.value / (76f * fontScale)).toInt().coerceIn(2, 8)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            categories.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    row.forEach { category ->
                        val selected = category == selectedFilter
                        val label = category?.let { text.filterLabels.getValue(it) } ?: stringResource(Res.string.filter_all)
                        Column(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .focusOutline(shape)
                                    .clip(shape)
                                    .silverwaveMetalPanel(if (xpTheme) { if (selected) SilverwaveXpBlue else SilverwaveXpSilver } else if (selected) palette.primaryContainer else palette.surfaceContainerHigh)
                                    .border(1.dp, if (selected) palette.primary else palette.outlineVariant, shape)
                                    .selectable(selected = selected, role = Role.Tab, onClick = { onFilterChange(category) })
                                    .padding(horizontal = 3.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            val color = if (xpTheme) { if (selected) Color.White else SilverwaveXpInk } else if (selected) palette.onPrimaryContainer else palette.onSurface
                            Icon(libraryCategoryIcon(category), contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = color,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
internal fun SilverwaveLibraryCommandBar(
    text: LibraryContentText,
    sortType: LibrarySortType,
    availableSorts: List<LibrarySortType>,
    ascending: Boolean,
    onSortChange: (LibrarySortType) -> Unit,
    onDirectionChange: () -> Unit,
    isSearchOpen: Boolean,
    onSearchToggle: () -> Unit,
    isGridView: Boolean,
    onGridViewChange: (Boolean) -> Unit,
) {
    val palette = MaterialTheme.colorScheme
    val xpTheme = LocalSilverwaveXpTheme.current
    val shape = RoundedCornerShape(5.dp)
    var sortExpanded by remember { mutableStateOf(false) }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .then(if (xpTheme) Modifier.silverwaveXpSculptedDeck() else Modifier.silverwaveMetalPanel(palette.surfaceContainer))
                .border(1.dp, palette.outlineVariant, shape)
                .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .focusOutline(shape)
                        .clip(shape)
                        .silverwaveMetalPanel(if (xpTheme) SilverwaveXpSilver else palette.surfaceContainerHigh)
                        .border(1.dp, palette.outlineVariant, shape)
                        .clickable(role = Role.Button, onClick = { sortExpanded = true })
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text.sortLabels.getValue(sortType),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (xpTheme) SilverwaveXpInk else palette.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(MetrolistIcons.Outlined.KeyboardArrowDown, contentDescription = text.sortOptions, tint = if (xpTheme) SilverwaveXpInk else palette.onSurface, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                availableSorts.forEach { sort ->
                    DropdownMenuItem(
                        text = { Text(text.sortLabels.getValue(sort)) },
                        trailingIcon = {
                            if (sort == sortType) Icon(MetrolistIcons.Filled.Check, contentDescription = null)
                        },
                        onClick = {
                            onSortChange(sort)
                            sortExpanded = false
                        },
                    )
                }
            }
        }
        SilverwaveLibraryCommand(
            icon = MetrolistIcons.Outlined.KeyboardArrowDown,
            label =
                stringResource(
                    if (ascending) Res.string.playlist_direction_descending else Res.string.playlist_direction_ascending,
                ),
            enabled = sortType != LibrarySortType.MANUAL,
            onClick = onDirectionChange,
            rotation = if (ascending) 180f else 0f,
        )
        SilverwaveLibraryCommand(
            icon = if (isSearchOpen) MetrolistIcons.Default.Close else MetrolistIcons.Default.Search,
            label = text.search,
            selected = isSearchOpen,
            onClick = onSearchToggle,
        )
        SilverwaveLibraryCommand(
            icon = if (isGridView) MetrolistIcons.AutoMirrored.Outlined.List else MetrolistIcons.Default.GridView,
            label = if (isGridView) text.list else text.grid,
            state = if (isGridView) text.grid else text.list,
            onClick = { onGridViewChange(!isGridView) },
        )
    }
}

@Composable
private fun SilverwaveLibraryCommand(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    selected: Boolean = false,
    rotation: Float = 0f,
    state: String? = null,
) {
    val shape = RoundedCornerShape(5.dp)
    val palette = MaterialTheme.colorScheme
    val xpTheme = LocalSilverwaveXpTheme.current
    Box(
        modifier =
            Modifier
                .size(48.dp)
                .focusOutline(shape)
                .clip(shape)
                .silverwaveMetalPanel(if (xpTheme) { if (selected) SilverwaveXpBlue else SilverwaveXpSilver } else if (selected) palette.primaryContainer else palette.surfaceContainerHigh)
                .border(1.dp, palette.outlineVariant, shape)
                .semantics { if (state != null) stateDescription = state }
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = (if (xpTheme) { if (selected) Color.White else SilverwaveXpInk } else if (selected) palette.onPrimaryContainer else palette.onSurface).copy(alpha = if (enabled) 1f else 0.38f),
            modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = rotation },
        )
    }
}

@Composable
internal fun SilverwaveLibraryResults(
    count: Int,
    showDuration: Boolean,
) {
    val palette = MaterialTheme.colorScheme
    val xpTheme = LocalSilverwaveXpTheme.current
    Row(
        Modifier.fillMaxWidth().silverwaveMetalPanel(if (xpTheme) SilverwaveXpSilver else palette.surfaceContainer).padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            pluralStringResource(Res.plurals.silverwave_library_items_shown, count, count),
            style = MaterialTheme.typography.labelMedium,
            color = if (xpTheme) SilverwaveXpInk else palette.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (showDuration) {
            Text(
                stringResource(Res.string.duration),
                style = MaterialTheme.typography.labelMedium,
                color = if (xpTheme) SilverwaveXpInk else palette.onSurfaceVariant,
                modifier = Modifier.padding(end = 48.dp),
            )
        }
    }
}

@Composable
internal fun Modifier.silverwaveLibraryRow(
    index: Int,
    current: Boolean = false,
): Modifier {
    val palette = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(4.dp)
    val color =
        when {
            current -> palette.primaryContainer
            index % 2 == 0 -> palette.surfaceContainerLow
            else -> palette.surfaceContainer
        }
    return if (LocalSilverwaveXpTheme.current && palette.onSurface.luminance() > 0.5f) {
        clip(shape).background(if (current) Color(0xFF5256B8) else SilverwaveXpDisplay)
            .border(0.5.dp, SilverwaveXpEdge.copy(alpha = if (current) 0.85f else 0.3f), shape)
    } else clip(shape).background(color).border(1.dp, palette.outlineVariant.copy(alpha = 0.5f), shape)
}
