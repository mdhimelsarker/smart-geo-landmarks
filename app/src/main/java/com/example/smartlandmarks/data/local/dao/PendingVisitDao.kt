package com.example.smartlandmarks.data.local.dao

import androidx.room.*
import com.example.smartlandmarks.data.local.entity.PendingVisitEntity

@Dao
interface PendingVisitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingVisit(pendingVisit: PendingVisitEntity): Long

    @Query("SELECT * FROM pending_visits WHERE syncStatus = 'queued'")
    suspend fun getUnsentQueuedVisits(): List<PendingVisitEntity>

    @Query("UPDATE pending_visits SET jobId = :jobId, syncStatus = :syncStatus WHERE localId = :localId")
    suspend fun updatePendingVisitJobId(localId: Long, jobId: Long, syncStatus: String)

    @Query("DELETE FROM pending_visits WHERE localId = :localId")
    suspend fun deletePendingVisit(localId: Long)
}
