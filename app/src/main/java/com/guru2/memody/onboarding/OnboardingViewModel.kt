package com.guru2.memody.onboarding

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class OnboardingViewModel : ViewModel() {

    // 온보딩 플로우에서 화면 간 전달을 ViewModel로 통일 (임시 저장소 역할)
    val email = MutableLiveData("")
    val password = MutableLiveData("")

    val nickname = MutableLiveData("")
    val region = MutableLiveData<Region?>(null)

    // 선택형 값은 중복/토글을 단순하게 유지하려고 Set으로 관리
    val selectedArtists = MutableLiveData<Set<String>>(emptySet())
    val selectedGenres = MutableLiveData<Set<String>>(emptySet())
}
