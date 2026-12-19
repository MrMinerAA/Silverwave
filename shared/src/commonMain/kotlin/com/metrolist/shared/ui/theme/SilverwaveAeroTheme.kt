/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val AeroConsolePalette = SilverwaveConsolePalette(
    metal = Color(0xFFB9DDF8),
    metalInk = Color(0xFF102E50),
    accent = Color(0xFF0646B0),
    edge = Color(0xFF659BCB),
    display = Color(0xFF071D39),
    displayInk = Color(0xFF9DF9FF),
    signal = Color(0xFF18E1D5),
    selection = Color(0xFF104FAF),
    xpColors = false,
    aeroColors = true,
)

fun silverwaveAeroColorScheme(dark: Boolean): ColorScheme {
    val base = silverwaveRetroColorScheme(dark)
    val palette =
        if (dark) {
            base.copy(
                primary = Color(0xFF8CD9FF),
                onPrimary = Color(0xFF10364F),
                primaryContainer = Color(0xFF104FAF),
                onPrimaryContainer = Color(0xFFF0FAFF),
                secondary = Color(0xFFB4D8ED),
                onSecondary = Color(0xFF17384E),
                secondaryContainer = Color(0xFF254C69),
                onSecondaryContainer = Color(0xFFE4F5FF),
                tertiary = Color(0xFF73F4E8),
                onTertiary = Color(0xFF003C39),
                tertiaryContainer = Color(0xFF125B59),
                onTertiaryContainer = Color(0xFFC9FFF8),
                background = Color(0xFF091F37),
                onBackground = Color(0xFFE5F5FF),
                surface = Color(0xFF0D2843),
                onSurface = Color(0xFFE5F5FF),
                surfaceVariant = Color(0xFF294A66),
                onSurfaceVariant = Color(0xFFBED9ED),
                surfaceDim = Color(0xFF081D32),
                surfaceBright = Color(0xFF335C77),
                surfaceContainerLowest = Color(0xFF071B30),
                surfaceContainerLow = Color(0xFF102E49),
                surfaceContainer = Color(0xFF173C58),
                surfaceContainerHigh = Color(0xFF254D69),
                surfaceContainerHighest = Color(0xFF345F7D),
                outline = Color(0xFF8DBCD9),
                outlineVariant = Color(0xFF416B88),
                inverseSurface = Color(0xFFE0F1FB),
                inverseOnSurface = Color(0xFF102E48),
                inversePrimary = Color(0xFF0646B0),
                surfaceTint = Color(0xFF8CD9FF),
            )
        } else {
            base.copy(
                primary = Color(0xFF0646B0),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFBDE6FF),
                onPrimaryContainer = Color(0xFF10364F),
                secondary = Color(0xFF345D79),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD1EAF8),
                onSecondaryContainer = Color(0xFF17384E),
                tertiary = Color(0xFF006A65),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFAEF5EC),
                onTertiaryContainer = Color(0xFF003C39),
                background = Color(0xFFE6F4FC),
                onBackground = Color(0xFF102E48),
                surface = Color(0xFFE6F4FC),
                onSurface = Color(0xFF102E48),
                surfaceVariant = Color(0xFFCDE5F4),
                onSurfaceVariant = Color(0xFF30546D),
                surfaceDim = Color(0xFFBCD9EB),
                surfaceBright = Color(0xFFF5FBFF),
                surfaceContainerLowest = Color(0xFFF8FCFF),
                surfaceContainerLow = Color(0xFFDBEFFA),
                surfaceContainer = Color(0xFFCDE6F5),
                surfaceContainerHigh = Color(0xFFBEDDEF),
                surfaceContainerHighest = Color(0xFFAED1E8),
                outline = Color(0xFF567B96),
                outlineVariant = Color(0xFF8FB8D0),
                inverseSurface = Color(0xFF183C59),
                inverseOnSurface = Color(0xFFE0F1FB),
                inversePrimary = Color(0xFF8CD9FF),
                surfaceTint = Color(0xFF0646B0),
            )
        }
    return palette.copy(
        primaryFixed = Color(0xFFBDE6FF),
        primaryFixedDim = Color(0xFF8CD9FF),
        onPrimaryFixed = Color(0xFF10364F),
        onPrimaryFixedVariant = Color(0xFF104FAF),
        secondaryFixed = Color(0xFFD1EAF8),
        secondaryFixedDim = Color(0xFFB4D8ED),
        onSecondaryFixed = Color(0xFF17384E),
        onSecondaryFixedVariant = Color(0xFF254C69),
        tertiaryFixed = Color(0xFFAEF5EC),
        tertiaryFixedDim = Color(0xFF73F4E8),
        onTertiaryFixed = Color(0xFF003C39),
        onTertiaryFixedVariant = Color(0xFF125B59),
    )
}

