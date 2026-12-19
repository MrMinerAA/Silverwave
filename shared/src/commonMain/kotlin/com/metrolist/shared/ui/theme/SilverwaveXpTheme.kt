/*
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

// Layout is a platform decision, independent of the user's color preset.
val LocalSilverwaveConsoleLayout = staticCompositionLocalOf { false }

private val XpMetal = Color(0xFFC8CDE7)
private val XpInk = Color(0xFF111A46)
private val XpAccent = Color(0xFF123BAB)
private val XpEdge = Color(0xFF737DA8)
private val XpDisplay = Color(0xFF171C49)
private val XpDisplayInk = Color(0xFF8AF7FF)
private val XpSignal = Color(0xFF68E844)

data class SilverwaveConsolePalette(
    val metal: Color,
    val metalInk: Color,
    val accent: Color,
    val edge: Color,
    val display: Color,
    val displayInk: Color,
    val signal: Color,
    val selection: Color,
    val xpColors: Boolean,
    val aeroColors: Boolean = false,
) {
    // Keep the original XP highlights, but shade other presets using their own hue.
    fun metalShade(reference: Color): Color = shade(reference, XpMetal, metal)
    fun accentShade(reference: Color): Color = shade(reference, XpAccent, accent)
    fun signalShade(reference: Color): Color = shade(reference, XpSignal, signal)
    fun displayShade(reference: Color): Color = shade(reference, XpDisplay, display)

    private fun shade(reference: Color, xpBase: Color, base: Color): Color {
        if (xpColors && base == xpBase) return reference
        fun tone(color: Color) = (color.red + color.green + color.blue) / 3f
        val source = tone(reference)
        val anchor = tone(xpBase)
        return if (source >= anchor) {
            lerp(base, Color.White, ((source - anchor) / (1f - anchor)).coerceIn(0f, 1f))
        } else {
            lerp(base, Color.Black, ((anchor - source) / anchor).coerceIn(0f, 1f))
        }.copy(alpha = reference.alpha)
    }
}

private val XpConsolePalette = SilverwaveConsolePalette(
    metal = XpMetal,
    metalInk = XpInk,
    accent = XpAccent,
    edge = XpEdge,
    display = XpDisplay,
    displayInk = XpDisplayInk,
    signal = XpSignal,
    selection = Color(0xFF5256B8),
    xpColors = true,
)

val LocalSilverwaveConsolePalette = staticCompositionLocalOf { XpConsolePalette }

val consolePalette: SilverwaveConsolePalette
    @Composable get() = LocalSilverwaveConsolePalette.current

fun silverwaveConsolePalette(
    scheme: ColorScheme,
    xpColors: Boolean,
    pureBlack: Boolean,
    aeroColors: Boolean = false,
): SilverwaveConsolePalette {
    if (aeroColors) return if (pureBlack) AeroConsolePalette.copy(display = Color.Black) else AeroConsolePalette
    if (xpColors) return if (pureBlack) XpConsolePalette.copy(display = Color.Black) else XpConsolePalette
    // Metal remains light enough for dark labels; displays and selected controls remain dark for white text.
    fun darken(color: Color, maxLuminance: Float): Color {
        var result = color
        while (result.luminance() > maxLuminance) result = lerp(result, Color.Black, 0.12f)
        return result
    }
    fun brighten(color: Color, minLuminance: Float): Color {
        var result = color
        while (result.luminance() < minLuminance) result = lerp(result, Color.White, 0.12f)
        return result
    }
    val accent = darken(scheme.primary, 0.13f)
    val metal = brighten(lerp(scheme.primary, Color.White, 0.68f), 0.62f)
    val display = if (pureBlack) Color.Black else lerp(accent, Color.Black, 0.58f)
    return SilverwaveConsolePalette(
        metal = metal,
        metalInk = darken(scheme.primary, 0.035f),
        accent = accent,
        edge = lerp(metal, Color.Black, 0.43f),
        display = display,
        displayInk = brighten(scheme.tertiary, 0.7f),
        signal = brighten(scheme.tertiary, 0.48f),
        selection = darken(lerp(accent, scheme.primaryContainer, 0.28f), 0.16f),
        xpColors = false,
    )
}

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
                primaryContainer = Color(0xFF2040B0),
                onPrimaryContainer = Color(0xFFE7F0FF),
                secondary = Color(0xFFB9CCE7),
                onSecondary = Color(0xFF233C60),
                secondaryContainer = Color(0xFF344D73),
                onSecondaryContainer = Color(0xFFE4EDFC),
                tertiary = Color(0xFF88E3F0),
                onTertiary = Color(0xFF133943),
                tertiaryContainer = Color(0xFF234C5F),
                onTertiaryContainer = Color(0xFFD7F5FF),
                background = Color(0xFF151936),
                onBackground = Color(0xFFE7EDFA),
                surface = Color(0xFF1E2347),
                onSurface = Color(0xFFE7EDFA),
                surfaceVariant = Color(0xFF354867),
                onSurfaceVariant = Color(0xFFC6D4EA),
                surfaceDim = Color(0xFF101B2D),
                surfaceBright = Color(0xFF3F5372),
                surfaceContainerLowest = Color(0xFF141837),
                surfaceContainerLow = Color(0xFF23284C),
                surfaceContainer = Color(0xFF2C345B),
                surfaceContainerHigh = Color(0xFF414B77),
                surfaceContainerHighest = Color(0xFF505D91),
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
        onPrimaryFixedVariant = Color(0xFF2040B0),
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
@Composable
internal fun Modifier.silverwaveXpChrome(baseColor: Color): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val dark = baseColor.luminance() < 0.35f
        val highlight = lerp(baseColor, Color.White, if (dark) 0.28f else 0.82f)
        val bevel = lerp(baseColor, Color.Black, if (dark) 0.26f else 0.13f)
        val gradient =
            when (baseColor) {
                palette.metal ->
                    if (palette.aeroColors) {
                        aeroGlassGradient()
                    } else {
                        Brush.verticalGradient(
                            0f to palette.metalShade(Color(0xFFF8FAFF)),
                            0.12f to palette.metalShade(Color(0xFFE3E5F5)),
                            0.36f to palette.metalShade(Color(0xFFBFC5E3)),
                            0.52f to palette.metalShade(Color(0xFFA3ADD1)),
                            0.70f to palette.metalShade(Color(0xFFCED5EF)),
                            0.91f to palette.metalShade(Color(0xFFECEFFF)),
                            1f to palette.metalShade(Color(0xFF8592BA)),
                        )
                    }
                palette.accent ->
                    if (palette.aeroColors) {
                        aeroAccentGradient()
                    } else {
                        Brush.verticalGradient(
                            0f to palette.accentShade(Color(0xFF5B9DFF)),
                            0.10f to palette.accentShade(Color(0xFF2C64F1)),
                            0.35f to palette.accentShade(Color(0xFF1744C7)),
                            0.52f to palette.accentShade(Color(0xFF08277C)),
                            0.82f to palette.accentShade(Color(0xFF1742BE)),
                            1f to palette.accentShade(Color(0xFF3678FF)),
                        )
                    }
                else ->
                    Brush.verticalGradient(
                        0f to highlight,
                        0.22f to lerp(baseColor, Color.White, if (dark) 0.17f else 0.55f),
                        0.48f to baseColor,
                        0.50f to lerp(baseColor, Color.Black, if (dark) 0.17f else 0.20f),
                        0.94f to lerp(baseColor, Color.White, if (dark) 0.04f else 0.20f),
                        1f to bevel,
                    )
            }
        val line = 1.dp.toPx()
        onDrawBehind {
            drawRect(gradient)
            if (baseColor == palette.metal || baseColor == palette.accent) {
                val rim = minOf(2.dp.toPx(), size.minDimension / 4f)
                if (rim > 0f) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.68f),
                        topLeft = Offset(rim, rim),
                        size = Size(size.width - rim * 2, size.height - rim * 2),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = Stroke(1.dp.toPx()),
                    )
                }
            }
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
}

@Composable
internal fun Modifier.silverwaveXpBackdrop(baseColor: Color): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val backdrop =
            Brush.verticalGradient(
                0f to lerp(baseColor, palette.accentShade(Color(0xFF245FBE)), 0.36f),
                0.35f to baseColor,
                0.78f to baseColor,
                1f to lerp(baseColor, palette.accentShade(Color(0xFF1E4174)), 0.28f),
            )
        onDrawBehind { drawRect(backdrop) }
    }
}

/** A broad pearlescent console rim, with curved reflections rather than a flat color fill. */
@Composable
fun Modifier.silverwaveXpDeck(): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val radius = minOf(12.dp.toPx(), size.minDimension / 2f)
        val edge = minOf(2.dp.toPx(), size.minDimension / 4f)
        val metal =
            if (palette.aeroColors) {
                aeroGlassGradient()
            } else {
                Brush.verticalGradient(
                    0f to palette.metalShade(Color(0xFFF9FBFF)),
                    0.16f to palette.metalShade(Color(0xFFDCE0F5)),
                    0.38f to palette.metalShade(Color(0xFFA5ADD2)),
                    0.58f to palette.metalShade(Color(0xFFCCD1E9)),
                    0.86f to palette.metalShade(Color(0xFFE8ECFF)),
                    1f to palette.metalShade(Color(0xFF818BB4)),
                )
            }
        val reflection =
            Path().apply {
                moveTo(0f, size.height * 0.31f)
                cubicTo(
                    size.width * 0.18f, -size.height * 0.06f,
                    size.width * 0.35f, size.height * 0.39f,
                    size.width * 0.57f, size.height * 0.19f,
                )
                cubicTo(
                    size.width * 0.76f, size.height * 0.02f,
                    size.width * 0.90f, size.height * 0.13f,
                    size.width, size.height * 0.04f,
                )
            }
        onDrawBehind {
            drawRoundRect(metal, cornerRadius = CornerRadius(radius))
            if (edge > 0f) {
                drawRoundRect(
                    color = palette.edge,
                    cornerRadius = CornerRadius(radius),
                    style = Stroke(edge),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    topLeft = Offset(edge, edge),
                    size = Size(size.width - 2 * edge, size.height - 2 * edge),
                    cornerRadius = CornerRadius((radius - edge).coerceAtLeast(0f)),
                    style = Stroke(edge / 2f),
                )
                drawPath(reflection, Color.White.copy(alpha = 0.52f), style = Stroke(edge / 2f))
            }
        }
    }
}

