package com.guru2.memody.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RecordPinResponseDto (
    val recordId : Long,
    val thumbnailUrl : String,
    val latitude : Double,
    val longitude : Double
) : Parcelable