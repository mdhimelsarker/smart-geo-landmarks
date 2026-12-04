package com.example.smartlandmarks.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visit_history")
data class VisitEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val landmarkId: Long,
    val landmarkTitle: String,
    val visitTime: Long = System.currentTimeMillis(),
    val distance: Double? = null,
    val jobId: Long? = null,
    val status: String = "pending",
    val errorMessage: String? = null
)
