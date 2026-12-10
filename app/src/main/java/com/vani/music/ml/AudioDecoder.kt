package com.vani.music.ml

import android.content.ContentResolver
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import java.nio.ByteOrder
import kotlin.math.min

/**
 * Decodes local audio files (MP3, FLAC, M4A, OGG, WAV) into 16 kHz mono float PCM
 * using Android's native MediaExtractor + MediaCodec, capped to a bounded window
 * (default 30s) so large lossless files never exhaust memory on Redmi 13C.
 */
class AudioDecoder(private val contentResolver: ContentResolver) {

    fun decodeToMono16k(
        uri: Uri,
        maxSeconds: Int = 30
    ): FloatArray {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            val pfd = contentResolver.openFileDescriptor(uri, "r")
                ?: error("Cannot open audio descriptor")
            pfd.use {
                extractor.setDataSource(it.fileDescriptor)
            }

            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) {
                error("No audio track found in $uri")
            }

            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME)!!
            val srcSampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val srcChannels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION)
            } else {
                0L
            }

            // Seek into the middle-first-third of longer tracks for representative mood capture
            if (durationUs > 45_000_000L) {
                extractor.seekTo(durationUs / 4L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            }

            codec = MediaCodec.createDecoderByType(mime).apply {
                configure(format, null, null, 0)
                start()
            }

            val maxSourceSamples = maxSeconds * srcSampleRate
            var mono = FloatArray(min(maxSourceSamples, 48000 * maxSeconds))
            var monoSize = 0
            val shortChunk = ShortArray(4096)
            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false

            while (!outputDone && monoSize < maxSourceSamples) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 10_000)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && bufferInfo.size > 0) {
                        outBuf.position(bufferInfo.offset)
                        outBuf.limit(bufferInfo.offset + bufferInfo.size)
                        val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        while (shortBuf.hasRemaining() && monoSize < maxSourceSamples) {
                            val toRead = min(shortBuf.remaining(), shortChunk.size)
                            val usableFrames = toRead / srcChannels
                            if (usableFrames <= 0) break
                            val shortsNeeded = usableFrames * srcChannels
                            shortBuf.get(shortChunk, 0, shortsNeeded)

                            val framesToCopy = min(usableFrames, maxSourceSamples - monoSize)
                            if (monoSize + framesToCopy > mono.size) {
                                mono = mono.copyOf(min(maxSourceSamples, maxOf(mono.size * 2, monoSize + framesToCopy)))
                            }
                            if (srcChannels == 1) {
                                for (f in 0 until framesToCopy) {
                                    mono[monoSize++] = shortChunk[f] / 32768f
                                }
                            } else {
                                var sIdx = 0
                                for (f in 0 until framesToCopy) {
                                    var sum = 0f
                                    for (c in 0 until srcChannels) {
                                        sum += shortChunk[sIdx++] / 32768f
                                    }
                                    mono[monoSize++] = sum / srcChannels
                                }
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                }
            }

            return if (srcSampleRate == TARGET_SAMPLE_RATE) {
                if (monoSize == mono.size) mono else mono.copyOf(monoSize)
            } else {
                resampleLinear(mono, monoSize, srcSampleRate, TARGET_SAMPLE_RATE)
            }
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun resampleLinear(input: FloatArray, inputLen: Int, srcRate: Int, dstRate: Int): FloatArray {
        if (inputLen <= 0 || srcRate <= 0) return FloatArray(0)
        val lastIdx = inputLen - 1
        val outLen = ((inputLen.toLong() * dstRate) / srcRate).toInt().coerceAtLeast(1)
        val out = FloatArray(outLen)
        val ratio = srcRate.toDouble() / dstRate.toDouble()
        for (i in 0 until outLen) {
            val pos = i * ratio
            val idx0 = pos.toInt().coerceIn(0, lastIdx)
            val idx1 = (idx0 + 1).coerceAtMost(lastIdx)
            val frac = (pos - idx0).toFloat()
            out[i] = input[idx0] * (1f - frac) + input[idx1] * frac
        }
        return out
    }

    companion object {
        const val TARGET_SAMPLE_RATE = 16000
    }
}
