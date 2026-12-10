package com.vani.music.ml

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.net.Uri
import com.vani.music.domain.model.MoodCategory
import org.json.JSONObject
import java.nio.FloatBuffer

data class TrackAnalysisResult(
    val primaryMood: MoodCategory,
    val confidence: Float,
    val energy: Float,
    val spectralCentroidHz: Float,
    val estimatedBpm: Int?,
    val embedding1280: FloatArray,
    val topStyles: List<Pair<String, Float>>,
    val topMoodTags: List<Pair<String, Float>>,
    val modelVersion: String = MODEL_VERSION
) {
    companion object {
        const val MODEL_VERSION = "discogs-effnet-1+mtg-moodtheme-1.5-calibrated"
    }
}

/**
 * Runs real offline ONNX inference using MTG-UPF's pretrained:
 * - `models/discogs-effnet-bsdynamic-1.onnx` (Mel-spectrogram [n,128,96] -> 1280-D embeddings + 400 styles)
 * - `models/mtg_jamendo_moodtheme-discogs-effnet-1.onnx` (1280-D embedding -> 56 mood/theme probs)
 */
class OnnxAudioClassifier(private val context: Context) {

    private val decoder = AudioDecoder(context.contentResolver)
    private val env: OrtEnvironment by lazy { OrtEnvironment.getEnvironment() }

    private var effnetSession: OrtSession? = null
    private var moodSession: OrtSession? = null

    private fun getEffnetSession(): OrtSession = effnetSession ?: synchronized(this) {
        effnetSession ?: run {
            val bytes = context.assets.open("models/discogs-effnet-bsdynamic-1.onnx").use { it.readBytes() }
            val opts = OrtSession.SessionOptions().apply {
                setIntraOpNumThreads(2)
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                setMemoryPatternOptimization(true)
            }
            env.createSession(bytes, opts).also { effnetSession = it }
        }
    }

    private fun getMoodSession(): OrtSession = moodSession ?: synchronized(this) {
        moodSession ?: run {
            val bytes = context.assets.open("models/mtg_jamendo_moodtheme-discogs-effnet-1.onnx").use { it.readBytes() }
            val opts = OrtSession.SessionOptions().apply {
                setIntraOpNumThreads(2)
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                setMemoryPatternOptimization(true)
            }
            env.createSession(bytes, opts).also { moodSession = it }
        }
    }

    fun releaseSessions() {
        runCatching { effnetSession?.close() }
        runCatching { moodSession?.close() }
        effnetSession = null
        moodSession = null
    }

    private val effnetClasses: List<String> by lazy {
        loadClasses("models/discogs-effnet-bsdynamic-1.json")
    }

    private val moodClasses: List<String> by lazy {
        loadClasses("models/mtg_jamendo_moodtheme-discogs-effnet-1.json")
    }

    private fun loadClasses(assetPath: String): List<String> {
        val text = context.assets.open(assetPath).bufferedReader().use { it.readText() }
        val arr = JSONObject(text).getJSONArray("classes")
        return List(arr.length()) { i -> arr.getString(i) }
    }

    fun analyzeTrack(uri: Uri): TrackAnalysisResult {
        val mono16k = decoder.decodeToMono16k(uri, maxSeconds = 30)
        val features = MelSpectrogramExtractor.extract(mono16k)
        require(features.melPatches.isNotEmpty()) { "Audio too short for Mel-spectrogram extraction" }

        val n = features.melPatches.size
        val patchLen = MelSpectrogramExtractor.PATCH_FRAMES * MelSpectrogramExtractor.MEL_BANDS
        val flatInput = FloatArray(n * patchLen)
        features.melPatches.forEachIndexed { idx, patch ->
            System.arraycopy(patch, 0, flatInput, idx * patchLen, patchLen)
        }

        val session = getEffnetSession()
        val inputName = session.inputNames.first()
        val inputShape = longArrayOf(
            n.toLong(),
            MelSpectrogramExtractor.PATCH_FRAMES.toLong(),
            MelSpectrogramExtractor.MEL_BANDS.toLong()
        )

        val avgEmbedding = FloatArray(1280)
        val avgStyles = FloatArray(effnetClasses.size)

        OnnxTensor.createTensor(env, FloatBuffer.wrap(flatInput), inputShape).use { inputTensor ->
            session.run(mapOf(inputName to inputTensor)).use { result ->
                val styleVal = result.get("activations").orElse(result[0]).value
                val embVal = result.get("embeddings").orElse(result[1]).value
                @Suppress("UNCHECKED_CAST")
                val styleMat = styleVal as Array<FloatArray>
                @Suppress("UNCHECKED_CAST")
                val embMat = embVal as Array<FloatArray>

                for (p in embMat.indices) {
                    val emb = embMat[p]
                    for (d in 0 until 1280) avgEmbedding[d] += emb[d] / embMat.size
                }
                for (p in styleMat.indices) {
                    val st = styleMat[p]
                    for (c in avgStyles.indices) {
                        if (c < st.size) avgStyles[c] += st[c] / styleMat.size
                    }
                }
            }
        }

        val mSession = getMoodSession()
        val moodInputName = mSession.inputNames.first()
        val moodShape = longArrayOf(1L, 1280L)
        val moodProbs: FloatArray = OnnxTensor.createTensor(
            env,
            FloatBuffer.wrap(avgEmbedding),
            moodShape
        ).use { embTensor ->
            mSession.run(mapOf(moodInputName to embTensor)).use { res ->
                val outVal = res.get("activations").orElse(res[0]).value
                when (val v = outVal) {
                    is Array<*> -> (v[0] as FloatArray)
                    is FloatArray -> v
                    else -> error("Unexpected mood output tensor type: ${v?.javaClass}")
                }
            }
        }

        val mapped = MoodMapper.mapProbabilities(
            classes = moodClasses,
            probs = moodProbs,
            energyHint = features.energy,
            bpmHint = features.estimatedBpm
        )
        val topStyles = avgStyles.indices
            .sortedByDescending { avgStyles[it] }
            .take(3)
            .map { effnetClasses[it].substringAfter("---") to avgStyles[it] }

        return TrackAnalysisResult(
            primaryMood = mapped.primaryMood,
            confidence = mapped.confidence,
            energy = features.energy,
            spectralCentroidHz = features.spectralCentroidHz,
            estimatedBpm = features.estimatedBpm,
            embedding1280 = avgEmbedding,
            topStyles = topStyles,
            topMoodTags = mapped.topMoodTags
        )
    }
}
