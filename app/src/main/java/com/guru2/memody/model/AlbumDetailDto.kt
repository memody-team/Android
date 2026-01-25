package com.guru2.memody.model

data class AlbumDetailDto(
    val albumName: String,
    val artistName: String,
    val thumbnailUrl: String,
    val musicList: List<AlbumTrackDto>
)

data class AlbumTrackDto(
    val musicId: Long,
    val name: String,
    val artist: String,
    val thumbnailUrl: String
)