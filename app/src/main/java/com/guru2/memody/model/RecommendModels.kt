package com.example.memody.recommend

data class Track(
    val title: String,
    val artist: String,
    val coverResId: Int,
    val genre: String,
    val mood: String,
    val moment: String
)

data class OnboardingAnswer(
    var moment: String? = null,
    var mood: String? = null,
    var artists: MutableList<String> = mutableListOf(),
    var genres: MutableList<String> = mutableListOf()
)
