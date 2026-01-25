package com.guru2.memody.model

data class MusicDetailDto(
    val thumbnailUrl: String,
    val title: String,
    val artistName: String,
    val appleMusicUrl: String?,
    val spotifyMusicUrl: String?,
    val liked: Boolean,
    val record: List<RecordDto>?
)

data class RecordDto(
    val userName: String,
    val regionName: String,
    val content: String,
    val creationDate: String
)