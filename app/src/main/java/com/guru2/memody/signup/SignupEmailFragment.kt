package com.guru2.memody.signup

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.guru2.memody.R
import com.guru2.memody.onboarding.OnboardingViewModel
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class SignupEmailFragment : Fragment(R.layout.fragment_signup_email) {

    private val vm: OnboardingViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<View>(R.id.ivBack)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val btnCheckDup = view.findViewById<TextView>(R.id.btnCheckDup)
        val tvEmailHint = view.findViewById<TextView>(R.id.tvEmailHint)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        fun setNextEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.setBackgroundResource(if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled)
            btnNext.setTextColor(requireContext().getColor(if (enabled) R.color.white else R.color.gray_30))
        }

        fun showHint(text: String) {
            tvEmailHint.visibility = View.VISIBLE
            tvEmailHint.text = text
        }

        fun isValidEmail(email: String): Boolean {
            return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
        }

        // 초기
        tvEmailHint.visibility = View.GONE
        setNextEnabled(false)

        ivBack.setOnClickListener { requireActivity().finish() }

        btnCheckDup.setOnClickListener {
            val email = etEmail.text?.toString().orEmpty().trim()

            if (!isValidEmail(email)) {
                showHint("이메일 형식을 확인해주세요")
                setNextEnabled(false)
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.instance.checkEmail(email)

                    if (res.isSuccessful) {
                        val canUse = res.body() == true
                        if (canUse) {
                            showHint("사용 가능한 이메일입니다")
                            vm.email.value = email     // ✅ 저장
                            setNextEnabled(true)
                        } else {
                            showHint("이미 사용 중인 이메일입니다")
                            setNextEnabled(false)
                        }
                    } else {
                        showHint("중복확인 실패 (${res.code()})")
                        setNextEnabled(false)
                    }
                } catch (e: Exception) {
                    showHint("네트워크 오류가 발생했어요")
                    setNextEnabled(false)
                }
            }
        }

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener
            findNavController().navigate(R.id.action_email_to_password)
        }
    }
}
