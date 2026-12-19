/**
 * Silverwave, a GPL-3.0 fork of Metrolist.
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.AudioSpectrumMeter
import com.metrolist.shared.equalizer.AudioVisualizationFrame
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album_art
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.silverwave_visualizer
import com.metrolist.shared.generated.resources.silverwave_visualizer_aurora_ribbons
import com.metrolist.shared.generated.resources.silverwave_visualizer_chromatic_vortex
import com.metrolist.shared.generated.resources.silverwave_visualizer_chrome_wireframe
import com.metrolist.shared.generated.resources.silverwave_visualizer_firefly_drift
import com.metrolist.shared.generated.resources.silverwave_visualizer_frequency_wave
import com.metrolist.shared.generated.resources.silverwave_visualizer_local_audio
import com.metrolist.shared.generated.resources.silverwave_visualizer_luminous_loom
import com.metrolist.shared.generated.resources.silverwave_visualizer_motion_disabled
import com.metrolist.shared.generated.resources.silverwave_visualizer_neon_orbit
import com.metrolist.shared.generated.resources.silverwave_visualizer_oscilloscope
import com.metrolist.shared.generated.resources.silverwave_visualizer_pixel_mosaic
import com.metrolist.shared.generated.resources.silverwave_visualizer_plasma_currents
import com.metrolist.shared.generated.resources.silverwave_visualizer_prism_bloom
import com.metrolist.shared.generated.resources.silverwave_visualizer_solar_flare
import com.metrolist.shared.generated.resources.silverwave_visualizer_spectrum
import com.metrolist.shared.generated.resources.silverwave_visualizer_spectrum_terrain
import com.metrolist.shared.generated.resources.silverwave_visualizer_star_tunnel
import com.metrolist.shared.generated.resources.silverwave_visualizer_waiting
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_alchemy
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_ambience
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_bars_waves
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_battery
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_musical_colors
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_particle
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_plenoptic
import com.metrolist.shared.generated.resources.silverwave_visualizer_xp_spikes
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SilverwaveVisualizerMode
import com.metrolist.shared.ui.components.LocalVisualWorkActive
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.consolePalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private val visualizerBackground = Color(0xFF091421)
private val visualizerGrid = Color(0xFF20384C)
private val visualizerBlue = Color(0xFF53D6FF)
private val visualizerViolet = Color(0xFFBD80FF)
private val visualizerMint = Color(0xFF8AEEBD)

private val visualizerChoices =
    SilverwaveVisualizerMode.entries.sortedBy {
        when {
            it == SilverwaveVisualizerMode.ALBUM_ART -> 0
            it.isXpStyle -> 1
            else -> 2
        }
    }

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
            SilverwaveVisualizerMode.CHROMATIC_VORTEX -> Res.string.silverwave_visualizer_chromatic_vortex
            SilverwaveVisualizerMode.CHROME_WIREFRAME -> Res.string.silverwave_visualizer_chrome_wireframe
            SilverwaveVisualizerMode.FIREFLY_DRIFT -> Res.string.silverwave_visualizer_firefly_drift
            SilverwaveVisualizerMode.LUMINOUS_LOOM -> Res.string.silverwave_visualizer_luminous_loom
            SilverwaveVisualizerMode.PIXEL_MOSAIC -> Res.string.silverwave_visualizer_pixel_mosaic
            SilverwaveVisualizerMode.SOLAR_FLARE -> Res.string.silverwave_visualizer_solar_flare
            SilverwaveVisualizerMode.XP_AMBIENCE -> Res.string.silverwave_visualizer_xp_ambience
            SilverwaveVisualizerMode.XP_BARS_WAVES -> Res.string.silverwave_visualizer_xp_bars_waves
            SilverwaveVisualizerMode.XP_BATTERY -> Res.string.silverwave_visualizer_xp_battery
            SilverwaveVisualizerMode.XP_PARTICLE -> Res.string.silverwave_visualizer_xp_particle
            SilverwaveVisualizerMode.XP_PLENOPTIC -> Res.string.silverwave_visualizer_xp_plenoptic
            SilverwaveVisualizerMode.XP_SPIKES -> Res.string.silverwave_visualizer_xp_spikes
            SilverwaveVisualizerMode.XP_MUSICAL_COLORS -> Res.string.silverwave_visualizer_xp_musical_colors
            SilverwaveVisualizerMode.XP_ALCHEMY -> Res.string.silverwave_visualizer_xp_alchemy
        },
    )

@Composable
internal fun SilverwaveXpVisualizerSelector() {
    val mode = Settings.shared.silverwaveVisualizerMode
    val index = visualizerChoices.indexOf(mode).coerceAtLeast(0)
    var expanded by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        XpConsoleIcon(
            MetrolistIcons.AutoMirrored.Filled.KeyboardArrowLeft,
            stringResource(Res.string.previous),
            onClick = {
                Settings.shared.silverwaveVisualizerMode = visualizerChoices[(index + visualizerChoices.size - 1) % visualizerChoices.size]
            },
        )
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                visualizerModeLabel(mode),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(fontStyle = if (consolePalette.aeroColors) FontStyle.Normal else FontStyle.Italic),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(Res.string.silverwave_visualizer)) { expanded = true }.padding(vertical = 12.dp),
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                visualizerChoices.forEach { choice ->
                    DropdownMenuItem(
                        text = { Text(visualizerModeLabel(choice)) },
                        modifier = Modifier.semantics { selected = mode == choice },
                        onClick = {
                            Settings.shared.silverwaveVisualizerMode = choice
                            expanded = false
                        },
                    )
                }
            }
        }
        if (consolePalette.aeroColors) {
            XpConsoleIcon(
                MetrolistIcons.Outlined.Equalizer,
                stringResource(Res.string.silverwave_visualizer),
                onClick = { expanded = true },
            )
        }
        XpConsoleIcon(
            MetrolistIcons.AutoMirrored.Filled.KeyboardArrowRight,
            stringResource(Res.string.next),
            onClick = { Settings.shared.silverwaveVisualizerMode = visualizerChoices[(index + 1) % visualizerChoices.size] },
        )
    }
}

/** Replaces only the regular square artwork, leaving the seek and artwork navigation gestures intact. */
@Composable
internal fun SilverwaveVisualArtwork(
    enabled: Boolean,
    isPlaying: Boolean,
    localAudio: Boolean,
    trackId: String?,
    modifier: Modifier = Modifier,
    showPicker: Boolean = true,
    showArtworkWhilePaused: Boolean = false,
    artwork: @Composable () -> Unit,
) {
    val mode = Settings.shared.silverwaveVisualizerMode
    Box(modifier) {
        if (enabled && mode != SilverwaveVisualizerMode.ALBUM_ART && (isPlaying || !showArtworkWhilePaused)) {
            SilverwaveAudioCanvas(mode, isPlaying, localAudio, trackId, Modifier.fillMaxSize())
        } else {
            artwork()
        }
        if (enabled && showPicker) {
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
                    visualizerChoices.forEach { choice ->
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

private data class VisualizerDisplay(
    val frame: AudioVisualizationFrame = emptyVisualizationFrame(),
    val motion: ClassicVisualizerMotion = ClassicVisualizerMotion(),
)

private data class VisualizerTarget(
    val display: VisualizerDisplay = VisualizerDisplay(),
    val waiting: Boolean = false,
)

private const val ANALYSIS_INTERVAL_MS = 50L
// Skip intermediate refresh ticks on high-refresh displays instead of redrawing at 90 or 120 Hz.
private const val MIN_RENDER_INTERVAL_NANOS = 16_000_000L

private fun interpolateSamples(
    from: FloatArray,
    to: FloatArray,
    fraction: Float,
): FloatArray =
    FloatArray(to.size) { index ->
        val previous = from.getOrElse(index) { 0f }
        previous + (to[index] - previous) * fraction
    }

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
    var display by remember { mutableStateOf(VisualizerDisplay()) }
    var waiting by remember { mutableStateOf(false) }
    val description = visualizerModeLabel(mode)

    DisposableEffect(capture) {
        if (capture) AudioSpectrumMeter.addConsumer()
        onDispose { if (capture) AudioSpectrumMeter.removeConsumer() }
    }
    LaunchedEffect(capture, isPlaying, trackId, mode) {
        display = VisualizerDisplay()
        waiting = false
        if (!capture || !isPlaying) return@LaunchedEffect
        coroutineScope {
            val targets = MutableStateFlow(VisualizerTarget())
            launch {
                var misses = 0
                var motion = ClassicVisualizerMotion()
                while (true) {
                    val sample =
                        withContext(Dispatchers.Default) {
                            AudioSpectrumMeter.visualizationFrame(
                                captureWaveform = mode == SilverwaveVisualizerMode.OSCILLOSCOPE ||
                                    mode == SilverwaveVisualizerMode.XP_BARS_WAVES ||
                                    mode == SilverwaveVisualizerMode.XP_BATTERY,
                            )
                        }
                    misses = if (sample.hasSamples) 0 else misses + 1
                    val waitingForAudio = misses >= 20
                    if (waitingForAudio) {
                        motion = ClassicVisualizerMotion()
                        targets.value = VisualizerTarget(waiting = true)
                    } else {
                        if (mode.usesClassicMotion && sample.hasSamples) {
                            motion = motion.advance(sample, mode == SilverwaveVisualizerMode.SPECTRUM_TERRAIN)
                        }
                        targets.value = VisualizerTarget(VisualizerDisplay(sample, motion))
                    }
                    waiting = waitingForAudio
                    delay(if (waitingForAudio) 250L else ANALYSIS_INTERVAL_MS)
                }
            }

            // Analysis remains bounded to 20 Hz. Draw between real samples on the display frame clock.
            // When there is no PCM, suspend the frame loop until the sampler sees audio again.
            while (true) {
                targets.first { !it.waiting && it.display.frame.hasSamples }
                var rendered = VisualizerDisplay()
                var previousFrameNanos = 0L
                while (true) {
                    val frameNanos = withFrameNanos { it }
                    val target = targets.value
                    if (target.waiting) {
                        display = VisualizerDisplay()
                        break
                    }
                    val elapsedNanos =
                        if (previousFrameNanos == 0L) MIN_RENDER_INTERVAL_NANOS else frameNanos - previousFrameNanos
                    if (elapsedNanos < MIN_RENDER_INTERVAL_NANOS) continue
                    previousFrameNanos = frameNanos
                    val elapsedMs = (elapsedNanos / 1_000_000f).coerceAtMost(50f)
                    val blend = 1f - exp(-elapsedMs / 30f)
                    val current = target.display
                    rendered =
                        VisualizerDisplay(
                            frame =
                                AudioVisualizationFrame(
                                    levels = interpolateSamples(rendered.frame.levels, current.frame.levels, blend),
                                    waveform = interpolateSamples(rendered.frame.waveform, current.frame.waveform, blend),
                                    hasSamples = current.frame.hasSamples,
                                ),
                            motion = rendered.motion.interpolate(current.motion, blend, elapsedMs / ANALYSIS_INTERVAL_MS.toFloat()),
                        )
                    display = rendered
                }
            }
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
            val rendered = display
            val sample = rendered.frame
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
                -> drawClassicVisualizer(mode, sample, rendered.motion)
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