/** Continuous pearlescent surround underneath the inset screens and controls. */
@Composable
fun Modifier.silverwaveXpConsoleShell(): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val radius = minOf(16.dp.toPx(), size.minDimension / 2f)
        val rim = minOf(3.dp.toPx(), size.minDimension / 6f)
        val shell =
            if (palette.aeroColors) {
                aeroShellGradient()
            } else {
                Brush.verticalGradient(
                    0f to palette.metalShade(Color(0xFFE7EBFF)),
                    0.14f to palette.metalShade(Color(0xFFAAB2D7)),
                    0.40f to palette.metalShade(Color(0xFFBFC6E6)),
                    0.72f to palette.metalShade(Color(0xFF909AC9)),
                    1f to palette.metalShade(Color(0xFF60679F)),
                )
            }
        val edge = Brush.verticalGradient(
            0f to Color.White,
            0.38f to palette.metalShade(Color(0xFF8B95BC)),
            0.73f to palette.metalShade(Color(0xFFECEFFF)),
            1f to palette.metalShade(Color(0xFF424D88)),
        )
        onDrawBehind {
            drawRoundRect(shell, cornerRadius = CornerRadius(radius))
            if (rim > 0f) {
                drawRoundRect(edge, topLeft = Offset(rim / 2f, rim / 2f),
                    size = Size(size.width - rim, size.height - rim),
                    cornerRadius = CornerRadius((radius - rim / 2f).coerceAtLeast(0f)),
                    style = Stroke(rim))
                drawRoundRect(palette.metalShade(Color(0xFFF9FBFF)).copy(alpha = 0.85f), topLeft = Offset(rim, rim),
                    size = Size(size.width - rim * 2f, size.height - rim * 2f),
                    cornerRadius = CornerRadius((radius - rim).coerceAtLeast(0f)),
                    style = Stroke(0.75.dp.toPx()))
            }
        }
    }
}

