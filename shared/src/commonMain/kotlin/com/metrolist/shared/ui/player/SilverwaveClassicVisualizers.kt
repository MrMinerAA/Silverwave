/**
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.player

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
            SilverwaveVisualizerMode.CHROMATIC_VORTEX,
            SilverwaveVisualizerMode.CHROME_WIREFRAME,
            SilverwaveVisualizerMode.FIREFLY_DRIFT,
            SilverwaveVisualizerMode.LUMINOUS_LOOM,
            SilverwaveVisualizerMode.PIXEL_MOSAIC,
            SilverwaveVisualizerMode.SOLAR_FLARE,
            SilverwaveVisualizerMode.XP_AMBIENCE,
            SilverwaveVisualizerMode.XP_BARS_WAVES,
            SilverwaveVisualizerMode.XP_BATTERY,
            SilverwaveVisualizerMode.XP_PARTICLE,
            SilverwaveVisualizerMode.XP_PLENOPTIC,
            SilverwaveVisualizerMode.XP_SPIKES,
            SilverwaveVisualizerMode.XP_MUSICAL_COLORS,
            SilverwaveVisualizerMode.XP_ALCHEMY,
            -> true
            else -> false
        }

/** Phase advances with the measured energy, and terrain stores only a short history of actual PCM analysis. */
internal data class ClassicVisualizerMotion(
    val phase: Float = 0f,
    val terrain: List<FloatArray> = emptyList(),
    val terrainProgress: Float = 1f,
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

    fun interpolate(
        target: ClassicVisualizerMotion,
        fraction: Float,
        terrainStep: Float,
    ): ClassicVisualizerMotion {
        // Use the shortest arc so crossing 2π never sends the visible phase backward by a full turn.
        val delta = (target.phase - phase + tau * 1.5f) % tau - tau * 0.5f
        val progress =
            if (terrain !== target.terrain) {
                terrainStep.coerceIn(0f, 1f)
            } else {
                (terrainProgress + terrainStep).coerceAtMost(1f)
            }
        return ClassicVisualizerMotion(
            phase = (phase + delta * fraction + tau) % tau,
            terrain = target.terrain,
            terrainProgress = progress,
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
            SilverwaveVisualizerMode.SPECTRUM_TERRAIN -> drawSpectrumTerrain(motion.terrain, motion.terrainProgress)
            SilverwaveVisualizerMode.CHROMATIC_VORTEX -> drawChromaticVortex(frame.levels, motion.phase)
            SilverwaveVisualizerMode.CHROME_WIREFRAME -> drawChromeWireframe(frame.levels, motion.phase)
            SilverwaveVisualizerMode.FIREFLY_DRIFT -> drawFireflyDrift(frame.levels, motion.phase)
            SilverwaveVisualizerMode.LUMINOUS_LOOM -> drawLuminousLoom(frame.levels, motion.phase)
            SilverwaveVisualizerMode.PIXEL_MOSAIC -> drawPixelMosaic(frame.levels, motion.phase)
            SilverwaveVisualizerMode.SOLAR_FLARE -> drawSolarFlare(frame.levels, motion.phase)
            SilverwaveVisualizerMode.XP_AMBIENCE,
            SilverwaveVisualizerMode.XP_BARS_WAVES,
            SilverwaveVisualizerMode.XP_BATTERY,
            SilverwaveVisualizerMode.XP_PARTICLE,
            SilverwaveVisualizerMode.XP_PLENOPTIC,
            SilverwaveVisualizerMode.XP_SPIKES,
            SilverwaveVisualizerMode.XP_MUSICAL_COLORS,
            SilverwaveVisualizerMode.XP_ALCHEMY,
            -> drawXpVisualizer(mode, frame, motion.phase)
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
private fun DrawScope.drawSpectrumTerrain(
    history: List<FloatArray>,
    progress: Float,
) {
    if (history.isEmpty()) return
    val horizon = size.height * 0.23f
    val points = 36
    // Each fresh spectrum pushes the previous rows into the distance over one sample interval.
    fun rowDepth(row: Int): Float = (TERRAIN_DEPTH - history.size + row + 1f - progress) / (TERRAIN_DEPTH - 1f)
    fun vertex(row: Int, point: Int): Offset {
        val t = point / points.toFloat()
        val depth = rowDepth(row)
        val width = size.width * (0.26f + depth * 0.71f)
        val floor = horizon + depth * size.height * 0.68f
        val height = history[row].band(t) * size.height * (0.06f + depth * 0.32f)
        return Offset(center.x + (t - 0.5f) * width, floor - height)
    }
    for (row in history.indices) {
        val depth = rowDepth(row).coerceIn(0f, 1f)
        val fade = if (row == history.lastIndex) 0.25f + progress * 0.75f else 1f
        val color = lerp(lilac, ice, depth)
        val line = Path()
        for (point in 0..points) {
            val p = vertex(row, point)
            line.point(point, p)
            if (row > 0 && point % 3 == 0) {
                drawLine(
                    color.copy(alpha = (0.08f + depth * 0.22f) * fade),
                    vertex(row - 1, point),
                    p,
                    strokeWidth = 0.8.dp.toPx(),
                )
            }
        }
        val energy = history[row].energy()
        drawPath(line, color.copy(alpha = (0.10f + depth * 0.24f) * energy * fade), style = Stroke(5.dp.toPx()))
        drawPath(line, color.copy(alpha = (0.15f + depth * 0.85f) * (0.25f + 0.75f * energy) * fade), style = Stroke(1.4.dp.toPx()))
    }
}

/** Six spiral arms are pulled outward by the spectrum and curl as the music advances. */
private fun DrawScope.drawChromaticVortex(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    val bass = bands.bass()
    if (energy <= 0.001f) return
    val scale = size.minDimension * 0.47f
    drawCircle(
        brush = Brush.radialGradient(listOf(cobalt.copy(alpha = energy * 0.34f), Color.Transparent), center, scale),
        radius = scale,
    )
    for (arm in 0 until 6) {
        val path = Path()
        val spin = phase + tau * arm / 6f
        for (i in 0..72) {
            val t = i / 72f
            val level = bands.band(abs(sin(t * tau * 0.5f + arm * tau / 6f)))
            val radius = scale * (0.08f + t * 0.85f) * (0.76f + 0.12f * bass + 0.12f * level)
            val angle = spin + tau * t * 1.25f + sin(t * tau * 2f - phase) * level * 0.32f
            path.point(i, center + polar(angle, radius))
        }
        val color = prismColor(arm / 6f - phase / tau)
        drawPath(path, color.copy(alpha = 0.24f * energy), style = Stroke(11.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path, color.copy(alpha = 0.35f + 0.6f * energy), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
    }
}

private data class WireVertex(
    val point: Offset,
    val depth: Float,
)

/** A band-deformed torus projected through a perspective camera with dimmer rear edges. */
private fun DrawScope.drawChromeWireframe(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    if (energy <= 0.001f) return
    val bass = bands.bass()
    val scale = size.minDimension * 0.38f
    val around = 24
    val cross = 8
    val yaw = phase
    val tilt = 0.52f + 0.42f * sin(phase)
    val cosYaw = cos(yaw)
    val sinYaw = sin(yaw)
    val cosTilt = cos(tilt)
    val sinTilt = sin(tilt)
    val vertices =
        Array(around) { ring ->
            val u = ring * tau / around
            val level = bands.band(abs(sin(u * 0.5f)))
            val tube = 0.15f + 0.16f * level
            Array(cross) { side ->
                val v = side * tau / cross
                val radius = 0.62f + 0.12f * bass + tube * cos(v)
                val x = radius * cos(u)
                val y = radius * sin(u)
                val z = tube * sin(v)
                val tiltedY = y * cosTilt - z * sinTilt
                val tiltedZ = y * sinTilt + z * cosTilt
                val projectedX = x * cosYaw + tiltedZ * sinYaw
                val depth = -x * sinYaw + tiltedZ * cosYaw
                val perspective = 3.2f / (3.2f - depth)
                WireVertex(center + Offset(projectedX, tiltedY) * (scale * perspective), depth)
            }
        }
    drawCircle(
        brush = Brush.radialGradient(listOf(cobalt.copy(alpha = 0.2f * energy), Color.Transparent), center, scale * 1.25f),
        radius = scale * 1.25f,
    )
    fun edge(
        a: WireVertex,
        b: WireVertex,
        color: Color,
    ) {
        val shade = (0.5f + (a.depth + b.depth) * 0.25f).coerceIn(0f, 1f)
        drawLine(
            lerp(color, Color.White, shade * 0.58f).copy(alpha = (0.15f + shade * 0.8f) * (0.52f + 0.48f * energy)),
            a.point,
            b.point,
            strokeWidth = (0.8f + 1.4f * shade).dp.toPx(),
        )
    }
    for (ring in 0 until around) {
        val color = lerp(cobalt, ice, bands.band(abs(sin(ring * tau / around * 0.5f))))
        for (side in 0 until cross) {
            val vertex = vertices[ring][side]
            edge(vertex, vertices[(ring + 1) % around][side], color)
            edge(vertex, vertices[ring][(side + 1) % cross], lilac)
        }
    }
}

/** Deterministic fireflies travel on different looping paths, with smooth trails and band-driven sizes. */
private fun DrawScope.drawFireflyDrift(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    if (energy <= 0.001f) return
    val scale = size.minDimension * 0.45f
    for (i in 0 until 64) {
        val level = bands.band((i % bands.size) / bands.lastIndex.coerceAtLeast(1).toFloat())
        val lane = ((i * 29) % 67) / 67f
        val radius = scale * (0.12f + lane * 0.72f + level * 0.12f)
        val speed = if (i % 2 == 0) 1f else -2f
        val seed = i * 2.3999632f
        fun position(turn: Float): Offset {
            val angle = seed + turn * speed
            return center +
                Offset(
                    cos(angle) * radius + sin(turn * 2f + seed) * scale * 0.06f,
                    sin(angle + sin(turn + seed) * 0.24f) * radius * 0.82f,
                )
        }
        val point = position(phase)
        val tail = position(phase - (0.035f + level * 0.09f))
        val color = lerp(gold, lime, (i % 7) / 6f)
        val opacity = (0.25f + level * 0.68f) * (0.50f + 0.50f * energy)
        val dot = (1.3f + level * 3.2f).dp.toPx()
        drawLine(color.copy(alpha = opacity * 0.27f), tail, point, strokeWidth = dot * 2f, cap = StrokeCap.Round)
        drawLine(color.copy(alpha = opacity * 0.7f), tail, point, strokeWidth = dot, cap = StrokeCap.Round)
        drawCircle(color.copy(alpha = opacity * 0.16f), radius = dot * 3.1f, center = point)
        drawCircle(color.copy(alpha = opacity), radius = dot, center = point)
        drawCircle(Color.White.copy(alpha = opacity * 0.82f), radius = dot * 0.35f, center = point)
    }
}

/** Layers of woven Lissajous curves stretch and glow in response to different frequency ranges. */
private fun DrawScope.drawLuminousLoom(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    if (energy <= 0.001f) return
    val scale = size.minDimension * 0.44f
    for (layer in 0 until 5) {
        val path = Path()
        val color = prismColor(layer / 5f + phase / tau)
        val shift = layer * 0.43f
        for (i in 0..96) {
            val t = tau * i / 96f
            val level = bands.band(abs(sin(t * 0.5f)))
            val spread = scale * (0.54f + 0.08f * layer + 0.13f * level)
            val x = sin(3f * t + phase + shift) * spread
            val y = sin(2f * t - phase * 2f + shift * 2f) * spread
            path.point(i, center + Offset(x, y))
        }
        path.close()
        drawPath(path, color.copy(alpha = 0.13f + energy * 0.16f), style = Stroke(9.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path, color.copy(alpha = 0.30f + energy * 0.62f), style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}

/** Mirrored geometric tiles form a softly pulsing, color-shifting pixel mosaic. */
private fun DrawScope.drawPixelMosaic(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    if (energy <= 0.001f) return
    val cells = 12
    val pitch = size.minDimension * 0.92f / cells
    val origin = center - Offset(pitch * cells * 0.5f, pitch * cells * 0.5f)
    for (row in 0 until cells) {
        val y = (row + 0.5f - cells / 2f) / (cells / 2f)
        for (column in 0 until cells) {
            val x = (column + 0.5f - cells / 2f) / (cells / 2f)
            val distance = sqrt(x * x + y * y) / sqrt(2f)
            val level = bands.band(distance)
            val pulse = (1f + sin(phase + distance * tau * 2f + abs(x - y) * tau * 0.5f)) * 0.5f
            val tile = pitch * (0.40f + 0.40f * level + 0.13f * pulse)
            val middle = origin + Offset((column + 0.5f) * pitch, (row + 0.5f) * pitch)
            val topLeft = middle - Offset(tile * 0.5f, tile * 0.5f)
            val color = prismColor(distance + phase / tau + abs(x + y) * 0.10f)
            val opacity = 0.09f + level * (0.27f + 0.48f * pulse)
            drawRect(color.copy(alpha = opacity), topLeft, Size(tile, tile))
            drawRect(
                lerp(color, Color.White, 0.45f).copy(alpha = opacity * 0.52f),
                topLeft,
                Size(tile, tile * 0.10f),
            )
        }
    }
}

/** Warm curved prominences rise from a bass-reactive core. */
private fun DrawScope.drawSolarFlare(
    bands: FloatArray,
    phase: Float,
) {
    val energy = bands.energy()
    val bass = bands.bass()
    if (energy <= 0.001f) return
    val scale = size.minDimension * 0.47f
    val core = scale * (0.27f + bass * 0.13f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(gold.copy(alpha = energy * 0.4f), rose.copy(alpha = energy * 0.15f), Color.Transparent),
            center,
            scale,
        ),
        radius = scale,
    )
    for (i in 0 until 24) {
        val angle = tau * i / 24f + phase
        val level = bands.band(i / 23f)
        val spread = 0.05f + level * 0.13f
        val reach = scale * (0.48f + level * 0.46f + bass * 0.04f)
        val curve = 0.16f + sin(angle * 3f - phase * 2f) * 0.14f + bass * 0.2f
        val a = center + polar(angle - spread, core * 0.88f)
        val b = center + polar(angle + spread, core * 0.88f)
        val tip = center + polar(angle + curve, reach)
        val c1 = center + polar(angle - spread, reach * 0.68f)
        val c2 = center + polar(angle + curve - spread, reach * 0.93f)
        val c3 = center + polar(angle + curve + spread, reach * 0.87f)
        val c4 = center + polar(angle + spread * 2f, reach * 0.59f)
        val flare =
            Path().apply {
                moveTo(a.x, a.y)
                cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y)
                cubicTo(c3.x, c3.y, c4.x, c4.y, b.x, b.y)
                close()
            }
        val color = lerp(rose, gold, level)
        drawPath(flare, color.copy(alpha = 0.10f + 0.48f * level))
        drawPath(flare, color.copy(alpha = 0.23f + level * 0.45f), style = Stroke(1.5.dp.toPx()))
    }
    drawCircle(deep, radius = core)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(deep, rose.copy(alpha = 0.22f + energy * 0.32f), gold.copy(alpha = 0.85f)),
            center,
            core,
        ),
        radius = core,
    )
    drawCircle(gold.copy(alpha = 0.25f + bass * 0.65f), radius = core, style = Stroke(2.5.dp.toPx()))
}
