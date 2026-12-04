package com.example.smartlandmarks.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "landmarks")
data class LandmarkEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val latitude: Double,
    val longitude: Double,
    val image: String?,
    val score: Double,
    val visitCount: Int,
    val averageDistance: Double?,
    val isActive: Boolean,
    val lastUpdated: Long = System.currentTimeMillis()
)
