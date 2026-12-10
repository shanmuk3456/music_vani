package com.vani.music.data.repository

import com.vani.music.R
import com.vani.music.data.db.CollectionTrackCrossRef
import com.vani.music.data.db.RecentSearchDao
import com.vani.music.data.db.RecentSearchEntity
import com.vani.music.data.db.TrackAnalysisDao
import com.vani.music.data.db.TrackAnalysisEntity
import com.vani.music.data.db.TrackDao
import com.vani.music.data.db.TrackEntity
import com.vani.music.data.db.UserCollectionDao
import com.vani.music.data.db.UserCollectionEntity
import com.vani.music.data.db.toDomain
import com.vani.music.data.local.MediaStoreAudioSource
import com.vani.music.domain.model.AlbumSummary
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.ArtistSummary
import com.vani.music.domain.model.GenrePrediction
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.MoodCollection
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.domain.model.UserCollection
import com.vani.music.domain.model.formatDurationSeconds
import com.vani.music.domain.repository.MusicLibraryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class RoomMusicLibraryRepository(
    private val mediaStoreSource: MediaStoreAudioSource,
    private val trackDao: TrackDao,
    private val userCollectionDao: UserCollectionDao,
    private val recentSearchDao: RecentSearchDao,
    private val trackAnalysisDao: TrackAnalysisDao
) : MusicLibraryRepository {

    override fun observeAllTracks(): Flow<List<Track>> =
        combine(
            trackDao.observeAll(),
            trackAnalysisDao.observeAll()
        ) { tracks, analyses ->
            val byId = analyses.associateBy { it.trackId }
            tracks.map { it.toDomain(byId[it.id]) }
        }

    override fun observeExcludedTracks(): Flow<List<Track>> =
        trackDao.observeExcluded().map { list -> list.map { it.toDomain(null) } }

    override fun observeRecentlyAdded(limit: Int): Flow<List<Track>> =
        trackDao.observeRecentlyAdded(limit).map { list -> list.map { it.toDomain(null) } }

    override fun observeRecentlyPlayed(limit: Int): Flow<List<Track>> =
        trackDao.observeRecentlyPlayed(limit).map { list -> list.map { it.toDomain(null) } }

    override fun observeFavourites(): Flow<List<Track>> =
        trackDao.observeFavourites().map { list -> list.map { it.toDomain(null) } }

    override fun observeArtists(): Flow<List<ArtistSummary>> =
        trackDao.observeArtists().map { rows ->
            rows.map { ArtistSummary(it.name, it.trackCount, it.albumCount) }
        }

    override fun observeAlbums(): Flow<List<AlbumSummary>> =
        trackDao.observeAlbums().map { rows ->
            rows.map { AlbumSummary(it.title, it.artist, it.trackCount, it.artworkUri) }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeUserCollections(): Flow<List<UserCollection>> =
        userCollectionDao.observeAllCollections().flatMapLatest { entities ->
            if (entities.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    entities.map { col ->
                        userCollectionDao.observeTracksForCollection(col.id).map { trackEntities ->
                            val tracks = trackEntities.map { it.toDomain(null) }
                            val totalMin = (tracks.sumOf { it.durationSeconds } / 60).coerceAtLeast(0)
                            UserCollection(
                                id = col.id,
                                title = col.title,
                                songCount = tracks.size,
                                durationLabel = "${totalMin}m",
                                artworkResId = R.drawable.art_solar_drift,
                                tracks = tracks,
                                isEditable = true
                            )
                        }
                    }
                ) { it.toList() }
            }
        }

    override fun observeUserCollection(id: String): Flow<UserCollection?> =
        combine(
            userCollectionDao.observeCollection(id),
            userCollectionDao.observeTracksForCollection(id)
        ) { col, trackEntities ->
            col?.let {
                val tracks = trackEntities.map { t -> t.toDomain(null) }
                val totalMin = (tracks.sumOf { t -> t.durationSeconds } / 60).coerceAtLeast(0)
                UserCollection(
                    id = it.id,
                    title = it.title,
                    songCount = tracks.size,
                    durationLabel = "${totalMin}m",
                    artworkResId = R.drawable.art_solar_drift,
                    tracks = tracks,
                    isEditable = true
                )
            }
        }

    override fun observeMoodCollections(): Flow<List<MoodCollection>> =
        combine(
            MoodCategory.entries.map { category ->
                trackAnalysisDao.observeTracksByMood(category.name).map { entities ->
                    val tracks = entities.map { it.toDomain(null).copy(mood = category) }
                    val totalMin = (tracks.sumOf { it.durationSeconds } / 60).coerceAtLeast(0)
                    MoodCollection(
                        category = category,
                        songCount = tracks.size,
                        durationLabel = "${totalMin}m",
                        description = moodDescription(category),
                        artworkResId = moodArtworkRes(category),
                        tracks = tracks,
                        isReadOnly = true
                    )
                }
            }
        ) { it.toList() }

    override fun observeTrackAnalyses(): Flow<Map<String, TrackAnalysisSummary>> =
        combine(
            trackAnalysisDao.observeAll(),
            trackDao.observeAll()
        ) { analyses, tracks ->
            val analysisById = analyses.associateBy { it.trackId }
            val result = HashMap<String, TrackAnalysisSummary>(maxOf(analyses.size, tracks.size))
            for (entity in analyses) {
                result[entity.trackId] = TrackAnalysisSummary(
                    trackId = entity.trackId,
                    status = runCatching { AnalysisStatus.valueOf(entity.status) }
                        .getOrDefault(AnalysisStatus.PENDING),
                    primaryMood = entity.primaryMood?.let { m ->
                        runCatching { MoodCategory.valueOf(m) }.getOrNull()
                    },
                    manualMood = null,
                    confidence = entity.confidence,
                    energy = entity.energy,
                    spectralCentroidHz = entity.spectralCentroidHz,
                    estimatedBpm = entity.estimatedBpm,
                    topStyles = decodePredictions(entity.topStylesEncoded),
                    topMoodTags = decodePredictions(entity.topMoodTagsEncoded),
                    modelVersion = entity.modelVersion
                )
            }
            for (track in tracks) {
                val manual = track.manualMood?.let { m -> runCatching { MoodCategory.valueOf(m) }.getOrNull() }
                if (manual != null) {
                    val existing = result[track.id]
                    result[track.id] = existing?.copy(manualMood = manual) ?: TrackAnalysisSummary(
                        trackId = track.id,
                        status = AnalysisStatus.PENDING,
                        manualMood = manual
                    )
                }
            }
            result
        }

    override fun observeRecentSearches(): Flow<List<String>> =
        recentSearchDao.observeRecent()

    override suspend fun getMoodCollection(category: MoodCategory): MoodCollection? {
        val entities = trackAnalysisDao.observeTracksByMood(category.name).first()
        val tracks = entities.map { it.toDomain(null).copy(mood = category) }
        val totalMin = (tracks.sumOf { it.durationSeconds } / 60).coerceAtLeast(0)
        return MoodCollection(
            category = category,
            songCount = tracks.size,
            durationLabel = "${totalMin}m",
            description = moodDescription(category),
            artworkResId = moodArtworkRes(category),
            tracks = tracks,
            isReadOnly = true
        )
    }

    override suspend fun getUserCollection(id: String): UserCollection? = withContext(Dispatchers.IO) {
        val col = userCollectionDao.getCollection(id) ?: return@withContext null
        val tracks = userCollectionDao.getTracksForCollection(id).map { it.toDomain(null) }
        val totalMin = (tracks.sumOf { it.durationSeconds } / 60).coerceAtLeast(0)
        UserCollection(
            id = col.id,
            title = col.title,
            songCount = tracks.size,
            durationLabel = "${totalMin}m",
            artworkResId = R.drawable.art_solar_drift,
            tracks = tracks,
            isEditable = true
        )
    }

    override suspend fun searchLocalLibrary(query: String): List<Track> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        trackDao.search(trimmed).map { it.toDomain(null) }
    }

    override suspend fun toggleFavourite(trackId: String) = withContext(Dispatchers.IO) {
        trackDao.toggleFavourite(trackId)
    }

    override suspend fun excludeTrack(trackId: String) = withContext(Dispatchers.IO) {
        trackDao.setExcluded(trackId, true)
        userCollectionDao.removeTrackFromAllCollections(trackId)
    }

    override suspend fun restoreTrack(trackId: String) = withContext(Dispatchers.IO) {
        trackDao.setExcluded(trackId, false)
    }

    override suspend fun setManualMood(trackId: String, mood: MoodCategory?) = withContext(Dispatchers.IO) {
        trackDao.setManualMood(trackId, mood?.name)
    }

    override suspend fun finalizeDeletedTrack(trackId: String) = withContext(Dispatchers.IO) {
        trackDao.deleteByIds(listOf(trackId))
    }

    override suspend fun markTrackPlayed(trackId: String) = withContext(Dispatchers.IO) {
        trackDao.markPlayed(trackId, System.currentTimeMillis())
    }

    override suspend fun createUserCollection(title: String): String = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val id = "col_${UUID.randomUUID()}"
        userCollectionDao.upsertCollection(
            UserCollectionEntity(
                id = id,
                title = title.trim().ifBlank { "Untitled Collection" },
                createdAtMs = now,
                updatedAtMs = now
            )
        )
        id
    }

    override suspend fun renameUserCollection(id: String, newTitle: String) = withContext(Dispatchers.IO) {
        val clean = newTitle.trim()
        if (clean.isNotEmpty()) {
            userCollectionDao.renameCollection(id, clean, System.currentTimeMillis())
        }
    }

    override suspend fun deleteUserCollection(id: String) = withContext(Dispatchers.IO) {
        userCollectionDao.deleteCollection(id)
    }

    override suspend fun addTrackToCollection(collectionId: String, trackId: String) = withContext(Dispatchers.IO) {
        val nextPos = userCollectionDao.getMaxPosition(collectionId) + 1
        userCollectionDao.insertTrackRef(
            CollectionTrackCrossRef(
                collectionId = collectionId,
                trackId = trackId,
                position = nextPos
            )
        )
    }

    override suspend fun removeTrackFromCollection(collectionId: String, trackId: String) = withContext(Dispatchers.IO) {
        userCollectionDao.removeTrackRef(collectionId, trackId)
    }

    override suspend fun moveTrackInCollection(collectionId: String, fromIndex: Int, toIndex: Int) =
        withContext(Dispatchers.IO) {
            userCollectionDao.reorderTrack(collectionId, fromIndex, toIndex)
        }

    override suspend fun addRecentSearch(query: String) = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isNotEmpty()) {
            recentSearchDao.upsert(RecentSearchEntity(clean, System.currentTimeMillis()))
        }
    }

    override suspend fun removeRecentSearch(query: String) = withContext(Dispatchers.IO) {
        recentSearchDao.delete(query)
    }

    override suspend fun syncLocalLibrary(): Int = withContext(Dispatchers.IO) {
        val scanned = mediaStoreSource.scanLocalAudio()
        val entities = scanned.map {
            TrackEntity(
                id = it.id,
                title = it.title,
                artist = it.artist,
                album = it.album,
                albumId = it.albumId,
                durationMs = it.durationMs,
                contentUri = it.contentUri,
                artworkUri = it.artworkUri,
                formatBadge = it.formatBadge,
                dateAddedSec = it.dateAddedSec,
                dateModifiedSec = it.dateModifiedSec,
                sizeBytes = it.sizeBytes
            )
        }
        trackDao.syncScannedTracks(entities)
        entities.size
    }

    private fun decodePredictions(encoded: String?): List<GenrePrediction> {
        if (encoded.isNullOrBlank()) return emptyList()
        return encoded.split("|").mapNotNull { part ->
            val idx = part.lastIndexOf(':')
            if (idx <= 0) return@mapNotNull null
            val label = part.substring(0, idx)
            val pct = part.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
            GenrePrediction(label, pct)
        }
    }

    private fun moodArtworkRes(category: MoodCategory): Int = when (category) {
        MoodCategory.MELANCHOLIC -> R.drawable.art_melancholic_liquid_motion_artwork
        MoodCategory.ENERGETIC -> R.drawable.art_energetic_liquid_motion_artwork
        MoodCategory.HAPPY -> R.drawable.art_happy_liquid_motion_artwork
        MoodCategory.CALM -> R.drawable.art_calm_liquid_motion_artwork
        MoodCategory.INTENSE -> R.drawable.art_intense_liquid_motion_artwork
        MoodCategory.ROMANTIC -> R.drawable.art_romantic_liquid_motion_artwork
    }

    private fun moodDescription(category: MoodCategory): String = when (category) {
        MoodCategory.HAPPY -> "Upbeat rhythms, bright harmonic progressions, and positive acoustic energy."
        MoodCategory.MELANCHOLIC -> "Minor-key harmonics, restrained tempos, and reflective acoustic decay."
        MoodCategory.INTENSE -> "High dynamic pressure, heavy transients, and dramatic sonic density."
        MoodCategory.CALM -> "Soft textures, meditative pacing, and low-arousal acoustics."
        MoodCategory.ROMANTIC -> "Warm intimate phrasing, expressive ballad contours, and rich midtones."
        MoodCategory.ENERGETIC -> "Driving tempo, fast percussive pulse, and high-energy momentum."
    }
}
