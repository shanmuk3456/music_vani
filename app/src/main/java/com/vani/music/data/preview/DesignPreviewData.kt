package com.vani.music.data.preview

import com.vani.music.R
import com.vani.music.domain.model.AudioAnalysis
import com.vani.music.domain.model.EqualizerBand
import com.vani.music.domain.model.EqualizerState
import com.vani.music.domain.model.GenrePrediction
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.MoodCollection
import com.vani.music.domain.model.PersonalCapsule
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.UserCollection

/**
 * Stitch Design-Preview Data (Phase 1 UI Foundation Only).
 *
 * IMPORTANT: All track names, counts, BPM, and match percentages below are static
 * design-preview values extracted from the approved VANI Stitch project (12556657607723279768).
 * They are NOT actual user-library scan results or live AI inference outputs.
 */
object DesignPreviewData {

    val nocturneInViolet = Track(
        id = "preview_nocturne",
        title = "Nocturne in Violet",
        artist = "Kiasmos",
        album = "Local FLAC",
        durationLabel = "04:18",
        durationSeconds = 258,
        formatBadge = "FLAC",
        bpmLabel = "92 BPM",
        mood = MoodCategory.MELANCHOLIC,
        artworkResId = R.drawable.art_nocturne_in_violet,
        isFavourite = false
    )

    val solarDrift = Track(
        id = "preview_solar_drift",
        title = "Solar Drift",
        artist = "Nils Frahm",
        durationLabel = "03:54",
        durationSeconds = 234,
        formatBadge = "FLAC",
        bpmLabel = "90 BPM",
        mood = MoodCategory.CALM,
        artworkResId = R.drawable.art_solar_drift
    )

    val velvetPulse = Track(
        id = "preview_velvet_pulse",
        title = "Velvet Pulse",
        artist = "Ólafur Arnalds",
        durationLabel = "04:05",
        durationSeconds = 245,
        formatBadge = "FLAC",
        bpmLabel = "90 BPM",
        mood = MoodCategory.MELANCHOLIC,
        artworkResId = R.drawable.art_velvet_pulse
    )

    val hammers = Track(
        id = "preview_hammers",
        title = "Hammers",
        artist = "Nils Frahm",
        durationLabel = "03:48",
        durationSeconds = 228,
        formatBadge = "FLAC",
        bpmLabel = "96 BPM",
        mood = MoodCategory.MELANCHOLIC,
        artworkResId = R.drawable.art_solar_drift
    )

    val rememberTrack = Track(
        id = "preview_remember",
        title = "re:member",
        artist = "Ólafur Arnalds",
        durationLabel = "05:12",
        durationSeconds = 312,
        formatBadge = "FLAC",
        bpmLabel = "88 BPM",
        mood = MoodCategory.MELANCHOLIC,
        artworkResId = R.drawable.art_velvet_pulse
    )

    val saysTrack = Track(
        id = "preview_says",
        title = "Says",
        artist = "Nils Frahm",
        durationLabel = "08:16",
        durationSeconds = 496,
        formatBadge = "FLAC",
        bpmLabel = "108 BPM",
        mood = MoodCategory.CALM,
        artworkResId = R.drawable.art_solar_drift
    )

    val samanTrack = Track(
        id = "preview_saman",
        title = "Saman",
        artist = "Ólafur Arnalds",
        durationLabel = "02:14",
        durationSeconds = 134,
        formatBadge = "FLAC",
        bpmLabel = "76 BPM",
        mood = MoodCategory.CALM,
        artworkResId = R.drawable.art_velvet_pulse
    )

    val glassHorizon = Track(
        id = "preview_glass_horizon",
        title = "Glass Horizon",
        artist = "Rival Consoles",
        durationLabel = "04:32",
        durationSeconds = 272,
        formatBadge = "FLAC",
        bpmLabel = "94 BPM",
        mood = MoodCategory.MELANCHOLIC,
        artworkResId = R.drawable.art_midnight_thoughts_capsule
    )

    val stillWater = Track(
        id = "preview_still_water",
        title = "Still Water",
        artist = "Jon Hopkins",
        durationLabel = "05:04",
        durationSeconds = 304,
        formatBadge = "FLAC",
        bpmLabel = "84 BPM",
        mood = MoodCategory.CALM,
        artworkResId = R.drawable.art_quiet_mornings_capsule
    )

    val atomosVii = Track(
        id = "preview_atomos",
        title = "Atomos VII",
        artist = "A Winged Victory",
        durationLabel = "04:46",
        durationSeconds = 286,
        formatBadge = "FLAC",
        bpmLabel = "82 BPM",
        mood = MoodCategory.MELANCHOLIC,
        artworkResId = R.drawable.art_nocturne_in_violet
    )

    val initialPlayback = PlaybackUiState(
        currentTrack = nocturneInViolet,
        elapsedLabel = "01:42",
        elapsedSeconds = 102,
        isPlaying = true
    )

