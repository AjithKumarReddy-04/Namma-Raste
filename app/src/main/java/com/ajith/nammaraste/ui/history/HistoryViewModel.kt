package com.ajith.nammaraste.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.ajith.nammaraste.data.db.AppDatabase
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.data.repository.FaultRepository

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FaultRepository
    val last30Reports: LiveData<List<FaultReport>>

    init {
        val dao = AppDatabase.getDatabase(application).faultReportDao()
        repository = FaultRepository(dao)
        last30Reports = repository.last30Reports
    }
}
