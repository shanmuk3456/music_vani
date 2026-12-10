package com.vani.music.ml

import com.vani.music.domain.model.MoodCategory
import kotlin.math.exp

data class MoodClassificationOutput(
    val primaryMood: MoodCategory,
    val confidence: Float,
    val isUncertain: Boolean,
    val topMoodTags: List<Pair<String, Float>>,
    val secondaryMood: MoodCategory? = null
)

/**
 * Calibrated v2 mapper from the 56 MTG-Jamendo MoodTheme Sigmoid probabilities
 * (`mtg_jamendo_moodtheme-discogs-effnet-1.onnx`) to VANI's 6 fixed System A categories.
 *
 * Uses baseline-calibrated positive evidence + negative inhibitory evidence + high-prior tag
 * damping (`love`, `ballad`, `energetic`) + gentle supporting acoustic energy so sad/emotional
 * vocal tracks are not misclassified as ROMANTIC and mass/action BGMs are not swamped by
 * ENERGETIC.
 */
object MoodMapper {

    private val positiveWeights: Map<MoodCategory, Map<String, Float>> = mapOf(
        MoodCategory.HAPPY to mapOf(
            "happy" to 1.6f, "upbeat" to 1.3f, "uplifting" to 1.2f, "positive" to 1.1f,
            "fun" to 1.0f, "funny" to 0.9f, "summer" to 0.9f, "party" to 0.8f
        ),
        MoodCategory.MELANCHOLIC to mapOf(
            "melancholic" to 1.7f, "sad" to 1.6f, "dark" to 1.2f,
            "emotional" to 1.3f, "deep" to 1.0f, "ballad" to 0.7f
        ),
        MoodCategory.INTENSE to mapOf(
            "epic" to 1.5f, "heavy" to 1.5f, "powerful" to 1.5f, "action" to 1.4f,
            "dramatic" to 1.3f, "trailer" to 1.2f, "dark" to 0.9f
        ),
        MoodCategory.CALM to mapOf(
            "calm" to 1.6f, "relaxing" to 1.5f, "meditative" to 1.5f, "soft" to 1.3f,
            "soundscape" to 1.2f, "nature" to 1.1f, "dream" to 1.0f, "slow" to 1.1f
        ),
        MoodCategory.ROMANTIC to mapOf(
            "romantic" to 1.8f, "love" to 0.75f, "sexy" to 1.1f,
            "hopeful" to 1.0f, "melodic" to 0.7f, "ballad" to 0.6f
        ),
        MoodCategory.ENERGETIC to mapOf(
            "energetic" to 1.2f, "fast" to 1.3f, "groovy" to 1.2f,
            "sport" to 1.2f, "motivational" to 1.1f, "party" to 1.0f
        )
    )

    private val negativeWeights: Map<MoodCategory, Map<String, Float>> = mapOf(
        MoodCategory.HAPPY to mapOf("sad" to 0.8f, "melancholic" to 0.8f, "dark" to 0.6f, "heavy" to 0.6f),
        MoodCategory.MELANCHOLIC to mapOf("happy" to 0.9f, "fun" to 0.8f, "party" to 0.8f, "upbeat" to 0.7f),
        MoodCategory.INTENSE to mapOf("relaxing" to 0.8f, "calm" to 0.8f, "meditative" to 0.7f, "soft" to 0.7f),
        MoodCategory.CALM to mapOf("energetic" to 0.8f, "heavy" to 0.8f, "fast" to 0.7f, "action" to 0.7f, "party" to 0.7f),
        MoodCategory.ROMANTIC to mapOf(
            "sad" to 0.9f, "dark" to 0.5f, "melancholic" to 0.8f,
            "heavy" to 0.8f, "action" to 0.7f
        ),
        MoodCategory.ENERGETIC to mapOf(
            "slow" to 0.7f, "meditative" to 0.7f, "relaxing" to 0.6f,
            "epic" to 0.5f, "dark" to 0.4f, "action" to 0.4f
        )
    )

