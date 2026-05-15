package com.ajith.nammaraste.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FaultReportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: FaultReport)

    @Query("SELECT * FROM fault_reports ORDER BY timestamp DESC")
    fun getAllReports(): LiveData<List<FaultReport>>

    @Query("SELECT * FROM fault_reports WHERE ticketId = :ticketId LIMIT 1")
    suspend fun getReportByTicketId(ticketId: String): FaultReport?

    @Query("SELECT * FROM fault_reports WHERE isSynced = 0")
    suspend fun getUnsyncedReports(): List<FaultReport>

    @Query("UPDATE fault_reports SET status = :status, resolutionNote = :resolutionNote, isSynced = :isSynced WHERE ticketId = :ticketId")
    suspend fun updateStatus(ticketId: String, status: String, resolutionNote: String, isSynced: Boolean)

    @Query("SELECT * FROM fault_reports ORDER BY timestamp DESC LIMIT 30")
    fun getLast30Reports(): LiveData<List<FaultReport>>

    @Query("UPDATE fault_reports SET photoPath = :photoPath WHERE ticketId = :ticketId")
    suspend fun updatePhotoPath(ticketId: String, photoPath: String)
}
