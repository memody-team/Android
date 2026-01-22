package com.guru2.memody

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.guru2.memody.model.LoginRequest
import com.guru2.memody.model.SignupRequest
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.network.TokenStore
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val api by lazy { RetrofitClient.create() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.d("API", "MainActivity onCreate 실행됨")

        // 테스트용
        testSignup()

    }

    private fun testLogin() {
        val tokenStore = TokenStore(this)

        lifecycleScope.launch {
            try {
                val response = api.login(
                    LoginRequest(
                        email = "kimswu@swu.ac.kr",
                        password = "12345qwert"
                    )
                )

                if (response.isSuccessful) {
                    val token = response.body().orEmpty()
                    tokenStore.saveToken(token)
                    Log.d("API", "로그인 성공 JWT=$token")
                } else {
                    Log.e(
                        "API",
                        "로그인 실패 code=${response.code()} err=${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("API", "로그인 통신 에러", e)
            }
        }
    }

    private fun testSignup() {
        lifecycleScope.launch {
            try {
                val response = api.signup(
                    SignupRequest(
                        email = "tester@test.com",
                        password = "12345678",
                        name = "임제영"
                    )
                )

                if (response.isSuccessful) {
                    Log.d("API", "회원가입 성공 userId=${response.body()?.userId}")
                } else {
                    Log.e(
                        "API",
                        "회원가입 실패 code=${response.code()} err=${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("API", "회원가입 통신 에러", e)
            }
        }
    }

    private fun testCheckEmail() {
        lifecycleScope.launch {
            try {
                val response = api.checkEmail("tester@test.com")
                if (response.isSuccessful) {
                    Log.d("API", "이메일 사용 가능? ${response.body()}")
                }
            } catch (e: Exception) {
                Log.e("API", "이메일 체크 에러", e)
            }
        }
    }
}
