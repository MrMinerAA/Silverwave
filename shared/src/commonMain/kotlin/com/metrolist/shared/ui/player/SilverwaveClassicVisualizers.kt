/**
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.player

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.AudioVisualizationFrame
import com.metrolist.shared.settings.SilverwaveVisualizerMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

private val tau = (2.0 * PI).toFloat()
private const val TERRAIN_DEPTH = 24

internal val SilverwaveVisualizerMode.usesClassicMotion: Boolean
    get() =
        when (this) {
            SilverwaveVisualizerMode.PRISM_BLOOM,
            SilverwaveVisualizerMode.AURORA_RIBBONS,
            SilverwaveVisualizerMode.STAR_TUNNEL,
            SilverwaveVisualizerMode.PLASMA_CURRENTS,
            SilverwaveVisualizerMode.SPECTRUM_TERRAIN,
            -> true
            else -> false
        }

/** Phase advances with the measured energy, and terrain stores only a short history of actual PCM analysis. */
internal data class ClassicVisualizerMotion(
    val phase: Float = 0f,
    val terrain: List<FloatArray> = emptyList(),
) {
    fun advance(
        frame: AudioVisualizationFrame,
        rememberTerrain: Boolean,
    ): ClassicVisualizerMotion {
        val energy = frame.levels.energy()
        val bass = frame.levels.bass()
        return ClassicVisualizerMotion(
            phase = (phase + 0.23f * sqrt(energy) + 0.12f * bass) % tau,
            terrain =
                if (rememberTerrain) {
                    (terrain + listOf(frame.levels)).takeLast(TERRAIN_DEPTH)
                } else {
                    emptyList()
                },
        )
    }
}

private val cobalt = Color(0xFF286DFF)
private val ice = Color(0xFF5CE5FF)
private val lilac = Color(0xFFC782FF)
private val rose = Color(0xFFFF4FA4)
private val lime = Color(0xFF8EF7AF)
private val gold = Color(0xFFFFC467)
private val deep = Color(0xFF050818)
private val prismColors = listOf(cobalt, ice, lime, gold, rose, lilac)

private fun FloatArray.energy(): Float = if (isEmpty()) 0f else average().toFloat().coerceIn(0f, 1f)

private fun FloatArray.bass(): Float {
    val count = size.coerceAtMost(4)
    if (count == 0) return 0f
    return (sumOfFirst(count) / count).coerceIn(0f, 1f)
}

private fun FloatArray.sumOfFirst(count: Int): Float {
    var sum = 0f
    for (i in 0 until count) sum += this[i]
    return sum
}

private fun FloatArray.band(position: Float): Float {
    if (isEmpty()) return 0f
    val index = position.coerceIn(0f, 1f) * lastIndex
    val low = index.toInt()
    val high = (low + 1).coerceAtMost(lastIndex)
    val mix = index - low
    return (this[low] + (this[high] - this[low]) * mix).coerceIn(0f, 1f)
}

private fun polar(angle: Float, radius: Float): Offset = Offset(cos(angle) * radius, sin(angle) * radius)

private fun Path.point(index: Int, point: Offset) {
    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
}

private fun prismColor(position: Float): Color {
    val hue = position - floor(position)
    val index = hue * prismColors.size
    val left = index.toInt().coerceAtMost(prismColors.lastIndex)
    return lerp(prismColors[left], prismColors[(left + 1) % prismColors.size], index - left)
}

internal fun DrawScope.drawClassicVisualizer(
    mode: SilverwaveVisualizerMode,
    frame: AudioVisualizationFrame,
    motion: ClassicVisualizerMotion,
) {
    clipRect {
        drawRect(deep)
        when (mode) {
            SilverwaveVisualizerMode.PRISM_BLOOM -> drawPrismBloom(frame.levels, motion.phase)
            SilverwaveVisualizerMode.AURORA_RIBBONS -> drawAuroraRibbons(frame.levels, motion.phase)
            SilverwaveVisualizerMode.STAR_TUNNEL -> drawStarTunnel(frame.levels, motion.phase)
            SilverwaveVisualizerMode.PLASMA_CURRENTS -> drawPlasmaCurrents(frame.levels, motion.phase)
            SilverwaveVisualizerMode.SPECTRUM_TERRAIN -> drawSpectrumTerrain(motion.terrain)
            else -> Unit
        }
    }
}

