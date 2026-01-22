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

                // 바깥 NavHost
                val outerHost =
                    supportFragmentManager.findFragmentById(R.id.signupNavHost) as NavHostFragment
                val outerNav = outerHost.navController

                val currentOuter =
                    outerHost.childFragmentManager.primaryNavigationFragment

                // 온보딩 중이면 → 안쪽 NavHost부터 pop
                if (currentOuter is OnboardingFragment) {
                    val innerHost =
                        currentOuter.childFragmentManager
                            .findFragmentById(R.id.onboardingNavHost) as? NavHostFragment

                    val innerNav = innerHost?.navController
                    if (innerNav != null && innerNav.popBackStack()) {
                        return
                    }
                }

                // 바깥 스택 pop
                if (outerNav.popBackStack()) return

                // 전부 없으면 로그인으로
                finish()
            }
        })
    }
}
