package com.guru2.memody.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response as OkHttpResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://nathalie-photospectroscopical-nonconnubially.ngrok-free.dev/"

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