/** Concentric stained-glass rosettes with mirrored, band-driven facets. */
private fun DrawScope.drawPrismBloom(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    val bass = bands.bass()
    if (energy <= 0.001f) return
    val scale = size.minDimension * 0.46f
    drawCircle(
        brush = Brush.radialGradient(listOf(lilac.copy(alpha = energy * 0.32f), Color.Transparent), center, scale),
        radius = scale,
    )
    for (ring in 4 downTo 0) {
        val points = 12 + ring * 6
        val radius = scale * (0.24f + ring * 0.15f)
        val turn = phase * if (ring % 2 == 0) 1 else -1
        val path = Path()
        for (i in 0 until points) {
            val angle = tau * i / points + turn + ring * 0.17f
            val mirroredBand = bands.band(abs(sin(tau * i / points * 3f)))
            val tooth = if (i % 2 == 0) 1f else 0.64f + mirroredBand * 0.2f
            val point = center + polar(angle, radius * tooth * (0.76f + bass * 0.18f + mirroredBand * 0.24f))
            path.point(i, point)
            val nextAngle = tau * (i + 1) / points + turn + ring * 0.17f
            val facet = Path().apply {
                moveTo(point.x, point.y)
                val inner = center + polar(angle + 0.12f, radius * 0.34f)
                lineTo(inner.x, inner.y)
                val next = center + polar(nextAngle, radius * (0.60f + mirroredBand * 0.24f))
                lineTo(next.x, next.y)
                close()
            }
            val color = prismColor((i % 6) / 6f + ring * 0.13f + phase / tau)
            drawPath(facet, color.copy(alpha = (0.12f + mirroredBand * 0.46f) * energy.coerceAtMost(0.85f)))
        }
        path.close()
        val color = prismColor(ring / 5f + phase / tau)
        drawPath(path, color.copy(alpha = 0.12f * energy), style = Stroke(7.dp.toPx()))
        drawPath(path, color.copy(alpha = 0.3f + energy * 0.65f), style = Stroke(1.6.dp.toPx()))
    }
}

/** Translucent curtains formed from the spectrum; the phase controls their drift and twist. */
private fun DrawScope.drawAuroraRibbons(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    if (energy <= 0.001f) return
    val colors = listOf(cobalt, lilac, ice, lime, rose)
    for (layer in colors.indices) {
        val color = colors[layer]
        val path = Path()
        val edge = Path()
        val points = 80
        fun ridge(t: Float): Float {
            val band = bands.band(t)
            return size.height *
                (0.22f + layer * 0.135f +
                    sin(t * tau * 1.5f + phase + layer * 0.71f) * (0.035f + band * 0.12f) +
                    cos(t * tau * 2.5f - phase * 2f + layer) * band * 0.035f)
        }
        for (i in 0..points) {
            val t = i / points.toFloat()
            val point = Offset(size.width * t, ridge(t))
            path.point(i, point)
            edge.point(i, point)
        }
        for (i in points downTo 0) {
            val t = i / points.toFloat()
            val width = size.height * (0.025f + bands.band(t) * (0.055f + layer * 0.009f))
            path.lineTo(size.width * t, ridge(t) + width)
        }
        path.close()
        drawPath(
            path,
            brush =
                Brush.horizontalGradient(
                    listOf(color.copy(alpha = 0.04f), color.copy(alpha = 0.25f + energy * 0.48f), ice.copy(alpha = 0.08f)),
                ),
        )
        drawPath(edge, color.copy(alpha = energy * 0.3f), style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
        drawPath(edge, color.copy(alpha = 0.25f + energy * 0.65f), style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round))
    }
}

