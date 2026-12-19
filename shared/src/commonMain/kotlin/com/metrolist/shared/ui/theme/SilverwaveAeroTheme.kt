/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

internal val AeroConsolePalette = SilverwaveConsolePalette(
    metal = Color(0xFFB0DBF2),
    metalInk = Color(0xFF102E50),
    accent = Color(0xFF0755A7),
    edge = Color(0xFF4B88B4),
    display = Color(0xFF092743),
    displayInk = Color(0xFF9DF9FF),
    signal = Color(0xFF18E1D5),
    selection = Color(0xFF105CA5),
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
                primaryContainer = Color(0xFF105CA5),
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
                inversePrimary = Color(0xFF0755A7),
                surfaceTint = Color(0xFF8CD9FF),
            )
        } else {
            base.copy(
                primary = Color(0xFF0755A7),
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
                surfaceTint = Color(0xFF0755A7),
            )
        }
    return palette.copy(
        primaryFixed = Color(0xFFBDE6FF),
        primaryFixedDim = Color(0xFF8CD9FF),
        onPrimaryFixed = Color(0xFF10364F),
        onPrimaryFixedVariant = Color(0xFF105CA5),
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

// Opaque layered gradients imitate frosted glass without a live backdrop blur.
internal fun aeroGlassGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFFEAF9FF),
        0.12f to Color(0xFFCBEAFF),
        0.44f to Color(0xFFA3D4EF),
        0.49f to Color(0xFF83BDE2),
        0.85f to Color(0xFFB3DDF4),
        1f to Color(0xFFD8F2FF),
    )

internal fun aeroAccentGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFF87D9FF),
        0.09f to Color(0xFF2278BD),
        0.34f to Color(0xFF135EA9),
        0.52f to Color(0xFF074183),
        0.86f to Color(0xFF0B54A3),
        1f to Color(0xFF61B9EE),
    )

internal fun aeroShellGradient(): Brush =
    Brush.verticalGradient(
        0f to Color(0xFFDAF1FF),
        0.16f to Color(0xFF92C8E8),
        0.44f to Color(0xFFB2DFF4),
        0.78f to Color(0xFF83B6D8),
        1f to Color(0xFF5288B3),
    )
