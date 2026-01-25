package com.guru2.memody.model

data class RecordPinResponseDto (
    val recordId : Long,
    val thumbnailUrl : String,
    val latitude : Double,
    val longitude : Double
)