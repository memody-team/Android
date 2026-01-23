package com.example.memody.model

data class MusicItem(
    val title: String,
    val artist: String,
    val coverResId: Int,
    val location: String? = null
)
