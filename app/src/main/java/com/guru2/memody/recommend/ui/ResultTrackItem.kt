package com.guru2.memody.recommend.ui

// 추천 결과 화면에서 사용하는 UI 전용 모델
data class ResultTrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String
)
