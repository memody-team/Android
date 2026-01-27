package com.guru2.memody.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // no-auth 요청인지 아닌지 확인
        val noAuth = original.header("No-Auth") == "true"

        // 인증 필요여부 확인용으로 설정해 두었던 no-auth 헤더는 백엔드로 보낼 때 제거해야 함
        val builder = original.newBuilder().removeHeader("No-Auth")

        // 헤더가 필요한 요청인 경우 authorization 헤더를 붙임
        if (!noAuth) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                builder.addHeader("Authorization", "Bearer $token")
            }
        }

        return chain.proceed(builder.build())
    }
}
