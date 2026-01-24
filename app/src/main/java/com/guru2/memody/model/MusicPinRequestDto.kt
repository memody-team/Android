package com.guru2.memody.model

data class MusicPinRequestDto(
    val musicId: Long,
    val latitude: Double,
    val longitude: Double,
    val content: String
)