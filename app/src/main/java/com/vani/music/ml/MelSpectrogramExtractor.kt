package com.vani.music.ml

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

data class ExtractedAudioFeatures(
    val melPatches: List<FloatArray>, // each patch is 128 * 96 floats
    val energy: Float,                // 0f..1f RMS energy
    val spectralCentroidHz: Float,    // Hz
    val estimatedBpm: Int?            // null if insufficient/non-rhythmic
)

/**
 * Exact Kotlin implementation of Essentia's `TensorflowInputMusiCNN`:
 * - Frame size: 512, Hop size: 256, Sample rate: 16000 Hz
 * - Hann window (normalized = false)
 * - Unnormalized FFT magnitude-squared power spectrum (`|X[k]|^2`)
 * - 96-band Slaney Mel filterbank (`slaneyMel`, `unit_tri`, evaluated at exact bin frequencies)
 * - Log compression: `log10(1.0 + 10000.0 * mel)`
 */
object MelSpectrogramExtractor {

    const val SAMPLE_RATE = 16000
    const val FFT_SIZE = 512
    const val HOP_SIZE = 256
    const val MEL_BANDS = 96
    const val PATCH_FRAMES = 128

    private val hannWindow: FloatArray by lazy {
        FloatArray(FFT_SIZE) { i ->
            (0.5 * (1.0 - cos(2.0 * PI * i / FFT_SIZE))).toFloat()
        }
    }

    private val filterStartBin = IntArray(MEL_BANDS)
    private val filterEndBin = IntArray(MEL_BANDS)
    private val melFilterbank: Array<FloatArray> by lazy { buildEssentiaMelFilterbank() }
    private val stageTwiddleRe: FloatArray by lazy {
        FloatArray(10) { s -> cos(-2.0 * PI / (2 shl s)).toFloat() }
    }
    private val stageTwiddleIm: FloatArray by lazy {
        FloatArray(10) { s -> sin(-2.0 * PI / (2 shl s)).toFloat() }
    }

    /**
     * Computes a single 96-band log-Mel frame for a 512-sample 16 kHz mono frame,
     * matching Essentia's `TensorflowInputMusiCNN::compute()`.
     */
    fun extractSingleFrame(frame512: FloatArray): FloatArray {
        require(frame512.size == FFT_SIZE) { "Frame must have exactly $FFT_SIZE samples" }
        val re = FloatArray(FFT_SIZE)
        val im = FloatArray(FFT_SIZE)
        for (i in 0 until FFT_SIZE) {
            re[i] = frame512[i] * hannWindow[i]
            im[i] = 0f
        }
        fftRadix2(re, im)

        val nBins = FFT_SIZE / 2 + 1
        val power = FloatArray(nBins)
        for (k in 0 until nBins) {
            power[k] = re[k] * re[k] + im[k] * im[k]
        }

        val melOut = FloatArray(MEL_BANDS)
        val fb = melFilterbank
        for (m in 0 until MEL_BANDS) {
            val weights = fb[m]
            val startK = filterStartBin[m]
            val endK = filterEndBin[m]
            var acc = 0.0
            for (k in startK..endK) {
                acc += power[k] * weights[k]
            }
            melOut[m] = log10(1.0 + 10000.0 * max(0.0, acc)).toFloat()
        }
        return melOut
    }

    fun extract(mono16k: FloatArray): ExtractedAudioFeatures {
        if (mono16k.size < FFT_SIZE) {
            return ExtractedAudioFeatures(emptyList(), 0f, 0f, null)
        }

        // 1. RMS Energy
        var sumSq = 0.0
        for (s in mono16k) sumSq += s * s
        val rms = sqrt(sumSq / mono16k.size).toFloat()
        val energy = (rms / 0.35f).coerceIn(0f, 1f)

        // 2. STFT + Essentia Mel frames (streaming directly into [128, 96] patches)
        val numFrames = ((mono16k.size - FFT_SIZE) / HOP_SIZE) + 1
        val numPatches = numFrames / PATCH_FRAMES
        val patches = List(numPatches) { FloatArray(PATCH_FRAMES * MEL_BANDS) }
        val usableFrames = numPatches * PATCH_FRAMES
        val frameFlux = FloatArray(numFrames)
        val fb = melFilterbank

        val re = FloatArray(FFT_SIZE)
        val im = FloatArray(FFT_SIZE)
        val nBins = FFT_SIZE / 2 + 1
        val power = FloatArray(nBins)
        val prevMag = FloatArray(nBins)

        var centroidSum = 0.0
        var centroidWeight = 0.0

        for (f in 0 until numFrames) {
            val offset = f * HOP_SIZE
            for (i in 0 until FFT_SIZE) {
                re[i] = mono16k[offset + i] * hannWindow[i]
                im[i] = 0f
            }
            fftRadix2(re, im)

            var flux = 0.0
            for (k in 0 until nBins) {
                val p = re[k] * re[k] + im[k] * im[k]
                power[k] = p
                val mag = sqrt(p)
                val diff = mag - prevMag[k]
                if (diff > 0f) flux += diff
                prevMag[k] = mag

                val freq = k.toDouble() * SAMPLE_RATE / FFT_SIZE
                centroidSum += freq * mag
                centroidWeight += mag
            }
            frameFlux[f] = flux.toFloat()

            if (f < usableFrames) {
                val patch = patches[f / PATCH_FRAMES]
                val base = (f % PATCH_FRAMES) * MEL_BANDS
                for (m in 0 until MEL_BANDS) {
                    val weights = fb[m]
                    val startK = filterStartBin[m]
                    val endK = filterEndBin[m]
                    var acc = 0.0
                    for (k in startK..endK) {
                        acc += power[k] * weights[k]
                    }
                    patch[base + m] = log10(1.0 + 10000.0 * max(0.0, acc)).toFloat()
                }
            }
        }

        val centroidHz = if (centroidWeight > 1e-9) (centroidSum / centroidWeight).toFloat() else 0f
        val bpm = estimateBpm(frameFlux)

        return ExtractedAudioFeatures(
            melPatches = patches,
            energy = energy,
            spectralCentroidHz = centroidHz,
            estimatedBpm = bpm
        )
    }

