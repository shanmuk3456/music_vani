package com.vani.music.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vani.music.VaniApplication
import com.vani.music.domain.model.AlbumSummary
import com.vani.music.domain.model.AnalysisWorkStatus
import com.vani.music.domain.model.ArtistSummary
import com.vani.music.domain.model.EqualizerBand
import com.vani.music.domain.model.EqualizerPreset
import com.vani.music.domain.model.EqualizerState
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.MoodCollection
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.ScanStatus
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.domain.model.UserCollection
import com.vani.music.domain.model.VisualizerFrame
import com.vani.music.playback.AudioSessionBridge
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class VaniMainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as VaniApplication
    private val repository = app.libraryRepository
    private val playback = app.playbackController
    private val scanScheduler = app.scanScheduler
    private val moodEngine = app.moodEngine
    private val recommendationEngine = app.recommendationEngine
    private val equalizerController = app.equalizerController
    private val visualizerEngine = app.visualizerEngine

    val allTracks: StateFlow<List<Track>> = repository.observeAllTracks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val excludedTracks: StateFlow<List<Track>> = repository.observeExcludedTracks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyAdded: StateFlow<List<Track>> = repository.observeRecentlyAdded(20)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<Track>> = repository.observeRecentlyPlayed(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favourites: StateFlow<List<Track>> = repository.observeFavourites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val artists: StateFlow<List<ArtistSummary>> = repository.observeArtists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val albums: StateFlow<List<AlbumSummary>> = repository.observeAlbums()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userCollections: StateFlow<List<UserCollection>> = repository.observeUserCollections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSearches: StateFlow<List<String>> = repository.observeRecentSearches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbackState: StateFlow<PlaybackUiState> = playback.observePlaybackState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlaybackUiState())

    val playbackQueue: StateFlow<List<Track>> = playback.observeQueue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scanStatus: StateFlow<ScanStatus> = scanScheduler.observeScanStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScanStatus.Idle)

    val moodCollections: StateFlow<List<MoodCollection>> = repository.observeMoodCollections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trackAnalyses: StateFlow<Map<String, TrackAnalysisSummary>> = repository.observeTrackAnalyses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val analysisStatus: StateFlow<AnalysisWorkStatus> = moodEngine.observeAnalysisStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalysisWorkStatus.Idle)

    val recommendations: StateFlow<List<RecommendationItem>> = recommendationEngine.observeQueue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skipFeedback: StateFlow<String?> = recommendationEngine.observeSkipFeedback()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val equalizerState: StateFlow<EqualizerState> = equalizerController.observeEqualizerState()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            EqualizerState(bands = List(10) { EqualizerBand("", 0) })
        )

    val visualizerFrame: StateFlow<VisualizerFrame> = visualizerEngine.frame
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VisualizerFrame())

    val audioSessionId: StateFlow<Int> = AudioSessionBridge.audioSessionId

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Track>> = _searchQuery
        .debounce(150)
        .flatMapLatest { q ->
            flow {
                emit(if (q.isBlank()) emptyList() else repository.searchLocalLibrary(q))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeUserCollection(id: String): Flow<UserCollection?> =
        repository.observeUserCollection(id)

    fun onAudioPermissionResult(granted: Boolean) {
        if (granted) {
            triggerScanNow()
        } else {
            scanScheduler.markPermissionRequired()
        }
    }

    fun triggerScanNow() {
        viewModelScope.launch {
            scanScheduler.runImmediateScan()
        }
    }

    fun rescanAllMoods() {
        viewModelScope.launch {
            moodEngine.rescanAllMoods()
        }
    }

    fun refreshRecommendations() {
        val seedId = playbackState.value.currentTrack?.id
            ?: recentlyPlayed.value.firstOrNull()?.id
            ?: allTracks.value.firstOrNull()?.id
            ?: return
        viewModelScope.launch {
            recommendationEngine.generateQueueForTrack(seedId)
        }
    }

    fun skipRecommendedTrack(trackId: String) {
        viewModelScope.launch {
            recommendationEngine.recordSkipAndReshape(trackId)
        }
    }

    fun playRecommendedTrack(item: RecommendationItem) {
        viewModelScope.launch {
            recommendationEngine.recordRecommendationSelected(item.track.id)
            playback.playTrack(item.track)
        }
    }

    fun playTrack(track: Track) {
        viewModelScope.launch {
            playback.playTrack(track)
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        viewModelScope.launch {
            playback.playQueue(tracks, startIndex)
        }
    }

    fun togglePlayPause() {
        viewModelScope.launch {
            val cur = playbackState.value.currentTrack
            if (cur == null && allTracks.value.isNotEmpty()) {
                playback.playQueue(allTracks.value, 0)
            } else {
                playback.togglePlayPause()
            }
        }
    }

    fun skipNext() {
        viewModelScope.launch { playback.skipNext() }
    }

    fun skipPrevious() {
        viewModelScope.launch { playback.skipPrevious() }
    }

    fun seekTo(seconds: Int) {
        viewModelScope.launch { playback.seekTo(seconds) }
    }

    fun toggleShuffle() {
        viewModelScope.launch { playback.toggleShuffle() }
    }

    fun cycleRepeatMode() {
        viewModelScope.launch { playback.cycleRepeatMode() }
    }

    fun jumpToQueueIndex(index: Int) {
        viewModelScope.launch { playback.jumpToQueueIndex(index) }
    }

    fun removeFromQueue(index: Int) {
        viewModelScope.launch { playback.removeFromQueue(index) }
    }

    fun toggleFavourite(trackId: String) {
        viewModelScope.launch { repository.toggleFavourite(trackId) }
    }

    fun excludeTrack(trackId: String) {
        viewModelScope.launch {
            repository.excludeTrack(trackId)
            playback.removeTrackById(trackId)
            refreshRecommendations()
        }
    }

    fun restoreTrack(trackId: String) {
        viewModelScope.launch {
            repository.restoreTrack(trackId)
            moodEngine.schedulePendingAnalysis()
            refreshRecommendations()
        }
    }

    fun setManualMood(trackId: String, mood: MoodCategory?) {
        viewModelScope.launch {
            repository.setManualMood(trackId, mood)
            refreshRecommendations()
        }
    }

    fun finalizeDeletedTrack(trackId: String) {
        viewModelScope.launch {
            repository.finalizeDeletedTrack(trackId)
            playback.removeTrackById(trackId)
            refreshRecommendations()
        }
    }

    fun createUserCollection(title: String) {
        viewModelScope.launch { repository.createUserCollection(title) }
    }

    fun renameUserCollection(id: String, newTitle: String) {
        viewModelScope.launch { repository.renameUserCollection(id, newTitle) }
    }

    fun deleteUserCollection(id: String) {
        viewModelScope.launch { repository.deleteUserCollection(id) }
    }

    fun addTrackToCollection(collectionId: String, trackId: String) {
        viewModelScope.launch { repository.addTrackToCollection(collectionId, trackId) }
    }

    fun removeTrackFromCollection(collectionId: String, trackId: String) {
        viewModelScope.launch { repository.removeTrackFromCollection(collectionId, trackId) }
    }

    fun moveTrackInCollection(collectionId: String, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch { repository.moveTrackInCollection(collectionId, fromIndex, toIndex) }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun submitSearch(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            viewModelScope.launch { repository.addRecentSearch(query) }
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { repository.removeRecentSearch(query) }
    }

    fun setEqEnabled(enabled: Boolean) {
        viewModelScope.launch { equalizerController.setEnabled(enabled) }
    }

    fun selectEqPreset(preset: EqualizerPreset) {
        viewModelScope.launch { equalizerController.selectPreset(preset) }
    }

    fun setEqBandGain(index: Int, gainDb: Int) {
        viewModelScope.launch { equalizerController.setBandGain(index, gainDb) }
    }

    fun setEqBassBoost(gainDb: Int) {
        viewModelScope.launch { equalizerController.setBassBoost(gainDb) }
    }

    fun setEqTrebleAir(gainDb: Int) {
        viewModelScope.launch { equalizerController.setTrebleAir(gainDb) }
    }

    fun resetEqualizer() {
        viewModelScope.launch { equalizerController.reset() }
    }

    fun updateVisualizer(
        audioSessionId: Int,
        isPlaying: Boolean,
        enabled: Boolean,
        hasPermission: Boolean,
        reducedMotion: Boolean
    ) {
        visualizerEngine.updateState(
            audioSessionId = audioSessionId,
            isPlaying = isPlaying,
            enabled = enabled,
            hasPermission = hasPermission,
            reducedMotion = reducedMotion
        )
    }

    fun releaseVisualizer() {
        visualizerEngine.release()
    }
}
