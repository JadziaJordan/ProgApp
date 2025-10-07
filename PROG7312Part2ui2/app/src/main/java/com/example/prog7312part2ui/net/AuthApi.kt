package com.example.prog7312part2ui.net

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    data class RegisterReq(val email: String, val username: String, val password: String)
    data class LoginReq(val email: String, val password: String)

    data class UserDTO(val id: String?, val email: String, val username: String)
    data class AuthResp(val token: String, val user: UserDTO)

    @POST("auth/register")
    suspend fun register(@Body body: RegisterReq): Response<AuthResp>

    @POST("auth/login")
    suspend fun login(@Body body: LoginReq): Response<AuthResp>
}
