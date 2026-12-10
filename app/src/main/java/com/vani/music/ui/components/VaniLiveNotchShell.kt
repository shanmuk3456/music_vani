package com.vani.music.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.Track
import com.vani.music.ui.theme.VaniTheme

private val NotchMorphEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun VaniLiveNotchHeader(
    enabled: Boolean,
    isExpanded: Boolean,
    isPlaying: Boolean,
    currentTrack: Track?,
    trackCount: Int,
    onToggleExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface.copy(alpha = 0.92f))
            .statusBarsPadding()
            .displayCutoutPadding()
            .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterSm),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Vani",
                style = typo.labelSm,
                color = colors.onSurfaceVariant
            )

            if (enabled) {
                Row(
                    modifier = Modifier
                        .clip(shapes.full)
                        .background(colors.surfaceContainerLowest)
                        .border(1.dp, colors.outlineVariant, shapes.full)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { onToggleExpand() },
                                onDoubleTap = { onToggleExpand() }
                            )
                        }
                        .pointerInput(isExpanded) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 14f && !isExpanded) onToggleExpand()
                                else if (dragAmount < -14f && isExpanded) onToggleExpand()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(colors.scrim)
                            .border(1.dp, colors.outlineVariant, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(12.dp)
                            .clip(shapes.full)
                            .background(if (isPlaying) colors.secondary else colors.outline)
                    )
                    Text(
                        text = if (currentTrack != null) {
                            "${currentTrack.formatBadge} · ${currentTrack.durationLabel}"
                        } else {
                            "IDLE · $trackCount TRACKS"
                        },
                        style = typo.labelSm,
                        color = colors.onSurface
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = "Toggle Vani Live Notch",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.gutterXs)
            ) {
                Icon(
                    imageVector = Icons.Outlined.OfflinePin,
                    contentDescription = "Offline",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "LOCAL",
                    style = typo.labelSm,
                    color = colors.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(
            visible = enabled && isExpanded,
            enter = expandVertically(tween(280, easing = NotchMorphEasing)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(280, easing = NotchMorphEasing)) + fadeOut(tween(150))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.lg)
                    .background(colors.surfaceContainerLowest)
                    .border(1.dp, colors.outlineVariant, shapes.lg)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterSm)
                ) {
                    VaniArtworkImage(
                        artworkUri = currentTrack?.artworkUri,
                        fallbackResId = currentTrack?.artworkResId ?: R.drawable.art_nocturne_in_violet,
                        contentDescription = currentTrack?.title ?: "No track playing",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(shapes.default)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentTrack?.title ?: "No active track",
                            style = typo.titleMd,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (currentTrack != null) {
                                "${currentTrack.artist} · ${currentTrack.album.ifBlank { currentTrack.formatBadge }}"
                            } else {
                                "Select a local track to begin playback"
                            },
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSkipPrevious, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = colors.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = colors.onPrimary
                        )
                    }
                    IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.SkipNext,
                            contentDescription = "Next track",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
