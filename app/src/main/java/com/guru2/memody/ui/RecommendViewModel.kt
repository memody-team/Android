package com.guru2.memody.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.guru2.memody.data.RecommendRepository
import com.example.memody.recommend.OnboardingAnswer
import com.example.memody.recommend.Track

class RecommendViewModel : ViewModel() {

    // 온보딩 단계에서 수집되는 답변을 하나의 객체로 관리
    private val _answer = MutableLiveData(OnboardingAnswer())
    val answer: LiveData<OnboardingAnswer> = _answer

    // 추천 결과는 별도 LiveData로 분리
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
        // 토글 방식으로 처리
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
        // 온보딩 입력이 모두 모인 시점에서만 추천을 실행
        val a = _answer.value ?: OnboardingAnswer()
        _result.value = RecommendRepository.recommend(a)
    }
}