    val personalCapsules = listOf(
        PersonalCapsule(
            id = "cap_midnight",
            title = "Midnight Thoughts",
            subtitle = "18 Tracks · Late Ambient",
            artworkResId = R.drawable.art_midnight_thoughts_capsule
        ),
        PersonalCapsule(
            id = "cap_electric",
            title = "Electric Energy",
            subtitle = "24 Tracks · Peak Focus",
            artworkResId = R.drawable.art_electric_energy_capsule
        ),
        PersonalCapsule(
            id = "cap_quiet",
            title = "Quiet Mornings",
            subtitle = "16 Tracks · Soft Piano",
            artworkResId = R.drawable.art_quiet_mornings_capsule
        )
    )

    val moodCollections = listOf(
        MoodCollection(
            category = MoodCategory.MELANCHOLIC,
            songCount = 42,
            durationLabel = "2h 48m",
            description = "Minor-key harmonics, restrained tempos, and warm acoustic decay detected automatically across your local files.",
            artworkResId = R.drawable.art_melancholic_liquid_motion_artwork,
            tracks = listOf(nocturneInViolet, hammers, rememberTrack)
        ),
        MoodCollection(
            category = MoodCategory.ENERGETIC,
            songCount = 54,
            durationLabel = "3h 12m",
            description = "High-tempo percussion and bright transients detected automatically across your local files.",
            artworkResId = R.drawable.art_energetic_liquid_motion_artwork,
            tracks = listOf(solarDrift, velvetPulse)
        ),
        MoodCollection(
            category = MoodCategory.HAPPY,
            songCount = 38,
            durationLabel = "2h 15m",
            description = "Bright harmonic progressions and uplifting rhythmic cadence.",
            artworkResId = R.drawable.art_happy_liquid_motion_artwork,
            tracks = listOf(solarDrift)
        ),
        MoodCollection(
            category = MoodCategory.CALM,
            songCount = 29,
            durationLabel = "1h 54m",
            description = "Soft textures and low-arousal acoustics for quiet focus.",
            artworkResId = R.drawable.art_calm_liquid_motion_artwork,
            tracks = listOf(saysTrack, samanTrack, stillWater)
        ),
        MoodCollection(
            category = MoodCategory.INTENSE,
            songCount = 31,
            durationLabel = "2h 04m",
            description = "Dense sub-bass pressure and driving rhythmic tension.",
            artworkResId = R.drawable.art_intense_liquid_motion_artwork,
            tracks = listOf(glassHorizon)
        ),
        MoodCollection(
            category = MoodCategory.ROMANTIC,
            songCount = 22,
            durationLabel = "1h 28m",
            description = "Warm intimate strings and expressive vocal/piano phrasing.",
            artworkResId = R.drawable.art_romantic_liquid_motion_artwork,
            tracks = listOf(rememberTrack)
        )
    )

    val userCollections = listOf(
        UserCollection(
            id = "user_after_rain",
            title = "After Rain Acoustics",
            songCount = 14,
            durationLabel = "58m",
            artworkResId = R.drawable.art_solar_drift,
            tracks = listOf(solarDrift, saysTrack, samanTrack)
        ),
        UserCollection(
            id = "user_studio_late",
            title = "Studio Late Shifts",
            songCount = 21,
            durationLabel = "1h 32m",
            artworkResId = R.drawable.art_velvet_pulse,
            tracks = listOf(nocturneInViolet, velvetPulse, glassHorizon)
        )
    )

    val initialQueueRecommendations = listOf(
        RecommendationItem("01", solarDrift, 94, "Warm analog Rhodes"),
        RecommendationItem("02", velvetPulse, 91, "Shared 90 BPM pulse"),
        RecommendationItem("03", glassHorizon, 89, "Soft synth arpeggio"),
        RecommendationItem("04", stillWater, 87, "Low-arousal ambient"),
        RecommendationItem("05", atomosVii, 85, "Strings & tape reverb")
    )

    val currentTrackAnalysis = AudioAnalysis(
        track = nocturneInViolet,
        primaryMood = MoodCategory.MELANCHOLIC,
        predictions = listOf(
            GenrePrediction("Ambient Techno", 78),
            GenrePrediction("Neoclassical", 64)
        ),
        acousticMatches = listOf(
            RecommendationItem(
                indexLabel = "01",
                track = solarDrift,
                matchPercent = 94,
                reason = "Matches warm Rhodes harmonic decay and low-mid spectral density at 90 BPM."
            ),
            RecommendationItem(
                indexLabel = "02",
                track = velvetPulse,
                matchPercent = 91,
                reason = "Selected for shared minor-key cello overtones and your late-night replay history."
            )
        )
    )

    val defaultEqualizerBands = listOf(
        EqualizerBand("32", 4),
        EqualizerBand("64", 3),
        EqualizerBand("125", 1),
        EqualizerBand("250", 0),
        EqualizerBand("500", -2),
        EqualizerBand("1k", 0),
        EqualizerBand("2k", 2),
        EqualizerBand("4k", 4),
        EqualizerBand("8k", 5),
        EqualizerBand("16k", 3)
    )

    val defaultEqualizerState = EqualizerState(
        isEnabled = true,
        bands = defaultEqualizerBands,
        bassBoostDb = 4,
        trebleAirDb = 3
    )
}
