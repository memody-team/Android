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
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R

class OnboardingNicknameFragment : Fragment(R.layout.fragment_onboarding_nickname) {

    private val vm: OnboardingViewModel by activityViewModels()

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    //서버/더미 중복 체크 결과(중복이면 true)
    private var isDuplicated = false

    //더미 - 서버 붙이면 여기만 바꾸면 됨
    private val duplicatedNicknames = setOf("이어령", "test", "admin")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val et = view.findViewById<EditText>(R.id.etNickname)
        val tvError = view.findViewById<TextView>(R.id.tvNicknameError)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        // ✅ 중첩 nav_onboarding의 NavController
        val nav = (parentFragment as NavHostFragment).navController

        // 길이만 제한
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
            return s.matches(Regex("^[\\uAC00-\\uD7A3a-zA-Z]+$"))
        }

        fun checkDuplicatedNow(nickname: String): Boolean {
            // 서버 붙이면 여기서 API 호출로 교체
            // 지금은 더미로 즉시 판정
            return duplicatedNicknames.contains(nickname)
        }

        fun render(rawInput: String) {
            val input = rawInput.trim()

            // 1) 입력 없음
            if (input.isEmpty()) {
                hideError()
                setCtaEnabled(false)
                return
            }

            // 2) 조건 불일치
            if (!isValidNickname(input)) {
                showError("한글, 영어로만 8글자까지 입력이 가능해요")
                setCtaEnabled(false)
                return
            }

            // 3) 중복
            if (isDuplicated) {
                showError("이미 존재하는 닉네임이에요")
                setCtaEnabled(false)
                return
            }

            // 4) 정상
            hideError()
            setCtaEnabled(true)
        }

        // 초기 상태
        hideError()
        setCtaEnabled(false)

        ivBack.setOnClickListener {
            requireActivity().finish()
        }


        et.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val raw = s?.toString().orEmpty()
                val input = raw.trim()

                vm.nickname.value = input

                //입력 즉시: 형식이 맞을 때만 중복 체크
                isDuplicated = if (isValidNickname(input)) {
                    checkDuplicatedNow(input)
                } else {
                    false
                }

                render(raw)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener
            nav.navigate(R.id.action_nickname_to_region)
        }
    }
}
