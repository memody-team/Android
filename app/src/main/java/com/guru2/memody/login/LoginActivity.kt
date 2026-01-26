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
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.network.TokenStore
import com.guru2.memody.signup.SignupActivity
import com.guru2.memody.ui.HomeActivity
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class LoginActivity : AppCompatActivity() {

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

        // UI 상태 바인딩
        bindPasswordToggle(etPassword, ivTogglePw)
        bindEmailFieldStateAndClear(etEmail, ivClearEmail)
        bindInputState(etPassword)

        // 회원가입 화면 이동
        findViewById<View>(R.id.tvSignup)?.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        // 로그인 버튼 클릭 시 서버 통신 실행
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pw = etPassword.text.toString()

            lifecycleScope.launch {
                try {
                    val resp = api.login(LoginRequest(email, pw))

                    //테스트 지우기!!
                    Log.d("LOGIN", "code=${resp.code()}, isSuccessful=${resp.isSuccessful}, body=${resp.body()}, error=${resp.errorBody()?.string()}")


                    if (resp.isSuccessful) {
                        val token = resp.body().orEmpty()
                        if (token.isNotBlank()) {
                            TokenStore(this@LoginActivity).saveToken(token)
                            startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                            finish()
                            return@launch
                        }
                    }

                    // 서버 응답 코드에 따른 팝업 분기
                    when (resp.code()) {
                        404 -> showEmailErrorPopup()      // 이메일 없음
                        401 -> showPasswordErrorPopup()   // 비밀번호 틀림
                        else -> showPasswordErrorPopup()  // 기타 오류도 비밀번호 팝업으로 처리
                    }

                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Log.e("API_TEST", "login exception", e)

                    // 네트워크 오류 등 예외 발생 시 비밀번호 팝업 표시
                    if (!isFinishing && !supportFragmentManager.isStateSaved) {
                        showPasswordErrorPopup()
                    }
                }
            }
        }
    }

    // 이메일 오류 팝업
    private fun showEmailErrorPopup() {
        LoginErrorDialog.newInstance(
            title = "잘못된 이메일",
            message = "입력하신 이메일을 사용하는 계정을\n찾을 수 없어요. 이메일을 확인하고\n로그인을 다시 진행해주세요."
        ).show(supportFragmentManager, "email_error")
    }

    // 비밀번호 오류 팝업
    private fun showPasswordErrorPopup() {
        LoginErrorDialog.newInstance(
            title = "비밀번호 오류",
            message = "입력하신 비밀번호가 정확하지 않아요.\n다시 시도해주세요."
        ).show(supportFragmentManager, "pw_error")
    }

    // UI 보조 함수들

    private fun bindInputState(et: EditText) {
        et.setOnFocusChangeListener { _, hasFocus ->
            et.isSelected = !hasFocus && et.text?.isNotEmpty() == true
        }
    }

    private fun bindEmailFieldStateAndClear(emailEt: EditText, clearIv: ImageView) {
        fun updateUI(hasFocus: Boolean) {
            val hasText = emailEt.text?.isNotEmpty() == true
            emailEt.isSelected = !hasFocus && hasText
            clearIv.visibility = if (hasText && hasFocus) View.VISIBLE else View.GONE
        }

        emailEt.setOnFocusChangeListener { _, hasFocus -> updateUI(hasFocus) }
        emailEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateUI(emailEt.hasFocus())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        clearIv.setOnClickListener {
            emailEt.text?.clear()
            emailEt.requestFocus()
        }
    }

    private fun bindPasswordToggle(passwordEt: EditText, toggleIv: ImageView) {
        var isPasswordVisible = false
        toggleIv.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            passwordEt.transformationMethod = if (isPasswordVisible)
                HideReturnsTransformationMethod.getInstance() else PasswordTransformationMethod.getInstance()
            toggleIv.setImageResource(if (isPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eyeoff)
            passwordEt.setSelection(passwordEt.text?.length ?: 0)
        }
    }
}