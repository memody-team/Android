package com.example.memody.model

import android.net.Uri
import java.io.Serializable

data class PlacePin(
    val lat: Double,
    val lng: Double,
    val music: MusicInfo?,
    val memo: String = "",
    val photoUris: List<Uri> = emptyList(), // ✅ coverUri 대신 이걸로 통일
    val isMine: Boolean = true,            // ✅ 내 핀 / 다른유저 핀 구분
    var likeCount: Int = 9999,             // ✅ 좋아요 수
    var isLiked: Boolean = false,          // ✅ 좋아요 클릭 상태
    val userName: String = "이"            // ✅ 다른유저 표시용
) : Serializable