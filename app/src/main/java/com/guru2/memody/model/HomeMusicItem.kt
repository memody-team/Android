package com.guru2.memody.model

data class HomeMusicItem(
    val musicId: Long,
    val title: String,
    val artist: String,
    val thumbnailUrl: String,
    val region: String? = null // savedMusic에만 있음(없으면 null)
)
