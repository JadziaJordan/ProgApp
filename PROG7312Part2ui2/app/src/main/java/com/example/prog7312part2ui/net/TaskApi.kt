package com.example.prog7312part2ui.net

import com.example.prog7312part2ui.models.Task
import retrofit2.Response
import retrofit2.http.*

interface TaskApi {
    @GET("tasks")
    suspend fun list(): Response<List<Task>>

    @POST("tasks")
    suspend fun create(@Body task: Task): Response<Task>

    @PUT("tasks/{id}")
    suspend fun update(@Path("id") id: String, @Body task: Task): Response<Task>

    @DELETE("tasks/{id}")
    suspend fun delete(@Path("id") id: String): Response<Map<String, Boolean>>
}
