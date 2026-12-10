package com.vani.music.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vani.music.domain.model.EqualizerPreset
import com.vani.music.domain.model.EqualizerState
import com.vani.music.domain.model.Track
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.theme.VaniTheme

@Composable
fun EqualizerScreen(
    eqState: EqualizerState,
    currentTrack: Track?,
    isPlaying: Boolean,
    onSetEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onSetBandGain: (Int, Int) -> Unit,
    onSetBassBoost: (Int) -> Unit,
    onSetTrebleAir: (Int) -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes
    val caps = eqState.capabilities

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(
            start = spacing.pageMargin,
            end = spacing.pageMargin,
            top = spacing.gutterSm,
            bottom = 32.dp
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
                    }
                    Column {
                        Text(
                            text = "AUDIO ENGINE",
                            style = typo.labelSm,
                            color = colors.secondary
                        )
                        Text(
                            text = "Equalizer",
                            style = typo.headlineLgMobile,
                            color = colors.onSurface
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VaniTelemetryTag(
                        text = if (caps.isTenBandSupported) "24-Bit DSP" else "AudioFX",
                        color = colors.secondary
                    )
                    Switch(
                        checked = eqState.isEnabled,
                        enabled = caps.isSupported || currentTrack == null,
                        onCheckedChange = onSetEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimary,
                            checkedTrackColor = colors.primary
                        )
                    )
                }
            }
        }

        // Device DSP Backend Status
        item {
            Text(
                text = "Backend: ${caps.backendLabel}",
                style = typo.labelSm,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.md)
                    .background(colors.surfaceContainerLow)
                    .padding(12.dp)
            )
        }

        // Preset Pills + Reset
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(EqualizerPreset.entries) { preset ->
                    val selected = eqState.selectedPreset == preset
                    Text(
                        text = preset.label,
                        style = typo.labelLg,
                        color = if (selected) colors.onPrimary else colors.onSurface,
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(if (selected) colors.primary else colors.surfaceContainerHigh)
                            .border(1.dp, colors.outlineVariant, shapes.full)
                            .clickable { onSelectPreset(preset) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(colors.surfaceContainer)
                            .border(1.dp, colors.outlineVariant, shapes.full)
                            .clickable(onClick = onReset)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = "Reset equalizer bands",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(text = "Reset", style = typo.labelLg, color = colors.onSurfaceVariant)
                    }
                }
            }
        }

        // 10-Band Graphic EQ Curve + Interactive Band Sliders
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.xl)
                    .background(colors.surfaceContainer)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), shapes.xl)
                    .padding(spacing.gutterMd),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "10-Band Graphic EQ (dB)",
                        style = typo.titleMd,
                        color = colors.onSurface
                    )
                    Text(
                        text = "+12 / -12 dB",
                        style = typo.labelSm,
                        color = colors.onSurfaceVariant
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val midY = size.height / 2f
                    drawLine(
                        color = colors.outlineVariant,
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 1.dp.toPx()
                    )
                    val path = Path()
                    val stepX = size.width / (eqState.bands.size - 1)
                    eqState.bands.forEachIndexed { idx, band ->
                        val x = idx * stepX
                        val y = midY - (band.gainDb / 12f) * (size.height * 0.42f)
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(
                            color = colors.secondary,
                            radius = 3.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                    drawPath(
                        path = path,
                        color = colors.primary,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    eqState.bands.forEach { band ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (band.gainDb > 0) "+${band.gainDb}" else "${band.gainDb}",
                                style = typo.labelSm,
                                color = colors.secondary
                            )
                            Text(
                                text = band.freqLabel,
                                style = typo.labelSm,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Interactive per-band sliders
        itemsIndexed(eqState.bands, key = { idx, b -> "eq_${idx}_${b.freqLabel}" }) { idx, band ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.md)
                    .background(colors.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = band.freqLabel.padEnd(4),
                    style = typo.labelSm,
                    color = colors.onSurfaceVariant
                )
                Slider(
                    value = band.gainDb.toFloat(),
                    onValueChange = { onSetBandGain(idx, it.toInt()) },
                    valueRange = -12f..12f,
                    enabled = eqState.isEnabled,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = colors.primary,
                        activeTrackColor = colors.primary
                    )
                )
                Text(
                    text = "${if (band.gainDb > 0) "+" else ""}${band.gainDb} dB",
                    style = typo.labelSm,
                    color = colors.secondary
                )
            }
        }

        // Bass Boost & Treble Air Sliders (Honest capability gating)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.xl)
                    .background(colors.surfaceContainerLow)
                    .padding(spacing.gutterMd),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "Bass Boost (${if (eqState.bassBoostDb > 0) "+${eqState.bassBoostDb}" else eqState.bassBoostDb} dB)" +
                            if (!caps.isBassBoostSupported && caps.isSupported) " · Unsupported" else "",
                        style = typo.labelLg,
                        color = colors.onSurface
                    )
                    Slider(
                        value = eqState.bassBoostDb.toFloat(),
                        onValueChange = { onSetBassBoost(it.toInt()) },
                        valueRange = -12f..12f,
                        enabled = eqState.isEnabled && (caps.isBassBoostSupported || !caps.isSupported),
                        colors = SliderDefaults.colors(
                            thumbColor = colors.secondary,
                            activeTrackColor = colors.secondary
                        )
                    )
                }
                Column {
                    Text(
                        text = "Treble Air (${if (eqState.trebleAirDb > 0) "+${eqState.trebleAirDb}" else eqState.trebleAirDb} dB)" +
                            if (!caps.isTrebleSupported && caps.isSupported) " · Requires DynamicsProcessing" else "",
                        style = typo.labelLg,
                        color = colors.onSurface
                    )
                    Slider(
                        value = eqState.trebleAirDb.toFloat(),
                        onValueChange = { onSetTrebleAir(it.toInt()) },
                        valueRange = -12f..12f,
                        enabled = eqState.isEnabled && (caps.isTrebleSupported || !caps.isSupported),
                        colors = SliderDefaults.colors(
                            thumbColor = colors.primary,
                            activeTrackColor = colors.primary
                        )
                    )
                }
            }
        }

        // Audition Track Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.lg)
                    .background(colors.surfaceContainerHigh)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AUDITION TRACK",
                        style = typo.labelSm,
                        color = colors.secondary
                    )
                    Text(
                        text = currentTrack?.let { "${it.title} · ${it.artist}" }
                            ?: "No active track playing",
                        style = typo.bodyMd,
                        color = colors.onSurface
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play audition",
                        tint = colors.primary
                    )
                }
            }
        }
    }
}
