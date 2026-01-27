package com.guru2.memody.signup

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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

        fun hideHint() {
            tvEmailHint.visibility = View.GONE
            tvEmailHint.text = ""
        }

        fun isValidEmail(email: String): Boolean {
            return android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
        }

        // 다음 버튼은 "형식 통과 + 중복확인 통과" 이후에만 활성화
        hideHint()
        setNextEnabled(false)

        // 회원가입 플로우 시작 지점이라 뒤로가기는 종료 처리
        ivBack.setOnClickListener { requireActivity().finish() }

        // 이메일이 바뀌면 기존 중복확인 결과는 무효 처리
        etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                vm.email.value = "" // 검증 통과한 값만 유지
                hideHint()
                setNextEnabled(false)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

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
                            // 중복확인 통과한 이메일만 다음 단계로 전달
                            showHint("사용 가능한 이메일입니다")
                            vm.email.value = email
                            setNextEnabled(true)
                        } else {
                            showHint("이미 사용 중인 이메일입니다")
                            vm.email.value = ""
                            setNextEnabled(false)
                        }
                    } else {
                        showHint("중복확인 실패 (${res.code()})")
                        vm.email.value = ""
                        setNextEnabled(false)
                    }
                } catch (e: Exception) {
                    // 네트워크 실패 시에도 저장값은 비움
                    showHint("네트워크 오류가 발생했어요")
                    vm.email.value = ""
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
