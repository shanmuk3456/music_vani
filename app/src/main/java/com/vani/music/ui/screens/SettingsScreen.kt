package com.vani.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vani.music.data.preview.PreviewUiStateHolder
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.AnalysisWorkStatus
import com.vani.music.domain.model.EqualizerState
import com.vani.music.domain.model.ScanStatus
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.theme.VaniTheme

@Composable
fun SettingsScreen(
    uiState: PreviewUiStateHolder,
    allTracks: List<Track>,
    excludedTracks: List<Track>,
    analyses: Map<String, TrackAnalysisSummary>,
    eqState: EqualizerState,
    scanStatus: ScanStatus,
    analysisStatus: AnalysisWorkStatus,
    hasOverlayPermission: Boolean,
    onScanNow: () -> Unit,
    onRescanMoods: () -> Unit,
    onToggleLiveNotch: (Boolean) -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenHyperOsSettings: () -> Unit = {},
    onToggleVisualizer: (Boolean) -> Unit,
    onRestoreTrack: (String) -> Unit,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    val totalSizeMb = allTracks.sumOf { it.sizeBytes } / (1024.0 * 1024.0)
    val analysedCount = analyses.values.count { it.status == AnalysisStatus.ANALYSED }
    val scanSubtitle = when (scanStatus) {
        is ScanStatus.Scanning -> "Scanning MediaStore for local audio..."
        is ScanStatus.Completed -> "Last scan indexed ${scanStatus.trackCount} tracks"
        is ScanStatus.PermissionRequired -> "Audio permission required to scan"
        is ScanStatus.Error -> "Scan error: ${scanStatus.message}"
        ScanStatus.Idle -> "Tap Scan Now to index local audio"
    }
    val aiSubtitle = when (analysisStatus) {
        is AnalysisWorkStatus.Running -> "Analysing ${analysisStatus.completed + 1}/${analysisStatus.total}: ${analysisStatus.currentTitle}"
        else -> "$analysedCount / ${allTracks.size} analysed · Discogs-EffNet + MTG-Jamendo"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
        contentPadding = PaddingValues(
            start = spacing.pageMargin,
            end = spacing.pageMargin,
            top = spacing.gutterSm,
            bottom = 160.dp
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterLg)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    style = typo.displayLgMobile,
                    color = colors.onSurface
                )
                VaniTelemetryTag(text = "Redmi 13C · 90Hz", color = colors.secondary)
            }
        }

        // Local Library & AI
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Text(
                    text = "Local Library & AI",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.lg)
                        .background(colors.surfaceContainer)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "${allTracks.size} Tracks Indexed",
                            style = typo.titleMd,
                            color = colors.onSurface
                        )
                        Text(
                            text = scanSubtitle,
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (scanStatus is ScanStatus.Scanning) "Scanning" else "Scan Now",
                        style = typo.labelLg,
                        color = colors.onPrimary,
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(colors.primary)
                            .clickable(enabled = scanStatus !is ScanStatus.Scanning, onClick = onScanNow)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.lg)
                        .background(colors.surfaceContainerLow)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "System A · Offline Mood AI",
                            style = typo.titleMd,
                            color = colors.onSurface
                        )
                        Text(
                            text = aiSubtitle,
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (analysisStatus is AnalysisWorkStatus.Running) "Running" else "Rescan AI",
                        style = typo.labelLg,
                        color = colors.onSurface,
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(colors.surfaceContainerHigh)
                            .border(1.dp, colors.outlineVariant, shapes.full)
                            .clickable(enabled = analysisStatus !is AnalysisWorkStatus.Running, onClick = onRescanMoods)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Live Notch & Visualizer
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Text(
                    text = "Live Notch & Visualizer",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
                SettingsToggleRow(
                    title = "Vani Live Notch",
                    subtitle = "In-app top capsule + global floating pill when in background (even when paused).",
                    checked = uiState.liveNotchEnabled,
                    onCheckedChange = onToggleLiveNotch
                )
                SettingsLinkRow(
                    icon = Icons.Outlined.Layers,
                    title = "Global Overlay Permission",
                    subtitle = if (hasOverlayPermission) {
                        "Granted · Double-tap or swipe down on the pill outside Vani to expand controls."
                    } else {
                        "Required for floating Live Notch outside Vani · Tap to open system settings."
                    },
                    onClick = onOpenOverlaySettings
                )
                SettingsLinkRow(
                    icon = Icons.Outlined.BatterySaver,
                    title = "Xiaomi / HyperOS Background Pop-up & Autostart",
                    subtitle = "On Redmi 13C / HyperOS 2, enable 'Display pop-up windows while running in the background' and 'Autostart' for Vani.",
                    onClick = onOpenHyperOsSettings
                )
                SettingsToggleRow(
                    title = "Four-Sided Edge Visualizer",
                    subtitle = "Reacts to live Media3 FFT & waveform (requires audio-session permission).",
                    checked = uiState.edgeVisualizerEnabled,
                    onCheckedChange = onToggleVisualizer
                )
            }
        }

        // Android System & Playback
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Text(
                    text = "Android System & Playback",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
                SettingsLinkRow(
                    icon = Icons.Outlined.Equalizer,
                    title = "Equalizer & 24-Bit DSP",
                    subtitle = "${eqState.capabilities.backendLabel} · ${eqState.selectedPreset.label}",
                    onClick = onOpenEqualizer
                )
                SettingsInfoRow(
                    icon = Icons.Outlined.Layers,
                    title = "MediaSession Service",
                    subtitle = "Foreground playback & lock-screen controls",
                    badge = "Active"
                )
                SettingsInfoRow(
                    icon = Icons.Outlined.BatterySaver,
                    title = "Battery & Background",
                    subtitle = "Media3 foreground service enabled"
                )
                SettingsInfoRow(
                    icon = Icons.Outlined.SdStorage,
                    title = "Storage & Local Library",
                    subtitle = "%.1f MB indexed local audio".format(totalSizeMb)
                )
                SettingsInfoRow(
                    icon = Icons.Outlined.Palette,
                    title = "Appearance & Reduced Motion",
                    subtitle = "Obsidian Dark · V3 Design System"
                )
            }
        }

        // Excluded Songs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Text(
                    text = "Excluded Songs (${excludedTracks.size})",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
                if (excludedTracks.isEmpty()) {
                    Text(
                        text = "No excluded tracks. Songs excluded from Vani stay untouched on your phone and can be restored here.",
                        style = typo.bodyMd,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.lg)
                            .background(colors.surfaceContainerLow)
                            .padding(14.dp)
                    )
                } else {
                    excludedTracks.forEach { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shapes.lg)
                                .background(colors.surfaceContainerLow)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(text = track.title, style = typo.titleMd, color = colors.onSurface)
                                Text(text = track.artist, style = typo.bodyMd, color = colors.onSurfaceVariant)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(shapes.full)
                                    .background(colors.surfaceContainerHigh)
                                    .clickable { onRestoreTrack(track.id) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RestoreFromTrash,
                                    contentDescription = "Restore ${track.title}",
                                    tint = colors.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(text = "Restore", style = typo.labelLg, color = colors.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.lg)
            .background(colors.surfaceContainerLow)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = typo.titleMd, color = colors.onSurface)
            Text(text = subtitle, style = typo.bodyMd, color = colors.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary
            )
        )
    }
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.lg)
            .background(colors.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            Column {
                Text(text = title, style = typo.titleMd, color = colors.onSurface)
                Text(text = subtitle, style = typo.bodyMd, color = colors.onSurfaceVariant)
            }
        }
        Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant)
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.lg)
            .background(colors.surfaceContainerLow)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Column {
                Text(text = title, style = typo.titleMd, color = colors.onSurface)
                Text(text = subtitle, style = typo.bodyMd, color = colors.onSurfaceVariant)
            }
        }
        if (badge != null) {
            Text(
                text = badge.uppercase(),
                style = typo.labelSm,
                color = colors.secondary,
                modifier = Modifier
                    .clip(shapes.full)
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outlineVariant, shapes.full)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
