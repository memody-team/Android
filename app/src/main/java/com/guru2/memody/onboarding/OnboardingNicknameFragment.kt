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
import androidx.fragment.app.activityViewModels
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

    private val vm: OnboardingViewModel by activityViewModels()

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

        // 입력 제한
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
            // 한글/영문만 허용(중복확인 호출 전 로컬에서 차단)
            return s.matches(Regex("^[\\uAC00-\\uD7A3a-zA-Z]+$"))
        }

        // 진입 시에는 검증 전 상태(CTA 잠금 + 에러 숨김)로 고정
        hideError()
        setCtaEnabled(false)

        ivBack.setOnClickListener { requireActivity().finish() }

        et.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val nickname = s?.toString().orEmpty().trim()

                // 입력이 바뀌면 사용 가능 판정은 즉시 폐기
                nicknameAvailable = false
                setCtaEnabled(false)

                // 타이핑 중 호출은 마지막 입력만 유효하게 처리(이전 요청은 취소)
                lastCheckJob?.cancel()

                if (nickname.isEmpty()) {
                    hideError()
                    return
                }

                // 형식이 맞는 경우에만 서버 확인으로 넘어감
                if (!isValidNickname(nickname)) {
                    showError("한글, 영어로만 8글자까지 입력이 가능해요")
                    return
                }

                hideError()

                // 멈춘 시점의 값만 확인
                lastCheckJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(300)

                    try {
                        val res = RetrofitClient.instance.checkNickname(nickname)

                        if (res.isSuccessful) {
                            val available = (res.body() == true) // true = 사용 가능
                            nicknameAvailable = available

                            if (available) {
                                hideError()
                                setCtaEnabled(true)
                            } else {
                                showError("이미 사용 중인 닉네임이에요")
                                setCtaEnabled(false)
                            }
                        } else {
                            // 응답 자체가 실패면 진행을 막고 메시지만 통일
                            showError("닉네임 확인에 실패했어요")
                            setCtaEnabled(false)
                        }

                    } catch (e: Exception) {
                        // 네트워크/예외는 상세 분기보다 사용자 메시지를 단순화
                        showError("네트워크 오류가 발생했어요")
                        setCtaEnabled(false)
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnNext.setOnClickListener {
            // CTA는 중복확인 통과가 전제
            if (!btnNext.isEnabled || !nicknameAvailable) return@setOnClickListener

            val nickname = et.text?.toString().orEmpty().trim()
            vm.nickname.value = nickname

            // 온보딩 값 전달은 ViewModel로 통일
            val email = vm.email.value.orEmpty().trim()
            val password = vm.password.value.orEmpty()

            // 가입 요청 전제값이 없으면 진행하지 않음
            if (email.isBlank() || password.isBlank()) {
                setCtaEnabled(false)
                hideError()
                return@setOnClickListener
            }

            // 가입 요청은 중복 탭을 먼저 차단하고 처리
            setCtaEnabled(false)

            lifecycleScope.launch {
                try {
                    // 닉네임 검증 통과 후에만 가입 호출
                    val res = RetrofitClient.instance.signup(SignupRequest(email, password, nickname))

                    if (res.isSuccessful) {
                        val userId = res.body()?.userId
                        if (userId != null) {
                            // 온보딩 완료 후 식별에 필요한 최소 값만 저장
                            SessionStore.saveUserId(requireContext(), userId)
                            nav.navigate(R.id.action_nickname_to_region)
                            return@launch
                        }
                    }

                    // 실패 시에는 CTA를 다시 열어 재시도 가능하게 둠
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