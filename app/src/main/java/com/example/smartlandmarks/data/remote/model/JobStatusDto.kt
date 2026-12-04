package com.example.smartlandmarks.data.remote.model

import com.google.gson.annotations.SerializedName

data class JobStatusDto(
    @SerializedName("job_id") val jobId: Long?,
    val status: String?,
    val distance: Double?,
    val error: String?
)
