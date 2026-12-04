package com.example.smartlandmarks.data.remote.model

import com.google.gson.annotations.SerializedName

data class VisitRequestDto(
    @SerializedName("landmark_id") val landmarkId: Long,
    @SerializedName("user_lat") val userLat: Double,
    @SerializedName("user_lon") val userLon: Double
)

data class VisitResponseDto(
    @SerializedName("job_id") val jobId: Long?,
    val status: String?,
    val error: String?
)
