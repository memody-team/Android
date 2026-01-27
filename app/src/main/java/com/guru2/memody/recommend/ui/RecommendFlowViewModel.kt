package com.guru2.memody.recommend.ui

import androidx.lifecycle.ViewModel

class RecommendFlowViewModel : ViewModel() {

    // 추천 플로우에서 선택된 순간/기분 값
    // 외부에서는 setter로만 변경되게 제한
    var moment: String? = null
        private set

    var mood: String? = null
        private set

    // 아티스트/장르는 중복 없이 관리, 선택 순서는 유지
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

    // 추천 플로우 재시작 시 전체 상태 초기화
    fun clearAll() {
        moment = null
        mood = null
        _artistNames.clear()
        _genreNames.clear()
    }
}