/** Sculpted metal transport surround, with broad rounded shoulders and a flowing top edge. */
@Composable
fun Modifier.silverwaveXpSculptedDeck(): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val w = size.width
        val h = size.height
        val rim = minOf(2.dp.toPx(), size.minDimension / 8f)
        val contour = Path().apply {
            moveTo(rim, h * 0.28f)
            cubicTo(w * 0.015f, h * 0.07f, w * 0.12f, rim, w * 0.25f, h * 0.08f)
            cubicTo(w * 0.37f, h * 0.14f, w * 0.46f, rim, w * 0.58f, rim)
            cubicTo(w * 0.72f, rim, w * 0.82f, h * 0.10f, w * 0.91f, h * 0.06f)
            cubicTo(w * 0.97f, h * 0.04f, w - rim, h * 0.13f, w - rim, h * 0.31f)
            lineTo(w - rim, h * 0.71f)
            cubicTo(w - rim, h * 0.84f, w * 0.91f, h * 0.97f, w * 0.77f, h - rim)
            lineTo(w * 0.23f, h - rim)
            cubicTo(w * 0.09f, h * 0.97f, rim, h * 0.84f, rim, h * 0.71f)
            close()
        }
        val metal =
            if (palette.aeroColors) {
                aeroGlassGradient()
            } else {
                Brush.verticalGradient(
                    0f to palette.metalShade(Color(0xFFFFFFFF)),
                    0.13f to palette.metalShade(Color(0xFFE9EEFF)),
                    0.32f to palette.metalShade(Color(0xFFA3AED2)),
                    0.52f to palette.metalShade(Color(0xFFF0F3FF)),
                    0.75f to palette.metalShade(Color(0xFFABB5D8)),
                    0.92f to palette.metalShade(Color(0xFFDCE3FA)),
                    1f to palette.metalShade(Color(0xFF7E88B3)),
                )
            }
        val cast = Brush.horizontalGradient(listOf(
            palette.metalShade(Color(0xFF596699)).copy(alpha = 0.35f),
            Color.Transparent,
            Color.White.copy(alpha = 0.26f),
            Color.Transparent,
            palette.metalShade(Color(0xFF586292)).copy(alpha = 0.30f),
        ))
        val highlight = Path().apply {
            moveTo(w * 0.035f, h * 0.26f)
            cubicTo(w * 0.16f, h * 0.02f, w * 0.25f, h * 0.22f, w * 0.42f, h * 0.12f)
            cubicTo(w * 0.62f, h * 0.02f, w * 0.76f, h * 0.21f, w * 0.96f, h * 0.13f)
        }
        onDrawBehind {
            drawPath(contour, metal)
            drawPath(contour, cast)
            if (rim > 0f) {
                drawPath(contour, palette.metalShade(Color(0xFF6874A2)), style = Stroke(rim))
                drawPath(highlight, Color.White.copy(alpha = 0.88f), style = Stroke(rim))
            }
        }
    }
}

