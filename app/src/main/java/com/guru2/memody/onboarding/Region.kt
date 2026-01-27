package com.guru2.memody.onboarding

import java.io.Serializable

// 온보딩/화면 간 전달에 사용하는 지역 단위 모델
data class Region(
    val siDo: String,
    val siGunGu: String,
    val dong: String
) : Serializable {

    // 화면 표시용 문자열은 포맷을 여기서만 관리
    fun displayText(): String = "$siDo $siGunGu $dong"
}
