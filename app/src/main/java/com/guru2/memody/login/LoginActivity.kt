package com.guru2.memody.login

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.signup.SignupActivity
import kotlinx.coroutines.launch

// ✅ 이 2개는 "실제 위치"에 맞게 import 필요
import com.guru2.memody.model.LoginRequest
import com.guru2.memody.model.SignupRequest

// ✅ TokenStore 위치도 실제 위치에 맞게 import 필요
import com.guru2.memody.network.TokenStore

class LoginActivity : AppCompatActivity() {

    // ✅ 1) api 선언 (빨간줄 해결 포인트)
    private val api = RetrofitClient.create()

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var ivClearEmail: ImageView
    private lateinit var ivTogglePw: ImageView
    private lateinit var btnLogin: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        ivClearEmail = findViewById(R.id.ivClearEmail)
        ivTogglePw = findViewById(R.id.ivTogglePw)
        btnLogin = findViewById(R.id.btnLogin)

        bindPasswordToggle(etPassword, ivTogglePw)
        bindEmailFieldStateAndClear(etEmail, ivClearEmail)
        bindInputState(etPassword)

        findViewById<View>(R.id.tvSignup).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        // 로그인 버튼(현재는 더미 검증)
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pw = etPassword.text.toString()

            if (email != "exists@test.com") {
                showEmailErrorPopup()
            } else if (pw != "1234") {
                showPasswordErrorPopup()
            } else {
                // TODO 로그인 성공 처리
            }
        }

        // ===== API 연동 테스트 =====
        Log.e("API_TEST", "LoginActivity onCreate 실행됨")

        val testEmail = "tester+20260122_02@test.com"
        val testPassword = "a12345678!"

        lifecycleScope.launch {
            try {
                // 1) 이메일 중복 확인
                val checkResp = api.checkEmail(testEmail)
                Log.e("API_TEST", "check code=${checkResp.code()} success=${checkResp.isSuccessful}")
                Log.e("API_TEST", "check body=${checkResp.body()}")
                Log.e("API_TEST", "check error=${checkResp.errorBody()?.string()}")

                // 2) 회원가입
                val signupResp = api.signup(
                    SignupRequest(
                        email = testEmail,
                        password = testPassword,
                        name = "임제영"
                    )
                )
                Log.e("API_TEST", "signup code=${signupResp.code()} success=${signupResp.isSuccessful}")
                Log.e("API_TEST", "signup body=${signupResp.body()}")
                Log.e("API_TEST", "signup error=${signupResp.errorBody()?.string()}")

                // 3) 로그인
                val loginResp = api.login(
                    LoginRequest(
                        email = testEmail,
                        password = testPassword
                    )
                )
                Log.e("API_TEST", "login code=${loginResp.code()} success=${loginResp.isSuccessful}")
                Log.e("API_TEST", "login body=${loginResp.body()}")
                Log.e("API_TEST", "login error=${loginResp.errorBody()?.string()}")

                // 4) JWT 저장 (토큰 타입에 따라 달라짐)
                if (loginResp.isSuccessful) {
                    val token = loginResp.body().orEmpty()   // JWT 문자열
                    TokenStore(this@LoginActivity).saveToken(token)
                    Log.e("API_TEST", "JWT 저장 완료 token=$token")
                } else {
                    Log.e("API_TEST", "login failed error=${loginResp.errorBody()?.string()}")
                }


            } catch (e: Exception) {
                Log.e("API_TEST", "exception", e)
            }
        }
    }

    private fun bindInputState(et: EditText) {
        fun updateSelected(hasFocus: Boolean) {
            et.isSelected = !hasFocus && et.text?.isNotEmpty() == true
        }

        updateSelected(et.hasFocus())

        et.setOnFocusChangeListener { _, hasFocus ->
            updateSelected(hasFocus)
        }

        et.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateSelected(et.hasFocus())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun bindEmailFieldStateAndClear(emailEt: EditText, clearIv: ImageView) {
        fun updateSelectedAndClear(hasFocus: Boolean) {
            val hasText = emailEt.text?.isNotEmpty() == true
            emailEt.isSelected = !hasFocus && hasText
            clearIv.visibility = if (hasText && hasFocus) View.VISIBLE else View.GONE
        }

        updateSelectedAndClear(emailEt.hasFocus())

        emailEt.setOnFocusChangeListener { _, hasFocus ->
            updateSelectedAndClear(hasFocus)
        }

        emailEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateSelectedAndClear(emailEt.hasFocus())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        clearIv.setOnClickListener {
            emailEt.text?.clear()
            emailEt.requestFocus()
            updateSelectedAndClear(true)
        }
    }

    private fun showEmailErrorPopup() {
        LoginErrorDialog.newInstance(
            title = "잘못된 이메일",
            message =
                "입력하신 이메일을 사용하는 계정을\n" +
                        "찾을 수 없어요. 이메일을 확인하고\n" +
                        "로그인을 다시 진행해주세요."
        ).show(supportFragmentManager, "email_error")
    }

    private fun showPasswordErrorPopup() {
        LoginErrorDialog.newInstance(
            title = "비밀번호 오류",
            message =
                "입력하신 비밀번호가 정확하지 않아요.\n" +
                        "다시 시도해주세요."
        ).show(supportFragmentManager, "pw_error")
    }

    private fun bindPasswordToggle(passwordEt: EditText, toggleIv: ImageView) {
        var isPasswordVisible = false
        passwordEt.transformationMethod = PasswordTransformationMethod.getInstance()

        fun updateIcon() {
            toggleIv.setImageResource(
                if (isPasswordVisible) R.drawable.ic_eye
                else R.drawable.ic_eyeoff
            )
        }

        updateIcon()

        toggleIv.setOnClickListener {
            isPasswordVisible = !isPasswordVisible

            passwordEt.transformationMethod =
                if (isPasswordVisible) HideReturnsTransformationMethod.getInstance()
                else PasswordTransformationMethod.getInstance()

            passwordEt.setSelection(passwordEt.text?.length ?: 0)
            updateIcon()
        }
    }
}
