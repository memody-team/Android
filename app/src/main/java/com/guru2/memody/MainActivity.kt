package com.guru2.memody

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.guru2.memody.signup.SignupActivity
import com.guru2.memody.util.SessionStore

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ 재실행 시 온보딩 다시 안 보게: 완료 안 했으면 회원가입/온보딩으로 즉시 이동
        if (!SessionStore.isOnboardingDone(this)) {
            startActivity(Intent(this, SignupActivity::class.java))
            finish()
            return
        }

        // ✅ 온보딩 완료한 유저만 메인 진입
        setContentView(R.layout.activity_main)
    }
}
