package com.ajith.nammaraste.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.ajith.nammaraste.data.db.AppDatabase
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.data.repository.FaultRepository
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FaultRepository
    val allReports: LiveData<List<FaultReport>>

    init {
        val dao = AppDatabase.getDatabase(application).faultReportDao()
        repository = FaultRepository(dao)
        allReports = repository.allReports
    }

    fun updateReportStatus(ticketId: String, status: String, note: String) {
        viewModelScope.launch {
            repository.updateStatus(ticketId, status, note, false)
        }
    }
}
