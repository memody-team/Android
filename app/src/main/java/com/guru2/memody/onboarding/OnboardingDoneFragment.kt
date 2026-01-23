package com.guru2.memody.onboarding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.NavHostFragment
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
            // 온보딩 완료 플래그 저장 (앱 재실행 시 온보딩 다시 안 보이게 할 때 사용)
            requireContext()
                .getSharedPreferences("memody_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("onboarding_done", true)
                .apply()

            // 홈(메인) 화면으로 이동
            // 채연님 코드에서 홈이 MainActivity인지 확인!
            //val intent = Intent(requireContext(), com.guru2.memody.ui.MainActivity::class.java)

            // TODO: 만약 홈이 다른 Activity라면 여기만 바꾸면 됨
            // 예) val intent = Intent(requireContext(), com.guru2.memody.MainActivity::class.java)
            // 예) val intent = Intent(requireContext(), com.guru2.memody.home.HomeActivity::class.java)

            //startActivity(intent)

            // 뒤로가기 눌러도 온보딩으로 돌아오지 않게 스택 정리
            requireActivity().finishAffinity()
        }
    }
}
