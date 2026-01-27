package com.guru2.memody.signup

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.guru2.memody.R
import com.guru2.memody.onboarding.OnboardingFragment

class SignupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                // 회원가입 전체 플로우를 감싸는 바깥 NavHost
                val outerHost =
                    supportFragmentManager.findFragmentById(R.id.signupNavHost) as NavHostFragment
                val outerNav = outerHost.navController

                val currentOuter =
                    outerHost.childFragmentManager.primaryNavigationFragment

                // 온보딩 화면 내부에 NavHost가 있는 경우, 내부 스택을 먼저 처리
                if (currentOuter is OnboardingFragment) {
                    val innerHost =
                        currentOuter.childFragmentManager
                            .findFragmentById(R.id.onboardingNavHost) as? NavHostFragment

                    val innerNav = innerHost?.navController
                    if (innerNav != null && innerNav.popBackStack()) {
                        return
                    }
                }

                // 내부 스택이 없으면 바깥 회원가입 스택 pop
                if (outerNav.popBackStack()) return

                // 더 이상 돌아갈 화면이 없으면 회원가입 종료
                finish()
            }
        })
    }
}