// Cached color and reflection layers approximate frosted glass without a live blur.
internal fun aeroGlassGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFFE7F8FF),
        0.09f to Color(0xFFC3E4FA),
        0.32f to Color(0xFFAED2F0),
        0.49f to Color(0xFF87B3D9),
        0.62f to Color(0xFF90BDE3),
        0.86f to Color(0xFFC4E5FA),
        0.96f to Color(0xFFD4F0FF),
        1f to Color(0xFF86B5DE),
    )

internal fun aeroAccentGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFF78C8FC),
        0.09f to Color(0xFF2588E2),
        0.28f to Color(0xFF1460B8),
        0.47f to Color(0xFF0D4A97),
        0.58f to Color(0xFF082F73),
        0.82f to Color(0xFF104A9E),
        0.96f to Color(0xFF338DE0),
        1f to Color(0xFF84D1FF),
    )

internal fun aeroShellGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFFC4E9FF),
        0.10f to Color(0xFF96C2E5),
        0.35f to Color(0xFFB4D7F0),
        0.63f to Color(0xFF8CB5D8),
        0.88f to Color(0xFFAAD1EA),
        1f to Color(0xFF6799C3),
    )

internal fun aeroDisplayGradient(baseColor: Color): Brush =
    if (baseColor == Color.Black) {
        Brush.verticalGradient(listOf(Color.Black, Color.Black))
    } else {
        Brush.verticalGradient(
            0f to lerp(baseColor, Color(0xFF4079B5), 0.30f),
            0.32f to lerp(baseColor, Color(0xFF19538E), 0.14f),
            0.66f to lerp(baseColor, Color.Black, 0.14f),
            1f to lerp(baseColor, Color(0xFF205C9A), 0.20f),
        )
    }

