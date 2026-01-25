package com.guru2.memody.model

data class PinnedListDto(
    val pinnedDate: String,
    val musicList: List<PinnedMusicDto>
)
data class PinnedMusicDto(
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
    val region: String
)