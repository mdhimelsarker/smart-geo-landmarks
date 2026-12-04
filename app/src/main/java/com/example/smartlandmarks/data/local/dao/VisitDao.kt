package com.example.smartlandmarks.data.local.dao

import androidx.room.*
import com.example.smartlandmarks.data.local.entity.VisitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visit_history ORDER BY visitTime DESC")
    fun getAllVisits(): Flow<List<VisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(visit: VisitEntity): Long

    @Query("UPDATE visit_history SET status = :status, distance = :distance, errorMessage = :errorMessage WHERE jobId = :jobId")
    suspend fun updateVisitByJobId(jobId: Long, status: String, distance: Double?, errorMessage: String?)

    @Query("SELECT * FROM visit_history WHERE jobId = :jobId")
    suspend fun getVisitByJobId(jobId: Long): VisitEntity?

    @Query("SELECT * FROM visit_history WHERE status = 'pending'")
    suspend fun getPendingVisits(): List<VisitEntity>
}
