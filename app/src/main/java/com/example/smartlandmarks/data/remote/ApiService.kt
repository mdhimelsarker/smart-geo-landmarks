package com.example.smartlandmarks.data.remote

import com.example.smartlandmarks.data.remote.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api.php?action=get_landmarks")
    suspend fun getLandmarks(
        @Query("key") key: String
    ): Response<List<LandmarkDto>>

    @POST("api.php?action=visit_landmark")
    suspend fun visitLandmark(
        @Query("key") key: String,
        @Body request: VisitRequestDto
    ): Response<VisitResponseDto>

    @GET("api.php?action=get_job_status")
    suspend fun getJobStatus(
        @Query("key") key: String,
        @Query("job_id") jobId: Long
    ): Response<JobStatusDto>

    @Multipart
    @POST("api.php?action=create_landmark")
    suspend fun createLandmark(
        @Query("key") key: String,
        @Part("title") title: RequestBody,
        @Part("lat") lat: RequestBody,
        @Part("lon") lon: RequestBody,
        @Part image: MultipartBody.Part
    ): Response<CreateLandmarkResponseDto>

    @Multipart
    @POST("api.php?action=create_landmark")
    suspend fun createLandmarkWithoutImage(
        @Query("key") key: String,
        @Part("title") title: RequestBody,
        @Part("lat") lat: RequestBody,
        @Part("lon") lon: RequestBody
    ): Response<CreateLandmarkResponseDto>

    @FormUrlEncoded
    @POST("api.php?action=delete_landmark")
    suspend fun deleteLandmark(
        @Query("key") key: String,
        @Field("id") id: Long
    ): Response<StatusResponseDto>

    @FormUrlEncoded
    @POST("api.php?action=restore_landmark")
    suspend fun restoreLandmark(
        @Query("key") key: String,
        @Field("id") id: Long
    ): Response<StatusResponseDto>
}
