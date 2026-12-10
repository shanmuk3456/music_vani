package com.vani.music.domain.recommendation

import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.Track
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Initial engineering weights for System B (tunable; not scientifically validated).
 */
data class RecommendationWeights(
    val embeddingSimilarity: Float = 0.35f,
    val moodEnergyCompatibility: Float = 0.20f,
    val personalPreferences: Float = 0.25f,
    val tempoRhythmCompatibility: Float = 0.10f,
    val diversityExploration: Float = 0.10f
)

data class TrackAnalysisSnapshot(
    val isAnalysed: Boolean,
    val primaryMood: MoodCategory?,
    val energy: Float?,
    val estimatedBpm: Int?,
    val embedding: FloatArray?
)

data class TrackPreferenceSnapshot(
    val preferenceScore: Float,
    val playCount: Int,
    val skipCount: Int
)

data class RecommendationCandidate(
    val track: Track,
    val analysis: TrackAnalysisSnapshot?,
    val preference: TrackPreferenceSnapshot?
)

/**
 * Pure-Kotlin deterministic System B scorer.
 * Never modifies System A mood classifications.
 */
object RecommendationScorer {

    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size || a.isEmpty()) return 0f
        var dot = 0.0
        var normA = 0.0
        var normB = 0.0
        for (i in a.indices) {
            val va = a[i].toDouble()
            val vb = b[i].toDouble()
            dot += va * vb
            normA += va * va
            normB += vb * vb
        }
        val denom = sqrt(normA) * sqrt(normB)
        if (denom <= 1e-9) return 0f
        return (dot / denom).toFloat().coerceIn(-1f, 1f)
    }

    fun moodCompatibility(a: MoodCategory?, b: MoodCategory?): Float {
        if (a == null || b == null) return 0.5f
        if (a == b) return 1.0f
        val calmCluster = setOf(MoodCategory.CALM, MoodCategory.MELANCHOLIC, MoodCategory.ROMANTIC)
        val highCluster = setOf(MoodCategory.ENERGETIC, MoodCategory.HAPPY, MoodCategory.INTENSE)
        return when {
            a in calmCluster && b in calmCluster -> 0.72f
            a in highCluster && b in highCluster -> 0.72f
            else -> 0.35f
        }
    }

    fun tempoCompatibility(bpmA: Int?, bpmB: Int?): Float {
        if (bpmA == null || bpmB == null || bpmA <= 0 || bpmB <= 0) return 0.5f
        val directDiff = abs(bpmA - bpmB)
        val halfDiff = abs(bpmA - bpmB * 2)
        val doubleDiff = abs(bpmA * 2 - bpmB)
        val bestDiff = minOf(directDiff, halfDiff, doubleDiff)
        return (1f - (bestDiff / 60f)).coerceIn(0f, 1f)
    }

    fun scoreAndSelectTopFive(
        current: RecommendationCandidate,
        allCandidates: List<RecommendationCandidate>,
        sessionSkippedIds: Set<String> = emptySet(),
        sessionSkippedEmbeddings: List<FloatArray> = emptyList(),
        weights: RecommendationWeights = RecommendationWeights(),
        limit: Int = 5
    ): List<RecommendationItem> {
        val eligible = allCandidates
            .filter { it.track.id != current.track.id }
            .distinctBy { it.track.id }
            .filter { it.track.id !in sessionSkippedIds }

        if (eligible.isEmpty()) return emptyList()

        val curEmb = current.analysis?.embedding
        val curEnergy = current.analysis?.energy
        val curMood = current.analysis?.primaryMood
        val curBpm = current.analysis?.estimatedBpm

        // Precompute static component scores for each eligible track
        data class ScoredCandidate(
            val candidate: RecommendationCandidate,
            val baseScore: Float,
            val embeddingSim: Float?,
            val moodEnergyScore: Float,
            val tempoScore: Float,
            val hasAudioMatch: Boolean
        )

        val preScored = eligible.map { cand ->
            val candEmb = cand.analysis?.embedding
            val rawCos = if (curEmb != null && candEmb != null) {
                ((cosineSimilarity(curEmb, candEmb) + 1f) * 0.5f).coerceIn(0f, 1f)
            } else {
                null
            }
            val embScore = rawCos ?: 0f

            val moodScore = moodCompatibility(curMood, cand.analysis?.primaryMood)
            val energyScore = if (curEnergy != null && cand.analysis?.energy != null) {
                (1f - abs(curEnergy - cand.analysis.energy)).coerceIn(0f, 1f)
            } else {
                0.5f
            }
            val moodEnergy = 0.6f * moodScore + 0.4f * energyScore

            var prefScore = cand.preference?.preferenceScore ?: 0.5f
            if (cand.track.isFavourite) prefScore = (prefScore + 0.15f).coerceAtMost(1f)

            // Weak session penalty against tracks acoustically similar to skipped tracks
            if (candEmb != null && sessionSkippedEmbeddings.isNotEmpty()) {
                val maxSkipSim = sessionSkippedEmbeddings.maxOf { skipEmb ->
                    cosineSimilarity(candEmb, skipEmb).coerceAtLeast(0f)
                }
                if (maxSkipSim > 0.75f) {
                    prefScore = (prefScore - (maxSkipSim - 0.75f) * 0.8f).coerceAtLeast(0.05f)
                }
            }

            val tempoScore = tempoCompatibility(curBpm, cand.analysis?.estimatedBpm)

            val base = weights.embeddingSimilarity * embScore +
                weights.moodEnergyCompatibility * moodEnergy +
                weights.personalPreferences * prefScore +
                weights.tempoRhythmCompatibility * tempoScore

            ScoredCandidate(
                candidate = cand,
                baseScore = base,
                embeddingSim = rawCos,
                moodEnergyScore = moodEnergy,
                tempoScore = tempoScore,
                hasAudioMatch = rawCos != null
            )
        }

        // Greedy diversity-aware top-N selection
        val selected = mutableListOf<ScoredCandidate>()
        val remaining = preScored.toMutableList()
        val artistCounts = HashMap<String, Int>()
        artistCounts[current.track.artist] = 1

        while (selected.size < limit && remaining.isNotEmpty()) {
            val best = remaining.maxWithOrNull(
                compareBy<ScoredCandidate> { sc ->
                    val artistFreq = artistCounts[sc.candidate.track.artist] ?: 0
                    val artistPenalty = (artistFreq * 0.25f).coerceAtMost(0.8f)
                    val noveltyBonus = if ((sc.candidate.preference?.playCount ?: 0) == 0) 0.2f else 0f
                    val diversity = (1f - artistPenalty + noveltyBonus).coerceIn(0f, 1f)
                    sc.baseScore + weights.diversityExploration * diversity
                }.thenBy { it.candidate.track.id }
            ) ?: break

            remaining.remove(best)
            selected.add(best)
            val art = best.candidate.track.artist
            artistCounts[art] = (artistCounts[art] ?: 0) + 1
        }

        return selected.mapIndexed { idx, sc ->
            val matchPct = if (sc.hasAudioMatch && sc.embeddingSim != null) {
                (sc.embeddingSim * 100f).roundToInt().coerceIn(1, 99)
            } else {
                null
            }
            val reason = buildReason(
                hasAudioMatch = sc.hasAudioMatch,
                mood = sc.candidate.analysis?.primaryMood,
                bpm = sc.candidate.analysis?.estimatedBpm,
                tempoScore = sc.tempoScore,
                isFavourite = sc.candidate.track.isFavourite
            )
            RecommendationItem(
                indexLabel = "%02d".format(idx + 1),
                track = sc.candidate.track,
                matchPercent = matchPct,
                reason = reason,
                isComputedFromAudio = sc.hasAudioMatch
            )
        }
    }

    private fun buildReason(
        hasAudioMatch: Boolean,
        mood: MoodCategory?,
        bpm: Int?,
        tempoScore: Float,
        isFavourite: Boolean
    ): String {
        if (!hasAudioMatch) {
            return "Local library track (audio embedding pending)"
        }
        val parts = mutableListOf("Audio embedding match")
        if (mood != null) parts.add(mood.displayName)
        if (bpm != null && tempoScore >= 0.75f) parts.add("$bpm BPM pulse")
        if (isFavourite) parts.add("Favourite")
        return parts.joinToString(" · ")
    }
}
