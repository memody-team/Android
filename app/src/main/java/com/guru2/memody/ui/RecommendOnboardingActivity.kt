package com.guru2.memody.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.guru2.memody.R

class RecommendOnboardingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 내부 화면 전환은 NavHostFragment에서 처리
        setContentView(R.layout.activity_recommend_onboarding)
    }
}