/** Layered bevel and reflected light, with the existing bounds and touch targets. */
internal fun Modifier.silverwaveAeroPanel(
    palette: SilverwaveConsolePalette,
    baseColor: Color,
    radius: Dp = 7.dp,
    shell: Boolean = false,
    inset: Boolean = false,
): Modifier =
    drawWithCache {
        val r = minOf(radius.toPx(), size.minDimension / 2f)
        val rim = minOf(1.2.dp.toPx(), size.minDimension / 6f)
        val accent = baseColor == palette.accent || baseColor == palette.selection
        val dark = baseColor.luminance() < 0.35f && !shell
        val reflective = shell || accent || baseColor == palette.metal
        val brush = when {
            shell -> aeroShellGradient()
            baseColor == palette.metal -> aeroGlassGradient()
            accent -> aeroAccentGradient()
            dark -> aeroDisplayGradient(baseColor)
            else -> Brush.verticalGradient(
                listOf(
                    lerp(baseColor, Color(0xFF3978BC), 0.06f),
                    baseColor,
                    lerp(baseColor, Color.Black, 0.04f),
                ),
            )
        }
        val reflection = Brush.linearGradient(
            0f to Color.White.copy(alpha = if (accent) 0.18f else 0.32f),
            0.30f to Color.White.copy(alpha = 0.09f),
            0.47f to Color.Transparent,
            0.61f to Color.Transparent,
            0.76f to Color(0xFFECFAFF).copy(alpha = if (accent) 0.10f else 0.20f),
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f)),
        )
        val outerEdge = Brush.verticalGradient(
            0f to Color(0xFFDEF5FF),
            0.22f to Color(0xFF83B7E6),
            0.52f to Color(0xFF284E7F),
            0.79f to Color(0xFF416D9C),
            1f to Color(0xFFB1E2FF),
        )
        val innerEdge = if (inset) {
            Brush.verticalGradient(
                listOf(Color(0xFFE0F6FF), Color(0xFF5799D4), Color(0xFF275B92), Color(0xFF85C7F8)),
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.94f), Color(0xFFCAE6FF).copy(alpha = 0.64f), Color.White.copy(alpha = 0.78f)),
            )
        }
        onDrawBehind {
            drawRoundRect(brush, cornerRadius = CornerRadius(r))
            if (reflective) {
                drawRoundRect(reflection, cornerRadius = CornerRadius(r))
            }
            if (rim > 0f) {
                drawRoundRect(
                    outerEdge,
                    topLeft = Offset(rim / 2f, rim / 2f),
                    size = Size(size.width - rim, size.height - rim),
                    cornerRadius = CornerRadius((r - rim / 2f).coerceAtLeast(0f)),
                    style = Stroke(rim),
                )
                drawRoundRect(
                    innerEdge,
                    topLeft = Offset(rim * 1.5f, rim * 1.5f),
                    size = Size(size.width - rim * 3f, size.height - rim * 3f),
                    cornerRadius = CornerRadius((r - rim * 1.5f).coerceAtLeast(0f)),
                    style = Stroke(rim * 0.65f),
                )
            }
        }
    }

internal fun Modifier.silverwaveAeroRoundButton(
    palette: SilverwaveConsolePalette,
    active: Boolean,
): Modifier =
    drawWithCache {
        val radius = size.minDimension / 2f
        val rim = minOf(1.9.dp.toPx(), radius / 4f)
        val center = Offset(size.width / 2f, size.height / 2f)
        val faceRadius = (radius - rim * 1.65f).coerceAtLeast(0f)
        val ring = Brush.verticalGradient(
            0f to Color(0xFFF4FBFF),
            0.19f to Color(0xFF8EBDE8),
            0.49f to Color(0xFF375F8C),
            0.69f to Color(0xFF163A68),
            1f to Color(0xFFCBE9FF),
        )
        val face = Brush.radialGradient(
            colors = if (active) {
                listOf(Color(0xFF4CBEFF), Color(0xFF185EBA), Color(0xFF092F75), Color(0xFF1B5DAD))
            } else {
                listOf(Color(0xFFF3FAFF), Color(0xFFC9E6FB), Color(0xFF88B4D8), Color(0xFFB7DAF1))
            },
            center = center + Offset(-faceRadius * 0.22f, -faceRadius * 0.50f),
            radius = (faceRadius * 1.56f).coerceAtLeast(1f),
        )
        val gloss = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = if (active) 0.42f else 0.70f), Color.Transparent),
            startY = center.y - faceRadius * 0.76f,
            endY = center.y - faceRadius * 0.08f + 0.01f,
        )
        onDrawBehind {
            if (radius > 0f) {
                drawCircle(Color(0xFF173C6C), radius = radius)
                drawCircle(ring, radius = (radius - rim * 0.25f).coerceAtLeast(0f))
                drawCircle(Color(0xFF204B7E), radius = (radius - rim * 1.25f).coerceAtLeast(0f))
                drawCircle(face, radius = faceRadius)
                if (faceRadius > 0f) {
                    drawOval(
                        gloss,
                        topLeft = center + Offset(-faceRadius * 0.69f, -faceRadius * 0.76f),
                        size = Size(faceRadius * 1.38f, faceRadius * 0.68f),
                    )
                    drawCircle(
                        if (active) Color(0xFFC2EBFF).copy(alpha = 0.78f) else palette.edge,
                        radius = faceRadius,
                        style = Stroke(rim * 0.4f),
                    )
                }
            }
        }
    }
