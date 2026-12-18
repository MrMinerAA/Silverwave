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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.AudioVisualizationFrame
import com.metrolist.shared.settings.SilverwaveVisualizerMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

internal val SilverwaveVisualizerMode.isXpStyle: Boolean
    get() =
        when (this) {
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

private val turn = (2.0 * PI).toFloat()
private val midnight = Color(0xFF030511)
private val ocean = Color(0xFF2878E8)
private val aqua = Color(0xFF3CF8D0)
private val violet = Color(0xFFAC6CFB)
private val magenta = Color(0xFFEE428D)
private val amber = Color(0xFFFFCA56)
private val spring = Color(0xFFCAFA65)
private val spectrumColors = listOf(ocean, aqua, spring, amber, magenta, violet)

private class XpSignal(val frame: AudioVisualizationFrame) {
    val energy = if (frame.levels.isEmpty()) 0f else frame.levels.average().toFloat().coerceIn(0f, 1f)
    val bass = if (frame.levels.isEmpty()) 0f else frame.levels.take(4).average().toFloat().coerceIn(0f, 1f)

    fun band(t: Float): Float {
        val levels = frame.levels
        if (levels.isEmpty()) return 0f
        val index = t.coerceIn(0f, 1f) * levels.lastIndex
        val low = index.toInt()
        val high = (low + 1).coerceAtMost(levels.lastIndex)
        return (levels[low] + (levels[high] - levels[low]) * (index - low)).coerceIn(0f, 1f)
    }

    fun wave(t: Float): Float {
        val waveform = frame.waveform
        if (waveform.isEmpty()) return 0f
        val index = t.coerceIn(0f, 1f) * waveform.lastIndex
        val low = index.toInt()
        val high = (low + 1).coerceAtMost(waveform.lastIndex)
        return (waveform[low] + (waveform[high] - waveform[low]) * (index - low)).coerceIn(-1f, 1f)
    }
}

private fun radial(angle: Float, radius: Float) = Offset(cos(angle) * radius, sin(angle) * radius)

private fun Path.plot(index: Int, point: Offset) {
    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
}

private fun xpHue(t: Float): Color {
    val index = (t - floor(t)) * spectrumColors.size
    val left = index.toInt().coerceAtMost(spectrumColors.lastIndex)
    return lerp(spectrumColors[left], spectrumColors[(left + 1) % spectrumColors.size], index - left)
}

/** Original procedural interpretations of XP-era visualization families, not Windows plugins. */
internal fun DrawScope.drawXpVisualizer(
    mode: SilverwaveVisualizerMode,
    frame: AudioVisualizationFrame,
    phase: Float,
) {
    drawRect(midnight)
    val signal = XpSignal(frame)
    if (signal.energy <= 0.001f) return
    when (mode) {
        SilverwaveVisualizerMode.XP_AMBIENCE -> drawXpAmbience(signal, phase)
        SilverwaveVisualizerMode.XP_BARS_WAVES -> drawXpBarsWaves(signal)
        SilverwaveVisualizerMode.XP_BATTERY -> drawXpBattery(signal, phase)
        SilverwaveVisualizerMode.XP_PARTICLE -> drawXpParticle(signal, phase)
        SilverwaveVisualizerMode.XP_PLENOPTIC -> drawXpPlenoptic(signal, phase)
        SilverwaveVisualizerMode.XP_SPIKES -> drawXpSpikes(signal, phase)
        SilverwaveVisualizerMode.XP_MUSICAL_COLORS -> drawXpMusicalColors(signal, phase)
        SilverwaveVisualizerMode.XP_ALCHEMY -> drawXpAlchemy(signal, phase)
        else -> Unit
    }
}

/** Offset translucent pools and rippling contours, with cool liquid colors. */
private fun DrawScope.drawXpAmbience(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.50f
    for (layer in 0 until 6) {
        val angle = phase + turn * layer / 6f
        val level = audio.band(layer / 5f)
        val origin = center + radial(angle, scale * (0.14f + 0.25f * level))
        val radius = scale * (0.30f + 0.43f * audio.bass + 0.30f * level)
        val color = xpHue(layer / 6f + phase / turn)
        drawCircle(
            Brush.radialGradient(
                listOf(color.copy(alpha = 0.30f + 0.38f * level), color.copy(alpha = 0.06f), Color.Transparent),
                center = origin,
                radius = radius,
            ),
            center = origin,
            radius = radius,
        )
        val ripple = Path()
        for (i in 0..64) {
            val t = turn * i / 64f
            val r = radius * (0.70f + sin(4f * t - phase + layer) * 0.08f + audio.band(i / 64f) * 0.20f)
            ripple.plot(i, origin + radial(t, r))
        }
        ripple.close()
        drawPath(ripple, color.copy(alpha = 0.15f + 0.32f * audio.energy), style = Stroke(1.7.dp.toPx()))
    }
}

/** Segmented level meters and a real PCM scope; no simulated waveform. */
private fun DrawScope.drawXpBarsWaves(audio: XpSignal) {
    val count = 18
    val segments = 18
    val pitch = size.width * 0.90f / count
    val left = size.width * 0.05f
    val step = size.height * 0.62f / segments
    val baseline = size.height * 0.77f
    for (bar in 0 until count) {
        val level = audio.band(bar / (count - 1f))
        for (segment in 0 until segments) {
            val intensity = (level * segments - segment).coerceIn(0f, 1f)
            if (intensity <= 0f) continue
            val color = lerp(aqua, amber, segment / (segments - 1f))
            drawRect(
                color.copy(alpha = intensity * 0.93f),
                Offset(left + bar * pitch + pitch * 0.10f, baseline - (segment + 1) * step),
                Size(pitch * 0.80f, step * 0.72f),
            )
        }
    }
    val scope = Path()
    for (point in 0..128) {
        val t = point / 128f
        scope.plot(point, Offset(left + size.width * 0.90f * t, size.height * (0.87f - 0.085f * audio.wave(t))))
    }
    drawPath(scope, ocean.copy(alpha = 0.48f), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
    drawPath(scope, aqua, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
}

/** Radial scope and concentric electrical trails, reusing measured waveform samples. */
private fun DrawScope.drawXpBattery(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.43f
    for (ring in 0 until 7) {
        val path = Path()
        val level = audio.band(ring / 6f)
        val base = scale * (0.18f + ring * 0.095f + audio.bass * 0.12f)
        val color = xpHue(ring / 7f - phase / turn)
        for (i in 0..96) {
            val t = i / 96f
            // The sine envelope joins the start and end of the real trace without a seam.
            val deviation = audio.wave(t) * sin(PI.toFloat() * t) * scale * (0.06f + level * 0.22f)
            val angle = t * turn + phase * if (ring % 2 == 0) 1f else -1f
            path.plot(i, center + radial(angle, base + deviation))
        }
        path.close()
        drawPath(path, color.copy(alpha = 0.10f + 0.12f * level), style = Stroke(7.dp.toPx()))
        drawPath(path, color.copy(alpha = 0.42f + 0.54f * level), style = Stroke(1.6.dp.toPx()))
    }
}

/** A projected rotating lattice of dots, displaced by the current frequency spectrum. */
private fun DrawScope.drawXpParticle(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.43f
    val yaw = sin(phase) * 0.55f
    val sinYaw = sin(yaw)
    val cosYaw = cos(yaw)
    val rows = 15
    val columns = 17
    for (row in 0 until rows) {
        val z = 2f * row / (rows - 1f) - 1f
        for (column in 0 until columns) {
            val t = column / (columns - 1f)
            val x = 2f * t - 1f
            val level = audio.band(t)
            val height = (0.65f + 0.35f * sin(z * turn - phase)) * level * 0.65f
            val rotatedX = x * cosYaw + z * sinYaw
            val depth = z * cosYaw - x * sinYaw
            val perspective = 2.7f / (2.7f + depth)
            val y = depth * 0.48f - height
            val pos = center + Offset(rotatedX, y) * (scale * perspective)
            val color = lerp(violet, aqua, t)
            val radius = (1.0f + 2.4f * level).dp.toPx() * perspective
            drawCircle(color.copy(alpha = 0.25f + 0.75f * level), radius = radius, center = pos)
        }
    }
}

/** Soft layered smoke coils with frequency-dependent thickness and curl. */
private fun DrawScope.drawXpPlenoptic(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.43f
    for (strand in 0 until 6) {
        val color = xpHue(strand / 6f + phase / turn)
        val level = audio.band(strand / 5f)
        val path = Path()
        for (i in 0..80) {
            val t = i / 80f
            val angle = turn * (t * 1.8f + strand / 6f) - phase
            val r = scale * (0.10f + t * 0.91f) * (0.75f + level * 0.25f)
            val curl = sin(t * turn * 2f + phase + strand) * audio.energy * 0.22f
            val pos = center + radial(angle + curl, r) + Offset(0f, sin(angle * 2f) * scale * t * 0.10f)
            path.plot(i, pos)
        }
        for (halo in 3 downTo 1) {
            drawPath(
                path,
                color.copy(alpha = (0.06f + 0.06f * level) / halo),
                style = Stroke((halo * (8f + level * 9f)).dp.toPx(), cap = StrokeCap.Round),
            )
        }
        drawPath(path, color.copy(alpha = 0.27f + 0.38f * level), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }
}

/** A spectrum-driven radial crown rather than a fixed star animation. */
private fun DrawScope.drawXpSpikes(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.47f
    val inner = scale * (0.19f + audio.bass * 0.20f)
    val path = Path()
    val count = 48
    for (i in 0 until count * 2) {
        val angle = phase + turn * i / (count * 2f)
        val band = audio.band(abs(sin(angle + phase)))
        val radius = if (i % 2 == 0) inner + scale * (0.14f + band * 0.58f) else inner
        path.plot(i, center + radial(angle, radius))
    }
    path.close()
    drawPath(
        path,
        Brush.radialGradient(listOf(ocean.copy(alpha = 0.23f), spring.copy(alpha = 0.60f)), center, scale),
    )
    drawPath(path, spring.copy(alpha = 0.25f + audio.energy * 0.35f), style = Stroke(6.dp.toPx()))
    drawPath(path, amber.copy(alpha = 0.62f + audio.energy * 0.38f), style = Stroke(1.4.dp.toPx()))
    drawCircle(midnight, radius = inner * 0.90f)
    drawCircle(aqua.copy(alpha = 0.30f + audio.bass * 0.53f), radius = inner * 0.92f, style = Stroke(2.dp.toPx()))
}

/** A fan of colored beams with band-driven length and moving color gradients. */
private fun DrawScope.drawXpMusicalColors(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.46f
    for (beam in 0 until 30) {
        val t = beam / 30f
        val angle = turn * t + phase
        val level = audio.band(abs(sin(turn * t)))
        val base = scale * (0.08f + audio.bass * 0.14f)
        val reach = scale * (0.43f + 0.50f * level)
        val color = xpHue(t + phase / turn)
        val p = center + radial(angle, base)
        val end = center + radial(angle, reach)
        val wing = 0.035f + level * 0.045f
        val path =
            Path().apply {
                moveTo(p.x, p.y)
                val a = center + radial(angle - wing, reach * 0.88f)
                val b = center + radial(angle + wing, reach * 0.88f)
                lineTo(a.x, a.y)
                lineTo(end.x, end.y)
                lineTo(b.x, b.y)
                close()
            }
        drawPath(path, Brush.linearGradient(listOf(Color.Transparent, color.copy(alpha = 0.32f + 0.60f * level)), p, end))
    }
}

/** Overlapping rotationally symmetric iridescent forms with smooth spectral deformation. */
private fun DrawScope.drawXpAlchemy(
    audio: XpSignal,
    phase: Float,
) {
    val scale = size.minDimension * 0.44f
    for (layer in 0 until 7) {
        val shift = turn * layer / 7f
        val level = audio.band(layer / 6f)
        val path = Path()
        for (i in 0..96) {
            val t = turn * i / 96f
            val lobes = 0.58f + 0.19f * sin(t * 5f + phase + shift) + 0.10f * cos(t * 3f - phase * 2f)
            val radius = scale * lobes * (0.66f + 0.38f * level + 0.31f * audio.bass)
            val point = center + radial(t + shift + phase, radius) + radial(shift - phase, scale * 0.12f * level)
            path.plot(i, point)
        }
        path.close()
        val color = xpHue(layer / 7f + phase / turn)
        drawPath(
            path,
            Brush.radialGradient(listOf(color.copy(alpha = 0.11f), color.copy(alpha = 0.22f + 0.25f * level)), center, scale),
        )
        drawPath(path, color.copy(alpha = 0.36f + 0.48f * level), style = Stroke(1.5.dp.toPx()))
    }
}
