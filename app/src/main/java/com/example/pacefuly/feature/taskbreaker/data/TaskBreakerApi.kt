package com.example.pacefuly.feature.taskbreaker.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TaskBreakerApi {

    @GET("api/health")
    suspend fun health(): HealthResponse

    @POST("api/breakdown")
    suspend fun breakdown(@Body body: BreakdownRequest): BreakdownResponse

    @POST("api/breakdown/sub")
    suspend fun subBreakdown(@Body body: SubBreakdownRequest): SubBreakdownResponse
}
