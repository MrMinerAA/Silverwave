/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val LocalSilverwaveXpTheme = staticCompositionLocalOf { false }

// Fixed chrome colors: the shell stays metallic in either content color mode.
val SilverwaveXpSilver = Color(0xFFCED8E5)
val SilverwaveXpInk = Color(0xFF142B4E)
val SilverwaveXpBlue = Color(0xFF194A9B)
val SilverwaveXpEdge = Color(0xFF69819F)
val SilverwaveXpDisplay = Color(0xFF0B192A)
val SilverwaveXpDisplayInk = Color(0xFFB5E7FF)

val SilverwaveXpShapes =
    Shapes(
        extraSmall = RoundedCornerShape(3.dp),
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(6.dp),
        large = RoundedCornerShape(8.dp),
        extraLarge = RoundedCornerShape(12.dp),
    )

/** A distinct cobalt, silver and cyan palette with light and dark variants. */
fun silverwaveXpColorScheme(dark: Boolean): ColorScheme {
    val base = silverwaveRetroColorScheme(dark)
    val palette =
        if (dark) {
            base.copy(
                primary = Color(0xFFA9C9FF),
                onPrimary = Color(0xFF102D62),
                primaryContainer = Color(0xFF244A85),
                onPrimaryContainer = Color(0xFFE7F0FF),
                secondary = Color(0xFFB9CCE7),
                onSecondary = Color(0xFF233C60),
                secondaryContainer = Color(0xFF344D73),
                onSecondaryContainer = Color(0xFFE4EDFC),
                tertiary = Color(0xFF88E3F0),
                onTertiary = Color(0xFF133943),
                tertiaryContainer = Color(0xFF234C5F),
                onTertiaryContainer = Color(0xFFD7F5FF),
                background = Color(0xFF111D33),
                onBackground = Color(0xFFE7EDFA),
                surface = Color(0xFF17253C),
                onSurface = Color(0xFFE7EDFA),
                surfaceVariant = Color(0xFF354867),
                onSurfaceVariant = Color(0xFFC6D4EA),
                surfaceDim = Color(0xFF101B2D),
                surfaceBright = Color(0xFF3F5372),
                surfaceContainerLowest = Color(0xFF0C172B),
                surfaceContainerLow = Color(0xFF1D2E49),
                surfaceContainer = Color(0xFF293D5F),
                surfaceContainerHigh = Color(0xFF354F75),
                surfaceContainerHighest = Color(0xFF405A7D),
                outline = Color(0xFF8CA6CB),
                outlineVariant = Color(0xFF506A91),
                inverseSurface = Color(0xFFE6EDFA),
                inverseOnSurface = Color(0xFF182E51),
                inversePrimary = Color(0xFF2459A4),
                surfaceTint = Color(0xFFA9C9FF),
            )
        } else {
            base.copy(
                primary = Color(0xFF2155A4),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFBDD3FA),
                onPrimaryContainer = Color(0xFF102C5B),
                secondary = Color(0xFF48668C),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD1E1F7),
                onSecondaryContainer = Color(0xFF183B62),
                tertiary = Color(0xFF176F86),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFC7EDF5),
                onTertiaryContainer = Color(0xFF123F50),
                background = Color(0xFFF0F3FA),
                onBackground = Color(0xFF172B4D),
                surface = Color(0xFFF0F3FA),
                onSurface = Color(0xFF172B4D),
                surfaceVariant = Color(0xFFD7E1F1),
                onSurfaceVariant = Color(0xFF385477),
                surfaceDim = Color(0xFFD0DAEB),
                surfaceBright = Color(0xFFFAFCFF),
                surfaceContainerLowest = Color(0xFFFDFEFF),
                surfaceContainerLow = Color(0xFFE6ECF6),
                surfaceContainer = Color(0xFFD5E0F1),
                surfaceContainerHigh = Color(0xFFC7D4E7),
                surfaceContainerHighest = Color(0xFFB7C8E1),
                outline = Color(0xFF59779F),
                outlineVariant = Color(0xFFA0B4D0),
                inverseSurface = Color(0xFF233D63),
                inverseOnSurface = Color(0xFFF0F5FF),
                inversePrimary = Color(0xFFA9C9FF),
                surfaceTint = Color(0xFF2155A4),
            )
        }
    return palette.copy(
        primaryFixed = Color(0xFFD0E0FF),
        primaryFixedDim = Color(0xFFA9C9FF),
        onPrimaryFixed = Color(0xFF102D62),
        onPrimaryFixedVariant = Color(0xFF244A85),
        secondaryFixed = Color(0xFFD1E1F7),
        secondaryFixedDim = Color(0xFFB9CCE7),
        onSecondaryFixed = Color(0xFF183B62),
        onSecondaryFixedVariant = Color(0xFF344D73),
        tertiaryFixed = Color(0xFFC7EDF5),
        tertiaryFixedDim = Color(0xFF88E3F0),
        onTertiaryFixed = Color(0xFF133943),
        onTertiaryFixedVariant = Color(0xFF234C5F),
    )
}

/** Gloss and a two-sided bevel drawn procedurally; no bitmap skin or proprietary assets. */
internal fun Modifier.silverwaveXpChrome(baseColor: Color): Modifier =
    drawWithCache {
        val dark = baseColor.luminance() < 0.35f
        val highlight = lerp(baseColor, Color.White, if (dark) 0.28f else 0.82f)
        val bevel = lerp(baseColor, Color.Black, if (dark) 0.26f else 0.13f)
        val gradient =
            Brush.verticalGradient(
                0f to highlight,
                0.22f to lerp(baseColor, Color.White, if (dark) 0.17f else 0.55f),
                0.48f to baseColor,
                0.50f to lerp(baseColor, Color.Black, if (dark) 0.17f else 0.20f),
                0.94f to lerp(baseColor, Color.White, if (dark) 0.04f else 0.20f),
                1f to bevel,
            )
        val line = 1.dp.toPx()
        onDrawBehind {
            drawRect(gradient)
            if (size.height >= line && size.width >= line) {
                val bright = Color.White.copy(alpha = if (dark) 0.25f else 0.82f)
                val shade = Color.Black.copy(alpha = if (dark) 0.52f else 0.28f)
                drawLine(bright, Offset(0f, line / 2f), Offset(size.width, line / 2f), strokeWidth = line)
                drawLine(bright, Offset(line / 2f, 0f), Offset(line / 2f, size.height), strokeWidth = line)
                drawLine(shade, Offset(0f, size.height - line / 2f), Offset(size.width, size.height - line / 2f), strokeWidth = line)
                drawLine(shade, Offset(size.width - line / 2f, 0f), Offset(size.width - line / 2f, size.height), strokeWidth = line)
            }
        }
    }

internal fun Modifier.silverwaveXpBackdrop(baseColor: Color): Modifier =
    drawWithCache {
        val backdrop =
            Brush.verticalGradient(
                0f to lerp(baseColor, Color(0xFF245FBE), 0.36f),
                0.35f to baseColor,
                0.78f to baseColor,
                1f to lerp(baseColor, Color(0xFF1E4174), 0.28f),
            )
        onDrawBehind { drawRect(backdrop) }
    }
