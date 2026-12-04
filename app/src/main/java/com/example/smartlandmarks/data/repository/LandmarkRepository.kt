package com.example.smartlandmarks.data.repository

import android.content.Context
import androidx.work.*
import com.example.smartlandmarks.BuildConfig
import com.example.smartlandmarks.data.local.LandmarkDatabase
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.data.local.entity.PendingVisitEntity
import com.example.smartlandmarks.data.local.entity.VisitEntity
import com.example.smartlandmarks.data.remote.ApiClient
import com.example.smartlandmarks.data.remote.model.VisitRequestDto
import com.example.smartlandmarks.util.NetworkUtils
import com.example.smartlandmarks.worker.JobPollingWorker
import com.example.smartlandmarks.worker.OfflineSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class LandmarkRepository(private val context: Context) {

    private val db = LandmarkDatabase.getInstance(context)
    private val landmarkDao = db.landmarkDao()
    private val visitDao = db.visitDao()
    private val pendingVisitDao = db.pendingVisitDao()

    val activeLandmarks: Flow<List<LandmarkEntity>> = landmarkDao.getAllActiveLandmarks()
    val visitHistory: Flow<List<VisitEntity>> = visitDao.getAllVisits()

    suspend fun refreshLandmarks(): Result<List<LandmarkEntity>> = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isOnline(context)) {
            val cached = landmarkDao.getAllActiveLandmarksDirect()
            return@withContext Result.success(cached)
        }

        try {
            val response = ApiClient.apiService.getLandmarks(BuildConfig.API_KEY)
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                val entities = dtos.mapNotNull { dto ->
                    if (dto.id != null && dto.title != null && dto.lat != null && dto.lon != null) {
                        LandmarkEntity(
                            id = dto.id,
                            title = dto.title,
                            latitude = dto.lat,
                            longitude = dto.lon,
                            image = dto.image?.let {
                                if (it.startsWith("http")) it else "${BuildConfig.API_BASE_URL}$it"
                            },
                            score = dto.score ?: 0.0,
                            visitCount = dto.visitCount ?: 0,
                            averageDistance = dto.avgDistance,
                            isActive = dto.isActive == 1
                        )
                    } else null
                }
                landmarkDao.insertAll(entities)
                Result.success(entities)
            } else {
                Result.failure(Exception("HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            val cached = landmarkDao.getAllActiveLandmarksDirect()
            if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun visitLandmark(
        landmarkId: Long,
        landmarkTitle: String,
        userLat: Double,
        userLon: Double
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!NetworkUtils.isOnline(context)) {
            // Queue offline visit
            val pendingId = pendingVisitDao.insertPendingVisit(
                PendingVisitEntity(
                    landmarkId = landmarkId,
                    userLatitude = userLat,
                    userLongitude = userLon
                )
            )
            visitDao.insertVisit(
                VisitEntity(
                    landmarkId = landmarkId,
                    landmarkTitle = landmarkTitle,
                    status = "pending (queued offline)"
                )
            )

            scheduleOfflineSyncWorker()
            return@withContext Result.success("Offline: Visit request queued. Will sync automatically when online.")
        }

        try {
            val response = ApiClient.apiService.visitLandmark(
                key = BuildConfig.API_KEY,
                request = VisitRequestDto(landmarkId, userLat, userLon)
            )

            if (response.isSuccessful && response.body()?.jobId != null) {
                val jobId = response.body()!!.jobId!!
                visitDao.insertVisit(
                    VisitEntity(
                        landmarkId = landmarkId,
                        landmarkTitle = landmarkTitle,
                        jobId = jobId,
                        status = "pending"
                    )
                )

                // Schedule background WorkManager job status polling
                OfflineSyncWorker.scheduleJobPolling(context, jobId, landmarkId, landmarkTitle)
                Result.success("Visit submitted! Job ID: $jobId (polling status...)")
            } else {
                Result.failure(Exception(response.body()?.error ?: "Failed to submit visit"))
            }
        } catch (e: Exception) {
            // Fallback to queueing if network error occurred during call
            pendingVisitDao.insertPendingVisit(
                PendingVisitEntity(
                    landmarkId = landmarkId,
                    userLatitude = userLat,
                    userLongitude = userLon
                )
            )
            visitDao.insertVisit(
                VisitEntity(
                    landmarkId = landmarkId,
                    landmarkTitle = landmarkTitle,
                    status = "pending (queued offline)"
                )
            )
            scheduleOfflineSyncWorker()
            Result.success("Network error: Visit queued offline.")
        }
    }

    suspend fun createLandmark(
        title: String,
        lat: Double,
        lon: Double,
        imagePart: MultipartBody.Part?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val titleBody = title.toRequestBody("text/plain".toMediaTypeOrNull())
            val latBody = lat.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val lonBody = lon.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            val response = if (imagePart != null) {
                ApiClient.apiService.createLandmark(
                    key = BuildConfig.API_KEY,
                    title = titleBody,
                    lat = latBody,
                    lon = lonBody,
                    image = imagePart
                )
            } else {
                ApiClient.apiService.createLandmarkWithoutImage(
                    key = BuildConfig.API_KEY,
                    title = titleBody,
                    lat = latBody,
                    lon = lonBody
                )
            }

            if (response.isSuccessful && response.body()?.id != null) {
                refreshLandmarks()
                Result.success("Landmark created successfully with ID: ${response.body()!!.id}")
            } else {
                Result.failure(Exception(response.body()?.error ?: "Failed to create landmark"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteLandmark(id: Long): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.deleteLandmark(BuildConfig.API_KEY, id)
            if (response.isSuccessful && response.body()?.status == "deleted") {
                landmarkDao.deleteById(id)
                refreshLandmarks()
                Result.success("Landmark deleted successfully.")
            } else {
                Result.failure(Exception(response.body()?.error ?: "Failed to delete landmark"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreLandmark(id: Long): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.restoreLandmark(BuildConfig.API_KEY, id)
            if (response.isSuccessful && response.body()?.status == "restored") {
                refreshLandmarks()
                Result.success("Landmark restored successfully.")
            } else {
                Result.failure(Exception(response.body()?.error ?: "Failed to restore landmark"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun scheduleOfflineSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWork = OneTimeWorkRequestBuilder<OfflineSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "offline_visit_sync",
            ExistingWorkPolicy.KEEP,
            syncWork
        )
    }
}
