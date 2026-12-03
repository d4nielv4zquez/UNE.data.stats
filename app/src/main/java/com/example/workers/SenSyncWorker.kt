package com.example.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.repository.SenRepository

class SenSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val WORK_NAME = "pulso_sen_periodic_sync"
    }

    override suspend fun doWork(): Result {
        return try {
            val repository = SenRepository(applicationContext)
            repository.ensureSeeded()
            repository.syncAllRealSources(notifyOnNew = true)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
