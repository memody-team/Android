package com.guru2.memody.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response as OkHttpResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory

object RetrofitClient {

    // ✅ 네 ngrok 주소 그대로
    private const val BASE_URL =
        "https://nathalie-photospectroscopical-nonconnubially.ngrok-free.dev/"

    // ✅ 토큰 자동 주입은 "토큰 필요한 API" 생긴 뒤에 쓰면 됨.
    // 지금 명세서 3개는 토큰 불필요라서, No-Auth 헤더 있으면 토큰 안 붙이도록만 구성해둠.
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(object : Interceptor {
                override fun intercept(chain: Interceptor.Chain): OkHttpResponse {
                    val req = chain.request()

                    // No-Auth면 그대로 보냄 (로그인/회원가입/체크)
                    if (req.header("No-Auth") != null) {
                        val clean = req.newBuilder().removeHeader("No-Auth").build()
                        return chain.proceed(clean)
                    }

                    // (추후 토큰 필요한 API 생기면 여기서 Authorization 붙이면 됨)
                    return chain.proceed(req)
                }
            })
            .build()
    }

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            // ✅ 문자열 응답(JWT) 때문에 Scalars 먼저
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
