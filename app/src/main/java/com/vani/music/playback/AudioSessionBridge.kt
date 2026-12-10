package com.vani.music.playback

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shares the active Media3 ExoPlayer audioSessionId across the process
 * so Android Equalizer/DynamicsProcessing and Visualizer attach to the real session.
 */
object AudioSessionBridge {
    private val _audioSessionId = MutableStateFlow(0)
    val audioSessionId: StateFlow<Int> = _audioSessionId.asStateFlow()

    fun updateSessionId(sessionId: Int) {
        if (sessionId > 0) {
            _audioSessionId.value = sessionId
        }
    }

    fun clear() {
        _audioSessionId.value = 0
    }
}
