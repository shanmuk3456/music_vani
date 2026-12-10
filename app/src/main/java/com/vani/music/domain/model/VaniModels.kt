package com.vani.music.domain.model

import androidx.annotation.DrawableRes

/**
 * Six fixed System A mood categories.
 * Automatic organisation only; never user-deletable and never altered by playback skips.
 */
enum class MoodCategory(val displayName: String) {
    MELANCHOLIC("Melancholic"),
    ENERGETIC("Energetic"),
    HAPPY("Happy"),
    CALM("Calm"),
    INTENSE("Intense"),
    ROMANTIC("Romantic")
}

enum class RepeatModeOption {
    OFF, ALL, ONE
}

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val durationLabel: String,
    val durationSeconds: Int,
    val formatBadge: String = "MP3",
    val bpmLabel: String = "-- BPM",
    val mood: MoodCategory = MoodCategory.MELANCHOLIC,
    @DrawableRes val artworkResId: Int,
    val isFavourite: Boolean = false,
    val contentUri: String? = null,
    val artworkUri: String? = null,
    val dateAddedSec: Long = 0L,
    val sizeBytes: Long = 0L
)

data class ArtistSummary(
    val name: String,
    val trackCount: Int,
    val albumCount: Int
)

data class AlbumSummary(
    val title: String,
    val artist: String,
    val trackCount: Int,
    val artworkUri: String? = null
)

data class MoodCollection(
    val category: MoodCategory,
    val songCount: Int,
    val durationLabel: String,
    val description: String,
    @DrawableRes val artworkResId: Int,
    val tracks: List<Track> = emptyList(),
    val isReadOnly: Boolean = true
)

data class UserCollection(
    val id: String,
    val title: String,
    val songCount: Int,
    val durationLabel: String,
    @DrawableRes val artworkResId: Int,
    val tracks: List<Track> = emptyList(),
    val isEditable: Boolean = true
)

data class PersonalCapsule(
    val id: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val artworkResId: Int
)

data class RecommendationItem(
    val indexLabel: String,
    val track: Track,
    val matchPercent: Int?,
    val reason: String,
    val isComputedFromAudio: Boolean = matchPercent != null
)

data class GenrePrediction(
    val label: String,
    val confidencePercent: Int
)

data class AudioAnalysis(
    val track: Track,
    val primaryMood: MoodCategory,
    val predictions: List<GenrePrediction>,
    val acousticMatches: List<RecommendationItem>
)

data class EqualizerBand(
    val freqLabel: String,
    val gainDb: Int
)

enum class EqualizerPreset(val label: String) {
    CUSTOM("Custom"),
    BALANCED("Balanced"),
    LATE_NIGHT("Late Night"),
    VOCAL_CLARITY("Vocal Clarity")
}

data class EqualizerCapabilities(
    val isSupported: Boolean = false,
    val isTenBandSupported: Boolean = false,
    val isBassBoostSupported: Boolean = false,
    val isTrebleSupported: Boolean = false,
    val backendLabel: String = "Unavailable"
)

data class EqualizerState(
    val isEnabled: Boolean = true,
    val selectedPreset: EqualizerPreset = EqualizerPreset.CUSTOM,
    val bands: List<EqualizerBand>,
    val bassBoostDb: Int = 4,
    val trebleAirDb: Int = 3,
    val capabilities: EqualizerCapabilities = EqualizerCapabilities()
)

data class VisualizerFrame(
    val leftSpectrum: List<Float> = emptyList(),
    val rightWaveform: List<Float> = emptyList(),
    val topBeatLevel: Float = 0f,
    val bottomBassLevel: Float = 0f,
    val isActive: Boolean = false
)

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val elapsedLabel: String = "00:00",
    val elapsedSeconds: Int = 0,
    val isPlaying: Boolean = false,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val currentIndex: Int = -1,
    val audioSessionId: Int = 0
)

enum class AnalysisStatus {
    PENDING, ANALYSED, FAILED
}

data class TrackAnalysisSummary(
    val trackId: String,
    val status: AnalysisStatus,
    val primaryMood: MoodCategory? = null,
    val manualMood: MoodCategory? = null,
    val confidence: Float? = null,
    val energy: Float? = null,
    val spectralCentroidHz: Float? = null,
    val estimatedBpm: Int? = null,
    val topStyles: List<GenrePrediction> = emptyList(),
    val topMoodTags: List<GenrePrediction> = emptyList(),
    val modelVersion: String = ""
) {
    val effectiveMood: MoodCategory?
        get() = manualMood ?: primaryMood
}

sealed interface AnalysisWorkStatus {
    data object Idle : AnalysisWorkStatus
    data class Running(val completed: Int, val total: Int, val currentTitle: String) : AnalysisWorkStatus
    data class Completed(val analysedCount: Int, val failedCount: Int) : AnalysisWorkStatus
}

sealed interface ScanStatus {
    data object Idle : ScanStatus
    data object Scanning : ScanStatus
    data class Completed(val trackCount: Int, val timestampMs: Long) : ScanStatus
    data object PermissionRequired : ScanStatus
    data class Error(val message: String) : ScanStatus
}

fun formatDurationSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
