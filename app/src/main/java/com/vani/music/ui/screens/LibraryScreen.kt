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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.data.preview.PreviewUiStateHolder
import com.vani.music.domain.model.AlbumSummary
import com.vani.music.domain.model.AnalysisWorkStatus
import com.vani.music.domain.model.ArtistSummary
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.MoodCollection
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.UserCollection
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

private enum class LocalIndexSection {
    NONE, ALL_SONGS, ARTISTS, ALBUMS, FAVOURITES
}

@Composable
fun LibraryScreen(
    uiState: PreviewUiStateHolder,
    allTracks: List<Track>,
    artists: List<ArtistSummary>,
    albums: List<AlbumSummary>,
    favourites: List<Track>,
    moodCollections: List<MoodCollection>,
    analysisStatus: AnalysisWorkStatus,
    userCollections: List<UserCollection>,
    onCreateCollection: (String) -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenMoodCollection: (MoodCategory) -> Unit,
    onOpenUserCollection: (String) -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    var showCreateDialog by remember { mutableStateOf(false) }
    var newCollectionName by remember { mutableStateOf("") }
    var activeSection by remember { mutableStateOf(LocalIndexSection.NONE) }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = colors.surfaceContainerHigh,
            title = { Text("New Collection", style = typo.headlineMd, color = colors.onSurface) },
            text = {
                OutlinedTextField(
                    value = newCollectionName,
                    onValueChange = { newCollectionName = it },
                    placeholder = { Text("Collection name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCollectionName.isNotBlank()) {
                        onCreateCollection(newCollectionName)
                        newCollectionName = ""
                        showCreateDialog = false
                    }
                }) { Text("Create", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = colors.onSurfaceVariant)
                }
            }
        )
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
        verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Library",
                    style = typo.displayLgMobile,
                    color = colors.onSurface
                )
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search library",
                        tint = colors.onSurface
                    )
                }
            }
        }

        // Segmented Pill Tabs: Moods (AI) | My Collections
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.full)
                    .background(colors.surfaceContainer)
                    .border(1.dp, colors.outlineVariant, shapes.full)
                    .padding(4.dp)
            ) {
                val isMoods = uiState.libraryTabIndex == 0
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shapes.full)
                        .background(if (isMoods) colors.primary else Color.Transparent)
                        .clickable { uiState.libraryTabIndex = 0 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Moods (AI)",
                        style = typo.labelLg,
                        color = if (isMoods) colors.onPrimary else colors.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shapes.full)
                        .background(if (!isMoods) colors.primary else Color.Transparent)
                        .clickable { uiState.libraryTabIndex = 1 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "My Collections",
                        style = typo.labelLg,
                        color = if (!isMoods) colors.onPrimary else colors.onSurfaceVariant
                    )
                }
            }
        }

        if (uiState.libraryTabIndex == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SYSTEM A · AUTO-CLASSIFIED · READ-ONLY",
                        style = typo.labelSm,
                        color = colors.secondary
                    )
                    Text(
                        text = "6 MOODS",
                        style = typo.labelSm,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            if (analysisStatus is AnalysisWorkStatus.Running) {
                item {
                    Text(
                        text = "Analysing audio (${analysisStatus.completed + 1}/${analysisStatus.total}): ${analysisStatus.currentTitle}",
                        style = typo.bodyMd,
                        color = colors.secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.md)
                            .background(colors.surfaceContainerLow)
                            .padding(12.dp)
                    )
                }
            }

            items(moodCollections.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { mood ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(136.dp)
                                .clip(shapes.xl)
                                .clickable { onOpenMoodCollection(mood.category) }
                        ) {
                            Image(
                                painter = painterResource(mood.artworkResId),
                                contentDescription = "${mood.category.displayName} liquid motion artwork",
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
                                                colors.surfaceContainerLowest.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = mood.category.displayName,
                                    style = typo.titleMd,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "${mood.songCount} Songs",
                                    style = typo.labelSm,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "USER-CREATED · EDITABLE",
                        style = typo.labelSm,
                        color = colors.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(colors.surfaceContainerHigh)
                            .clickable { showCreateDialog = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "New",
                            style = typo.labelLg,
                            color = colors.primary
                        )
                    }
                }
            }

            if (userCollections.isEmpty()) {
                item {
                    Text(
                        text = "No personal collections yet. Tap + New to create one.",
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
                items(userCollections, key = { it.id }) { collection ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.lg)
                            .background(colors.surfaceContainer)
                            .clickable { onOpenUserCollection(collection.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VaniArtworkImage(
                            artworkUri = collection.tracks.firstOrNull()?.artworkUri,
                            fallbackResId = collection.artworkResId,
                            contentDescription = collection.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(shapes.md)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = collection.title,
                                style = typo.titleMd,
                                color = colors.onSurface
                            )
                            Text(
                                text = "${collection.songCount} Songs · Custom order",
                                style = typo.bodyMd,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Local Index (Real Room Counts + Expandable Drill-down)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                Text(
                    text = "Local Index",
                    style = typo.headlineMd,
                    color = colors.onSurface
                )
                LocalIndexRow(
                    icon = Icons.Outlined.MusicNote,
                    label = "All Songs",
                    count = allTracks.size.toString(),
                    selected = activeSection == LocalIndexSection.ALL_SONGS,
                    onClick = {
                        activeSection = if (activeSection == LocalIndexSection.ALL_SONGS) {
                            LocalIndexSection.NONE
                        } else {
                            LocalIndexSection.ALL_SONGS
                        }
                    }
                )
                LocalIndexRow(
                    icon = Icons.Outlined.Person,
                    label = "Artists",
                    count = artists.size.toString(),
                    selected = activeSection == LocalIndexSection.ARTISTS,
                    onClick = {
                        activeSection = if (activeSection == LocalIndexSection.ARTISTS) {
                            LocalIndexSection.NONE
                        } else {
                            LocalIndexSection.ARTISTS
                        }
                    }
                )
                LocalIndexRow(
                    icon = Icons.Outlined.Album,
                    label = "Albums",
                    count = albums.size.toString(),
                    selected = activeSection == LocalIndexSection.ALBUMS,
                    onClick = {
                        activeSection = if (activeSection == LocalIndexSection.ALBUMS) {
                            LocalIndexSection.NONE
                        } else {
                            LocalIndexSection.ALBUMS
                        }
                    }
                )
                LocalIndexRow(
                    icon = Icons.Outlined.Favorite,
                    label = "Favourites",
                    count = favourites.size.toString(),
                    tint = colors.warmGold,
                    selected = activeSection == LocalIndexSection.FAVOURITES,
                    onClick = {
                        activeSection = if (activeSection == LocalIndexSection.FAVOURITES) {
                            LocalIndexSection.NONE
                        } else {
                            LocalIndexSection.FAVOURITES
                        }
                    }
                )
            }
        }

        when (activeSection) {
            LocalIndexSection.ALL_SONGS -> {
                itemsIndexed(allTracks, key = { _, t -> "all_${t.id}" }) { idx, track ->
                    TrackRowItem(
                        track = track,
                        onClick = { onPlayQueue(allTracks, idx) },
                        onChangeMood = { onRequestChangeMood(track) },
                        onTrashTrack = { onRequestTrashTrack(track) }
                    )
                }
            }
            LocalIndexSection.FAVOURITES -> {
                itemsIndexed(favourites, key = { _, t -> "fav_${t.id}" }) { idx, track ->
                    TrackRowItem(
                        track = track,
                        onClick = { onPlayQueue(favourites, idx) },
                        onChangeMood = { onRequestChangeMood(track) },
                        onTrashTrack = { onRequestTrashTrack(track) }
                    )
                }
            }
            LocalIndexSection.ARTISTS -> {
                items(artists, key = { "art_${it.name}" }) { artist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.md)
                            .background(colors.surfaceContainer)
                            .clickable {
                                val tracksByArtist = allTracks.filter { it.artist == artist.name }
                                if (tracksByArtist.isNotEmpty()) onPlayQueue(tracksByArtist, 0)
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = artist.name, style = typo.titleMd, color = colors.onSurface)
                        Text(
                            text = "${artist.trackCount} tracks · ${artist.albumCount} albums",
                            style = typo.labelSm,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
            LocalIndexSection.ALBUMS -> {
                items(albums, key = { "alb_${it.title}_${it.artist}" }) { album ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.md)
                            .background(colors.surfaceContainer)
                            .clickable {
                                val tracksInAlbum = allTracks.filter { it.album == album.title }
                                if (tracksInAlbum.isNotEmpty()) onPlayQueue(tracksInAlbum, 0)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VaniArtworkImage(
                            artworkUri = album.artworkUri,
                            fallbackResId = R.drawable.art_nocturne_in_violet,
                            contentDescription = album.title,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(shapes.default)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = album.title,
                                style = typo.titleMd,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${album.artist} · ${album.trackCount} tracks",
                                style = typo.bodyMd,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            LocalIndexSection.NONE -> Unit
        }
    }
}

@Composable
private fun TrackRowItem(
    track: Track,
    onClick: () -> Unit,
    onChangeMood: () -> Unit,
    onTrashTrack: () -> Unit
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.md)
            .background(colors.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VaniArtworkImage(
            artworkUri = track.artworkUri,
            fallbackResId = R.drawable.art_nocturne_in_violet,
            contentDescription = track.title,
            modifier = Modifier
                .size(44.dp)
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
        Text(
            text = track.formatBadge,
            style = typo.labelSm,
            color = colors.secondary
        )
        VaniTrackRowActions(
            track = track,
            onChangeMood = onChangeMood,
            onTrashTrack = onTrashTrack
        )
    }
}

@Composable
private fun LocalIndexRow(
    icon: ImageVector,
    label: String,
    count: String,
    selected: Boolean,
    onClick: () -> Unit,
    tint: Color = VaniTheme.colors.primary
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.md)
            .background(if (selected) colors.surfaceContainerHigh else colors.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = typo.bodyLg,
                color = colors.onSurface
            )
        }
        Text(
            text = count,
            style = typo.labelSm,
            color = colors.onSurfaceVariant
        )
    }
}
