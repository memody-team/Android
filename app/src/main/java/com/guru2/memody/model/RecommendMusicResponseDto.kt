package com.guru2.memody.model

data class RecommendMusicResponseDto(
    val musicId: Long,
    val name: String,
    val artist: String,
    val thumbnailUrl: String
)