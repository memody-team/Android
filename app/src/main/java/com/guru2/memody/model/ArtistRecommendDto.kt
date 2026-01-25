package com.guru2.memody.model

data class ArtistRecommendDto(
    val artistName: String,
    val musicList: List<ArtistMusicDto>
)
data class ArtistMusicDto(
    val musicId: Long,
    val name: String,
    val artist: String,
    val thumbnailUrl: String
)