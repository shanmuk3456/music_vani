package com.vani.music.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vani.music.VaniApplication
import com.vani.music.domain.model.ScanStatus
import com.vani.music.domain.repository.AudioScanScheduler
import com.vani.music.domain.repository.MoodClassificationEngine
import com.vani.music.domain.repository.MusicLibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalAudioScanWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? VaniApplication ?: return Result.failure()
        return try {
            app.scanScheduler.runImmediateScan()
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }
}

class WorkManagerAudioScanScheduler(
    private val appContext: Context,
    private val repository: MusicLibraryRepository,
    private val moodEngine: MoodClassificationEngine
) : AudioScanScheduler {

    private val _scanStatus = MutableStateFlow<ScanStatus>(ScanStatus.Idle)

    override fun observeScanStatus(): Flow<ScanStatus> = _scanStatus.asStateFlow()

    fun markPermissionRequired() {
        _scanStatus.value = ScanStatus.PermissionRequired
    }

    override suspend fun scheduleLocalScan() {
        val request = OneTimeWorkRequestBuilder<LocalAudioScanWorker>().build()
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            UNIQUE_SCAN_WORK,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    override suspend fun runImmediateScan(): Int {
        _scanStatus.value = ScanStatus.Scanning
        return try {
            val count = repository.syncLocalLibrary()
            _scanStatus.value = ScanStatus.Completed(count, System.currentTimeMillis())
            if (count > 0) {
                moodEngine.schedulePendingAnalysis()
            }
            count
        } catch (se: SecurityException) {
            _scanStatus.value = ScanStatus.PermissionRequired
            0
        } catch (t: Throwable) {
            _scanStatus.value = ScanStatus.Error(t.message ?: "Local audio scan failed")
            0
        }
    }

    companion object {
        private const val UNIQUE_SCAN_WORK = "vani_local_audio_scan"
    }
}
