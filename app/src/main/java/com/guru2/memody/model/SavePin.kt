package com.guru2.memody.model

data class SavedPin(
    val lat: Double,
    val lng: Double,
    val music: MusicInfo? = null,
    val photoUri: String? = null
)
