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
import com.guru2.memody.model.LoginRequest
import com.guru2.memody.model.SignupRequest
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.network.TokenStore
import com.guru2.memody.signup.SignupActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // ✅ create() ❌ / instance ✅
    private val api = RetrofitClient.instance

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

        // ✅ 실사용: 버튼 클릭 시 로그인 호출 (권장)
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pw = etPassword.text.toString()

            lifecycleScope.launch {
                try {
                    val resp = api.login(LoginRequest(email, pw))
                    Log.e("API_TEST", "login code=${resp.code()} success=${resp.isSuccessful}")
                    Log.e("API_TEST", "login body=${resp.body()}")
                    Log.e("API_TEST", "login error=${resp.errorBody()?.string()}")

                    if (resp.isSuccessful) {
                        val token = resp.body().orEmpty()
                        TokenStore(this@LoginActivity).saveToken(token)
                        Log.e("API_TEST", "✅ JWT 저장 완료 token=$token")

                        // TODO: MainActivity 이동
                        // startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        // finish()
                    }

                } catch (e: Exception) {
                    Log.e("API_TEST", "💥 login exception", e)
                }
            }
        }

        // ✅ 개발용 테스트(원하면): 화면 뜬 뒤에만 실행하고 싶으면 아래처럼 분리해서 버튼이나 디버그용으로만 돌려
        // runApiDebugTest()
    }

    // ====== (선택) 개발용 디버그 테스트 ======
    private fun runApiDebugTest() {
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
                val loginResp = api.login(LoginRequest(testEmail, testPassword))
                Log.e("API_TEST", "login code=${loginResp.code()} success=${loginResp.isSuccessful}")
                Log.e("API_TEST", "login body=${loginResp.body()}")
                Log.e("API_TEST", "login error=${loginResp.errorBody()?.string()}")

                if (loginResp.isSuccessful) {
                    val token = loginResp.body().orEmpty()
                    TokenStore(this@LoginActivity).saveToken(token)
                    Log.e("API_TEST", "✅ JWT 저장 완료 token=$token")
                }

            } catch (e: Exception) {
                Log.e("API_TEST", "💥 exception", e)
            }
        }
    }

    // ====== UI helpers ======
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
