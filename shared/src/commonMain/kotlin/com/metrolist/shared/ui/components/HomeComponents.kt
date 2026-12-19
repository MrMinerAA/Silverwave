@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.LocalSilverwaveConsoleLayout
import com.metrolist.shared.ui.theme.consolePalette
import com.metrolist.shared.ui.theme.silverwaveMetalPanel
import com.metrolist.shared.ui.theme.silverwaveXpDeck
import com.metrolist.shared.ui.utils.artistArtworkShape
import org.jetbrains.compose.resources.stringResource

@Composable
fun GenreCard(
    title: String,
    onClick: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val consoleLayout = LocalSilverwaveConsoleLayout.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = if (consoleLayout) RoundedCornerShape(3.dp) else shape,
        color = if (consoleLayout) consolePalette.metal else MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 1.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize().then(if (consoleLayout) Modifier.silverwaveMetalPanel(consolePalette.metal) else Modifier),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = title,
                color = if (consoleLayout) consolePalette.metalInk else LocalContentColor.current,
                modifier = Modifier.padding(horizontal = 13.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    thumbnailUrl: String? = null,
    isArtistEndpoint: Boolean = false,
    artworkSeed: String = thumbnailUrl.orEmpty(),
    seeAllLabel: String? = null,
    showSeeAllLabel: Boolean = true,
    shuffleLabel: String? = null,
    playAllLabel: String? = null,
    onClick: (() -> Unit)? = null,
    onPlayAllClick: (() -> Unit)? = null,
    onShuffleClick: (() -> Unit)? = null,
    isWide: Boolean = false,
) {
    val consoleLayout = LocalSilverwaveConsoleLayout.current
    val aeroChrome = consoleLayout && consolePalette.aeroColors
    val titleStyle =
        when {
            aeroChrome -> MaterialTheme.typography.titleMedium
            consoleLayout -> MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic)
            isWide -> MaterialTheme.typography.headlineMediumEmphasized
            else -> MaterialTheme.typography.headlineSmallEmphasized
        }
    val titleColor = if (consoleLayout) consolePalette.metalInk else MaterialTheme.colorScheme.primary
    val rowHeight = if (isWide || label != null) 60.dp else if (consoleLayout) 34.dp else 50.dp

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = rowHeight)
                .then(
                    if (consoleLayout) {
                        Modifier.clip(if (aeroChrome) RoundedCornerShape(6.dp) else RoundedCornerShape(percent = 50))
                            .silverwaveXpDeck().padding(start = 13.dp)
                    } else {
                        Modifier
                    },
                ).then(
                    if (onClick != null) {
                        Modifier.clip(RoundedCornerShape(if (consoleLayout) 3.dp else 12.dp)).clickable(
                            role = Role.Button,
                            onClickLabel = seeAllLabel ?: stringResource(Res.string.see_all),
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (thumbnailUrl != null) {
            AsyncImage(
                url = thumbnailUrl,
                contentDescription = null,
                modifier =
                    Modifier
                        .size(48.dp)
                        .clip(
                            if (isArtistEndpoint) artistArtworkShape(artworkSeed) else RoundedCornerShape(4.dp),
                        ),
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (consoleLayout) consolePalette.metalInk else MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = title,
                style = titleStyle,
                fontWeight = if (consoleLayout) FontWeight.Bold else titleStyle.fontWeight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = titleColor,
            )
        }

        if (onClick != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showSeeAllLabel && seeAllLabel != null) {
                    Text(
                        text = seeAllLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                SectionActionButton(
                    icon = MetrolistIcons.Outlined.ChevronRight,
                    contentDescription = null,
                    isWide = isWide,
                )
            }
        } else if (onShuffleClick != null) {
            SectionActionButton(
                icon = MetrolistIcons.Rounded.Shuffle,
                contentDescription = shuffleLabel,
                onClick = onShuffleClick,
                isWide = isWide,
            )
        } else if (onPlayAllClick != null) {
            SectionActionButton(
                icon = MetrolistIcons.Default.PlayArrow,
                contentDescription = playAllLabel,
                onClick = onPlayAllClick,
                isWide = isWide,
            )
        }
    }
}

@Composable
private fun SectionActionButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: (() -> Unit)? = null,
    isWide: Boolean = false,
) {
    val consoleLayout = LocalSilverwaveConsoleLayout.current
    val buttonShape = RoundedCornerShape(if (consoleLayout) 3.dp else 100.dp)
    val buttonColor = if (consoleLayout) consolePalette.metal else MaterialTheme.colorScheme.primary
    val boxSize = if (isWide) 56.dp else if (consoleLayout && onClick == null) 34.dp else 48.dp
    val surfaceSize = Modifier.size(if (consoleLayout && onClick == null) 28.dp else 40.dp, 32.dp)
    val iconSize = 20.dp

    Box(
        modifier = Modifier.size(boxSize),
        contentAlignment = Alignment.Center,
    ) {
        val content: @Composable () -> Unit = {
            Box(
                modifier = Modifier.fillMaxSize().then(if (consoleLayout) Modifier.silverwaveMetalPanel(buttonColor) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (consoleLayout) consolePalette.metalInk else MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
        if (consoleLayout && onClick == null) {
            Icon(icon, contentDescription = contentDescription, tint = consolePalette.metalInk, modifier = Modifier.size(22.dp))
        } else if (onClick != null) {
            Surface(
                modifier = surfaceSize,
                shape = buttonShape,
                color = buttonColor,
                onClick = onClick,
                content = content,
            )
        } else {
            Surface(
                modifier = surfaceSize,
                shape = buttonShape,
                color = buttonColor,
                content = content,
            )
        }
    }
}
