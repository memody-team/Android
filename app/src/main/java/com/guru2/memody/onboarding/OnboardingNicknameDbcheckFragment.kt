package com.guru2.memody.onboarding

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class OnboardingNicknameDupcheckFragment
    : Fragment(R.layout.fragment_onboarding_nickname_dbcheck) {

    private val vm: OnboardingViewModel by activityViewModels()

    private val bgDisabled = R.drawable.bg_next_disabled
    private val bgEnabled = R.drawable.bg_next_enabled

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val tvError = view.findViewById<TextView>(R.id.tvNicknameError)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)
        val etNickname = view.findViewById<EditText>(R.id.etNickname)

        fun setCtaEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.isClickable = enabled
            btnNext.isFocusable = enabled
            btnNext.setBackgroundResource(if (enabled) bgEnabled else bgDisabled)
            btnNext.setTextColor(if (enabled) 0xFFFFFFFF.toInt() else 0xFFAEB1C1.toInt())
        }

        fun hideError() { tvError.visibility = View.GONE }
        fun showError(msg: String) { tvError.text = msg; tvError.visibility = View.VISIBLE }

        ivBack.setOnClickListener { nav.popBackStack() }

        // 이전 단계에서 입력된 닉네임을 검증하
        val nickname = vm.nickname.value.orEmpty().trim()
        etNickname.setText(nickname)
        etNickname.isEnabled = false

        // 중복 확인이 완료되기 전에는 CTA를 열지 않음
        setCtaEnabled(false)
        hideError()

        // 진입 시 1회 중복 확인 요청: 성공일 때만 다음 단계로 진행
        viewLifecycleOwner.lifecycleScope.launch {
            if (nickname.isBlank()) {
                showError("닉네임을 다시 입력해주세요")
                setCtaEnabled(false)
                return@launch
            }

            val resp = runCatching {
                RetrofitClient.instance.checkNickname(nickname)
            }.getOrElse {
                showError("네트워크 오류가 발생했어요")
                setCtaEnabled(false)
                return@launch
            }

            if (!resp.isSuccessful) {
                showError("중복 확인 실패 (${resp.code()})")
                setCtaEnabled(false)
                return@launch
            }

            val canUse = resp.body() == true  // 서버 응답
            if (canUse) {
                hideError()
                setCtaEnabled(true)                 // true = 사용 가능
            } else {
                showError("이미 존재하는 닉네임이에요")
                setCtaEnabled(false)                // false=중복
            }
        }

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener
            nav.navigate(R.id.onboardingRegionFragment)
        }
    }
}