package com.vani.music.audio

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.os.Build
import com.vani.music.domain.model.EqualizerBand
import com.vani.music.domain.model.EqualizerCapabilities
import com.vani.music.domain.model.EqualizerPreset
import com.vani.music.domain.model.EqualizerState
import com.vani.music.domain.repository.EqualizerController
import com.vani.music.playback.AudioSessionBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Functional Android AudioEffects Equalizer & DSP controller.
 * - Uses 10-band DynamicsProcessing + Limiter on API 28+ (Redmi 13C).
 * - Falls back to standard Equalizer + BassBoost on API 26–27 or if DynamicsProcessing is unsupported.
 * - Persists user preferences in SharedPreferences (`vani_eq_prefs`).
 */
class AndroidEqualizerController(context: Context) : EqualizerController {

    private val prefs = context.getSharedPreferences("vani_eq_prefs", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val bandFreqLabels = listOf("32", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
    private val bandCutoffHz = floatArrayOf(32f, 64f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)

    private val _state = MutableStateFlow(loadInitialState())
    private var currentSessionId: Int = 0
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var legacyEqualizer: Equalizer? = null
    private var bassBoost: BassBoost? = null

    init {
        scope.launch {
            AudioSessionBridge.audioSessionId.collect { sessionId ->
                if (sessionId > 0 && sessionId != currentSessionId) {
                    attachToSession(sessionId)
                } else if (sessionId == 0) {
                    releaseEffects()
                }
            }
        }
    }

    override fun observeEqualizerState(): Flow<EqualizerState> = _state.asStateFlow()

    override suspend fun setEnabled(enabled: Boolean) {
        updateAndPersist { it.copy(isEnabled = enabled) }
    }

    override suspend fun selectPreset(preset: EqualizerPreset) {
        val gains = presetGains(preset)
        updateAndPersist { st ->
            st.copy(
                selectedPreset = preset,
                bands = st.bands.mapIndexed { i, b -> b.copy(gainDb = gains[i]) }
            )
        }
    }

    override suspend fun setBandGain(index: Int, gainDb: Int) {
        val clamped = gainDb.coerceIn(-12, 12)
        updateAndPersist { st ->
            if (index !in st.bands.indices) st
            else {
                val updated = st.bands.toMutableList()
                updated[index] = updated[index].copy(gainDb = clamped)
                st.copy(selectedPreset = EqualizerPreset.CUSTOM, bands = updated)
            }
        }
    }

    override suspend fun setBassBoost(gainDb: Int) {
        updateAndPersist { it.copy(bassBoostDb = gainDb.coerceIn(-12, 12)) }
    }

    override suspend fun setTrebleAir(gainDb: Int) {
        updateAndPersist { it.copy(trebleAirDb = gainDb.coerceIn(-12, 12)) }
    }

    override suspend fun reset() {
        updateAndPersist { st ->
            st.copy(
                selectedPreset = EqualizerPreset.BALANCED,
                bands = st.bands.map { it.copy(gainDb = 0) },
                bassBoostDb = 0,
                trebleAirDb = 0
            )
        }
    }

    private fun updateAndPersist(transform: (EqualizerState) -> EqualizerState) {
        val next = transform(_state.value)
        _state.value = next
        savePrefs(next)
        applyEffectsToHardware(next)
    }

    private fun attachToSession(sessionId: Int) {
        releaseEffects()
        currentSessionId = sessionId

        var caps = EqualizerCapabilities()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true, 10,
                    false, 0,
                    false, 0,
                    true
                ).build()
                val dp = DynamicsProcessing(0, sessionId, config)
                dynamicsProcessing = dp
                caps = EqualizerCapabilities(
                    isSupported = true,
                    isTenBandSupported = true,
                    isBassBoostSupported = true,
                    isTrebleSupported = true,
                    backendLabel = "DynamicsProcessing 10-Band + Limiter"
                )
            } catch (_: Throwable) {
                dynamicsProcessing = null
            }
        }

        if (dynamicsProcessing == null) {
            try {
                val eq = Equalizer(0, sessionId)
                legacyEqualizer = eq
                val bb = runCatching { BassBoost(0, sessionId) }.getOrNull()
                bassBoost = bb
                caps = EqualizerCapabilities(
                    isSupported = true,
                    isTenBandSupported = eq.numberOfBands >= 10,
                    isBassBoostSupported = bb?.strengthSupported == true,
                    isTrebleSupported = false,
                    backendLabel = "Android Equalizer (${eq.numberOfBands}-Band)"
                )
            } catch (_: Throwable) {
                caps = EqualizerCapabilities(
                    isSupported = false,
                    backendLabel = "AudioEffects unavailable on device"
                )
            }
        }