/** A silver caption without the heavy double bevel used on interactive buttons. */
@Composable
fun Modifier.silverwaveXpCaption(): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val metal =
            if (palette.aeroColors) {
                aeroGlassGradient()
            } else {
                Brush.verticalGradient(
                    0f to palette.metalShade(Color(0xFFF5F7FF)),
                    0.18f to palette.metalShade(Color(0xFFDCE2F6)),
                    0.78f to palette.metalShade(Color(0xFFB5BEDF)),
                    1f to palette.metalShade(Color(0xFF8794BE)),
                )
            }
        onDrawBehind {
            drawRect(metal)
            drawLine(Color.White, Offset.Zero, Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
        }
    }
}

/** A small illuminated activity lamp rather than a flat green dot. */
@Composable
fun Modifier.silverwaveXpLamp(active: Boolean = true): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val r = size.minDimension / 2f
        val lamp = Brush.radialGradient(
            colors = if (active) listOf(palette.signalShade(Color(0xFFF3FFB2)), palette.signalShade(Color(0xFF84F52B)), palette.signalShade(Color(0xFF31910C)))
                else listOf(palette.metalShade(Color(0xFFE1E8FF)), palette.metalShade(Color(0xFF8794B9)), palette.metalShade(Color(0xFF535E8A))),
            center = Offset(size.width * 0.36f, size.height * 0.30f),
            radius = r * 1.55f,
        )
        onDrawBehind {
            if (r > 0f) {
                drawCircle(palette.metalShade(Color(0xFF49567C)), radius = r)
                drawCircle(lamp, radius = r * 0.77f)
                drawCircle(Color.White.copy(alpha = 0.65f), radius = r * 0.23f, center = Offset(size.width * 0.36f, size.height * 0.30f))
            }
        }
    }
}

