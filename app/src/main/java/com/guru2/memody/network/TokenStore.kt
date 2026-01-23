package com.guru2.memody.network

import android.content.Context

class TokenStore(context: Context) {

    private val prefs =
        context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("jwt", token).apply()
    }

    fun getToken(): String? {
        return prefs.getString("jwt", null)
    }

    fun clear() {
        prefs.edit().remove("jwt").apply()
    }
}
