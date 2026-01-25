package com.guru2.memody.model

data class HomeDto(
    val todayRecommends: List<HomeMusicDto> = emptyList(),
    val savedMusic: List<SavedMusicDto> = emptyList(),
    val albumRecommends: List<HomeMusicDto> = emptyList(),
    val artistName: String = "",
    val artistRecommends: List<HomeMusicDto> = emptyList()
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
