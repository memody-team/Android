package com.guru2.memody.onboarding

data class ArtistItem(
    val id: String,          // 내부 id
    val name: String,        // 서버로 보낼 값 ("아이유", "ILLIT")
    val imageRes: Int? = null,  // 디자이너 이미지
    val imageUrl: String? = null // Spotify/서버 URL
)
