package com.vani.music.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.Track
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

@Composable
fun UpNextQueueScreen(
    playbackState: PlaybackUiState,
    recommendations: List<RecommendationItem>,
    skipFeedback: String?,
    queue: List<Track>,
    onRefreshRecommendations: () -> Unit,
    onSkipRecommendation: (String) -> Unit,
    onPlayRecommendation: (RecommendationItem) -> Unit,
    onJumpToIndex: (Int) -> Unit,
    onRemoveIndex: (Int) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes
    val nowPlaying = playbackState.currentTrack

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
        verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Up Next",
                    style = typo.displayLgMobile,
                    color = colors.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VaniTelemetryTag(text = "System B · Adaptive ${recommendations.size}", color = colors.secondary)
                    IconButton(onClick = onRefreshRecommendations, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh recommendations",
                            tint = colors.secondary
                        )
                    }
                }
            }
        }

        if (nowPlaying != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.lg)
                        .background(colors.surfaceContainerHigh)
                        .border(1.dp, colors.primary.copy(alpha = 0.4f), shapes.lg)
                        .clickable(onClick = onOpenNowPlaying)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VaniArtworkImage(
                        artworkUri = nowPlaying.artworkUri,
                        fallbackResId = R.drawable.art_nocturne_in_violet,
                        contentDescription = nowPlaying.title,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(shapes.default)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NOW PLAYING",
                            style = typo.labelSm,
                            color = colors.primary
                        )
                        Text(
                            text = nowPlaying.title,
                            style = typo.titleMd,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${nowPlaying.artist} · ${nowPlaying.formatBadge}",
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = colors.secondary
                    )
                }
            }
        }

        item {
            AnimatedVisibility(visible = skipFeedback != null) {
                Text(
                    text = skipFeedback.orEmpty(),
                    style = typo.bodyMd,
                    color = colors.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainerLowest)
                        .border(1.dp, colors.secondary.copy(alpha = 0.5f), shapes.md)
                        .padding(12.dp)
                )
            }
        }

        // System B Recommended Next (5)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recommended Next (${recommendations.size})",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
                Text(
                    text = "TAP SKIP TO RESHAPE",
                    style = typo.labelSm,
                    color = colors.onSurfaceVariant
                )
            }
        }

        if (recommendations.isEmpty()) {
            item {
                Text(
                    text = "Play any local track to generate an adaptive 5-song System B queue.",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.lg)
                        .background(colors.surfaceContainerLow)
                        .padding(16.dp)
                )
            }
        } else {
            items(recommendations, key = { "${it.indexLabel}_${it.track.id}" }) { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.lg)
                        .background(colors.surfaceContainer)
                        .clickable { onPlayRecommendation(rec) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = rec.indexLabel,
                        style = typo.labelSm,
                        color = colors.secondary
                    )
                    VaniArtworkImage(
                        artworkUri = rec.track.artworkUri,
                        fallbackResId = R.drawable.art_solar_drift,
                        contentDescription = rec.track.title,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(shapes.default)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${rec.track.title} — ${rec.track.artist}",
                            style = typo.titleMd,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val matchPrefix = rec.matchPercent?.let { "$it% match · " } ?: ""
                        Text(
                            text = "$matchPrefix${rec.reason}",
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    VaniTrackRowActions(
                        track = rec.track,
                        onChangeMood = { onRequestChangeMood(rec.track) },
                        onTrashTrack = { onRequestTrashTrack(rec.track) }
                    )
                    IconButton(onClick = { onSkipRecommendation(rec.track.id) }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Skip ${rec.track.title}",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Active Media3 Queue (if non-empty)
        if (queue.isNotEmpty()) {
            item {
                Text(
                    text = "Active Player Queue (${queue.size})",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
            }
            itemsIndexed(queue, key = { idx, t -> "q_${idx}_${t.id}" }) { idx, track ->
                val isCurrent = idx == playbackState.currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(if (isCurrent) colors.surfaceContainerHigh else colors.surfaceContainerLow)
                        .clickable { onJumpToIndex(idx) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "%02d".format(idx + 1),
                        style = typo.labelSm,
                        color = if (isCurrent) colors.secondary else colors.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = typo.titleMd,
                            color = if (isCurrent) colors.primary else colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.artist} · ${track.durationLabel}",
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    VaniTrackRowActions(
                        track = track,
                        onChangeMood = { onRequestChangeMood(track) },
                        onTrashTrack = { onRequestTrashTrack(track) }
                    )
                    if (!isCurrent) {
                        IconButton(onClick = { onRemoveIndex(idx) }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove ${track.title}",
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
