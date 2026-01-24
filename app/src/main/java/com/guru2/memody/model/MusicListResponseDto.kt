package com.guru2.memody.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class MusicListResponseDto (
    val musicId : Long,
    val name : String,
    val artist : String,
    val thumbnailUrl : String
) : Parcelable

