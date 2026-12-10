package com.vani.music.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.data.preview.DesignPreviewData
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.ScanStatus
import com.vani.music.domain.model.Track
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniBrandMark
import com.vani.music.ui.components.VaniSectionHeader
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

@Composable
fun HomeDiscoverScreen(
    allTracks: List<Track>,
    recentlyPlayed: List<Track>,
    recentlyAdded: List<Track>,
    recommendations: List<RecommendationItem>,
    playbackState: PlaybackUiState,
    scanStatus: ScanStatus,
    onRequestScan: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenQueue: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onPlayRecommendation: (RecommendationItem) -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    val heroTrack = playbackState.currentTrack
        ?: recentlyPlayed.firstOrNull()
        ?: allTracks.firstOrNull()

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
        // Brand + Search Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)
                    ) {
                        VaniBrandMark(iconSize = 20.dp)
                        val statusTag = when (scanStatus) {
                            is ScanStatus.Scanning -> "Scanning Local Audio..."
                            is ScanStatus.PermissionRequired -> "Audio Permission Needed"
                            else -> "Offline Library · ${allTracks.size} Tracks"
                        }
                        VaniTelemetryTag(text = statusTag)
                    }
                    Text(
                        text = "Listening Room",
                        style = typo.displayLgMobile,
                        color = colors.onSurface
                    )
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search local library",
                        tint = colors.onSurface
                    )
                }
            }
        }

        // Permission or Empty Library Banner
        if (scanStatus is ScanStatus.PermissionRequired || (allTracks.isEmpty() && scanStatus !is ScanStatus.Scanning)) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.xl)
                        .background(colors.surfaceContainer)
                        .border(1.dp, colors.outlineVariant, shapes.xl)
                        .padding(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (scanStatus is ScanStatus.PermissionRequired) {
                            "Local audio access required"
                        } else {
                            "No local music found yet"
                        },
                        style = typo.titleMd,
                        color = colors.onSurface
                    )
                    Text(
                        text = if (scanStatus is ScanStatus.PermissionRequired) {
                            "Grant audio permission so Vani can index MP3 and local audio files on your device."
                        } else {
                            "Place MP3 or audio files on your device and tap Scan Now to build your offline library."
                        },
                        style = typo.bodyMd,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Scan Now",
                        style = typo.labelLg,
                        color = colors.onPrimary,
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(colors.primary)
                            .clickable(onClick = onRequestScan)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Last Played / Active Track Hero Card
        if (heroTrack != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.xl)
                        .background(
                            Brush.verticalGradient(
                                listOf(colors.surfaceContainerHigh, colors.surfaceContainerLow)
                            )
                        )
                        .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shapes.xl)
                        .clickable {
                            if (playbackState.currentTrack != null) {
                                onOpenNowPlaying()
                            } else {
                                onPlayTrack(heroTrack)
                            }
                        }
                        .padding(spacing.gutterMd)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd)
                    ) {
                        VaniArtworkImage(
                            artworkUri = heroTrack.artworkUri,
                            fallbackResId = R.drawable.art_nocturne_in_violet,
                            contentDescription = "Last played album artwork",
                            modifier = Modifier
                                .size(84.dp)
                                .clip(shapes.lg)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (playbackState.currentTrack != null) "NOW PLAYING" else "READY TO PLAY",
                                style = typo.labelSm,
                                color = colors.secondary
                            )
                            Text(
                                text = "${heroTrack.title} — ${heroTrack.artist}",
                                style = typo.titleMd,
                                color = colors.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .clip(shapes.full)
                                    .background(colors.primary)
                                    .clickable {
                                        if (playbackState.currentTrack != null) {
                                            onOpenNowPlaying()
                                        } else {
                                            onPlayTrack(heroTrack)
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (playbackState.currentTrack != null) "Open Player" else "Play",
                                    style = typo.labelLg,
                                    color = colors.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recommended Next (Real System B Adaptive Queue)
        if (recommendations.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    VaniSectionHeader(
                        title = "Recommended Next",
                        actionLabel = "System B Queue",
                        onActionClick = onOpenQueue
                    )
                    recommendations.take(2).forEach { rec ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shapes.lg)
                                .background(colors.surfaceContainer)
                                .clickable { onPlayRecommendation(rec) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VaniArtworkImage(
                                artworkUri = rec.track.artworkUri,
                                fallbackResId = R.drawable.art_solar_drift,
                                contentDescription = rec.track.title,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(shapes.md)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rec.track.title,
                                    style = typo.titleMd,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val matchText = rec.matchPercent?.let { "$it% match" } ?: "Pending AI"
                                Text(
                                    text = "${rec.track.artist} · $matchText",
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
                            IconButton(
                                onClick = { onPlayRecommendation(rec) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceContainerHigh)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = "Play ${rec.track.title}",
                                    tint = colors.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recently Added Local Tracks
        if (recentlyAdded.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    VaniSectionHeader(
                        title = "Recently Added",
                        actionLabel = "Queue",
                        onActionClick = onOpenQueue
                    )
                    recentlyAdded.take(5).forEachIndexed { idx, track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shapes.lg)
                                .background(colors.surfaceContainer)
                                .clickable { onPlayQueue(recentlyAdded, idx) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VaniArtworkImage(
                                artworkUri = track.artworkUri,
                                fallbackResId = R.drawable.art_solar_drift,
                                contentDescription = track.title,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(shapes.md)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = typo.titleMd,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.artist} · ${track.formatBadge} · ${track.durationLabel}",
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
                            IconButton(
                                onClick = { onPlayQueue(recentlyAdded, idx) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceContainerHigh)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = "Play ${track.title}",
                                    tint = colors.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recently Played
        if (recentlyPlayed.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                    Text(
                        text = "Recently Played",
                        style = typo.headlineMd,
                        color = colors.onSurface
                    )
                    recentlyPlayed.take(3).forEach { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shapes.md)
                                .background(colors.surfaceContainerLow)
                                .clickable { onPlayTrack(track) }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = typo.titleMd,
                                    color = colors.onSurface,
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
                            VaniTelemetryTag(text = track.formatBadge)
                        }
                    }
                }
            }
        }

        // Personal Capsules (Phase 3/4 Preview)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Personal Capsules",
                        style = typo.headlineMd,
                        color = colors.onSurface
                    )
                    Text(
                        text = "PHASE 3 PREVIEW",
                        style = typo.labelSm,
                        color = colors.warmGold
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(DesignPreviewData.personalCapsules, key = { it.id }) { capsule ->
                        Column(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(shapes.xl)
                                .background(colors.surfaceContainer)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(capsule.artworkResId),
                                contentDescription = "${capsule.title} capsule",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(shapes.lg)
                            )
                            Text(
                                text = capsule.title,
                                style = typo.titleMd,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = capsule.subtitle,
                                style = typo.labelSm,
                                color = colors.warmGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
