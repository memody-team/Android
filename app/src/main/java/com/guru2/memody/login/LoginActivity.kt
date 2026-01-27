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
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.guru2.memody.R
import com.guru2.memody.model.LoginRequest
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.network.TokenStore
import com.guru2.memody.signup.SignupActivity
import com.guru2.memody.ui.HomeActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // 로그인/인증 관련 API 호출 전용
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

        // 입력 UX 관련 동작만 분리해서 바인딩
        bindPasswordToggle(etPassword, ivTogglePw)
        bindEmailFieldStateAndClear(etEmail, ivClearEmail)
        bindInputState(etPassword)

        // 회원가입 진입
        findViewById<View>(R.id.tvSignup)?.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pw = etPassword.text.toString()

            lifecycleScope.launch {
                try {
                    val resp = api.login(LoginRequest(email, pw))
                    Log.d("LOGIN_FINAL", "Response Code: ${resp.code()}")

                    if (resp.isSuccessful) {
                        val token = resp.body().orEmpty()

                        if (token.isNotBlank()) {
                            // 비밀번호는 저장하지 않고, 인증 토큰만 로그인 유지 용도로 관리
                            TokenStore(this@LoginActivity).saveToken(token)

                            startActivity(
                                Intent(this@LoginActivity, HomeActivity::class.java)
                            )
                            finish()
                            return@launch
                        }
                    } else {
                        // 서버 에러 코드는 사용자 UX 기준으로만 분기
                        when (resp.code()) {
                            404 -> showEmailErrorPopup()    // 존재하지 않는 이메일
                            403 -> showPasswordErrorPopup() // 비밀번호 불일치
                            else -> {
                                Toast.makeText(
                                    this@LoginActivity,
                                    "로그인 정보가 일치하지 않습니다.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

                } catch (e: Exception) {
                    // 코루틴 취소는 정상 흐름이므로 그대로 전달
                    if (e is CancellationException) throw e

                    Log.e("API_ERROR", "login exception", e)
                    Toast.makeText(
                        this@LoginActivity,
                        "서버 연결에 실패했습니다. 네트워크를 확인해주세요.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // 이메일 미존재(404) 안내용 팝업
    private fun showEmailErrorPopup() {
        LoginErrorDialog.newInstance(
            title = "잘못된 이메일",
            message = "입력하신 이메일을 사용하는 계정을\n찾을 수 없어요. 이메일을 확인하고\n로그인을 다시 진행해주세요."
        ).show(supportFragmentManager, "email_error")
    }

    // 비밀번호 불일치(403) 안내용 팝업
    private fun showPasswordErrorPopup() {
        LoginErrorDialog.newInstance(
            title = "비밀번호 오류",
            message = "입력하신 비밀번호가 정확하지 않아요.\n다시 시도해주세요."
        ).show(supportFragmentManager, "pw_error")
    }

    // 포커스 해제 시 입력 완료 상태를 시각적으로 표현
    private fun bindInputState(et: EditText) {
        et.setOnFocusChangeListener { _, hasFocus ->
            et.isSelected = !hasFocus && et.text?.isNotEmpty() == true
        }
    }

    // 이메일 입력: 포커스 + 입력 상태에 따라 클리어 버튼 제어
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

    // 비밀번호 표시/숨김 토글 (커서 위치 유지)
    private fun bindPasswordToggle(passwordEt: EditText, toggleIv: ImageView) {
        var isPasswordVisible = false
        toggleIv.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            passwordEt.transformationMethod =
                if (isPasswordVisible)
                    HideReturnsTransformationMethod.getInstance()
                else
                    PasswordTransformationMethod.getInstance()

            toggleIv.setImageResource(
                if (isPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eyeoff
            )
            passwordEt.setSelection(passwordEt.text?.length ?: 0)
        }
    }
}
