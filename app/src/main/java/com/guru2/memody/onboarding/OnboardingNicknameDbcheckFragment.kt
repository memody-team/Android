package com.guru2.memody.onboarding

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R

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
        val et = view.findViewById<TextView>(R.id.etNickname) // EditText를 그대로 쓰면 EditText로 캐스팅해도 됨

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

        ivBack.setOnClickListener { nav.popBackStack() }

        val nickname = vm.nickname.value.orEmpty()

        if (et is android.widget.EditText) {
            et.setText(nickname)
            et.isEnabled = false
        } else {
            et.text = nickname
        }

        // 중복 여부 판단(테스트용)
        val duplicated = (nickname == "이어령")  // <- 나중에 API 결과로 바꾸면 됨

        if (duplicated) {

            showError("이미 존재하는 닉네임이에요")
            setCtaEnabled(false)
        } else {

            hideError()
            setCtaEnabled(true)
        }

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener
            nav.navigate(R.id.onboardingRegionFragment)

        }
    }
}
