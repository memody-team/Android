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

        // 닉네임을 영어/한글
        vm.nickname.observe(viewLifecycleOwner) { nickname ->
            if (!nickname.isNullOrBlank()) {
                tvHello.text = "반가워요 ${nickname}님!\nMeMody를 시작해볼까요?"
            } else {
                tvHello.text = "반가워요!\nMeMody를 시작해볼까요?"
            }
        }


        btnStart.setOnClickListener {
            // 온보딩 완료 플래그 저장
            SessionStore.setOnboardingDone(requireContext(), true)

            // 홈 대신 로그인 화면으로 이동
            val intent = Intent(requireContext(), com.guru2.memody.login.LoginActivity::class.java).apply {
                // 이전의 온보딩/회원가입 화면 기록을 모두 지우고 로그인 화면을 첫 화면으로 만들기
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(intent)

            // 현재 온보딩 액티비티를 완전히 종료
            requireActivity().finish()
        }


//        btnStart.setOnClickListener {
//            // 온보딩 완료 플래그 저장
//            SessionStore.setOnboardingDone(requireContext(), true)
//
//            // 홈 화면(MainActivity)으로 이동하며 이전 기록 삭제
//            val intent = Intent(requireContext(), com.guru2.memody.ui.HomeActivity::class.java).apply {
//                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//            }
//            startActivity(intent)
//
//            // 현재 온보딩 액티비티 종료
//            requireActivity().finish()
//        }
    }
}