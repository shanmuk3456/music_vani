package com.vani.music.ml

import com.vani.music.domain.model.MoodCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class AudioIntelligenceTest {

    @Test
    fun `mel spectrogram produces normalized 128x96 patches without saturation`() {
        val sampleRate = 16000
        val seconds = 3
        val samples = FloatArray(sampleRate * seconds) { i ->
            (0.4 * sin(2.0 * PI * 440.0 * i / sampleRate)).toFloat()
        }
        val features = MelSpectrogramExtractor.extract(samples)
        assertTrue(features.melPatches.isNotEmpty())
        assertEquals(128 * 96, features.melPatches.first().size)
        val maxVal = features.melPatches.first().maxOrNull() ?: 0f
        val meanVal = features.melPatches.first().average().toFloat()
        assertTrue("Expected Essentia Mel max in 0.5..7.0, got $maxVal", maxVal in 0.5f..7.0f)
        assertTrue("Expected non-collapsed Mel mean >= 0.05, got $meanVal", meanVal >= 0.05f)
        assertTrue(features.energy > 0f)
        assertTrue(features.spectralCentroidHz > 100f)
    }

    @Test
    fun `mood mapper classifies each of the six categories without energetic bias`() {
        val classes = listOf("happy", "melancholic", "heavy", "calm", "romantic", "energetic", "relaxing", "sad", "love", "powerful")

        val calmProbs = floatArrayOf(0.05f, 0.12f, 0.02f, 0.78f, 0.10f, 0.28f, 0.72f, 0.08f, 0.09f, 0.04f)
        assertEquals(MoodCategory.CALM, MoodMapper.mapProbabilities(classes, calmProbs).primaryMood)

        val melProbs = floatArrayOf(0.04f, 0.75f, 0.05f, 0.15f, 0.12f, 0.22f, 0.10f, 0.70f, 0.08f, 0.05f)
        assertEquals(MoodCategory.MELANCHOLIC, MoodMapper.mapProbabilities(classes, melProbs).primaryMood)

        val romProbs = floatArrayOf(0.10f, 0.10f, 0.02f, 0.20f, 0.76f, 0.24f, 0.18f, 0.05f, 0.74f, 0.03f)
        assertEquals(MoodCategory.ROMANTIC, MoodMapper.mapProbabilities(classes, romProbs).primaryMood)

        val intProbs = floatArrayOf(0.04f, 0.08f, 0.80f, 0.03f, 0.04f, 0.25f, 0.02f, 0.05f, 0.02f, 0.78f)
        assertEquals(MoodCategory.INTENSE, MoodMapper.mapProbabilities(classes, intProbs).primaryMood)

        val hapProbs = floatArrayOf(0.82f, 0.04f, 0.03f, 0.10f, 0.12f, 0.28f, 0.08f, 0.03f, 0.15f, 0.05f)
        assertEquals(MoodCategory.HAPPY, MoodMapper.mapProbabilities(classes, hapProbs).primaryMood)

        val eneProbs = floatArrayOf(0.18f, 0.05f, 0.10f, 0.04f, 0.05f, 0.82f, 0.03f, 0.04f, 0.04f, 0.12f)
        assertEquals(MoodCategory.ENERGETIC, MoodMapper.mapProbabilities(classes, eneProbs).primaryMood)
    }

    @Test
    fun `ambiguous low-energy scores do not default to energetic`() {
        val classes = listOf("happy", "melancholic", "heavy", "calm", "romantic", "energetic")
        val flatProbs = floatArrayOf(0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.21f)
        val out = MoodMapper.mapProbabilities(classes, flatProbs, energyHint = 0.25f, bpmHint = 78)
        assertTrue(out.isUncertain)
        assertNotEquals(MoodCategory.ENERGETIC, out.primaryMood)
    }

    @Test
    fun `melancholic vocal tracks with love and ballad tags are not misclassified as romantic`() {
        val classes = listOf("love", "ballad", "romantic", "sad", "melancholic", "dark", "emotional")
        val probs = floatArrayOf(0.45f, 0.42f, 0.14f, 0.48f, 0.36f, 0.32f, 0.40f)
        val out = MoodMapper.mapProbabilities(classes, probs)
        assertEquals(MoodCategory.MELANCHOLIC, out.primaryMood)
    }

    @Test
    fun `intense action and epic tracks with energetic tag are not misclassified as energetic`() {
        val classes = listOf("energetic", "fast", "epic", "action", "dark", "dramatic", "film")
        val probs = floatArrayOf(0.48f, 0.15f, 0.36f, 0.34f, 0.35f, 0.30f, 0.32f)
        val out = MoodMapper.mapProbabilities(classes, probs, energyHint = 0.72f)
        assertEquals(MoodCategory.INTENSE, out.primaryMood)
    }

    @Test
    fun `cinematic orchestral romantic tracks are not misclassified as intense and preserve secondary mood`() {
        val classes = listOf(
            "epic", "film", "emotional", "love", "romantic", "melodic", "relaxing",
            "background", "corporate", "space", "sport", "party", "heavy", "sad",
            "happy", "fun", "funny", "upbeat", "uplifting", "positive", "summer",
            "calm", "meditative", "soft", "soundscape", "nature", "dream", "slow"
        )
        val probs = floatArrayOf(
            0.110f, 0.096f, 0.087f, 0.077f, 0.066f, 0.065f, 0.073f,
            0.01f, 0.01f, 0.01f, 0.01f, 0.01f, 0.01f, 0.01f,
            0.01f, 0.01f, 0.01f, 0.01f, 0.01f, 0.01f, 0.01f,
            0.01f, 0.01f, 0.01f, 0.01f, 0.01f, 0.01f, 0.01f
        )
        val out = MoodMapper.mapProbabilities(classes, probs, energyHint = 0.43f)
        assertEquals(MoodCategory.ROMANTIC, out.primaryMood)
        assertTrue(out.secondaryMood != null)
        assertNotEquals(out.primaryMood, out.secondaryMood)
    }

    @Test
    fun `mood mapper is deterministic and mel extractor handles short and 30s audio safely`() {
        val classes = listOf("happy", "sad", "calm", "romantic", "energetic", "epic")
        val probs = floatArrayOf(0.10f, 0.45f, 0.12f, 0.30f, 0.15f, 0.08f)
        val a = MoodMapper.mapProbabilities(classes, probs, energyHint = 0.30f)
        val b = MoodMapper.mapProbabilities(classes, probs, energyHint = 0.30f)
        assertEquals(a, b)

        val tooShort = MelSpectrogramExtractor.extract(FloatArray(256))
        assertTrue(tooShort.melPatches.isEmpty())
        assertEquals(0f, tooShort.energy)
        assertEquals(null, tooShort.estimatedBpm)

        val thirtySec = FloatArray(16000 * 30) { i ->
            (0.3 * sin(2.0 * PI * 440.0 * i / 16000.0)).toFloat()
        }
        val full = MelSpectrogramExtractor.extract(thirtySec)
        assertEquals(14, full.melPatches.size)
        assertEquals(128 * 96, full.melPatches.first().size)
    }
}
