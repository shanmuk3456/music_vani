package com.vani.music.audio

import android.media.audiofx.Visualizer
import com.vani.music.domain.model.VisualizerFrame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.hypot
import kotlin.math.log10

/**
 * Pure-Kotlin processor converting real Android Visualizer FFT & Waveform bytes
 * into the 4-sided visualizer channels (Left spectrum, Right waveform, Top beat, Bottom bass).
 */
object VisualizerDataProcessor {

    private const val BAR_COUNT = 24

    fun processFft(fft: ByteArray): Triple<List<Float>, Float, Float> {
        if (fft.size < 4) {
            return Triple(List(BAR_COUNT) { 0f }, 0f, 0f)
        }
        val numBins = fft.size / 2
        val mags = FloatArray(numBins)
        // DC component
        mags[0] = kotlin.math.abs(fft[0].toInt()).toFloat()
        for (i in 1 until numBins) {
            val re = fft[2 * i].toFloat()
            val im = fft[2 * i + 1].toFloat()
            mags[i] = hypot(re, im)
        }

        val spectrum = MutableList(BAR_COUNT) { bar ->
            val start = (bar * numBins) / BAR_COUNT
            val end = (((bar + 1) * numBins) / BAR_COUNT).coerceAtLeast(start + 1).coerceAtMost(numBins)
            var sum = 0f
            for (k in start until end) sum += mags[k]
            val avg = sum / (end - start)
            (log10(1f + avg) / 2.2f).coerceIn(0f, 1f)
        }

        // Low-frequency bass bins (first ~12% of spectrum)
        val bassEnd = (numBins * 0.12f).toInt().coerceAtLeast(2).coerceAtMost(numBins)
        var bassSum = 0f
        for (k in 1 until bassEnd) bassSum += mags[k]
        val bassLevel = (log10(1f + bassSum / (bassEnd - 1)) / 2.2f).coerceIn(0f, 1f)

        // Mid-high transient / beat energy (15%..55% of spectrum)
        val beatStart = bassEnd
        val beatEnd = (numBins * 0.55f).toInt().coerceAtLeast(beatStart + 1).coerceAtMost(numBins)
        var beatSum = 0f
        for (k in beatStart until beatEnd) beatSum += mags[k]
        val beatLevel = (log10(1f + beatSum / (beatEnd - beatStart)) / 2.1f).coerceIn(0f, 1f)

        return Triple(spectrum, beatLevel, bassLevel)
    }

    fun processWaveform(waveform: ByteArray): List<Float> {
        if (waveform.isEmpty()) return List(BAR_COUNT) { 0f }
        val step = (waveform.size / BAR_COUNT).coerceAtLeast(1)
        return List(BAR_COUNT) { bar ->
            val start = bar * step
            val end = (start + step).coerceAtMost(waveform.size)
            var peak = 0f
            for (i in start until end) {
                // Android Visualizer waveform bytes are unsigned 0..255 centered at 128
                val centered = kotlin.math.abs((waveform[i].toInt() and 0xFF) - 128) / 128f
                if (centered > peak) peak = centered
            }
            peak.coerceIn(0f, 1f)
        }
    }
}

/**
 * Lifecycle-aware wrapper around Android's `Visualizer` API.
 * Captures real playback audio data only when enabled, playing, and permitted.
 */
class AudioVisualizerEngine {

    private val _frame = MutableStateFlow(VisualizerFrame())
    val frame: StateFlow<VisualizerFrame> = _frame.asStateFlow()

    private var visualizer: Visualizer? = null
    private var attachedSessionId: Int = 0

    fun updateState(
        audioSessionId: Int,
        isPlaying: Boolean,
        enabled: Boolean,
        hasPermission: Boolean,
        reducedMotion: Boolean
    ) {
        val shouldRun = audioSessionId > 0 && isPlaying && enabled && hasPermission && !reducedMotion
        if (!shouldRun) {
            release()
            return
        }
        if (visualizer != null && attachedSessionId == audioSessionId) {
            return
        }
        release()
        attach(audioSessionId)
    }

    private fun attach(sessionId: Int) {
        try {
            val v = Visualizer(sessionId)
            val range = Visualizer.getCaptureSizeRange()
            v.captureSize = range[1].coerceAtMost(1024)
            val rate = Visualizer.getMaxCaptureRate().coerceAtMost(20000)

            v.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (waveform == null) return
                        val bars = VisualizerDataProcessor.processWaveform(waveform)
                        _frame.value = _frame.value.copy(
                            rightWaveform = bars,
                            isActive = true
                        )
                    }

                    override fun onFftDataCapture(
                        visualizer: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (fft == null) return
                        val (spec, beat, bass) = VisualizerDataProcessor.processFft(fft)
                        _frame.value = _frame.value.copy(
                            leftSpectrum = spec,
                            topBeatLevel = beat,
                            bottomBassLevel = bass,
                            isActive = true
                        )
                    }
                },
                rate,
                true,
                true
            )
            v.enabled = true
            visualizer = v
            attachedSessionId = sessionId
        } catch (_: Throwable) {
            release()
        }
    }

    fun release() {
        runCatching {
            visualizer?.enabled = false
            visualizer?.release()
        }
        visualizer = null
        attachedSessionId = 0
        _frame.value = VisualizerFrame(isActive = false)
    }
}
