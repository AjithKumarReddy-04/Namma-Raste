package com.ajith.nammaraste.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.data.db.FaultReportDao
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FaultRepository(private val faultReportDao: FaultReportDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("fault_reports")

    val allReports: LiveData<List<FaultReport>> = faultReportDao.getAllReports()
    val last30Reports: LiveData<List<FaultReport>> = faultReportDao.getLast30Reports()

    init {
        // Start listening to remote changes when repository is created
        listenToRemoteChanges()
    }

    private fun listenToRemoteChanges() {
        collection.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("FaultRepository", "Listen failed.", e)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                // In a real production app we might want to do this on a background thread
                // For simplicity, we can do it directly. Room handles inserts on background.
                CoroutineScope(Dispatchers.IO).launch {
                    for (doc in snapshot.documents) {
                        try {
                            val report = FaultReport(
                                ticketId = doc.getString("ticketId") ?: "",
                                photoPath = doc.getString("photoPath") ?: "",
                                latitude = doc.getDouble("latitude") ?: 0.0,
                                longitude = doc.getDouble("longitude") ?: 0.0,
                                faultType = doc.getString("faultType") ?: "",
                                severity = doc.getString("severity") ?: "",
                                timestamp = doc.getLong("timestamp") ?: 0L,
                                status = doc.getString("status") ?: "",
                                resolutionNote = doc.getString("resolutionNote") ?: "",
                                isSynced = true
                            )
                            if (report.ticketId.isNotEmpty()) {
                                faultReportDao.insert(report) // Using onConflict=REPLACE
                            }
                        } catch (e: Exception) {
                            Log.e("FaultRepository", "Error parsing doc", e)
                        }
                    }
                }
            }
        }
    }

    suspend fun insertLocal(report: FaultReport) {
        faultReportDao.insert(report)
    }

    suspend fun syncToCloud(report: FaultReport) {
        try {
            var finalPhotoPath = report.photoPath

            // If it's a local file, upload it to Firebase Storage
            if (finalPhotoPath.isNotEmpty() && !finalPhotoPath.startsWith("http")) {
                val storageRef = FirebaseStorage.getInstance().reference.child("fault_images/${report.ticketId}.jpg")
                val fileUri = android.net.Uri.fromFile(java.io.File(finalPhotoPath))
                storageRef.putFile(fileUri).await()
                finalPhotoPath = storageRef.downloadUrl.await().toString()
                
                // Update local DB with new remote URL so we don't upload again
                faultReportDao.updatePhotoPath(report.ticketId, finalPhotoPath)
            }

            val docData = hashMapOf(
                "ticketId" to report.ticketId,
                "photoPath" to finalPhotoPath,
                "latitude" to report.latitude,
                "longitude" to report.longitude,
                "faultType" to report.faultType,
                "severity" to report.severity,
                "timestamp" to report.timestamp,
                "status" to report.status,
                "resolutionNote" to report.resolutionNote
            )
            collection.document(report.ticketId).set(docData).await()
            // Mark as synced if successful
            faultReportDao.updateStatus(report.ticketId, report.status, report.resolutionNote, true)
        } catch (e: Exception) {
            Log.e("FaultRepository", "Error pushing to Firestore", e)
            throw e // rethrow so SyncWorker knows it failed
        }
    }

    suspend fun getReportByTicketId(ticketId: String): FaultReport? {
        return faultReportDao.getReportByTicketId(ticketId)
    }

    suspend fun getUnsyncedReports(): List<FaultReport> {
        return faultReportDao.getUnsyncedReports()
    }

    suspend fun updateStatus(ticketId: String, status: String, resolutionNote: String, isSynced: Boolean) {
        faultReportDao.updateStatus(ticketId, status, resolutionNote, isSynced)
        // Try to update remote
        try {
            val updates = hashMapOf<String, Any>(
                "status" to status,
                "resolutionNote" to resolutionNote
            )
            collection.document(ticketId).update(updates).await()
            // Mark synced
            faultReportDao.updateStatus(ticketId, status, resolutionNote, true)
        } catch (e: Exception) {
            Log.e("FaultRepository", "Error updating Firestore", e)
            // Failed remote update, leave it or just fallback to local
        }
    }
}
