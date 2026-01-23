package com.guru2.memody.onboarding

import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R
import com.guru2.memody.model.SignupRequest
import com.guru2.memody.network.RetrofitClient
import com.guru2.memody.util.SessionStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OnboardingNicknameFragment : Fragment(R.layout.fragment_onboarding_nickname) {

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    private var lastCheckJob: Job? = null
    private var nicknameAvailable: Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val et = view.findViewById<EditText>(R.id.etNickname)
        val tvError = view.findViewById<TextView>(R.id.tvNicknameError)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        val nav = (parentFragment as NavHostFragment).navController

        // 길이 제한(기존 코드 유지)
        et.filters = arrayOf(InputFilter.LengthFilter(8))

        fun setCtaEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.isClickable = enabled
            btnNext.isFocusable = enabled
            btnNext.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnNext.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        fun hideError() { tvError.visibility = View.GONE }

        fun showError(msg: String) {
            tvError.text = msg
            tvError.visibility = View.VISIBLE
        }

        fun isValidNickname(raw: String): Boolean {
            val s = raw.trim()
            if (s.isEmpty()) return false
            if (s.length > 8) return false
            // 한글/영문만
            return s.matches(Regex("^[\\uAC00-\\uD7A3a-zA-Z]+$"))
        }

        // 초기 상태
        hideError()
        setCtaEnabled(false)

        ivBack.setOnClickListener { requireActivity().finish() }

        et.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val nickname = s?.toString().orEmpty().trim()

                // 입력 바뀌면 일단 비활성
                nicknameAvailable = false
                setCtaEnabled(false)

                // 이전 요청 취소(디바운스)
                lastCheckJob?.cancel()

                // 빈값
                if (nickname.isEmpty()) {
                    hideError()
                    return
                }

                // 형식 오류
                if (!isValidNickname(nickname)) {
                    showError("한글, 영어로만 8글자까지 입력이 가능해요")
                    return
                }

                hideError()

                //닉네임 중복 확인 API 호출
                lastCheckJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(300)

                    try {
                        val res = RetrofitClient.instance.checkNickname(nickname)

                        if (res.isSuccessful) {
                            val available = (res.body() == true)
                            nicknameAvailable = available

                            if (available) {
                                hideError()
                                setCtaEnabled(true)
                            } else {
                                showError("이미 사용 중인 닉네임이에요")
                                setCtaEnabled(false)
                            }
                        } else {
                            showError("닉네임 확인에 실패했어요")
                            setCtaEnabled(false)
                        }

                    } catch (e: Exception) {
                        showError("네트워크 오류가 발생했어요")
                        setCtaEnabled(false)
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled || !nicknameAvailable) return@setOnClickListener

            val nickname = et.text?.toString().orEmpty().trim()

            // 바깥 signupNavHost에 저장된 email/password 꺼내기
            val outerHost = requireActivity()
                .supportFragmentManager
                .findFragmentById(R.id.signupNavHost) as NavHostFragment

            val entry = outerHost.navController.currentBackStackEntry
            val email = entry?.savedStateHandle?.get<String>("signup_email").orEmpty()
            val password = entry?.savedStateHandle?.get<String>("signup_password").orEmpty()

            if (email.isBlank() || password.isBlank()) {
                showError("이메일/비밀번호 정보가 없어요. 다시 시도해주세요.")
                return@setOnClickListener
            }

            // 중복 클릭 방지
            setCtaEnabled(false)

            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.instance.signup(SignupRequest(email, password, nickname))

                    if (res.isSuccessful) {
                        val userId = res.body()?.userId
                        if (userId != null) {
                            SessionStore.saveUserId(requireContext(), userId)
                            nav.navigate(R.id.action_nickname_to_region)
                            return@launch
                        }
                    }

                    showError("회원가입에 실패했어요")
                    setCtaEnabled(true)

                } catch (e: Exception) {
                    showError("네트워크 오류가 발생했어요")
                    setCtaEnabled(true)
                }
            }
        }
    }
}
