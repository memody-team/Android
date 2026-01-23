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

        val nickname = vm.nickname.value.orEmpty()
        tvHello.text = "반가워요 ${nickname}님!\nMeMody를 시작해볼까요?"

        btnStart.setOnClickListener {
            // 온보딩 완료 플래그 저장
            SessionStore.setOnboardingDone(requireContext(), true)

            // 채연님 홈 Activity로 이동 (여기만 바꾸면 됨)
            val intent = Intent(requireContext(), com.guru2.memody.MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            startActivity(intent)
        }
    }
}
