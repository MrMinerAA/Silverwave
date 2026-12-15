/**
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.AudioSpectrumMeter
import com.metrolist.shared.equalizer.AudioVisualizationFrame
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album_art
import com.metrolist.shared.generated.resources.silverwave_visualizer
import com.metrolist.shared.generated.resources.silverwave_visualizer_aurora_ribbons
import com.metrolist.shared.generated.resources.silverwave_visualizer_frequency_wave
import com.metrolist.shared.generated.resources.silverwave_visualizer_local_audio
import com.metrolist.shared.generated.resources.silverwave_visualizer_motion_disabled
import com.metrolist.shared.generated.resources.silverwave_visualizer_neon_orbit
import com.metrolist.shared.generated.resources.silverwave_visualizer_oscilloscope
import com.metrolist.shared.generated.resources.silverwave_visualizer_plasma_currents
import com.metrolist.shared.generated.resources.silverwave_visualizer_prism_bloom
import com.metrolist.shared.generated.resources.silverwave_visualizer_spectrum
import com.metrolist.shared.generated.resources.silverwave_visualizer_spectrum_terrain
import com.metrolist.shared.generated.resources.silverwave_visualizer_star_tunnel
import com.metrolist.shared.generated.resources.silverwave_visualizer_waiting
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SilverwaveVisualizerMode
import com.metrolist.shared.ui.components.LocalVisualWorkActive
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val visualizerBackground = Color(0xFF091421)
private val visualizerGrid = Color(0xFF20384C)
private val visualizerBlue = Color(0xFF53D6FF)
private val visualizerViolet = Color(0xFFBD80FF)
private val visualizerMint = Color(0xFF8AEEBD)

@Composable
private fun visualizerModeLabel(mode: SilverwaveVisualizerMode): String =
    stringResource(
        when (mode) {
            SilverwaveVisualizerMode.ALBUM_ART -> Res.string.album_art
            SilverwaveVisualizerMode.SPECTRUM -> Res.string.silverwave_visualizer_spectrum
            SilverwaveVisualizerMode.OSCILLOSCOPE -> Res.string.silverwave_visualizer_oscilloscope
            SilverwaveVisualizerMode.FREQUENCY_WAVE -> Res.string.silverwave_visualizer_frequency_wave
            SilverwaveVisualizerMode.NEON_ORBIT -> Res.string.silverwave_visualizer_neon_orbit
            SilverwaveVisualizerMode.PRISM_BLOOM -> Res.string.silverwave_visualizer_prism_bloom
            SilverwaveVisualizerMode.AURORA_RIBBONS -> Res.string.silverwave_visualizer_aurora_ribbons
            SilverwaveVisualizerMode.STAR_TUNNEL -> Res.string.silverwave_visualizer_star_tunnel
            SilverwaveVisualizerMode.PLASMA_CURRENTS -> Res.string.silverwave_visualizer_plasma_currents
            SilverwaveVisualizerMode.SPECTRUM_TERRAIN -> Res.string.silverwave_visualizer_spectrum_terrain
        },
    )

/** Replaces only the regular square artwork, leaving the seek and artwork navigation gestures intact. */
@Composable
internal fun SilverwaveVisualArtwork(
    enabled: Boolean,
    isPlaying: Boolean,
    localAudio: Boolean,
    trackId: String?,
    modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit,
) {
    val mode = Settings.shared.silverwaveVisualizerMode
    Box(modifier) {
        if (enabled && mode != SilverwaveVisualizerMode.ALBUM_ART) {
            SilverwaveAudioCanvas(mode, isPlaying, localAudio, trackId, Modifier.fillMaxSize())
        } else {
            artwork()
        }
        if (enabled) {
            var expanded by remember { mutableStateOf(false) }
            val shape = RoundedCornerShape(6.dp)
            val selectedLabel = visualizerModeLabel(mode)
            val pickerLabel = stringResource(Res.string.silverwave_visualizer)
            Box(Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                IconButton(
                    onClick = { expanded = true },
                    modifier =
                        Modifier
                            .size(48.dp)
                            .focusOutline(shape, Color.White)
                            .clip(shape)
                            .background(visualizerBackground.copy(alpha = 0.92f))
                            .semantics { stateDescription = selectedLabel },
                ) {
                    Icon(
                        MetrolistIcons.Outlined.Equalizer,
                        contentDescription = pickerLabel,
                        tint = Color.White,
                    )
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    SilverwaveVisualizerMode.entries.forEach { choice ->
                        DropdownMenuItem(
                            text = { Text(visualizerModeLabel(choice)) },
                            modifier = Modifier.semantics { selected = choice == mode },
                            trailingIcon = {
                                if (choice == mode) {
                                    Icon(MetrolistIcons.Filled.Check, contentDescription = null)
                                }
                            },
                            onClick = {
                                Settings.shared.silverwaveVisualizerMode = choice
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun emptyVisualizationFrame() = AudioVisualizationFrame(
    FloatArray(AudioSpectrumMeter.frequencies.size),
    FloatArray(0),
    false,
)

@Composable
private fun SilverwaveAudioCanvas(
    mode: SilverwaveVisualizerMode,
    isPlaying: Boolean,
    localAudio: Boolean,
    trackId: String?,
    modifier: Modifier = Modifier,
) {
    val shown by LocalVisualWorkActive.current.collectAsState()
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val capture = shown && LocalPlayerContentActive.current && localAudio && motionScale > 0f
    var frame by remember { mutableStateOf(emptyVisualizationFrame()) }
    var classicMotion by remember { mutableStateOf(ClassicVisualizerMotion()) }
    var waiting by remember { mutableStateOf(false) }
    val description = visualizerModeLabel(mode)

    DisposableEffect(capture) {
        if (capture) AudioSpectrumMeter.addConsumer()
        onDispose { if (capture) AudioSpectrumMeter.removeConsumer() }
    }
    LaunchedEffect(capture, isPlaying, trackId, mode) {
        frame = emptyVisualizationFrame()
        classicMotion = ClassicVisualizerMotion()
        waiting = false
        if (!capture || !isPlaying) return@LaunchedEffect
        var misses = 0
        while (true) {
            val sample =
                withContext(Dispatchers.Default) {
                    AudioSpectrumMeter.visualizationFrame(captureWaveform = mode == SilverwaveVisualizerMode.OSCILLOSCOPE)
                }
            misses = if (sample.hasSamples) 0 else misses + 1
            val waitingForAudio = misses >= 20
            if (!waitingForAudio) {
                frame = sample
                if (mode.usesClassicMotion && sample.hasSamples) {
                    classicMotion = classicMotion.advance(sample, mode == SilverwaveVisualizerMode.SPECTRUM_TERRAIN)
                }
            } else if (!waiting) {
                frame = emptyVisualizationFrame()
                classicMotion = ClassicVisualizerMotion()
            }
            waiting = waitingForAudio
            // Bound analysis to 20 Hz and reduce polling when the route supplies no PCM.
            delay(if (waitingForAudio) 250 else 50)
        }
    }

    Box(modifier.background(visualizerBackground)) {
        Canvas(
            Modifier
                .fillMaxSize()
                .padding(if (mode.usesClassicMotion) 0.dp else 16.dp)
                .semantics { contentDescription = description },
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val sample = frame
            when (mode) {
                SilverwaveVisualizerMode.SPECTRUM -> drawSpectrum(sample)
                SilverwaveVisualizerMode.OSCILLOSCOPE -> drawOscilloscope(sample)
                SilverwaveVisualizerMode.FREQUENCY_WAVE -> drawFrequencyWaves(sample)
                SilverwaveVisualizerMode.NEON_ORBIT -> drawNeonOrbit(sample)
                SilverwaveVisualizerMode.PRISM_BLOOM,
                SilverwaveVisualizerMode.AURORA_RIBBONS,
                SilverwaveVisualizerMode.STAR_TUNNEL,
                SilverwaveVisualizerMode.PLASMA_CURRENTS,
                SilverwaveVisualizerMode.SPECTRUM_TERRAIN,
                -> drawClassicVisualizer(mode, sample, classicMotion)
                SilverwaveVisualizerMode.ALBUM_ART -> Unit
            }
        }
        val status =
            when {
                !localAudio -> stringResource(Res.string.silverwave_visualizer_local_audio)
                motionScale <= 0f -> stringResource(Res.string.silverwave_visualizer_motion_disabled)
                waiting -> stringResource(Res.string.silverwave_visualizer_waiting)
                else -> null
            }
        if (status != null) {
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier.align(Alignment.Center).padding(20.dp)
                        .clip(RoundedCornerShape(5.dp)).background(visualizerBackground)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

private fun DrawScope.drawGrid() {
    for (i in 1..7) {
        val x = size.width * i / 8f
        val y = size.height * i / 8f
        drawLine(visualizerGrid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
        drawLine(visualizerGrid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
    }
}

private fun DrawScope.drawSpectrum(frame: AudioVisualizationFrame) {
    drawGrid()
    val spacing = size.width / frame.levels.size.coerceAtLeast(1)
    val width = spacing * 0.72f
    frame.levels.forEachIndexed { index, level ->
        val height = level.coerceIn(0f, 1f) * size.height * 0.83f
        val x = index * spacing + (spacing - width) / 2f
        val color = lerp(visualizerBlue, visualizerMint, index.toFloat() / frame.levels.size.coerceAtLeast(1))
        drawRect(color.copy(alpha = 0.13f), Offset(x, size.height - height), Size(width, height))
        val segment = size.height / 24f
        for (step in 0 until (height / segment).toInt()) {
            val y = size.height - (step + 1) * segment
            drawRect(color, Offset(x, y), Size(width, segment * 0.70f))
        }
    }
}

private fun DrawScope.drawOscilloscope(frame: AudioVisualizationFrame) {
    drawGrid()
    val path = Path()
    if (frame.waveform.isEmpty()) {
        path.moveTo(0f, center.y)
        path.lineTo(size.width, center.y)
    } else {
        frame.waveform.forEachIndexed { index, sample ->
            val x = size.width * index / (frame.waveform.size - 1).coerceAtLeast(1)
            val y = center.y - sample.coerceIn(-1f, 1f) * size.height * 0.43f
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
    }
    drawPath(path, visualizerMint.copy(alpha = 0.18f), style = Stroke(7.dp.toPx()))
    drawPath(path, visualizerMint, style = Stroke(1.8.dp.toPx()))
}

private fun DrawScope.drawFrequencyWaves(frame: AudioVisualizationFrame) {
    drawGrid()
    val bands = frame.levels
    if (bands.isEmpty()) return
    val colors = listOf(visualizerBlue, visualizerViolet, visualizerMint)
    colors.forEachIndexed { layer, color ->
        val path = Path()
        for (i in 0..100) {
            val t = i / 100f
            val band = bands[(t * bands.lastIndex).toInt()]
            val ripple = sin(t * 2 * PI * (layer + 2) + layer * PI / 3).toFloat()
            val y = center.y + ripple * band * size.height * (0.23f + layer * 0.07f)
            if (i == 0) path.moveTo(0f, y) else path.lineTo(size.width * t, y)
        }
        drawPath(path, color.copy(alpha = 0.19f), style = Stroke(9.dp.toPx()))
        drawPath(path, color, style = Stroke(2.dp.toPx()))
    }
}

private fun DrawScope.drawNeonOrbit(frame: AudioVisualizationFrame) {
    val bands = frame.levels
    if (bands.isEmpty()) return
    val radius = size.minDimension * 0.46f
    val energy = bands.average().toFloat().coerceIn(0f, 1f)
    val bass = bands.take(4).average().toFloat().coerceIn(0f, 1f)
    val inner = radius * (0.30f + energy * 0.25f)
    drawCircle(visualizerGrid, radius * 0.74f, style = Stroke(1.dp.toPx()))
    drawCircle(visualizerViolet.copy(alpha = 0.20f + bass * 0.30f), radius * (0.42f + bass * 0.20f), style = Stroke(8.dp.toPx()))
    drawCircle(visualizerBlue, inner, style = Stroke(2.dp.toPx()))
    bands.forEachIndexed { index, level ->
        val angle = 2 * PI * index / bands.size - PI / 2
        val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
        val color = lerp(visualizerBlue, visualizerViolet, index.toFloat() / bands.size)
        drawLine(
            color,
            center + direction * inner,
            center + direction * (inner + radius * 0.44f * level),
            strokeWidth = 3.dp.toPx(),
        )
    }
}
