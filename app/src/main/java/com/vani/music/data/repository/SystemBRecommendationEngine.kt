package com.vani.music.data.repository

import com.vani.music.R
import com.vani.music.data.db.PreferenceDao
import com.vani.music.data.db.TrackAnalysisDao
import com.vani.music.data.db.TrackAnalysisEntity
import com.vani.music.data.db.TrackDao
import com.vani.music.data.db.TrackEntity
import com.vani.music.data.db.TrackPreferenceEntity
import com.vani.music.data.db.toDomain
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.formatDurationSeconds
import com.vani.music.domain.recommendation.RecommendationCandidate
import com.vani.music.domain.recommendation.RecommendationScorer
import com.vani.music.domain.recommendation.RecommendationWeights
import com.vani.music.domain.recommendation.TrackAnalysisSnapshot
import com.vani.music.domain.recommendation.TrackPreferenceSnapshot
import com.vani.music.domain.repository.RecommendationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Phase 4 System B Recommendation Engine.
 * Operates completely offline using cached System A embeddings/features and
 * persistent TrackPreferenceEntity signals, without modifying System A moods.
 */
class SystemBRecommendationEngine(
    private val trackDao: TrackDao,
    private val trackAnalysisDao: TrackAnalysisDao,
    private val preferenceDao: PreferenceDao,
    private val weights: RecommendationWeights = RecommendationWeights()
) : RecommendationEngine {

    private val mutex = Mutex()
    private val _queue = MutableStateFlow<List<RecommendationItem>>(emptyList())
    private val _skipFeedback = MutableStateFlow<String?>(null)

    private var currentSeedTrackId: String? = null
    private val sessionSkippedIds = LinkedHashSet<String>()
    private val sessionSkippedEmbeddings = mutableListOf<FloatArray>()

    override fun observeQueue(): Flow<List<RecommendationItem>> = _queue.asStateFlow()

    override fun observeSkipFeedback(): Flow<String?> = _skipFeedback.asStateFlow()

    override suspend fun generateQueueForTrack(trackId: String) {
        mutex.withLock {
            currentSeedTrackId = trackId
            recomputeLocked(trackId)
        }
    }

    override suspend fun recordSkipAndReshape(trackId: String) {
        withContext(Dispatchers.IO) {
            if (trackDao.isTrackExcluded(trackId) == true) return@withContext
            val now = System.currentTimeMillis()
            val prev = preferenceDao.getByTrackId(trackId) ?: TrackPreferenceEntity(trackId = trackId)
            val newScore = (prev.preferenceScore - 0.07f).coerceIn(0.10f, 0.95f)
            preferenceDao.upsert(
                prev.copy(
                    skipCount = prev.skipCount + 1,
                    lastSkippedAtMs = now,
                    preferenceScore = newScore
                )
            )
        }

        mutex.withLock {
            sessionSkippedIds.add(trackId)
            val analyses = trackAnalysisDao.getAllSnapshot()
            val skippedEmb = analyses.firstOrNull { it.trackId == trackId }
                ?.embeddingBytes
                ?.let { bytesToFloats(it) }
            if (skippedEmb != null) {
                sessionSkippedEmbeddings.add(skippedEmb)
                if (sessionSkippedEmbeddings.size > 10) {
                    sessionSkippedEmbeddings.removeAt(0)
                }
            }
            val seed = currentSeedTrackId
            if (seed != null) {
                recomputeLocked(seed)
            }
            _skipFeedback.value =
                "Skip noted — reshaping adaptive 5-song queue while keeping mood classifications intact."
        }
    }

    override suspend fun recordTrackPlayed(trackId: String) {
        withContext(Dispatchers.IO) {
            if (trackDao.isTrackExcluded(trackId) == true) return@withContext
            val now = System.currentTimeMillis()
            val prev = preferenceDao.getByTrackId(trackId) ?: TrackPreferenceEntity(trackId = trackId)
            val newScore = (prev.preferenceScore + 0.03f).coerceIn(0.10f, 0.95f)
            preferenceDao.upsert(
                prev.copy(
                    playCount = prev.playCount + 1,
                    lastPlayedAtMs = now,
                    preferenceScore = newScore
                )
            )
        }
    }

    override suspend fun recordTrackCompleted(trackId: String) {
        withContext(Dispatchers.IO) {
            if (trackDao.isTrackExcluded(trackId) == true) return@withContext
            val prev = preferenceDao.getByTrackId(trackId) ?: TrackPreferenceEntity(trackId = trackId)
            val newScore = (prev.preferenceScore + 0.06f).coerceIn(0.10f, 0.95f)
            preferenceDao.upsert(
                prev.copy(
                    completionCount = prev.completionCount + 1,
                    preferenceScore = newScore
                )
            )
        }
    }

    override suspend fun recordRecommendationSelected(trackId: String) {
        withContext(Dispatchers.IO) {
            if (trackDao.isTrackExcluded(trackId) == true) return@withContext
            val prev = preferenceDao.getByTrackId(trackId) ?: TrackPreferenceEntity(trackId = trackId)
            val newScore = (prev.preferenceScore + 0.08f).coerceAtMost(0.98f)
            preferenceDao.upsert(
                prev.copy(
                    recommendationSelectCount = prev.recommendationSelectCount + 1,
                    preferenceScore = newScore
                )
            )
        }
    }

    private suspend fun recomputeLocked(seedTrackId: String) = withContext(Dispatchers.Default) {
        val tracks = trackDao.observeAll().first()
        if (tracks.isEmpty()) {
            _queue.value = emptyList()
            return@withContext
        }
        val analysisById = trackAnalysisDao.getAllSnapshot().associateBy { it.trackId }
        val prefById = preferenceDao.getAllSnapshot().associateBy { it.trackId }

        val candidates = tracks.map { t ->
            val a = analysisById[t.id]
            val p = prefById[t.id]
            val manualMood = t.manualMood?.let { runCatching { MoodCategory.valueOf(it) }.getOrNull() }
            val snap = a?.toSnapshot(manualMoodOverride = manualMood) ?: manualMood?.let {
                TrackAnalysisSnapshot(
                    isAnalysed = true,
                    primaryMood = it,
                    energy = null,
                    estimatedBpm = null,
                    embedding = null
                )
            }
            RecommendationCandidate(
                track = t.toDomain(a),
                analysis = snap,
                preference = p?.let {
                    TrackPreferenceSnapshot(
                        preferenceScore = it.preferenceScore,
                        playCount = it.playCount,
                        skipCount = it.skipCount
                    )
                }
            )
        }

        val current = candidates.firstOrNull { it.track.id == seedTrackId }
        if (current == null) {
            _queue.value = emptyList()
            return@withContext
        }

        _queue.value = RecommendationScorer.scoreAndSelectTopFive(
            current = current,
            allCandidates = candidates,
            sessionSkippedIds = sessionSkippedIds,
            sessionSkippedEmbeddings = sessionSkippedEmbeddings,
            weights = weights,
            limit = 5
        )
    }

    private fun TrackAnalysisEntity.toSnapshot(manualMoodOverride: MoodCategory? = null): TrackAnalysisSnapshot {
        val isAnalysed = status == AnalysisStatus.ANALYSED.name
        val aiMood = primaryMood?.let { runCatching { MoodCategory.valueOf(it) }.getOrNull() }
        val effectiveMood = manualMoodOverride ?: aiMood
        val emb = if (isAnalysed && embeddingBytes != null) bytesToFloats(embeddingBytes) else null
        return TrackAnalysisSnapshot(
            isAnalysed = isAnalysed || manualMoodOverride != null,
            primaryMood = effectiveMood,
            energy = energy,
            estimatedBpm = estimatedBpm,
            embedding = emb
        )
    }

    private fun bytesToFloats(bytes: ByteArray): FloatArray {
        val count = bytes.size / 4
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        return FloatArray(count) { buf.getFloat() }
    }
}
