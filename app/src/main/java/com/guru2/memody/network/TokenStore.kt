package com.guru2.memody.network

import android.content.Context

// 클래스로그인 상태 유지를 목적으로 SharedPreferences를 사용

class TokenStore(context: Context) {

    private val prefs =
        context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    // 로그인 성공 시 발급된 토큰 저장
    fun saveToken(token: String) {
        prefs.edit().putString("jwt", token).apply()
    }

    // 저장된 토큰 조회 (미로그인 상태인 경우 null)
    fun getToken(): String? {
        return prefs.getString("jwt", null)
    }

    // 로그아웃 또는 인증 만료 시 토큰 삭제
    fun clear() {
        prefs.edit().remove("jwt").apply()
    }
}
