package com.example.memody.model

import java.io.Serializable

data class MusicInfo(
    val musicId: String,
    val title: String,
    val artist: String,
    val albumImageUrl: String? = null
) : Serializable
