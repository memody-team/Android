package com.guru2.memody.model

data class MyRecordResponseDto(
    val recordId : Long,
    val title: String,       // 노래 제목
    val artist: String,      // 가수
    val content: String,     // 리뷰/메모 내용
    val recordDate: String,  // 날짜 (2026-01-18)
    val thumbnail: String,   // 앨범 커버 이미지 URL
    val spotifyUrl: String,  // 스포티파이 링크
    val regionName: String,  // 지역명
    val itunesUrl: String    // 애플뮤직 링크
)