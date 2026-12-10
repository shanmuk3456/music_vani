package com.vani.music

import com.vani.music.audio.VisualizerDataProcessor
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.Track
import com.vani.music.domain.recommendation.RecommendationCandidate
import com.vani.music.domain.recommendation.RecommendationScorer
import com.vani.music.domain.recommendation.TrackAnalysisSnapshot
import com.vani.music.ml.MelSpectrogramExtractor
import com.vani.music.ml.MoodMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeCaseAndReliabilityTest {

    @Test
    fun `empty or short audio buffers return empty patches without crashing`() {
        val empty = MelSpectrogramExtractor.extract(FloatArray(0))
        assertTrue(empty.melPatches.isEmpty())
        assertNull(empty.estimatedBpm)

        val shortBuf = MelSpectrogramExtractor.extract(FloatArray(100))
        assertTrue(shortBuf.melPatches.isEmpty())
        assertNull(shortBuf.estimatedBpm)
    }

    @Test
    fun `mood mapper handles zero probabilities without NaN`() {
        val result = MoodMapper.mapProbabilities(listOf("happy", "calm"), FloatArray(2))
        assertFalse(result.confidence.isNaN())
        assertEquals(0f, result.confidence, 0.0001f)
    }

    @Test
    fun `visualizer processor handles empty fft and waveform safely`() {
        val (spec, beat, bass) = VisualizerDataProcessor.processFft(ByteArray(0))
        assertEquals(24, spec.size)
        assertEquals(0f, beat, 0.0001f)
        assertEquals(0f, bass, 0.0001f)

        val wave = VisualizerDataProcessor.processWaveform(ByteArray(0))
        assertEquals(24, wave.size)
        assertTrue(wave.all { it == 0f })
    }

    @Test
    fun `recommendation scorer handles empty library and zero-norm embeddings`() {
        val seedTrack = Track(
            id = "seed",
            title = "Seed",
            artist = "Artist",
            durationLabel = "03:00",
            durationSeconds = 180,
            artworkResId = R.drawable.art_nocturne_in_violet,
            mood = MoodCategory.CALM
        )
        val seed = RecommendationCandidate(
            track = seedTrack,
            analysis = TrackAnalysisSnapshot(true, MoodCategory.CALM, 0.2f, 80, FloatArray(4)),
            preference = null
        )
        val emptyRecs = RecommendationScorer.scoreAndSelectTopFive(seed, listOf(seed))
        assertTrue(emptyRecs.isEmpty())
        assertEquals(0f, RecommendationScorer.cosineSimilarity(FloatArray(4), FloatArray(4)), 0.0001f)
    }
}