        val updated = _state.value.copy(capabilities = caps)
        _state.value = updated
        applyEffectsToHardware(updated)
    }

    private fun applyEffectsToHardware(state: EqualizerState) {
        val dp = dynamicsProcessing
        if (dp != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                dp.enabled = state.isEnabled
                val preEq = DynamicsProcessing.Eq(true, state.isEnabled, 10)
                for (i in 0 until 10) {
                    val extra = when (i) {
                        0 -> state.bassBoostDb * 0.5f
                        1 -> state.bassBoostDb * 0.35f
                        8 -> state.trebleAirDb * 0.35f
                        9 -> state.trebleAirDb * 0.5f
                        else -> 0f
                    }
                    val totalGain = (state.bands[i].gainDb + extra).coerceIn(-12f, 12f)
                    preEq.getBand(i).apply {
                        isEnabled = state.isEnabled
                        cutoffFrequency = bandCutoffHz[i]
                        gain = totalGain
                    }
                }
                dp.setPreEqAllChannelsTo(preEq)
                val limiter = DynamicsProcessing.Limiter(true, state.isEnabled, 0, 1f, 60f, 10f, -0.5f, 0f)
                dp.setLimiterAllChannelsTo(limiter)
            }
            return
        }

        val eq = legacyEqualizer
        if (eq != null) {
            runCatching {
                eq.enabled = state.isEnabled
                val range = eq.bandLevelRange
                val minMb = range[0].toInt()
                val maxMb = range[1].toInt()
                val numBands = eq.numberOfBands.toInt()
                for (b in 0 until numBands) {
                    val mappedIdx = ((b * 10) / numBands).coerceIn(0, 9)
                    val gainMb = (state.bands[mappedIdx].gainDb * 100).coerceIn(minMb, maxMb)
                    eq.setBandLevel(b.toShort(), gainMb.toShort())
                }
            }
        }
        bassBoost?.let { bb ->
            runCatching {
                bb.enabled = state.isEnabled && state.bassBoostDb > 0
                if (bb.strengthSupported) {
                    val strength = ((state.bassBoostDb.coerceIn(0, 12) / 12f) * 1000f).toInt().toShort()
                    bb.setStrength(strength)
                }
            }
        }
    }

    fun releaseEffects() {
        runCatching { dynamicsProcessing?.release() }
        runCatching { legacyEqualizer?.release() }
        runCatching { bassBoost?.release() }
        dynamicsProcessing = null
        legacyEqualizer = null
        bassBoost = null
        currentSessionId = 0
    }

    private fun loadInitialState(): EqualizerState {
        val enabled = prefs.getBoolean("eq_enabled", true)
        val presetName = prefs.getString("eq_preset", EqualizerPreset.CUSTOM.name)
        val preset = runCatching { EqualizerPreset.valueOf(presetName.orEmpty()) }
            .getOrDefault(EqualizerPreset.CUSTOM)
        val defaults = presetGains(EqualizerPreset.CUSTOM)
        val bands = bandFreqLabels.mapIndexed { idx, label ->
            EqualizerBand(label, prefs.getInt("eq_band_$idx", defaults[idx]).coerceIn(-12, 12))
        }
        val bass = prefs.getInt("eq_bass", 4).coerceIn(-12, 12)
        val treble = prefs.getInt("eq_treble", 3).coerceIn(-12, 12)
        return EqualizerState(
            isEnabled = enabled,
            selectedPreset = preset,
            bands = bands,
            bassBoostDb = bass,
            trebleAirDb = treble
        )
    }

    private fun savePrefs(state: EqualizerState) {
        val ed = prefs.edit()
            .putBoolean("eq_enabled", state.isEnabled)
            .putString("eq_preset", state.selectedPreset.name)
            .putInt("eq_bass", state.bassBoostDb)
            .putInt("eq_treble", state.trebleAirDb)
        state.bands.forEachIndexed { idx, b ->
            ed.putInt("eq_band_$idx", b.gainDb)
        }
        ed.apply()
    }

    companion object {
        fun presetGains(preset: EqualizerPreset): List<Int> = when (preset) {
            EqualizerPreset.CUSTOM -> listOf(4, 3, 1, 0, -2, 0, 2, 4, 5, 3)
            EqualizerPreset.BALANCED -> listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            EqualizerPreset.LATE_NIGHT -> listOf(-2, -1, 0, 1, 2, 2, 1, 0, -1, -2)
            EqualizerPreset.VOCAL_CLARITY -> listOf(-3, -2, 0, 2, 4, 5, 4, 2, 1, 0)
        }
    }
}
