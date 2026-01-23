package com.guru2.memody.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // 연동가이드
        val noAuth = original.header("No-Auth") == "true"

        val builder = original.newBuilder().removeHeader("No-Auth")

        if (!noAuth) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                builder.addHeader("Authorization", "Bearer $token")
            }
        }

        return chain.proceed(builder.build())
    }
}
