package com.ajith.nammaraste.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fault_reports")
data class FaultReport(
    @PrimaryKey val ticketId: String,       // NR-YYYYMMDD-XXXXXX
    val photoPath: String,                  // absolute file path
    val latitude: Double,
    val longitude: Double,
    val faultType: String,                  // POTHOLE | STREETLIGHT | OTHER
    val severity: String,                   // LOW | MEDIUM | HIGH
    val timestamp: Long,                    // System.currentTimeMillis()
    val status: String,                     // SUBMITTED | UNDER_REVIEW | WORK_IN_PROGRESS | RESOLVED
    val resolutionNote: String = "",
    val isSynced: Boolean = false
)
