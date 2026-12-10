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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.Track
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniTrackRowActions
import com.vani.music.ui.theme.VaniTheme

@Composable
fun SearchScreen(
    query: String,
    results: List<Track>,
    recentSearches: List<String>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onBack: () -> Unit,
    onRequestChangeMood: (Track) -> Unit = {},
    onRequestTrashTrack: (Track) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes
    val filters = listOf("All", "Songs", "Artists", "Albums")
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredResults = when (selectedFilter) {
        "Artists" -> results.filter { it.artist.contains(query, ignoreCase = true) }
        "Albums" -> results.filter { it.album.contains(query, ignoreCase = true) }
        "Songs" -> results.filter { it.title.contains(query, ignoreCase = true) }
        else -> results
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.onSurface
                    )
                }
                Text(
                    text = "Offline Search",
                    style = typo.headlineLgMobile,
                    color = colors.onSurface
                )
            }
        }

        // Pill Searchbar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.full)
                    .background(colors.surfaceContainer)
                    .border(1.dp, colors.outlineVariant, shapes.full)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = typo.bodyMd.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(query) }),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                text = "Songs, artists, albums...",
                                style = typo.bodyMd,
                                color = colors.onSurfaceVariant
                            )
                        }
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onQueryChange("") }
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Submit search",
                    tint = colors.primary,
                    modifier = Modifier.clickable { onSubmitSearch(query) }
                )
            }
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    val selected = selectedFilter == filter
                    Text(
                        text = filter,
                        style = typo.labelLg,
                        color = if (selected) colors.onPrimary else colors.onSurface,
                        modifier = Modifier
                            .clip(shapes.full)
                            .background(if (selected) colors.primary else colors.surfaceContainerHigh)
                            .border(1.dp, colors.outlineVariant, shapes.full)
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Recent Searches (Room-persisted)
        if (recentSearches.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recent Searches",
                        style = typo.headlineMd,
                        color = colors.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentSearches, key = { it }) { term ->
                            Row(
                                modifier = Modifier
                                    .clip(shapes.full)
                                    .background(colors.surfaceContainer)
                                    .border(1.dp, colors.outlineVariant, shapes.full)
                                    .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = term,
                                    style = typo.labelLg,
                                    color = colors.onSurface,
                                    modifier = Modifier.clickable { onQueryChange(term) }
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove $term",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onRemoveRecentSearch(term) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Matches in Local Library (${filteredResults.size})",
                style = typo.headlineMd,
                color = colors.onSurface
            )
        }

        if (query.isBlank()) {
            item {
                Text(
                    text = "Type a song, artist, or album name to search your local library.",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant
                )
            }
        } else if (filteredResults.isEmpty()) {
            item {
                Text(
                    text = "No local tracks match \"$query\".",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            itemsIndexed(filteredResults, key = { _, t -> t.id }) { idx, track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.md)
                        .background(colors.surfaceContainerLow)
                        .clickable {
                            onSubmitSearch(query)
                            onPlayQueue(filteredResults, idx)
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VaniArtworkImage(
                        artworkUri = track.artworkUri,
                        fallbackResId = R.drawable.art_solar_drift,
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
                            text = "${track.artist} · ${track.album} · ${track.durationLabel}",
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
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}
