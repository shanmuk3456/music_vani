package com.vani.music.domain.recommendation

import com.vani.music.R
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationScorerTest {

    private fun makeCandidate(
        id: String,
        artist: String = "Artist $id",
        mood: MoodCategory = MoodCategory.MELANCHOLIC,
        energy: Float = 0.4f,
        bpm: Int = 92,
        emb: FloatArray? = floatArrayOf(1f, 0f, 0f, 0f),
        prefScore: Float = 0.5f,
        isFav: Boolean = false
    ): RecommendationCandidate {
        val track = Track(
            id = id,
            title = "Track $id",
            artist = artist,
            durationLabel = "03:30",
            durationSeconds = 210,
            artworkResId = R.drawable.art_nocturne_in_violet,
            isFavourite = isFav,
            mood = mood
        )
        val analysis = if (emb != null) {
            TrackAnalysisSnapshot(true, mood, energy, bpm, emb)
        } else {
            null
        }
        return RecommendationCandidate(
            track = track,
            analysis = analysis,
            preference = TrackPreferenceSnapshot(prefScore, 1, 0)
        )
    }

    @Test
    fun `generates five unique recommendations excluding current track`() {
        val current = makeCandidate("0", emb = floatArrayOf(1f, 0f, 0f, 0f))
        val pool = (1..8).map { i ->
            makeCandidate(
                id = "$i",
                artist = "Artist $i",
                emb = floatArrayOf(1f - i * 0.1f, i * 0.1f, 0f, 0f)
            )
        }
        val recs = RecommendationScorer.scoreAndSelectTopFive(current, listOf(current) + pool)
        assertEquals(5, recs.size)
        assertFalse(recs.any { it.track.id == "0" })
        assertEquals(5, recs.map { it.track.id }.toSet().size)
        assertTrue(recs.all { it.isComputedFromAudio && it.matchPercent != null })
    }

    @Test
    fun `skip suppression excludes skipped track and handles small libraries`() {
        val current = makeCandidate("0")
        val c1 = makeCandidate("1", emb = floatArrayOf(0.99f, 0.01f, 0f, 0f))
        val c2 = makeCandidate("2", emb = floatArrayOf(0.8f, 0.2f, 0f, 0f))
        val c3 = makeCandidate("3", emb = null)

        val recs = RecommendationScorer.scoreAndSelectTopFive(
            current = current,
            allCandidates = listOf(current, c1, c2, c3),
            sessionSkippedIds = setOf("1")
        )
        assertEquals(2, recs.size)
        assertFalse(recs.any { it.track.id == "1" })
        val pendingRec = recs.first { it.track.id == "3" }
        assertNull(pendingRec.matchPercent)
        assertFalse(pendingRec.isComputedFromAudio)
    }
}