    private fun estimateBpm(flux: FloatArray): Int? {
        if (flux.size < 120) return null
        val fps = SAMPLE_RATE.toFloat() / HOP_SIZE // 62.5 frames/sec
        val minLag = (60f * fps / 180f).toInt().coerceAtLeast(1)
        val maxLag = (60f * fps / 60f).toInt().coerceAtMost(flux.size / 2)
        if (maxLag <= minLag) return null

        var bestLag = -1
        var bestCorr = 0.0
        for (lag in minLag..maxLag) {
            var corr = 0.0
            for (i in 0 until flux.size - lag) {
                corr += flux[i] * flux[i + lag]
            }
            if (corr > bestCorr) {
                bestCorr = corr
                bestLag = lag
            }
        }
        if (bestLag <= 0 || bestCorr <= 0.0) return null
        return (60f * fps / bestLag).toInt().coerceIn(60, 180)
    }

    /**
     * Exact Essentia MelBands + TriangularBands (`slaneyMel`, `linear` weighting, `unit_tri`).
     */
    private fun buildEssentiaMelFilterbank(): Array<FloatArray> {
        val nBins = FFT_SIZE / 2 + 1
        val lowMel = hzToMelSlaney(0.0)
        val highMel = hzToMelSlaney(SAMPLE_RATE / 2.0)
        val melInc = (highMel - lowMel) / (MEL_BANDS + 1)
        val bandFreqs = DoubleArray(MEL_BANDS + 2) { i ->
            melToHzSlaney(lowMel + i * melInc)
        }
        val freqScale = (SAMPLE_RATE / 2.0) / (nBins - 1) // 31.25 Hz per bin

        return Array(MEL_BANDS) { m ->
            val filter = FloatArray(nBins)
            val f0 = bandFreqs[m]
            val f1 = bandFreqs[m + 1]
            val f2 = bandFreqs[m + 2]
            val fstep1 = f1 - f0
            val fstep2 = f2 - f1
            val weight = (fstep1 + fstep2) / 2.0 // unit_tri

            val jBegin = ceil(f0 / freqScale).toInt().coerceIn(0, nBins - 1)
            val jEnd = floor(f2 / freqScale).toInt().coerceIn(0, nBins - 1)
            filterStartBin[m] = jBegin
            filterEndBin[m] = jEnd

            for (j in jBegin..jEnd) {
                val binFreq = j * freqScale
                val c = if (binFreq < f1) {
                    (binFreq - f0) / fstep1
                } else {
                    (f2 - binFreq) / fstep2
                }
                filter[j] = (c / weight).toFloat()
            }
            filter
        }
    }

    private fun hzToMelSlaney(f: Double): Double {
        val fMin = 0.0
        val fSp = 200.0 / 3.0
        val minLogHz = 1000.0
        val minLogMel = (minLogHz - fMin) / fSp
        val logStep = ln(6.4) / 27.0
        return if (f >= minLogHz) {
            minLogMel + ln(f / minLogHz) / logStep
        } else {
            (f - fMin) / fSp
        }
    }

    private fun melToHzSlaney(m: Double): Double {
        val fMin = 0.0
        val fSp = 200.0 / 3.0
        val minLogHz = 1000.0
        val minLogMel = (minLogHz - fMin) / fSp
        val logStep = ln(6.4) / 27.0
        return if (m >= minLogMel) {
            minLogHz * exp(logStep * (m - minLogMel))
        } else {
            fMin + fSp * m
        }
    }

    private fun fftRadix2(re: FloatArray, im: FloatArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while ((j and bit) != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var len = 2
        var stage = 0
        while (len <= n) {
            val wLenRe = stageTwiddleRe[stage]
            val wLenIm = stageTwiddleIm[stage]
            for (i in 0 until n step len) {
                var wRe = 1f
                var wIm = 0f
                val half = len / 2
                for (k in 0 until half) {
                    val uRe = re[i + k]
                    val uIm = im[i + k]
                    val vRe = re[i + k + half] * wRe - im[i + k + half] * wIm
                    val vIm = re[i + k + half] * wIm + im[i + k + half] * wRe
                    re[i + k] = uRe + vRe
                    im[i + k] = uIm + vIm
                    re[i + k + half] = uRe - vRe
                    im[i + k + half] = uIm - vIm
                    val nextWRe = wRe * wLenRe - wIm * wLenIm
                    wIm = wRe * wLenIm + wIm * wLenRe
                    wRe = nextWRe
                }
            }
            len = len shl 1
            stage++
        }
    }
}