    fun mapProbabilities(
        classes: List<String>,
        probs: FloatArray,
        energyHint: Float? = null,
        bpmHint: Int? = null
    ): MoodClassificationOutput {
        if (classes.isEmpty() || probs.isEmpty()) {
            return MoodClassificationOutput(MoodCategory.CALM, 0f, true, emptyList())
        }

        val byTag = HashMap<String, Float>(classes.size)
        var sumAll = 0f
        var countAll = 0
        for (i in classes.indices) {
            if (i < probs.size) {
                val p = probs[i].coerceIn(0f, 1f)
                byTag[classes[i]] = p
                sumAll += p
                countAll++
            }
        }
        val baselineMean = if (countAll > 0) sumAll / countAll else 0f

        val rawScores = HashMap<MoodCategory, Float>(MoodCategory.entries.size)
        for (cat in MoodCategory.entries) {
            val posMap = positiveWeights[cat].orEmpty()
            val posVals = posMap.mapNotNull { (tag, weight) ->
                val raw = byTag[tag] ?: return@mapNotNull null
                (raw - baselineMean * 0.5f).coerceAtLeast(0f) * weight
            }.sortedDescending()

            val posScore = if (posVals.isEmpty()) {
                0f
            } else {
                val top2Mean = posVals.take(2).average().toFloat()
                val groupMean = posVals.average().toFloat()
                0.65f * top2Mean + 0.35f * groupMean
            }

            val negMap = negativeWeights[cat].orEmpty()
            val maxNeg = negMap.mapNotNull { (tag, weight) ->
                val raw = byTag[tag] ?: return@mapNotNull null
                (raw - baselineMean).coerceAtLeast(0f) * weight
            }.maxOrNull() ?: 0f

            rawScores[cat] = posScore - 0.55f * maxNeg
        }

        // Check if model output is completely flat / zero
        val maxRaw = rawScores.values.maxOrNull() ?: 0f
        val minRaw = rawScores.values.minOrNull() ?: 0f
        if (maxRaw <= 0f && (maxRaw - minRaw) < 1e-5f) {
            val fallbackMood = if (energyHint != null && energyHint < 0.35f) {
                MoodCategory.CALM
            } else {
                MoodCategory.MELANCHOLIC
            }
            return MoodClassificationOutput(
                primaryMood = fallbackMood,
                confidence = 0f,
                isUncertain = true,
                topMoodTags = byTag.entries.sortedByDescending { it.value }.take(5).map { it.key to it.value }
            )
        }

        // Supporting acoustic energy (gentle, never overrides strong model signal)
        if (energyHint != null) {
            if (energyHint < 0.32f) {
                rawScores[MoodCategory.CALM] = rawScores.getValue(MoodCategory.CALM) + 0.015f
                rawScores[MoodCategory.MELANCHOLIC] = rawScores.getValue(MoodCategory.MELANCHOLIC) + 0.010f
            } else if (energyHint > 0.65f) {
                rawScores[MoodCategory.ENERGETIC] = rawScores.getValue(MoodCategory.ENERGETIC) + 0.012f
                rawScores[MoodCategory.INTENSE] = rawScores.getValue(MoodCategory.INTENSE) + 0.012f
            }
        }

        val sortedEntries = rawScores.entries.sortedByDescending { it.value }
        val margin = sortedEntries[0].value - sortedEntries[1].value
        val isUncertain = margin < 0.02f
        val secondaryMood = if (sortedEntries[1].value > 0f && margin < 0.04f) {
            sortedEntries[1].key
        } else {
            null
        }

        // Softmax over calibrated scores with temperature 0.12 for clean confidence
        val temp = 0.12f
        val maxS = rawScores.values.max()
        val expScores = rawScores.mapValues { (_, v) -> exp(((v - maxS) / temp).toDouble()).toFloat() }
        val expSum = expScores.values.sum().coerceAtLeast(1e-6f)

        val winner = rawScores.maxBy { it.value }.key
        val confidence = (expScores.getValue(winner) / expSum).coerceIn(0f, 1f)

        val topTags = byTag.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }

        return MoodClassificationOutput(
            primaryMood = winner,
            confidence = confidence,
            isUncertain = isUncertain,
            topMoodTags = topTags,
            secondaryMood = secondaryMood
        )
    }
}
