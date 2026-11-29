package com.pulseloop.grafana

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.Constraints
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit

class GrafanaCloudExportWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = GrafanaCloudPrefsStore.get(applicationContext).current
        if (!prefs.isConfigured) {
            return Result.success()
        }

        return passMutex.withLock {
            when (GrafanaCloudExporter.publishNow(applicationContext)) {
                is GrafanaCloudExporter.Result.Failure ->
                    if (runAttemptCount < 3) Result.retry() else Result.success()
                else -> Result.success()
            }
        }
    }

    companion object {
        private const val WORK_NAME = "pulseloop.grafana.export"
        private val passMutex = Mutex()

        /**
         * KEEP (not MQTT's REPLACE): every enqueue site fires on measurement/sync
         * events, and bursts are expected — a live workout samples every few seconds.
         * REPLACE would cancel-and-rearm on each, starving the push until the burst
         * ends; KEEP coalesces a burst into the one already-pending run.
         */
        fun enqueue(context: Context) {
            if (!GrafanaCloudPrefsStore.get(context).current.isConfigured) return

            val request = OneTimeWorkRequestBuilder<GrafanaCloudExportWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setInitialDelay(10, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request)
        }
    }
}
