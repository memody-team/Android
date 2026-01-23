package com.example.memody.recommend.ui

import androidx.lifecycle.ViewModel

class OnboardingViewModel : ViewModel() {

    // Moment(순간)
    val selectedMoments = mutableSetOf<String>()

    // Mood(기분)
    val selectedMoods = mutableSetOf<String>()

    // Artist(아티스트)
    val selectedArtists = mutableSetOf<String>()

    // Genre(장르)
    val selectedGenres = mutableSetOf<String>()
}
