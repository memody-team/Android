package com.example.memody.model

data class OtherUserPin(
    val id: String,
    val lat: Double,
    val lng: Double,
    val music: MusicInfo,
    val memo: String,
    val dateText: String,
    var liked: Boolean = false,
    var likeCount: Int = 0
)