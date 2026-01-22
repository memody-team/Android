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

    private val api by lazy { RetrofitClient.instance }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.e("API_TEST", "MainActivity onCreate 실행됨")

        // “회원가입 → 로그인” 테스트
        testSignupThenLogin()
    }

    private fun testSignupThenLogin() {
        // 매번 email 숫자만 바꿔서 테스트
        val email = "tester+20260123_01@test.com"
        val password = "a12345678!"
        val name = "tester"

        lifecycleScope.launch {
            try {
                // 1) 회원가입
                val signupResp = api.signup(SignupRequest(email, password, name))
                Log.e("API_TEST", "signup code=${signupResp.code()} success=${signupResp.isSuccessful}")
                Log.e("API_TEST", "signup body=${signupResp.body()}")
                Log.e("API_TEST", "signup error=${signupResp.errorBody()?.string()}")


                if (!signupResp.isSuccessful && signupResp.code() != 409) {
                    Log.e("API_TEST", "signup 실패(409 제외)라서 login 진행 중단")
                    return@launch
                }

                // 2) 로그인 (JWT 토큰)
                val loginResp = api.login(LoginRequest(email, password))
                Log.e("API_TEST", "login code=${loginResp.code()} success=${loginResp.isSuccessful}")
                Log.e("API_TEST", "login body=${loginResp.body()}")
                Log.e("API_TEST", "login error=${loginResp.errorBody()?.string()}")

                // 3) 토큰 저장
                if (loginResp.isSuccessful) {
                    val token = loginResp.body().orEmpty()
                    TokenStore(this@MainActivity).saveToken(token)
                    Log.e("API_TEST", "JWT 저장 완료 token=$token")
                }

            } catch (e: Exception) {
                Log.e("API_TEST", "exception", e)
            }
        }
    }
}