/** Inset screen with a polished lip and a darker inner edge. Content color is supplied by the caller. */
@Composable
fun Modifier.silverwaveXpRecessedPanel(baseColor: Color = consolePalette.display): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val radius = minOf(9.dp.toPx(), size.minDimension / 2f)
        val rim = minOf(1.5.dp.toPx(), size.minDimension / 4f)
        val shade = Brush.verticalGradient(listOf(lerp(baseColor, palette.displayShade(Color(0xFF43477B)), 0.22f), baseColor, lerp(baseColor, Color.Black, 0.14f)))
        onDrawBehind {
            drawRoundRect(shade, cornerRadius = CornerRadius(radius))
            if (rim > 0f) {
                drawRoundRect(
                    Color.White.copy(alpha = 0.72f),
                    cornerRadius = CornerRadius(radius),
                    style = Stroke(rim),
                )
                drawRoundRect(
                    palette.edge,
                    topLeft = Offset(rim, rim),
                    size = Size(size.width - rim * 2, size.height - rim * 2),
                    cornerRadius = CornerRadius((radius - rim).coerceAtLeast(0f)),
                    style = Stroke(rim),
                )
            }
        }
    }
}

/** Metallic ring and glossy cobalt center for compact transport buttons. */
@Composable
fun Modifier.silverwaveXpRoundButton(active: Boolean = true): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val radius = size.minDimension / 2f
        val ring = Brush.verticalGradient(0f to Color.White, 0.25f to palette.metalShade(Color(0xFFB2BEDD)), 0.45f to palette.metalShade(Color(0xFF536087)), 0.75f to palette.metalShade(Color(0xFFE7ECFF)), 1f to palette.metalShade(Color(0xFF8290BC)))
        val centerBrush =
            if (active) {
                if (palette.aeroColors) {
                    aeroAccentGradient()
                } else {
                    Brush.verticalGradient(
                        0f to palette.accentShade(Color(0xFF70B5FF)),
                        0.25f to palette.accentShade(Color(0xFF2055E2)),
                        0.51f to palette.accentShade(Color(0xFF082B9C)),
                        0.88f to palette.accentShade(Color(0xFF143EAD)),
                        1f to palette.accentShade(Color(0xFF71ABFF)),
                    )
                }
            } else {
                Brush.verticalGradient(listOf(palette.metalShade(Color(0xFFF0F3FF)), palette.metal, palette.edge))
            }
        val ringWidth = minOf(4.dp.toPx(), radius / 3f)
        onDrawBehind {
            drawCircle(palette.metalShade(Color(0xFF475578)), radius = radius)
            drawCircle(ring, radius = (radius - 0.75.dp.toPx()).coerceAtLeast(0f))
            drawCircle(centerBrush, radius = (radius - ringWidth).coerceAtLeast(0f))
            if (radius > ringWidth) {
                drawCircle(
                    palette.accentShade(Color(0xFF0C235C)),
                    radius = radius - ringWidth,
                    style = Stroke(1.dp.toPx()),
                )
            }
        }
    }
}

/** Thin cobalt rails around the app, without changing system insets or touch layout. */
@Composable
fun Modifier.silverwaveXpFrame(): Modifier {
    val palette = consolePalette
    return drawWithCache {
        val rail = minOf(2.dp.toPx(), size.width / 4f)
        val blue = Brush.verticalGradient(listOf(palette.accentShade(Color(0xFF64A3FF)), palette.accentShade(Color(0xFF0B2C84)), palette.accentShade(Color(0xFF366EF8))))
        onDrawWithContent {
            drawContent()
            if (rail > 0f) {
                drawRect(blue, size = Size(rail, size.height))
                drawRect(blue, topLeft = Offset(size.width - rail, 0f), size = Size(rail, size.height))
            }
        }
    }
}
