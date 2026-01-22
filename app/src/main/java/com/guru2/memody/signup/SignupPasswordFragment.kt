package com.guru2.memody.signup

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.guru2.memody.R

class SignupPasswordFragment : Fragment(R.layout.fragment_signup_password) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<View>(R.id.ivBack)

        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val ivTogglePw = view.findViewById<ImageView>(R.id.ivTogglePw)
        val tvPwError = view.findViewById<TextView>(R.id.tvPwError)

        val pwConfirmGroup = view.findViewById<View>(R.id.pwConfirmGroup)
        val etPasswordConfirm = view.findViewById<EditText>(R.id.etPasswordConfirm)
        val ivTogglePwConfirm = view.findViewById<ImageView>(R.id.ivTogglePwConfirm)
        val tvPwMatchError = view.findViewById<TextView>(R.id.tvPwMatchError)

        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        fun setNextEnabled(enabled: Boolean) {
            btnNext.isEnabled = enabled
            btnNext.setBackgroundResource(if (enabled) R.drawable.bg_next_enabled else R.drawable.bg_next_disabled)
            btnNext.setTextColor(requireContext().getColor(if (enabled) R.color.white else R.color.gray_30))
        }

        // 초기 상태
        tvPwError.visibility = View.GONE
        pwConfirmGroup.visibility = View.GONE
        tvPwMatchError.visibility = View.GONE
        setNextEnabled(false)

        // 뒤로가기: 이메일 화면으로
        ivBack.setOnClickListener { findNavController().popBackStack() }

        // 비번 보기 토글
        bindPasswordToggle(etPassword, ivTogglePw)
        bindPasswordToggle(etPasswordConfirm, ivTogglePwConfirm)

        fun validatePassword(pw: String): Boolean {
            // 8~13자 + 영문 + 숫자 + 특수문자 1개 이상
            val lengthOk = pw.length in 8..13
            val hasLetter = pw.any { it.isLetter() }
            val hasDigit = pw.any { it.isDigit() }
            val hasSpecial = pw.any { !it.isLetterOrDigit() }
            return lengthOk && hasLetter && hasDigit && hasSpecial
        }

        fun refreshState() {
            val pw = etPassword.text?.toString().orEmpty()
            val pwOk = validatePassword(pw)

            if (!pwOk) {
                // 조건 불일치
                tvPwError.visibility = if (pw.isEmpty()) View.GONE else View.VISIBLE
                pwConfirmGroup.visibility = View.GONE
                tvPwMatchError.visibility = View.GONE
                setNextEnabled(false)
                return
            }

            // 조건 일치 → 재확인 입력칸 등장
            tvPwError.visibility = View.GONE
            pwConfirmGroup.visibility = View.VISIBLE

            val confirm = etPasswordConfirm.text?.toString().orEmpty()
            val match = confirm.isNotEmpty() && confirm == pw

            // 재확인 불일치 문구
            tvPwMatchError.visibility = if (confirm.isEmpty() || match) View.GONE else View.VISIBLE

            // 일치하면 CTA 활성
            setNextEnabled(match)
        }

        etPassword.addTextChangedListener(simpleWatcher { refreshState() })
        etPasswordConfirm.addTextChangedListener(simpleWatcher { refreshState() })

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener
            // TODO 온보딩 화면으로 이동 (네 nav_graph에 맞춰 destination id만 바꿔주면 됨)
            findNavController().navigate(R.id.action_password_to_onboarding)
        }
    }

    private fun bindPasswordToggle(et: EditText, iv: ImageView) {
        var visible = false
        fun apply() {
            et.inputType =
                if (visible) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            et.setSelection(et.text?.length ?: 0)
            iv.setImageResource(if (visible) R.drawable.ic_eye else R.drawable.ic_eyeoff)
        }
        apply()
        iv.setOnClickListener {
            visible = !visible
            apply()
        }
    }

    private fun simpleWatcher(onChanged: () -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { onChanged() }
        override fun afterTextChanged(s: Editable?) {}
    }
}
