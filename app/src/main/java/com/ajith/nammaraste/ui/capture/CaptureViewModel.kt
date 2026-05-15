package com.ajith.nammaraste.ui.capture

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ajith.nammaraste.data.db.AppDatabase
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.data.repository.FaultRepository
import com.ajith.nammaraste.utils.TicketIdGenerator
import kotlinx.coroutines.launch
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Constraints
import androidx.work.NetworkType
import com.ajith.nammaraste.worker.SyncWorker

class CaptureViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FaultRepository
    private val _submissionResult = MutableLiveData<String?>()
    val submissionResult: LiveData<String?> = _submissionResult

    init {
        val dao = AppDatabase.getDatabase(application).faultReportDao()
        repository = FaultRepository(dao)
    }

    fun saveReport(
        photoPath: String,
        latitude: Double,
        longitude: Double,
        faultType: String,
        severity: String
    ) {
        viewModelScope.launch {
            val ticketId = TicketIdGenerator.generate()
            val report = FaultReport(
                ticketId = ticketId,
                photoPath = photoPath,
                latitude = latitude,
                longitude = longitude,
                faultType = faultType,
                severity = severity,
                timestamp = System.currentTimeMillis(),
                status = "SUBMITTED",
                isSynced = false
            )
            repository.insertLocal(report)
            _submissionResult.postValue(ticketId)
            
            // Trigger immediate background sync
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(constraints).build()
            WorkManager.getInstance(getApplication()).enqueue(syncRequest)
        }
    }
}
