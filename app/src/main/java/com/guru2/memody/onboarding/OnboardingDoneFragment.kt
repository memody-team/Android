package com.guru2.memody.onboarding

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.fragment.app.activityViewModels
import com.guru2.memody.R

class OnboardingDoneFragment : Fragment(R.layout.fragment_onboarding_done) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nav = (parentFragment as NavHostFragment).navController

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val tvHello = view.findViewById<TextView>(R.id.tvHello)
        val btnStart = view.findViewById<TextView>(R.id.btnStart)

        val vm: OnboardingViewModel by activityViewModels()


        ivBack.setOnClickListener { nav.popBackStack() }


        val nickname = vm.nickname.value.orEmpty()
        tvHello.text = "반가워요 ${nickname}님!\nMeMody를 시작해볼까요?"

        btnStart.setOnClickListener {
            // TODO: 홈 화면으로 이동
        }
    }
}
