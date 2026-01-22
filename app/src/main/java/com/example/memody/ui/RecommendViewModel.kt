package com.example.memody.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.memody.data.RecommendRepository
import com.example.memody.recommend.OnboardingAnswer
import com.example.memody.recommend.Track

class RecommendViewModel : ViewModel() {

    private val _answer = MutableLiveData(OnboardingAnswer())
    val answer: LiveData<OnboardingAnswer> = _answer

    private val _result = MutableLiveData<List<Track>>(emptyList())
    val result: LiveData<List<Track>> = _result

    fun setMoment(value: String) {
        val a = _answer.value ?: OnboardingAnswer()
        a.moment = value
        _answer.value = a
    }

    fun setMood(value: String) {
        val a = _answer.value ?: OnboardingAnswer()
        a.mood = value
        _answer.value = a
    }

    fun toggleArtist(name: String) {
        val a = _answer.value ?: OnboardingAnswer()
        if (a.artists.contains(name)) a.artists.remove(name) else a.artists.add(name)
        _answer.value = a
    }

    fun toggleGenre(name: String) {
        val a = _answer.value ?: OnboardingAnswer()
        if (a.genres.contains(name)) a.genres.remove(name) else a.genres.add(name)
        _answer.value = a
    }

    fun runRecommend() {
        val a = _answer.value ?: OnboardingAnswer()
        _result.value = RecommendRepository.recommend(a)
    }
}