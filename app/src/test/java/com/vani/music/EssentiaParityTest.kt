package com.vani.music.ml

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Numerical parity test comparing Kotlin `MelSpectrogramExtractor.extractSingleFrame`
 * against the official Essentia `TensorflowInputMusiCNN` specification
 * (frameSize=512, sampleRate=16000, 96 bands, slaneyMel, unit_tri, shift=1, scale=10000, log10).
 */
class EssentiaParityTest {

    @Test
    fun `440Hz sine frame matches Essentia TensorflowInputMusiCNN within 1e-4`() {
        val frame = FloatArray(512) { i ->
            (0.4 * sin(2.0 * PI * 440.0 * i / 16000.0)).toFloat()
        }
        val expected = floatArrayOf(
            0.0001303f, 0.0003250f, 0.0007448f, 0.0016000f, 0.0033913f, 0.0073776f, 0.0170264f, 0.0428826f,
            0.1193897f, 0.3496616f, 0.9219365f, 2.0218759f, 5.1849308f, 5.8969874f, 5.4809918f, 4.2955770f,
            1.4265832f, 0.5366014f, 0.1811503f, 0.0631215f, 0.0246990f, 0.0108644f, 0.0052702f, 0.0027675f,
            0.0015496f, 0.0009152f, 0.0005650f, 0.0003623f, 0.0002399f, 0.0001635f, 0.0001141f, 0.0000803f,
            0.0000581f, 0.0000436f, 0.0000318f, 0.0000221f, 0.0000164f, 0.0000122f, 0.0000098f, 0.0000074f,
            0.0000050f, 0.0000044f, 0.0000031f, 0.0000025f, 0.0000018f, 0.0000015f, 0.0000011f, 0.0000009f,
            0.0000007f, 0.0000005f, 0.0000004f, 0.0000004f, 0.0000003f, 0.0000002f, 0.0000002f, 0.0000002f,
            0.0000001f, 0.0000001f, 0.0000001f, 0.0000001f, 0.0000001f, 0.0000001f, 0.0000001f, 0.0000000f,
            0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f,
            0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f,
            0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f,
            0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f
        )
        val actual = MelSpectrogramExtractor.extractSingleFrame(frame)
        assertParity(expected, actual, maxTol = 1e-4f, meanTol = 1e-5f)
    }

    @Test
    fun `complex multi-tone chord frame matches Essentia TensorflowInputMusiCNN within 1e-4`() {
        val frame = FloatArray(512) { i ->
            val t = i / 16000.0
            (0.25 * sin(2.0 * PI * 261.6 * t) +
                0.20 * sin(2.0 * PI * 1200.0 * t) +
                0.15 * sin(2.0 * PI * 3500.0 * t)).toFloat()
        }
        val expected = floatArrayOf(
            0.1304668f, 0.2064698f, 0.3886773f, 0.7572261f, 1.3824741f, 2.3629112f, 4.2719603f, 5.4232721f,
            5.2950978f, 4.0917864f, 2.4808581f, 1.3171004f, 0.6746673f, 0.3097399f, 0.1344153f, 0.0591760f,
            0.0272041f, 0.0130083f, 0.0063405f, 0.0030476f, 0.0013664f, 0.0005105f, 0.0001221f, 0.0000503f,
            0.0002681f, 0.0008599f, 0.0020697f, 0.0044549f, 0.0092807f, 0.0195587f, 0.0428895f, 0.0981031f,
            0.2369146f, 0.6336801f, 1.5582250f, 3.4807129f, 4.8766642f, 5.1515846f, 4.5450578f, 2.5166845f,
            0.8370291f, 0.3133005f, 0.0831907f, 0.0271989f, 0.0098483f, 0.0041870f, 0.0017295f, 0.0009102f,
            0.0004660f, 0.0002401f, 0.0001396f, 0.0000825f, 0.0000499f, 0.0000309f, 0.0000196f, 0.0000127f,
            0.0000087f, 0.0000055f, 0.0000038f, 0.0000027f, 0.0000018f, 0.0000013f, 0.0000009f, 0.0000007f,
            0.0000005f, 0.0000004f, 0.0000003f, 0.0000002f, 0.0000002f, 2.6990018f, 4.5772357f, 4.0410476f,
            0.0000001f, 0.0000001f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f,
            0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f,
            0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f, 0.0000000f
        )
        val actual = MelSpectrogramExtractor.extractSingleFrame(frame)
        assertParity(expected, actual, maxTol = 1e-4f, meanTol = 1e-5f)
    }

    private fun assertParity(expected: FloatArray, actual: FloatArray, maxTol: Float, meanTol: Float) {
        var maxErr = 0f
        var sumErr = 0.0
        for (i in expected.indices) {
            val err = abs(expected[i] - actual[i])
            if (err > maxErr) maxErr = err
            sumErr += err
        }
        val meanErr = (sumErr / expected.size).toFloat()
        assertTrue("Max absolute error $maxErr exceeded $maxTol", maxErr <= maxTol)
        assertTrue("Mean absolute error $meanErr exceeded $meanTol", meanErr <= meanTol)
    }
}
