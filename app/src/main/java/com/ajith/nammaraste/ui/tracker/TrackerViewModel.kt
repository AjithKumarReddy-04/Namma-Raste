package com.ajith.nammaraste.ui.tracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ajith.nammaraste.data.db.AppDatabase
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.data.repository.FaultRepository
import kotlinx.coroutines.launch

class TrackerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FaultRepository
    private val _reportResult = MutableLiveData<FaultReport?>()
    val reportResult: LiveData<FaultReport?> = _reportResult

    init {
        val dao = AppDatabase.getDatabase(application).faultReportDao()
        repository = FaultRepository(dao)
    }

    fun fetchReport(ticketId: String) {
        viewModelScope.launch {
            val report = repository.getReportByTicketId(ticketId)
            _reportResult.postValue(report)
        }
    }
}
