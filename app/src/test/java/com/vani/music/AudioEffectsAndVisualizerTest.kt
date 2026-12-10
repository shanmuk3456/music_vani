package com.vani.music.audio

import com.vani.music.domain.model.EqualizerPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioEffectsAndVisualizerTest {

    @Test
    fun `visualizer processor extracts 24 spectrum bars and waveform bars in 0-1 range`() {
        val fft = ByteArray(128) { i -> (i % 64).toByte() }
        val (spec, beat, bass) = VisualizerDataProcessor.processFft(fft)
        assertEquals(24, spec.size)
        assertTrue(spec.all { it in 0f..1f })
        assertTrue(beat in 0f..1f)
        assertTrue(bass in 0f..1f)

        val wave = ByteArray(128) { i -> if (i % 2 == 0) 200.toByte() else 50.toByte() }
        val waveBars = VisualizerDataProcessor.processWaveform(wave)
        assertEquals(24, waveBars.size)
        assertTrue(waveBars.all { it > 0f && it <= 1f })
    }

    @Test
    fun `equalizer preset gains define 10 bands for all presets`() {
        EqualizerPreset.entries.forEach { preset ->
            val gains = AndroidEqualizerController.presetGains(preset)
            assertEquals(10, gains.size)
            assertTrue(gains.all { it in -12..12 })
        }
        assertTrue(AndroidEqualizerController.presetGains(EqualizerPreset.BALANCED).all { it == 0 })
    }
}
