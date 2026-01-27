package com.guru2.memody.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R
import com.guru2.memody.login.LoginActivity
import com.guru2.memody.util.SessionStore

class OnboardingDoneFragment : Fragment(R.layout.fragment_onboarding_done) {

    private val vm: OnboardingViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController
        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val tvHello = view.findViewById<TextView>(R.id.tvHello)
        val btnStart = view.findViewById<TextView>(R.id.btnStart)

        ivBack.setOnClickListener { nav.popBackStack() }

        // 닉네임(한/영) 문구
        vm.nickname.observe(viewLifecycleOwner) { nickname ->
            tvHello.text = if (!nickname.isNullOrBlank()) {
                "반가워요 ${nickname}님!\nMeMody를 시작해볼까요?"
            } else {
                "반가워요!\nMeMody를 시작해볼까요?"
            }
        }

        btnStart.setOnClickListener {
            // 온보딩 완료 상태 저장 (재진입 시 온보딩을 건너뛰기 위함)
            SessionStore.setOnboardingDone(requireContext(), true)

            // 온보딩 흐름을 종료하고 로그인 화면을 루트로 설정
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(intent)

            // 현재 온보딩 액티비티 종료
            requireActivity().finish()
        }
    }
}