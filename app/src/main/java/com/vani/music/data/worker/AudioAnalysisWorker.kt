package com.vani.music.data.worker

import android.content.Context
import androidx.core.net.toUri
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vani.music.VaniApplication
import com.vani.music.data.db.TrackAnalysisDao
import com.vani.music.data.db.TrackAnalysisEntity
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.AnalysisWorkStatus
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.repository.MoodClassificationEngine
import com.vani.music.ml.OnnxAudioClassifier
import com.vani.music.ml.TrackAnalysisResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

class AudioAnalysisWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? VaniApplication ?: return Result.failure()
        return try {
            app.moodEngine.runPendingBatch()
            Result.success()
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.retry()
        }
    }
}

class SystemAMoodEngine(
    private val appContext: Context,
    private val trackAnalysisDao: TrackAnalysisDao
) : MoodClassificationEngine {

    private val classifier by lazy { OnnxAudioClassifier(appContext) }
    private val analysisMutex = Mutex()
    private val _status = MutableStateFlow<AnalysisWorkStatus>(AnalysisWorkStatus.Idle)

    override fun observeAnalysisStatus(): Flow<AnalysisWorkStatus> = _status.asStateFlow()

    override suspend fun classifyTrack(trackId: String): MoodCategory? = analysisMutex.withLock {
        val pending = trackAnalysisDao.getTracksPendingAnalysis(TrackAnalysisResult.MODEL_VERSION)
        val target = pending.firstOrNull { it.id == trackId } ?: return null
        return analyzeAndPersist(target.id, target.contentUri)
    }

    override suspend fun schedulePendingAnalysis() {
        val request = OneTimeWorkRequestBuilder<AudioAnalysisWorker>().build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            UNIQUE_ANALYSIS_WORK,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    override suspend fun rescanAllMoods() = withContext(Dispatchers.IO) {
        trackAnalysisDao.clearAll()
        schedulePendingAnalysis()
    }

    suspend fun runPendingBatch() = withContext(Dispatchers.IO) {
        analysisMutex.withLock {
            val pending = trackAnalysisDao.getTracksPendingAnalysis(TrackAnalysisResult.MODEL_VERSION)
            if (pending.isEmpty()) {
                _status.value = AnalysisWorkStatus.Completed(0, 0)
                return@withLock
            }

            var analysed = 0
            var failed = 0
            val total = pending.size

            try {
                for ((idx, track) in pending.withIndex()) {
                    coroutineContext.ensureActive()
                    _status.value = AnalysisWorkStatus.Running(
                        completed = idx,
                        total = total,
                        currentTitle = track.title
                    )
                    val mood = analyzeAndPersist(track.id, track.contentUri)
                    if (mood != null) analysed++ else failed++
                    // Yield between tracks so playback & UI remain responsive on Redmi 13C
                    yield()
                }
                _status.value = AnalysisWorkStatus.Completed(analysed, failed)
            } finally {
                // Free native ONNX sessions when batch ends to preserve Redmi 13C RAM
                classifier.releaseSessions()
            }
        }
    }

    private suspend fun analyzeAndPersist(trackId: String, contentUri: String): MoodCategory? {
        return try {
            val res = classifier.analyzeTrack(contentUri.toUri())
            trackAnalysisDao.upsert(
                TrackAnalysisEntity(
                    trackId = trackId,
                    status = AnalysisStatus.ANALYSED.name,
                    primaryMood = res.primaryMood.name,
                    confidence = res.confidence,
                    energy = res.energy,
                    spectralCentroidHz = res.spectralCentroidHz,
                    estimatedBpm = res.estimatedBpm,
                    topStylesEncoded = encodePredictions(res.topStyles),
                    topMoodTagsEncoded = encodePredictions(res.topMoodTags),
                    embeddingBytes = floatsToBytes(res.embedding1280),
                    modelVersion = res.modelVersion,
                    analysedAtMs = System.currentTimeMillis()
                )
            )
            res.primaryMood
        } catch (t: Throwable) {
            trackAnalysisDao.upsert(
                TrackAnalysisEntity(
                    trackId = trackId,
                    status = AnalysisStatus.FAILED.name,
                    primaryMood = null,
                    confidence = null,
                    energy = null,
                    spectralCentroidHz = null,
                    estimatedBpm = null,
                    topStylesEncoded = null,
                    topMoodTagsEncoded = null,
                    embeddingBytes = null,
                    modelVersion = TrackAnalysisResult.MODEL_VERSION,
                    analysedAtMs = System.currentTimeMillis(),
                    errorMessage = t.message
                )
            )
            null
        }
    }

    private fun encodePredictions(items: List<Pair<String, Float>>): String =
        items.joinToString("|") { (label, score) ->
            val pct = (score * 100f).roundToInt().coerceIn(0, 100)
            "$label:$pct"
        }

    private fun floatsToBytes(arr: FloatArray): ByteArray {
        val buf = ByteBuffer.allocate(arr.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (v in arr) buf.putFloat(v)
        return buf.array()
    }

    companion object {
        private const val UNIQUE_ANALYSIS_WORK = "vani_system_a_mood_analysis"
    }
}
