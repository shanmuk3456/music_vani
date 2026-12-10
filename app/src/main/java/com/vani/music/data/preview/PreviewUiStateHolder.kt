package com.vani.music.data.preview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vani.music.domain.model.EqualizerBand
import com.vani.music.domain.model.EqualizerPreset
import com.vani.music.domain.model.RecommendationItem

/**
 * Phase 1 UI-shell state holder.
 * Handles purely visual/UI interactions (tab selection, Live Notch expansion,
 * EQ slider state, search filter chips, Settings switches) without simulating
 * playback progress, audio reactivity, or ML inference.
 */
class PreviewUiStateHolder {
    var isLiveNotchExpanded by mutableStateOf(false)
    var isPlayingShell by mutableStateOf(DesignPreviewData.initialPlayback.isPlaying)
    var isFavouriteShell by mutableStateOf(false)
    var isShuffleShell by mutableStateOf(false)
    var isRepeatShell by mutableStateOf(false)
    var seekPositionSeconds by mutableIntStateOf(DesignPreviewData.initialPlayback.elapsedSeconds)

    // Library tab: 0 = Moods (AI), 1 = My Collections
    var libraryTabIndex by mutableIntStateOf(0)

    // Queue skip banner (UI shell preview)
    val queueItems = mutableStateListOf<RecommendationItem>().apply {
        addAll(DesignPreviewData.initialQueueRecommendations)
    }
    var skipFeedbackMessage by mutableStateOf<String?>(null)

    // Search UI state
    var searchQuery by mutableStateOf("Nils Frahm")
    var selectedSearchFilter by mutableStateOf("All")
    val recentSearches = mutableStateListOf("Melancholic", "Kiasmos")

    // Equalizer UI state
    var eqEnabled by mutableStateOf(DesignPreviewData.defaultEqualizerState.isEnabled)
    var eqPreset by mutableStateOf(DesignPreviewData.defaultEqualizerState.selectedPreset)
    val eqBands = mutableStateListOf<EqualizerBand>().apply {
        addAll(DesignPreviewData.defaultEqualizerBands)
    }
    var bassBoostDb by mutableIntStateOf(DesignPreviewData.defaultEqualizerState.bassBoostDb)
    var trebleAirDb by mutableIntStateOf(DesignPreviewData.defaultEqualizerState.trebleAirDb)

    // Settings UI switches
    var liveNotchEnabled by mutableStateOf(true)
    var edgeVisualizerEnabled by mutableStateOf(true)

    fun toggleLiveNotch() {
        isLiveNotchExpanded = !isLiveNotchExpanded
    }

    fun togglePlayPauseShell() {
        isPlayingShell = !isPlayingShell
    }

    fun skipQueuePreviewItem(item: RecommendationItem) {
        skipFeedbackMessage =
            "Skip noted — shifting away from heavy sub-bass while keeping your mood intact."
        val idx = queueItems.indexOf(item)
        if (idx >= 0) {
            queueItems[idx] = item.copy(
                track = item.track.copy(
                    title = "Dawn Chorus",
                    artist = "Thom Yorke"
                ),
                matchPercent = 88,
                reason = "Reshaped preview · Soft analog synth"
            )
        }
    }

    fun selectEqPreset(preset: EqualizerPreset) {
        eqPreset = preset
        val targetGains = when (preset) {
            EqualizerPreset.CUSTOM -> listOf(4, 3, 1, 0, -2, 0, 2, 4, 5, 3)
            EqualizerPreset.BALANCED -> listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            EqualizerPreset.LATE_NIGHT -> listOf(-2, -1, 0, 1, 2, 2, 1, 0, -1, -2)
            EqualizerPreset.VOCAL_CLARITY -> listOf(-3, -2, 0, 2, 4, 5, 4, 2, 1, 0)
        }
        targetGains.forEachIndexed { i, g ->
            eqBands[i] = eqBands[i].copy(gainDb = g)
        }
    }

    fun resetEqualizer() {
        eqPreset = EqualizerPreset.BALANCED
        eqBands.indices.forEach { i ->
            eqBands[i] = eqBands[i].copy(gainDb = 0)
        }
        bassBoostDb = 0
        trebleAirDb = 0
    }
}
