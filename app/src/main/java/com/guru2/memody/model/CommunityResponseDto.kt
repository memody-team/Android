package com.guru2.memody.model

data class CommunityResponseDto (
    val recordId: Long,
    val userName : String,
    val musicName : String,
    val artistName : String,
    val content : String,
    val regionName : String,
    val thumbnailUrl : String,
    val appleMusicUrl : String,
    val spotifyUrl : String,
    val recordDate : String,
    val likeCount : Int,
    val isLiked : Boolean
)