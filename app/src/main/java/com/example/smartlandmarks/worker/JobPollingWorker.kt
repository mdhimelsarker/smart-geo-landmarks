package com.example.smartlandmarks.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartlandmarks.BuildConfig
import com.example.smartlandmarks.data.local.LandmarkDatabase
import com.example.smartlandmarks.data.remote.ApiClient

class JobPollingWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val jobId = inputData.getLong(KEY_JOB_ID, -1L)
        if (jobId == -1L) {
            return Result.failure()
        }

        val db = LandmarkDatabase.getInstance(applicationContext)
        val visitDao = db.visitDao()

        return try {
            val response = ApiClient.apiService.getJobStatus(BuildConfig.API_KEY, jobId)
            if (response.isSuccessful) {
                val body = response.body()
                when (body?.status) {
                    "done" -> {
                        val distance = body.distance ?: 0.0
                        visitDao.updateVisitByJobId(
                            jobId = jobId,
                            status = "done",
                            distance = distance,
                            errorMessage = null
                        )
                        Result.success()
                    }
                    "failed" -> {
                        val errorMsg = body.error ?: "Job failed"
                        visitDao.updateVisitByJobId(
                            jobId = jobId,
                            status = "failed",
                            distance = null,
                            errorMessage = errorMsg
                        )
                        Result.failure()
                    }
                    "pending" -> {
                        // WorkManager retry will poll again according to backoff policy
                        Result.retry()
                    }
                    else -> {
                        Result.retry()
                    }
                }
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_JOB_ID = "key_job_id"
        const val KEY_LANDMARK_ID = "key_landmark_id"
        const val KEY_LANDMARK_TITLE = "key_landmark_title"
    }
}
