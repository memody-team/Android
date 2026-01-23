package com.example.memody.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pins")
data class PinEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,

    val ownerUserId: String,
    val ownerName: String,

    val lat: Double,
    val lng: Double,
    val createdAt: Long,

    val trackTitle: String,
    val artistName: String,
    val albumCoverResName: String,

    val memo: String,
    val placePhotoUri: String?,

    val likeCount: Int = 0,
    val isLikedByMe: Boolean = false
)
