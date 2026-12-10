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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.MoodCollection
import com.vani.music.domain.model.Track
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

@Composable
fun MoodCollectionDetailsScreen(
    moodCollection: MoodCollection,
    onBack: () -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = spacing.pageMargin,
            end = spacing.pageMargin,
            top = spacing.gutterSm,
            bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to Library",
                        tint = colors.onSurface
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    VaniTelemetryTag(text = "System A · Auto Mood")
                }
            }
        }

        // Hero Liquid-Motion Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(shapes.xl)
            ) {
                Image(
                    painter = painterResource(moodCollection.artworkResId),
                    contentDescription = "${moodCollection.category.displayName} liquid motion artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    colors.surfaceContainerLowest.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${moodCollection.songCount} SONGS · ${moodCollection.durationLabel.uppercase()}",
                        style = typo.labelSm,
                        color = colors.secondary
                    )
                    Text(
                        text = moodCollection.category.displayName,
                        style = typo.displayLgMobile,
                        color = colors.onSurface
                    )
                }
            }
        }

        item {
            Text(
                text = moodCollection.description,
                style = typo.bodyMd,
                color = colors.onSurfaceVariant
            )
        }

        // Play Mood + Shuffle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shapes.full)
                        .background(colors.primary)
                        .clickable(enabled = moodCollection.tracks.isNotEmpty()) {
                            onPlayQueue(moodCollection.tracks, 0)
                        }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.padding(end = 6.dp).size(18.dp)
                    )
                    Text(
                        text = "Play Mood",
                        style = typo.labelLg,
                        color = colors.onPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shapes.full)
                        .background(colors.surfaceContainerHigh)
                        .border(1.dp, colors.outlineVariant, shapes.full)
                        .clickable(enabled = moodCollection.tracks.isNotEmpty()) {
                            onPlayQueue(moodCollection.tracks.shuffled(), 0)
                        }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shuffle,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.padding(end = 6.dp).size(18.dp)
                    )
                    Text(
                        text = "Shuffle",
                        style = typo.labelLg,
                        color = colors.onSurface
                    )
                }
            }
        }

        item {
            Text(
                text = "Skipping during playback never alters a track's mood classification.",
                style = typo.bodyMd,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.md)
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shapes.md)
                    .padding(12.dp)
            )
        }

        item {
            Text(
                text = "Tracks",
                style = typo.headlineMd,
                color = colors.onSurface
            )
        }

        if (moodCollection.tracks.isEmpty()) {
            item {
                Text(
                    text = "No analysed local tracks are currently classified as ${moodCollection.category.displayName}.",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainerLow)
                        .padding(14.dp)
                )
            }
        } else {
            itemsIndexed(moodCollection.tracks, key = { idx, t -> "${t.id}_$idx" }) { idx, track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainerLow)
                        .clickable { onPlayQueue(moodCollection.tracks, idx) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VaniArtworkImage(
                        artworkUri = track.artworkUri,
                        fallbackResId = R.drawable.art_nocturne_in_violet,
                        contentDescription = track.title,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(shapes.default)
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
                            text = "${track.artist} · ${track.durationLabel}",
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    VaniTelemetryTag(text = track.formatBadge, color = colors.onSurfaceVariant)
                    VaniTrackRowActions(
                        track = track,
                        onChangeMood = { onRequestChangeMood(track) },
                        onTrashTrack = { onRequestTrashTrack(track) }
                    )
                }
            }
        }
    }
}
