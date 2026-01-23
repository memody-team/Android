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
import kotlinx.coroutines.launch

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

        bindPasswordToggle(etPassword, ivTogglePw)
        bindEmailFieldStateAndClear(etEmail, ivClearEmail)
        bindInputState(etPassword)

        findViewById<View>(R.id.tvSignup)?.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pw = etPassword.text.toString()

            // (선택) 빈칸 방어
            if (email.isEmpty() || pw.isEmpty()) {
                showCommonFailPopup("입력 오류", "이메일과 비밀번호를 입력해주세요.")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val resp = api.login(LoginRequest(email, pw))

                    // 디버깅 로그
                    Log.e("API_TEST", "login code=${resp.code()} success=${resp.isSuccessful}")
                    Log.e("API_TEST", "login body=${resp.body()}")
                    Log.e("API_TEST", "login error=${resp.errorBody()?.string()}")

                    if (resp.isSuccessful) {
                        val token = resp.body().orEmpty()

                        if (token.isBlank()) {
                            showCommonFailPopup("로그인 실패", "토큰이 비어있어요. 서버 응답을 확인해주세요.")
                            return@launch
                        }

                        TokenStore(this@LoginActivity).saveToken(token)
                        Log.e("API_TEST", "✅ JWT 저장 완료 token=$token")

                        // TODO: 성공 시 MainActivity 이동
                        // startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        // finish()
                        return@launch
                    }

                    // 실패 분기
                    when (resp.code()) {
                        404 -> showEmailErrorPopup()
                        401, 400 -> showPasswordErrorPopup()
                        else -> showCommonFailPopup(
                            "로그인 실패",
                            "잠시 후 다시 시도해주세요. (code=${resp.code()})"
                        )
                    }

                } catch (e: Exception) {
                    Log.e("API_TEST", "login exception", e)
                    showCommonFailPopup("네트워크 오류", "네트워크 상태를 확인하고 다시 시도해주세요.")
                }
            }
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

    private fun showCommonFailPopup(title: String, message: String) {
        LoginErrorDialog.newInstance(title = title, message = message)
            .show(supportFragmentManager, "common_error")
    }

    // ===== UI helpers =====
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
