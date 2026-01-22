package com.guru2.memody.signup

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.guru2.memody.R

class SignupEmailFragment : Fragment(R.layout.fragment_signup_email) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<View>(R.id.ivBack)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val btnCheckDup = view.findViewById<TextView>(R.id.btnCheckDup)
        val tvEmailHint = view.findViewById<TextView>(R.id.tvEmailHint)
        val btnNext = view.findViewById<TextView>(R.id.btnNext)

        // 뒤로가기 → 로그인 화면(액티비티 종료)
        ivBack.setOnClickListener {
            requireActivity().finish()
        }

        // 중복확인 버튼 (테스트용)
        btnCheckDup.setOnClickListener {
            // TODO: 나중에 서버 연동 시 여기서 /auth/check 호출

            tvEmailHint.visibility = View.VISIBLE
            tvEmailHint.text = "사용가능한 이메일입니다"

            btnNext.isEnabled = true
            btnNext.setBackgroundResource(R.drawable.bg_next_enabled)
            btnNext.setTextColor(requireContext().getColor(R.color.white))
        }

        btnNext.setOnClickListener {
            if (!btnNext.isEnabled) return@setOnClickListener

            findNavController().navigate(R.id.action_email_to_password)
        }
    }
}
