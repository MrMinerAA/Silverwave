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

// Cached opaque gradients approximate glass without real-time backdrop blur.
internal fun aeroGlassGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFFF5FCFF),
        0.07f to Color(0xFFDBF1FF),
        0.27f to Color(0xFFC6E4FA),
        0.47f to Color(0xFF9CC6EB),
        0.51f to Color(0xFF79B3DF),
        0.74f to Color(0xFFB5DDF5),
        0.94f to Color(0xFFD3EFFF),
        1f to Color(0xFF88BDE9),
    )

internal fun aeroAccentGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFF9BE5FF),
        0.06f to Color(0xFF2989E9),
        0.24f to Color(0xFF1269D1),
        0.44f to Color(0xFF124FAE),
        0.51f to Color(0xFF082D81),
        0.80f to Color(0xFF084AB7),
        0.95f to Color(0xFF267EE1),
        1f to Color(0xFF7BCBFF),
    )

internal fun aeroShellGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFFD6EEFF),
        0.06f to Color(0xFF8DBCE5),
        0.25f to Color(0xFFC3DFF6),
        0.61f to Color(0xFFA2CDEF),
        0.92f to Color(0xFFB7DBF5),
        1f to Color(0xFF6EACE2),
    )

/** Thin illuminated glass lip, sized to the existing control rather than the XP sculpted silhouette. */
internal fun Modifier.silverwaveAeroPanel(
    palette: SilverwaveConsolePalette,
    baseColor: Color,
    radius: Dp = 7.dp,
    shell: Boolean = false,
    inset: Boolean = false,
): Modifier =
    drawWithCache {
        val r = minOf(radius.toPx(), size.minDimension / 2f)
        val rim = minOf(1.dp.toPx(), size.minDimension / 6f)
        val dark = baseColor.luminance() < 0.35f && !shell
        val brush = when {
            shell -> aeroShellGradient()
            baseColor == palette.metal -> aeroGlassGradient()
            baseColor == palette.accent || baseColor == palette.selection -> aeroAccentGradient()
            inset && baseColor == Color.Black -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
            else -> Brush.verticalGradient(
                listOf(
                    lerp(baseColor, Color(0xFF3978BC), if (dark) 0.14f else 0.06f),
                    baseColor,
                    lerp(baseColor, Color.Black, if (dark) 0.16f else 0.04f),
                ),
            )
        }
        val edge = Brush.verticalGradient(
            0f to Color(0xFFC9EDFF),
            0.36f to Color(0xFF7FBCF0),
            0.61f to Color(0xFF315E98),
            1f to Color(0xFF9CD9FF),
        )
        val innerEdge = if (inset) Color(0xFF4D8BCC) else Color.White
        onDrawBehind {
            drawRoundRect(brush, cornerRadius = CornerRadius(r))
            if (rim > 0f) {
                drawRoundRect(
                    edge,
                    topLeft = Offset(rim / 2f, rim / 2f),
                    size = Size(size.width - rim, size.height - rim),
                    cornerRadius = CornerRadius((r - rim / 2f).coerceAtLeast(0f)),
                    style = Stroke(rim),
                )
                drawRoundRect(
                    innerEdge.copy(alpha = if (dark) 0.58f else 0.85f),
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
        val rim = minOf(1.5.dp.toPx(), radius / 4f)
        val ring = Brush.verticalGradient(
            listOf(Color(0xFFEAF9FF), Color(0xFF76ADE4), Color(0xFF315E98), Color(0xFFB5E5FF)),
        )
        val fill = if (active) aeroAccentGradient() else aeroGlassGradient()
        onDrawBehind {
            if (radius > 0f) {
                drawCircle(Color(0xFF244D87), radius = radius)
                drawCircle(ring, radius = (radius - rim * 0.4f).coerceAtLeast(0f))
                drawCircle(fill, radius = (radius - rim * 1.4f).coerceAtLeast(0f))
                drawCircle(
                    if (active) Color(0xFFC2EBFF).copy(alpha = 0.8f) else palette.edge,
                    radius = (radius - rim * 1.5f).coerceAtLeast(0f),
                    style = Stroke(rim * 0.6f),
                )
            }
        }
    }
