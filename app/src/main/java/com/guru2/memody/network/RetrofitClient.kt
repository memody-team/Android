package com.guru2.memody.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response as OkHttpResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL =
        "https://nathalie-photospectroscopical-nonconnubially.ngrok-free.dev/"

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS) // 연결 타임아웃 (기본 10초 -> 30초)
            .readTimeout(30, TimeUnit.SECONDS)    // 읽기 타임아웃 (데이터 받는 시간)
            .writeTimeout(30, TimeUnit.SECONDS)   // 쓰기 타임아웃 (데이터 보내는 시간)
            .addInterceptor(object : Interceptor {
                override fun intercept(chain: Interceptor.Chain): OkHttpResponse {
                    var req = chain.request()

                    // No-Auth 헤더가 있으면 토큰 없이 요청
                    if (req.header("No-Auth") != null) {
                        val clean = req.newBuilder()
                            .removeHeader("No-Auth")
                            .build()
                        return chain.proceed(clean)
                    }

                    val token = TokenStore(appContext).getToken()
                    if (!token.isNullOrBlank()) {
                        req = req.newBuilder()
                            .addHeader("Authorization", "Bearer $token")
                            .build()
                    }

                    return chain.proceed(req)
                }
            })
            .build()
    }

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}