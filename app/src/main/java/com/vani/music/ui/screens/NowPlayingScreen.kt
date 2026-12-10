package com.vani.music.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RepeatModeOption
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.domain.model.formatDurationSeconds
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackUiState,
    trackAnalysis: TrackAnalysisSummary?,
    queueSize: Int,
    isFavourite: Boolean,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavourite: (String) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAiDiscover: () -> Unit,
    onOpenQueue: () -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes
    val track = playbackState.currentTrack
    var showLyricsNotice by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.surfaceContainerLowest,
                        colors.surface,
                        colors.surfaceContainerLow
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterSm),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Back",
                    tint = colors.onSurface
                )
            }
            Text(
                text = if (track != null) "${track.formatBadge} · LOCAL AUDIO" else "NO ACTIVE TRACK",
                style = typo.labelSm,
                color = colors.secondary
            )
            IconButton(onClick = onOpenEqualizer) {
                Icon(
                    imageVector = Icons.Outlined.Equalizer,
                    contentDescription = "Open Equalizer",
                    tint = colors.onSurface
                )
            }
        }

        // Artwork + Static Halo Ring Shell
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(292.dp)) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            colors.electricViolet.copy(alpha = 0.55f),
                            colors.cyanPulse.copy(alpha = 0.45f),
                            colors.magentaGlow.copy(alpha = 0.35f),
                            colors.electricViolet.copy(alpha = 0.55f)
                        )
                    ),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            VaniArtworkImage(
                artworkUri = track?.artworkUri,
                fallbackResId = track?.artworkResId ?: R.drawable.art_nocturne_in_violet,
                contentDescription = track?.title ?: "No active artwork",
                modifier = Modifier
                    .size(264.dp)
                    .clip(shapes.xl)
            )
        }

        // Track Metadata + Controls
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val moodBadgeText = when {
                    trackAnalysis?.manualMood != null -> "Mood: ${trackAnalysis.manualMood.displayName} · Manual"
                    trackAnalysis == null -> "Mood: Not Analysed"
                    trackAnalysis.status == AnalysisStatus.ANALYSED -> "Mood: ${trackAnalysis.primaryMood?.displayName ?: "Unknown"} · System A"
                    trackAnalysis.status == AnalysisStatus.FAILED -> "Mood: Analysis Failed"
                    else -> "Mood: Pending Analysis"
                }
                VaniTelemetryTag(
                    text = moodBadgeText,
                    color = colors.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track?.title ?: "Select a song to play",
                            style = typo.displayMdMobile,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track?.artist ?: "Local Library",
                            style = typo.bodyLg,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (track != null) {
                            VaniTrackRowActions(
                                track = track,
                                onChangeMood = { onRequestChangeMood(track) },
                                onTrashTrack = { onRequestTrashTrack(track) }
                            )
                        }
                        IconButton(
                            enabled = track != null,
                            onClick = { track?.let { onToggleFavourite(it.id) } }
                        ) {
                            Icon(
                                imageVector = if (isFavourite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favourite track",
                                tint = if (isFavourite) colors.warmGold else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Seekbar
            val maxSec = (track?.durationSeconds ?: 1).coerceAtLeast(1)
            val curSec = playbackState.elapsedSeconds.coerceIn(0, maxSec)
            Column {
                Slider(
                    value = curSec.toFloat(),
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..maxSec.toFloat(),
                    enabled = track != null,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.primary,
                        activeTrackColor = colors.primary,
                        inactiveTrackColor = colors.surfaceContainerHighest
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDurationSeconds(curSec),
                        style = typo.labelSm,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = track?.durationLabel ?: "00:00",
                        style = typo.labelSm,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            // Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        imageVector = Icons.Outlined.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.isShuffle) colors.secondary else colors.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSkipPrevious) {
                    Icon(
                        imageVector = Icons.Outlined.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = colors.onSurface,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = onSkipNext) {
                    Icon(
                        imageVector = Icons.Outlined.SkipNext,
                        contentDescription = "Next track",
                        tint = colors.onSurface,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = onCycleRepeat) {
                    Icon(
                        imageVector = if (playbackState.repeatMode == RepeatModeOption.ONE) {
                            Icons.Outlined.RepeatOne
                        } else {
                            Icons.Outlined.Repeat
                        },
                        contentDescription = "Repeat",
                        tint = if (playbackState.repeatMode != RepeatModeOption.OFF) {
                            colors.secondary
                        } else {
                            colors.onSurfaceVariant
                        }
                    )
                }
            }

            if (showLyricsNotice) {
                Text(
                    text = "Offline embedded lyrics support will be added in a later phase.",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainer)
                        .padding(12.dp)
                )
            }

            // Bottom Action Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)
            ) {
                ActionPill(
                    icon = Icons.Outlined.Lyrics,
                    label = "Lyrics",
                    onClick = { showLyricsNotice = !showLyricsNotice },
                    modifier = Modifier.weight(1f)
                )
                ActionPill(
                    icon = Icons.Outlined.Psychology,
                    label = "AI DNA",
                    onClick = onOpenAiDiscover,
                    modifier = Modifier.weight(1f)
                )
                ActionPill(
                    icon = Icons.AutoMirrored.Outlined.QueueMusic,
                    label = "Queue ($queueSize)",
                    onClick = onOpenQueue,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    Row(
        modifier = modifier
            .clip(shapes.full)
            .background(colors.surfaceContainerHigh)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shapes.full)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.secondary,
            modifier = Modifier
                .padding(end = 6.dp)
                .size(16.dp)
        )
        Text(
            text = label,
            style = typo.labelLg,
            color = colors.onSurface
        )
    }
}
