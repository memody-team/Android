package com.guru2.memody.onboarding

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class OnboardingViewModel : ViewModel() {
    // signup에 필요
    val email = MutableLiveData("")
    val password = MutableLiveData("")

    // 온보딩 데이터
    val nickname = MutableLiveData("")
    val region = MutableLiveData<Region?>(null)

    val selectedArtists = MutableLiveData<Set<String>>(emptySet())
    val selectedGenres = MutableLiveData<Set<String>>(emptySet())
}