/** Perspective star trails fade at both ends of their travel rather than flashing on wraparound. */
private fun DrawScope.drawStarTunnel(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    val bass = bands.bass()
    if (energy <= 0.001f) return
    val radius = size.minDimension * 0.53f
    val focus = center + Offset(sin(phase) * radius * 0.09f, cos(phase * 2f) * radius * 0.055f)
    drawCircle(
        brush = Brush.radialGradient(listOf(cobalt.copy(alpha = 0.35f * energy), Color.Transparent), focus, radius),
        center = focus,
        radius = radius,
    )
    for (i in 0 until 76) {
        val angle = i * 2.3999632f + sin(phase) * 0.3f
        val lane = (i * 37 % 77) / 77f
        val progress = (lane + phase / tau) % 1f
        val level = bands.band((i % bands.size.coerceAtLeast(1)) / bands.lastIndex.coerceAtLeast(1).toFloat())
        val depth = progress * progress
        val fade = sin(progress * PI.toFloat()).coerceAtLeast(0f)
        val length = depth * (0.045f + bass * 0.24f + level * 0.10f)
        val end = focus + polar(angle, radius * depth)
        val start = focus + polar(angle, radius * (depth - length).coerceAtLeast(0f))
        val color = lerp(ice, lilac, (i % 5) / 4f)
        val opacity = fade * (0.20f + 0.75f * level)
        drawLine(color.copy(alpha = opacity * 0.24f), start, end, strokeWidth = (2f + depth * 9f).dp.toPx(), cap = StrokeCap.Round)
        drawLine(color.copy(alpha = opacity), start, end, strokeWidth = (0.8f + depth * 2f).dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color.copy(alpha = opacity), radius = (0.9f + depth * 1.8f).dp.toPx(), center = end)
    }
}

/** Overlapping, breathing contours use separate spectral ranges for their radius and distortion. */
private fun DrawScope.drawPlasmaCurrents(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    val bass = bands.bass()
    if (energy <= 0.001f) return
    val scale = size.minDimension * 0.31f
    for (layer in 0 until 6) {
        val spin = phase + tau * layer / 6f
        val origin = center + polar(spin, scale * (0.22f + bass * 0.48f))
        val level = bands.band(layer / 5f)
        val radius = scale * (0.60f + 0.40f * level + 0.15f * bass)
        val path = Path()
        for (i in 0 until 72) {
            val angle = tau * i / 72f
            val ripple =
                1f + sin(angle * 3f + spin) * (0.08f + 0.15f * level) +
                    cos(angle * 5f - phase * 2f) * (0.04f + 0.10f * bands.band(i / 71f))
            path.point(i, origin + polar(angle, radius * ripple))
        }
        path.close()
        val color = prismColor(layer / 6f + phase / tau)
        drawPath(
            path,
            brush =
                Brush.radialGradient(
                    listOf(color.copy(alpha = 0.4f * energy), color.copy(alpha = 0.12f + 0.24f * level), Color.Transparent),
                    center = origin,
                    radius = radius * 1.23f,
                ),
        )
        drawPath(path, color.copy(alpha = 0.23f * energy), style = Stroke(10.dp.toPx()))
        drawPath(path, color.copy(alpha = 0.18f + 0.65f * level), style = Stroke(1.5.dp.toPx()))
    }
}

/** A perspective heightfield of recent spectra with older rows fading into the distance. */
private fun DrawScope.drawSpectrumTerrain(history: List<FloatArray>) {
    if (history.isEmpty()) return
    val horizon = size.height * 0.23f
    val points = 36
    fun vertex(row: Int, point: Int): Offset {
        val t = point / points.toFloat()
        val depth = (TERRAIN_DEPTH - history.size + row) / (TERRAIN_DEPTH - 1f)
        val width = size.width * (0.26f + depth * 0.71f)
        val floor = horizon + depth * size.height * 0.68f
        val height = history[row].band(t) * size.height * (0.06f + depth * 0.32f)
        return Offset(center.x + (t - 0.5f) * width, floor - height)
    }
    for (row in history.indices) {
        val depth = (TERRAIN_DEPTH - history.size + row) / (TERRAIN_DEPTH - 1f)
        val color = lerp(lilac, ice, depth)
        val line = Path()
        for (point in 0..points) {
            val p = vertex(row, point)
            line.point(point, p)
            if (row > 0 && point % 3 == 0) {
                drawLine(
                    color.copy(alpha = 0.08f + depth * 0.22f),
                    vertex(row - 1, point),
                    p,
                    strokeWidth = 0.8.dp.toPx(),
                )
            }
        }
        val energy = history[row].energy()
        drawPath(line, color.copy(alpha = (0.10f + depth * 0.24f) * energy), style = Stroke(5.dp.toPx()))
        drawPath(line, color.copy(alpha = (0.15f + depth * 0.85f) * (0.25f + 0.75f * energy)), style = Stroke(1.4.dp.toPx()))
    }
}
