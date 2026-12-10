package com.vani.music.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.vani.music.R
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.PlaybackUiState
import com.vani.music.domain.model.RepeatModeOption
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.formatDurationSeconds
import com.vani.music.domain.repository.MusicLibraryRepository
import com.vani.music.domain.repository.PlaybackController
import com.vani.music.domain.repository.RecommendationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Media3PlaybackController(
    private val appContext: Context,
    private val repository: MusicLibraryRepository,
    private val recommendationEngine: RecommendationEngine
) : PlaybackController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _playbackState = MutableStateFlow(PlaybackUiState())
    private val _queue = MutableStateFlow<List<Track>>(emptyList())

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var tickerJob: Job? = null
    private var lastMarkedTrackId: String? = null
    private var isAdaptiveQueueMode = false

    init {
        connectController()
        observeAdaptiveRecommendations()
    }

    private fun observeAdaptiveRecommendations() {
        scope.launch {
            recommendationEngine.observeQueue().collect { recItems ->
                if (!isAdaptiveQueueMode) return@collect
                val mc = controller ?: return@collect
                val curIdx = mc.currentMediaItemIndex
                if (curIdx < 0 || curIdx >= mc.mediaItemCount) return@collect
                val currentId = mc.getMediaItemAt(curIdx).mediaId
                val upcoming = recItems
                    .map { it.track }
                    .filter { it.id != currentId && !it.contentUri.isNullOrBlank() }
                if (upcoming.isEmpty()) return@collect
                mc.replaceMediaItems(
                    curIdx + 1,
                    mc.mediaItemCount,
                    upcoming.map { it.toMediaItem() }
                )
                syncStateFromPlayer(mc)
            }
        }
    }

    private fun connectController() {
        val token = SessionToken(
            appContext,
            ComponentName(appContext, VaniPlaybackService::class.java)
        )
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { mc ->
                    controller = mc
                    mc.addListener(playerListener)
                    syncStateFromPlayer(mc)
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            controller?.let { syncStateFromPlayer(it) }
            if (isPlaying) startTicker() else stopTicker()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val prevId = lastMarkedTrackId
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && prevId != null) {
                scope.launch { recommendationEngine.recordTrackCompleted(prevId) }
            }
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            controller?.let { syncStateFromPlayer(it) }
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) {
            controller?.let { syncStateFromPlayer(it) }
        }
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            while (isActive) {
                controller?.let { mc ->
                    val posSec = (mc.currentPosition / 1000L).toInt().coerceAtLeast(0)
                    val cur = _playbackState.value
                    if (cur.elapsedSeconds != posSec) {
                        _playbackState.value = cur.copy(
                            elapsedSeconds = posSec,
                            elapsedLabel = formatDurationSeconds(posSec)
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun syncStateFromPlayer(mc: MediaController) {
        val items = (0 until mc.mediaItemCount).mapNotNull { idx ->
            mc.getMediaItemAt(idx).toDomainTrack()
        }
        _queue.value = items

        val curIdx = mc.currentMediaItemIndex
        val currentTrack = items.getOrNull(curIdx)
        val posSec = (mc.currentPosition / 1000L).toInt().coerceAtLeast(0)
        val repeat = when (mc.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
            Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
            else -> RepeatModeOption.OFF
        }

        _playbackState.value = PlaybackUiState(
            currentTrack = currentTrack,
            elapsedLabel = formatDurationSeconds(posSec),
            elapsedSeconds = posSec,
            isPlaying = mc.isPlaying,
            isShuffle = mc.shuffleModeEnabled,
            repeatMode = repeat,
            currentIndex = curIdx
        )

        if (currentTrack != null && currentTrack.id != lastMarkedTrackId) {
            lastMarkedTrackId = currentTrack.id
            scope.launch {
                repository.markTrackPlayed(currentTrack.id)
                recommendationEngine.recordTrackPlayed(currentTrack.id)
                recommendationEngine.generateQueueForTrack(currentTrack.id)
            }
        }
    }

    override fun observePlaybackState(): Flow<PlaybackUiState> = _playbackState.asStateFlow()

    override fun observeQueue(): Flow<List<Track>> = _queue.asStateFlow()

    override suspend fun playTrack(track: Track) {
        if (track.contentUri.isNullOrBlank()) return
        isAdaptiveQueueMode = true
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            mc.setMediaItems(listOf(track.toMediaItem()), 0, 0L)
            mc.prepare()
            mc.play()
        }
    }

    override suspend fun playQueue(tracks: List<Track>, startIndex: Int) {
        val valid = tracks.filter { !it.contentUri.isNullOrBlank() }
        if (valid.isEmpty()) return
        isAdaptiveQueueMode = false
        val safeIndex = startIndex.coerceIn(0, valid.lastIndex)
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            mc.setMediaItems(valid.map { it.toMediaItem() }, safeIndex, 0L)
            mc.prepare()
            mc.play()
        }
    }

    override suspend fun togglePlayPause() {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            if (mc.isPlaying) mc.pause() else mc.play()
        }
    }

    override suspend fun skipNext() {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            val skippedId = _playbackState.value.currentTrack?.id
            if (skippedId != null && mc.duration > 0 && mc.currentPosition < mc.duration * 0.75) {
                scope.launch { recommendationEngine.recordSkipAndReshape(skippedId) }
            }
            if (mc.hasNextMediaItem()) mc.seekToNextMediaItem()
        }
    }

    override suspend fun skipPrevious() {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            if (mc.currentPosition > 3000L) {
                mc.seekTo(0L)
            } else if (mc.hasPreviousMediaItem()) {
                mc.seekToPreviousMediaItem()
            }
        }
    }

    override suspend fun seekTo(seconds: Int) {
        withContext(Dispatchers.Main.immediate) {
            controller?.seekTo(seconds.coerceAtLeast(0) * 1000L)
        }
    }

    override suspend fun toggleShuffle() {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            mc.shuffleModeEnabled = !mc.shuffleModeEnabled
        }
    }

    override suspend fun cycleRepeatMode() {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            mc.repeatMode = when (mc.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    override suspend fun jumpToQueueIndex(index: Int) {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            if (index in 0 until mc.mediaItemCount) {
                mc.seekToDefaultPosition(index)
                mc.play()
            }
        }
    }

    override suspend fun removeFromQueue(index: Int) {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            if (index in 0 until mc.mediaItemCount && index != mc.currentMediaItemIndex) {
                mc.removeMediaItem(index)
            }
        }
    }

    override suspend fun removeTrackById(trackId: String) {
        withContext(Dispatchers.Main.immediate) {
            val mc = controller ?: return@withContext
            for (i in mc.mediaItemCount - 1 downTo 0) {
                if (mc.getMediaItemAt(i).mediaId == trackId) {
                    mc.removeMediaItem(i)
                }
            }
            if (mc.mediaItemCount == 0) {
                mc.stop()
                mc.clearMediaItems()
            }
            syncStateFromPlayer(mc)
        }
    }

    private fun Track.toMediaItem(): MediaItem {
        val extras = Bundle().apply {
            putString(EXTRA_FORMAT, formatBadge)
            putInt(EXTRA_DURATION_SEC, durationSeconds)
            putString(EXTRA_ARTWORK_URI, artworkUri)
            putString(EXTRA_CONTENT_URI, contentUri)
        }
        val meta = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(artworkUri?.toUri())
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(contentUri.orEmpty().toUri())
            .setMediaMetadata(meta)
            .build()
    }

    private fun MediaItem.toDomainTrack(): Track? {
        val meta = mediaMetadata
        val extras = meta.extras ?: Bundle.EMPTY
        val durationSec = extras.getInt(EXTRA_DURATION_SEC, 0)
        return Track(
            id = mediaId,
            title = meta.title?.toString().orEmpty().ifBlank { "Untitled Track" },
            artist = meta.artist?.toString().orEmpty().ifBlank { "Unknown Artist" },
            album = meta.albumTitle?.toString().orEmpty(),
            durationLabel = formatDurationSeconds(durationSec),
            durationSeconds = durationSec,
            formatBadge = extras.getString(EXTRA_FORMAT).orEmpty().ifBlank { "MP3" },
            bpmLabel = "-- BPM",
            mood = MoodCategory.MELANCHOLIC,
            artworkResId = R.drawable.art_nocturne_in_violet,
            contentUri = extras.getString(EXTRA_CONTENT_URI),
            artworkUri = extras.getString(EXTRA_ARTWORK_URI) ?: meta.artworkUri?.toString()
        )
    }

    companion object {
        private const val EXTRA_FORMAT = "vani_format"
        private const val EXTRA_DURATION_SEC = "vani_duration_sec"
        private const val EXTRA_ARTWORK_URI = "vani_artwork_uri"
        private const val EXTRA_CONTENT_URI = "vani_content_uri"
    }
}
