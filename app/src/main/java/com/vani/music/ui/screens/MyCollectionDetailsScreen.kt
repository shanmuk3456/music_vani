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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.UserCollection
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

@Composable
fun MyCollectionDetailsScreen(
    collection: UserCollection?,
    allTracks: List<Track>,
    onBack: () -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onAddTrack: (String) -> Unit,
    onRemoveTrack: (String) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember(collection?.title) { mutableStateOf(collection?.title.orEmpty()) }
    var showAddTracksDialog by remember { mutableStateOf(false) }

    if (showRenameDialog && collection != null) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = colors.surfaceContainerHigh,
            title = { Text("Rename Collection", style = typo.headlineMd, color = colors.onSurface) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameText.isNotBlank()) {
                        onRename(renameText)
                        showRenameDialog = false
                    }
                }) { Text("Save", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = colors.onSurfaceVariant)
                }
            }
        )
    }

    if (showAddTracksDialog && collection != null) {
        val existingIds = collection.tracks.mapTo(HashSet()) { it.id }
        val available = allTracks.filter { it.id !in existingIds }
        AlertDialog(
            onDismissRequest = { showAddTracksDialog = false },
            containerColor = colors.surfaceContainerHigh,
            title = { Text("Add Local Tracks", style = typo.headlineMd, color = colors.onSurface) },
            text = {
                if (available.isEmpty()) {
                    Text("All local tracks are already in this collection.", style = typo.bodyMd, color = colors.onSurfaceVariant)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(available, key = { it.id }) { t ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddTrack(t.id)
                                        showAddTracksDialog = false
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${t.title} — ${t.artist}",
                                    style = typo.bodyMd,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddTracksDialog = false }) {
                    Text("Close", color = colors.primary)
                }
            }
        )
    }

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
                VaniTelemetryTag(text = "My Collection", color = colors.warmGold)
                Row {
                    IconButton(onClick = { showRenameDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Rename collection",
                            tint = colors.onSurface
                        )
                    }
                    IconButton(onClick = {
                        onDelete()
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete collection",
                            tint = colors.error
                        )
                    }
                }
            }
        }

        if (collection == null) {
            item {
                Text("Collection not found.", style = typo.bodyLg, color = colors.onSurfaceVariant)
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gutterMd)
                ) {
                    VaniArtworkImage(
                        artworkUri = collection.tracks.firstOrNull()?.artworkUri,
                        fallbackResId = R.drawable.art_solar_drift,
                        contentDescription = "${collection.title} cover",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(shapes.xl)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${collection.songCount} SONGS · ${collection.durationLabel.uppercase()}",
                            style = typo.labelSm,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            text = collection.title,
                            style = typo.headlineLgMobile,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Personal playlist · Editable",
                            style = typo.bodyMd,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shapes.full)
                            .background(colors.primary)
                            .clickable(enabled = collection.tracks.isNotEmpty()) {
                                onPlayQueue(collection.tracks, 0)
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
                        Text(text = "Play", style = typo.labelLg, color = colors.onPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shapes.full)
                            .background(colors.surfaceContainerHigh)
                            .border(1.dp, colors.outlineVariant, shapes.full)
                            .clickable(enabled = collection.tracks.isNotEmpty()) {
                                onPlayQueue(collection.tracks.shuffled(), 0)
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
                        Text(text = "Shuffle", style = typo.labelLg, color = colors.onSurface)
                    }
                    IconButton(
                        onClick = { showAddTracksDialog = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceContainerHigh)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                            contentDescription = "Add music to collection",
                            tint = colors.secondary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Playlist Order", style = typo.headlineMd, color = colors.onSurface)
                    Text(text = "${collection.tracks.size} TRACKS", style = typo.labelSm, color = colors.onSurfaceVariant)
                }
            }

            itemsIndexed(collection.tracks, key = { _, t -> t.id }) { idx, track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainerLow)
                        .clickable { onPlayQueue(collection.tracks, idx) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    if (idx > 0) {
                        IconButton(onClick = { onMoveTrack(idx, idx - 1) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (idx < collection.tracks.lastIndex) {
                        IconButton(onClick = { onMoveTrack(idx, idx + 1) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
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
