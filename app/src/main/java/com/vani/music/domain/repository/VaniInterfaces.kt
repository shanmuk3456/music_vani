package com.vani.music.domain.repository

import com.vani.music.domain.model.AlbumSummary
import com.vani.music.domain.model.AnalysisWorkStatus
import com.vani.music.domain.model.ArtistSummary
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.domain.model.EqualizerPreset
import com.vani.music.domain.model.EqualizerState
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.MoodCollection
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.ScanStatus
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.UserCollection
import kotlinx.coroutines.flow.Flow

/**
 * Core VANI architecture interfaces.
 * Phase 2 implements MusicLibraryRepository, PlaybackController, and AudioScanScheduler.
 * Phase 3/4/5 will implement MoodClassificationEngine, RecommendationEngine, and EqualizerController.
 */
interface MusicLibraryRepository {
    fun observeAllTracks(): Flow<List<Track>>
    fun observeExcludedTracks(): Flow<List<Track>>
    fun observeRecentlyAdded(limit: Int = 20): Flow<List<Track>>
    fun observeRecentlyPlayed(limit: Int = 10): Flow<List<Track>>
    fun observeFavourites(): Flow<List<Track>>
    fun observeArtists(): Flow<List<ArtistSummary>>
    fun observeAlbums(): Flow<List<AlbumSummary>>
    fun observeUserCollections(): Flow<List<UserCollection>>
    fun observeUserCollection(id: String): Flow<UserCollection?>
    fun observeMoodCollections(): Flow<List<MoodCollection>>
    fun observeTrackAnalyses(): Flow<Map<String, TrackAnalysisSummary>>
    fun observeRecentSearches(): Flow<List<String>>

    suspend fun getMoodCollection(category: MoodCategory): MoodCollection?
    suspend fun getUserCollection(id: String): UserCollection?
    suspend fun searchLocalLibrary(query: String): List<Track>
    suspend fun toggleFavourite(trackId: String)
    suspend fun excludeTrack(trackId: String)
    suspend fun restoreTrack(trackId: String)
    suspend fun setManualMood(trackId: String, mood: MoodCategory?)
    suspend fun finalizeDeletedTrack(trackId: String)
    suspend fun markTrackPlayed(trackId: String)

    suspend fun createUserCollection(title: String): String
    suspend fun renameUserCollection(id: String, newTitle: String)
    suspend fun deleteUserCollection(id: String)
    suspend fun addTrackToCollection(collectionId: String, trackId: String)
    suspend fun removeTrackFromCollection(collectionId: String, trackId: String)
    suspend fun moveTrackInCollection(collectionId: String, fromIndex: Int, toIndex: Int)

    suspend fun addRecentSearch(query: String)
    suspend fun removeRecentSearch(query: String)
    suspend fun syncLocalLibrary(): Int
}

interface PlaybackController {
    fun observePlaybackState(): Flow<PlaybackUiState>
    fun observeQueue(): Flow<List<Track>>
    suspend fun playTrack(track: Track)
    suspend fun playQueue(tracks: List<Track>, startIndex: Int = 0)
    suspend fun togglePlayPause()
    suspend fun skipNext()
    suspend fun skipPrevious()
    suspend fun seekTo(seconds: Int)
    suspend fun toggleShuffle()
    suspend fun cycleRepeatMode()
    suspend fun jumpToQueueIndex(index: Int)
    suspend fun removeFromQueue(index: Int)
    suspend fun removeTrackById(trackId: String)
}

/** System A — Automatic Mood Classification (Phase 3). */
interface MoodClassificationEngine {
    fun observeAnalysisStatus(): Flow<AnalysisWorkStatus>
    suspend fun classifyTrack(trackId: String): MoodCategory?
    suspend fun schedulePendingAnalysis()
    suspend fun rescanAllMoods()
}

/** System B — Intelligent Playback Recommendation (Phase 4). */
interface RecommendationEngine {
    fun observeQueue(): Flow<List<RecommendationItem>>
    fun observeSkipFeedback(): Flow<String?>
    suspend fun generateQueueForTrack(trackId: String)
    suspend fun recordSkipAndReshape(trackId: String)
    suspend fun recordTrackPlayed(trackId: String)
    suspend fun recordTrackCompleted(trackId: String)
    suspend fun recordRecommendationSelected(trackId: String)
}

/** 24-Bit DSP & Equalizer Controller (Phase 5). */
interface EqualizerController {
    fun observeEqualizerState(): Flow<EqualizerState>
    suspend fun setEnabled(enabled: Boolean)
    suspend fun selectPreset(preset: EqualizerPreset)
    suspend fun setBandGain(index: Int, gainDb: Int)
    suspend fun setBassBoost(gainDb: Int)
    suspend fun setTrebleAir(gainDb: Int)
    suspend fun reset()
}

interface AudioScanScheduler {
    fun observeScanStatus(): Flow<ScanStatus>
    suspend fun scheduleLocalScan()
    suspend fun runImmediateScan(): Int
}
