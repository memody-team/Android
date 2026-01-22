package com.guru2.memody.onboarding

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class OnboardingViewModel : ViewModel() {
    val nickname = MutableLiveData("")
    val region = MutableLiveData<Region?>(null)

    val selectedArtists = MutableLiveData<Set<String>>(emptySet())
    val selectedGenres = MutableLiveData<Set<String>>(emptySet())
}
