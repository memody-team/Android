package com.guru2.memody.network

import com.guru2.memody.model.LoginRequest
import com.guru2.memody.model.SignupRequest
import com.guru2.memody.model.UserIdResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // POST /auth/login  (JWT 토큰 불필요)
    @Headers("No-Auth: true")
    @POST("/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<String>

    // POST /auth/signup (JWT 토큰 불필요)
    @Headers("No-Auth: true")
    @POST("/auth/signup")
    suspend fun signup(
        @Body request: SignupRequest
    ): Response<UserIdResponse>

    // GET /auth/check?email
    @GET("/auth/check")
    suspend fun checkEmail(
        @Query("email") email: String
    ): Response<Boolean>
}
