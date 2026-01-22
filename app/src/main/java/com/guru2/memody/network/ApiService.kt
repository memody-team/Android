package com.guru2.memody.network

import com.guru2.memody.model.LoginRequest
import com.guru2.memody.model.SignupRequest
import com.guru2.memody.model.SignupResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // 로그인 (JWT 토큰 String 반환)
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<String>

    // 회원가입 ({ "userId": 3 })
    @POST("auth/signup")
    suspend fun signup(
        @Body request: SignupRequest
    ): Response<SignupResponse>

    // 이메일 중복 확인
    @GET("auth/check")
    suspend fun checkEmail(
        @Query("email") email: String
    ): Response<Boolean>
}
