package com.guru2.memody.recommend.ui

import androidx.lifecycle.ViewModel

class RecommendFlowViewModel : ViewModel() {

    var moment: String? = null
        private set

    var mood: String? = null
        private set

    private val _artistNames = linkedSetOf<String>()
    val artistNames: List<String> get() = _artistNames.toList()

    private val _genreNames = linkedSetOf<String>()
    val genreNames: List<String> get() = _genreNames.toList()

    fun setMoment(value: String) {
        moment = value
    }

    fun setMood(value: String) {
        mood = value
    }

    fun setArtists(values: List<String>) {
        _artistNames.clear()
        _artistNames.addAll(values)
    }

    fun setGenres(values: List<String>) {
        _genreNames.clear()
        _genreNames.addAll(values)
    }

    fun clearAll() {
        moment = null
        mood = null
        _artistNames.clear()
        _genreNames.clear()
    }
}
