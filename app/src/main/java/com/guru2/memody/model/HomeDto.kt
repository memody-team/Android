package com.guru2.memody.model

data class HomeDto(
    val todayRecommends: List<HomeMusicDto>,
    val savedMusic: List<SavedMusicDto>,
    val albumRecommends: List<HomeMusicDto>,
    val artistName: String,
    val artistRecommends: List<HomeMusicDto>
)

data class HomeMusicDto(
    val musicId: Int,
    val thumbnailUrl: String,
    val title: String,
    val artist: String
)

data class SavedMusicDto(
    val musicId: Int,
    val thumbnailUrl: String,
    val title: String,
    val artist: String,
    val region: String
)