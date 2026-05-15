package com.ajith.nammaraste.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ajith.nammaraste.data.db.AppDatabase
import com.ajith.nammaraste.data.repository.FaultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val dao = AppDatabase.getDatabase(applicationContext).faultReportDao()
            val repository = FaultRepository(dao)

            val unsyncedReports = repository.getUnsyncedReports()

            if (unsyncedReports.isEmpty()) {
                return@withContext Result.success()
            }

            for (report in unsyncedReports) {
                // Try pushing to Firestore and uploading image
                repository.syncToCloud(report)
                Log.d("SyncWorker", "Successfully synced report: ${report.ticketId}")
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Error syncing reports", e)
            Result.retry()
        }
    }
}
