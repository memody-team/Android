package com.guru2.memody.recommend.ui

import androidx.lifecycle.ViewModel

class OnboardingViewModel : ViewModel() {

    // 선택값은 중복 없이 관리하고, 순서는 의미 없어서 Set 사용
    val selectedMoments = mutableSetOf<String>()

    val selectedMoods = mutableSetOf<String>()

    val selectedArtists = mutableSetOf<String>()

    val selectedGenres = mutableSetOf<String>()
}
