package com.vani.music.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vani.music.R
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.ui.theme.VaniTheme

val VaniDeleteRed = Color(0xFFFF5252)

@Composable
fun VaniArtworkImage(
    artworkUri: String?,
    @DrawableRes fallbackResId: Int = R.drawable.art_nocturne_in_violet,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    if (!artworkUri.isNullOrBlank()) {
        AsyncImage(
            model = artworkUri,
            contentDescription = contentDescription,
            placeholder = painterResource(fallbackResId),
            error = painterResource(fallbackResId),
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(fallbackResId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun VaniTelemetryTag(
    text: String,
    color: Color = VaniTheme.colors.secondary,
    backgroundColor: Color = VaniTheme.colors.surfaceContainerHigh,
    modifier: Modifier = Modifier
) {
    val shapes = VaniTheme.shapes
    val typo = VaniTheme.typography
    Text(
        text = text.uppercase(),
        style = typo.labelSm,
        color = color,
        modifier = modifier
            .clip(shapes.full)
            .background(backgroundColor)
            .border(1.dp, VaniTheme.colors.outlineVariant.copy(alpha = 0.6f), shapes.full)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun VaniSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = typo.headlineMd,
            color = colors.onSurface
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = typo.labelLg,
                color = colors.secondary,
                modifier = Modifier
                    .clip(VaniTheme.shapes.sm)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun VaniTrackRowActions(
    track: Track,
    onChangeMood: () -> Unit,
    onTrashTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        IconButton(onClick = onChangeMood, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "Change Mood",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onTrashTrack, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Delete or remove ${track.title}",
                tint = VaniDeleteRed,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaniChangeMoodDialog(
    track: Track,
    analysisSummary: TrackAnalysisSummary?,
    onConfirmMood: (MoodCategory) -> Unit,
    onResetToAi: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    val currentEffective = analysisSummary?.effectiveMood ?: track.mood
    val originalAi = analysisSummary?.primaryMood
    val hasOverride = analysisSummary?.manualMood != null
    var selectedMood by remember(track.id, currentEffective) { mutableStateOf(currentEffective) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerHigh,
        title = {
            Text(
                text = "Change Mood",
                style = typo.headlineMd,
                color = colors.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = track.title,
                    style = typo.titleMd,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val statusText = if (hasOverride && originalAi != null) {
                    "Current: ${currentEffective.displayName} (Manual) · AI: ${originalAi.displayName}"
                } else {
                    "Current: ${currentEffective.displayName} (AI)"
                }
                Text(
                    text = statusText,
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MoodCategory.entries.forEach { mood ->
                        val isSelected = selectedMood == mood
                        Text(
                            text = mood.displayName,
                            style = typo.labelLg,
                            color = if (isSelected) colors.onPrimary else colors.onSurface,
                            modifier = Modifier
                                .clip(shapes.full)
                                .background(if (isSelected) colors.primary else colors.surfaceContainerLow)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) colors.primary else colors.outlineVariant,
                                    shape = shapes.full
                                )
                                .clickable { selectedMood = mood }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        },
        dismissButton = {
            Row {
                if (hasOverride) {
                    TextButton(onClick = onResetToAi) {
                        Text("Reset to AI Mood", color = colors.secondary)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = colors.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmMood(selectedMood) }) {
                Text("Save", color = colors.primary)
            }
        }
    )
}

@Composable
fun VaniDeleteTrackDialog(
    track: Track,
    playlistTitle: String?,
    onRemoveFromPlaylist: (() -> Unit)?,
    onRemoveFromVani: () -> Unit,
    onDeleteFromDevice: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerHigh,
        title = {
            Text(
                text = "Remove Song",
                style = typo.headlineMd,
                color = colors.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = track.title,
                    style = typo.titleMd,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (playlistTitle != null && onRemoveFromPlaylist != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.md)
                            .background(colors.surfaceContainerLow)
                            .clickable { onRemoveFromPlaylist() }
                            .padding(12.dp)
                    ) {
                        Text("Remove from \"$playlistTitle\"", style = typo.titleMd, color = colors.onSurface)
                        Text(
                            "Removes only from this playlist. Keeps the song in Vani and on your device.",
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainerLow)
                        .clickable { onRemoveFromVani() }
                        .padding(12.dp)
                ) {
                    Text("Remove from Vani library", style = typo.titleMd, color = colors.onSurface)
                    Text(
                        "Hides from Vani library, moods, playlists, and queue. Keeps the audio file on your device (restorable in Settings).",
                        style = typo.bodyMd,
                        color = colors.onSurfaceVariant
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(VaniDeleteRed.copy(alpha = 0.12f))
                        .border(1.dp, VaniDeleteRed.copy(alpha = 0.5f), shapes.md)
                        .clickable { onDeleteFromDevice() }
                        .padding(12.dp)
                ) {
                    Text("Delete from device", style = typo.titleMd, color = VaniDeleteRed)
                    Text(
                        "Permanently deletes the original audio file from your phone.",
                        style = typo.bodyMd,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun VaniDeviceDeleteConfirmDialog(
    track: Track,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerHigh,
        title = {
            Text(
                text = "Delete this song from your device?",
                style = typo.headlineMd,
                color = colors.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = track.title,
                    style = typo.titleMd,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Vani will request permission to permanently delete the original audio file. This action cannot be undone.",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = VaniDeleteRed)
            ) {
                Text("Delete", color = VaniDeleteRed)
            }
        }
    )
}
