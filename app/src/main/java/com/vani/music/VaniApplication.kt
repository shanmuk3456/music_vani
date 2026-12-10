package com.vani.music

import android.app.Application
import com.vani.music.audio.AndroidEqualizerController
import com.vani.music.audio.AudioVisualizerEngine
import com.vani.music.data.db.VaniDatabase
import com.vani.music.data.local.MediaStoreAudioSource
import com.vani.music.data.repository.RoomMusicLibraryRepository
import com.vani.music.data.repository.SystemBRecommendationEngine
import com.vani.music.data.worker.SystemAMoodEngine
import com.vani.music.data.worker.WorkManagerAudioScanScheduler
import com.vani.music.domain.repository.MusicLibraryRepository
import com.vani.music.domain.repository.PlaybackController
import com.vani.music.domain.repository.RecommendationEngine
import com.vani.music.playback.Media3PlaybackController

class VaniApplication : Application() {

    val database: VaniDatabase by lazy {
        VaniDatabase.getInstance(this)
    }

    val libraryRepository: MusicLibraryRepository by lazy {
        RoomMusicLibraryRepository(
            mediaStoreSource = MediaStoreAudioSource(contentResolver),
            trackDao = database.trackDao(),
            userCollectionDao = database.userCollectionDao(),
            recentSearchDao = database.recentSearchDao(),
            trackAnalysisDao = database.trackAnalysisDao()
        )
    }

    val moodEngine: SystemAMoodEngine by lazy {
        SystemAMoodEngine(this, database.trackAnalysisDao())
    }

    val recommendationEngine: RecommendationEngine by lazy {
        SystemBRecommendationEngine(
            trackDao = database.trackDao(),
            trackAnalysisDao = database.trackAnalysisDao(),
            preferenceDao = database.preferenceDao()
        )
    }

    val scanScheduler: WorkManagerAudioScanScheduler by lazy {
        WorkManagerAudioScanScheduler(this, libraryRepository, moodEngine)
    }

    val equalizerController: AndroidEqualizerController by lazy {
        AndroidEqualizerController(this)
    }

    val visualizerEngine: AudioVisualizerEngine by lazy {
        AudioVisualizerEngine()
    }

    val playbackController: PlaybackController by lazy {
        Media3PlaybackController(this, libraryRepository, recommendationEngine)
    }
}
