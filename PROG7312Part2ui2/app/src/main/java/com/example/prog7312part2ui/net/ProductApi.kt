package com.example.prog7312part2ui.net

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ProductApi {
    @GET("products")
    suspend fun list(): Response<List<ApiProduct>>

    @POST("products")
    suspend fun create(@Body product: ApiProduct): Response<ApiProduct>
}
