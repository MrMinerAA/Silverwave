/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val LocalSilverwaveRetroTheme = staticCompositionLocalOf { false }

val SilverwaveRetroShapes =
    Shapes(
        extraSmall = RoundedCornerShape(3.dp),
        small = RoundedCornerShape(5.dp),
        medium = RoundedCornerShape(7.dp),
        large = RoundedCornerShape(9.dp),
        extraLarge = RoundedCornerShape(12.dp),
    )

fun silverwaveRetroColorScheme(dark: Boolean): ColorScheme {
    val palette =
        if (dark) {
            darkColorScheme(
                primary = Color(0xFF9AC9FF),
                onPrimary = Color(0xFF102D4C),
                primaryContainer = Color(0xFF264D74),
                onPrimaryContainer = Color(0xFFE4F1FF),
                secondary = Color(0xFFBECFE2),
                onSecondary = Color(0xFF243950),
                secondaryContainer = Color(0xFF31465D),
                onSecondaryContainer = Color(0xFFE3EEF9),
                tertiary = Color(0xFF9EDDDD),
                onTertiary = Color(0xFF153C40),
                tertiaryContainer = Color(0xFF294D51),
                onTertiaryContainer = Color(0xFFD2F6F4),
                background = Color(0xFF101B29),
                onBackground = Color(0xFFE5EDF6),
                surface = Color(0xFF142233),
                onSurface = Color(0xFFE5EDF6),
                surfaceVariant = Color(0xFF2C4055),
                onSurfaceVariant = Color(0xFFC2D2E3),
                surfaceDim = Color(0xFF101B29),
                surfaceBright = Color(0xFF34495F),
                surfaceContainerLowest = Color(0xFF0D1723),
                surfaceContainerLow = Color(0xFF192B3D),
                surfaceContainer = Color(0xFF22364B),
                surfaceContainerHigh = Color(0xFF2B4259),
                surfaceContainerHighest = Color(0xFF364D64),
                outline = Color(0xFF91A9C0),
                outlineVariant = Color(0xFF526B83),
                inverseSurface = Color(0xFFE2EAF3),
                inverseOnSurface = Color(0xFF172A3D),
                inversePrimary = Color(0xFF245E91),
                surfaceTint = Color(0xFF9AC9FF),
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF245E91),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFBCD7ED),
                onPrimaryContainer = Color(0xFF153653),
                secondary = Color(0xFF465F79),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD5E2EF),
                onSecondaryContainer = Color(0xFF213B55),
                tertiary = Color(0xFF336C70),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFCEE8E7),
                onTertiaryContainer = Color(0xFF204C50),
                background = Color(0xFFF0F4F9),
                onBackground = Color(0xFF172C40),
                surface = Color(0xFFEDF2F8),
                onSurface = Color(0xFF172C40),
                surfaceVariant = Color(0xFFD9E4EE),
                onSurfaceVariant = Color(0xFF3D566F),
                surfaceDim = Color(0xFFD1DEE9),
                surfaceBright = Color(0xFFF6F9FC),
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = Color(0xFFE7EEF5),
                surfaceContainer = Color(0xFFDAE5EF),
                surfaceContainerHigh = Color(0xFFD0DEEB),
                surfaceContainerHighest = Color(0xFFC4D5E6),
                outline = Color(0xFF667F97),
                outlineVariant = Color(0xFFB3C3D3),
                inverseSurface = Color(0xFF233B52),
                inverseOnSurface = Color(0xFFEDF5FC),
                inversePrimary = Color(0xFF9AC9FF),
                surfaceTint = Color(0xFF245E91),
            )
        }
    return palette.copy(
        primaryFixed = Color(0xFFD5E8FF),
        primaryFixedDim = Color(0xFF9AC9FF),
        onPrimaryFixed = Color(0xFF102D4C),
        onPrimaryFixedVariant = Color(0xFF264D74),
        secondaryFixed = Color(0xFFD5E2EF),
        secondaryFixedDim = Color(0xFFBECFE2),
        onSecondaryFixed = Color(0xFF213B55),
        onSecondaryFixedVariant = Color(0xFF31465D),
        tertiaryFixed = Color(0xFFD2F6F4),
        tertiaryFixedDim = Color(0xFF9EDDDD),
        onTertiaryFixed = Color(0xFF153C40),
        onTertiaryFixedVariant = Color(0xFF294D51),
    )
}

// Draws the metal finish only; existing controls own layout, touch targets and accessibility.
@Composable
fun Modifier.silverwaveMetalPanel(baseColor: Color): Modifier =
    if (LocalSilverwaveConsoleLayout.current && baseColor != Color.Black) {
        silverwaveXpChrome(baseColor)
    } else {
        silverwaveSteelPanel(baseColor)
    }

private fun Modifier.silverwaveSteelPanel(baseColor: Color): Modifier =
    drawWithCache {
        val dark = baseColor.luminance() < 0.35f
        val highlight = lerp(baseColor, Color.White, if (dark) 0.12f else 0.50f)
        val shadow = lerp(baseColor, Color.Black, if (dark) 0.15f else 0.07f)
        val brush =
            Brush.verticalGradient(
                0f to highlight,
                0.42f to baseColor,
                0.43f to lerp(baseColor, Color.Black, 0.04f),
                1f to shadow,
            )
        val line = 1.dp.toPx()
        onDrawBehind {
            drawRect(brush)
            if (size.height >= line) {
                drawLine(
                    color = Color.White.copy(alpha = if (dark) 0.16f else 0.68f),
                    start = Offset(0f, line / 2f),
                    end = Offset(size.width, line / 2f),
                    strokeWidth = line,
                )
                drawLine(
                    color = Color.Black.copy(alpha = if (dark) 0.44f else 0.20f),
                    start = Offset(0f, size.height - line / 2f),
                    end = Offset(size.width, size.height - line / 2f),
                    strokeWidth = line,
                )
            }
        }
    }

@Composable
fun Modifier.silverwavePlayerBackdrop(baseColor: Color): Modifier =
    if (LocalSilverwaveConsoleLayout.current && baseColor != Color.Black) {
        silverwaveXpBackdrop(baseColor)
    } else {
        silverwaveSteelBackdrop(baseColor)
    }

private fun Modifier.silverwaveSteelBackdrop(baseColor: Color): Modifier =
    drawWithCache {
        val backdrop =
            Brush.verticalGradient(
                listOf(
                    lerp(baseColor, Color.White, 0.07f),
                    baseColor,
                    lerp(baseColor, Color.Black, 0.05f),
                ),
            )
        onDrawBehind { drawRect(backdrop) }
    }
