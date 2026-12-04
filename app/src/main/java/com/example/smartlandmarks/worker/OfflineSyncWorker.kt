package com.example.smartlandmarks.worker

import android.content.Context
import androidx.work.*
import com.example.smartlandmarks.BuildConfig
import com.example.smartlandmarks.data.local.LandmarkDatabase
import com.example.smartlandmarks.data.local.entity.VisitEntity
import com.example.smartlandmarks.data.remote.ApiClient
import com.example.smartlandmarks.data.remote.model.VisitRequestDto
import java.util.concurrent.TimeUnit

class OfflineSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val db = LandmarkDatabase.getInstance(applicationContext)
        val pendingDao = db.pendingVisitDao()
        val visitDao = db.visitDao()
        val landmarkDao = db.landmarkDao()

        val unsentVisits = pendingDao.getUnsentQueuedVisits()
        if (unsentVisits.isEmpty()) {
            return Result.success()
        }

        var anyFailed = false

        for (item in unsentVisits) {
            try {
                val landmark = landmarkDao.getLandmarkById(item.landmarkId)
                val landmarkTitle = landmark?.title ?: "Landmark #${item.landmarkId}"

                val response = ApiClient.apiService.visitLandmark(
                    key = BuildConfig.API_KEY,
                    request = VisitRequestDto(
                        landmarkId = item.landmarkId,
                        userLat = item.userLatitude,
                        userLon = item.userLongitude
                    )
                )

                if (response.isSuccessful && response.body()?.jobId != null) {
                    val jobId = response.body()!!.jobId!!
                    
                    // Add to local visit history as pending
                    visitDao.insertVisit(
                        VisitEntity(
                            landmarkId = item.landmarkId,
                            landmarkTitle = landmarkTitle,
                            jobId = jobId,
                            status = "pending"
                        )
                    )

                    // Remove from unsent queue
                    pendingDao.deletePendingVisit(item.localId)

                    // Enqueue JobPollingWorker
                    scheduleJobPolling(applicationContext, jobId, item.landmarkId, landmarkTitle)
                } else {
                    anyFailed = true
                }
            } catch (e: Exception) {
                anyFailed = true
            }
        }

        return if (anyFailed) Result.retry() else Result.success()
    }

    companion object {
        fun scheduleJobPolling(context: Context, jobId: Long, landmarkId: Long, title: String) {
            val inputData = Data.Builder()
                .putLong(JobPollingWorker.KEY_JOB_ID, jobId)
                .putLong(JobPollingWorker.KEY_LANDMARK_ID, landmarkId)
                .putString(JobPollingWorker.KEY_LANDMARK_TITLE, title)
                .build()

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val pollWork = OneTimeWorkRequestBuilder<JobPollingWorker>()
                .setConstraints(constraints)
                .setInputData(inputData)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    5, TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "poll_job_$jobId",
                ExistingWorkPolicy.REPLACE,
                pollWork
            )
        }
    }
}
