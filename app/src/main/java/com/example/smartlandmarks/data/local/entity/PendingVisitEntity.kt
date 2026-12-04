package com.example.smartlandmarks.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_visits")
data class PendingVisitEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val landmarkId: Long,
    val userLatitude: Double,
    val userLongitude: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "queued",
    val jobId: Long? = null
)
