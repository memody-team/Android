package com.guru2.memody.model

data class RecordDetailDto (
    val recordId : Long,
    val title : String,
    val artist : String,
    val content : String,
    val recordDate : String,
    val thumbnail : String,
    val imageUrls : List<String>,
    val spotifyUrl : String,
    val liked : Boolean,
    val likeCount : Int,
    val itunesUrl : String

)