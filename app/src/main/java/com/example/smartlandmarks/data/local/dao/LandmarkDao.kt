package com.example.smartlandmarks.data.local.dao

import androidx.room.*
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LandmarkDao {
    @Query("SELECT * FROM landmarks WHERE isActive = 1 ORDER BY score DESC")
    fun getAllActiveLandmarks(): Flow<List<LandmarkEntity>>

    @Query("SELECT * FROM landmarks WHERE isActive = 1 ORDER BY score DESC")
    suspend fun getAllActiveLandmarksDirect(): List<LandmarkEntity>

    @Query("SELECT * FROM landmarks WHERE id = :id")
    suspend fun getLandmarkById(id: Long): LandmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(landmarks: List<LandmarkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(landmark: LandmarkEntity)

    @Update
    suspend fun update(landmark: LandmarkEntity)

    @Query("DELETE FROM landmarks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM landmarks")
    suspend fun clearAll()
}
