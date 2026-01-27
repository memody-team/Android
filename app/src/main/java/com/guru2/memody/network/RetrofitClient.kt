package com.guru2.memody.network

import android.content.Context
import com.guru2.memody.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response as OkHttpResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import com.guru2.memody.BuildConfig

object RetrofitClient {

    // 백엔드 통신용 base url
    const val BASE_URL = BuildConfig.SERVER_URL

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // 네트워크 연결 및 데이터 송수신 타임아웃 설정 (기본 10초 -> 60초로 연장)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(object : Interceptor {

                // 모든 API 요청을 가로채서 헤더 설정 등 공통 로직 처리
                override fun intercept(chain: Interceptor.Chain): OkHttpResponse {
                    var req = chain.request()

                    // No-Auth 헤더가 있으면 토큰 없이 요청
                    if (req.header("No-Auth") != null) {
                        val clean = req.newBuilder()
                            .removeHeader("No-Auth")
                            .build()
                        return chain.proceed(clean)
                    }

                    // 저장된 토큰 불러오기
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

    // Retrofit 인스턴스를 생성하여 ApiService 인터페이스 구현체 반환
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