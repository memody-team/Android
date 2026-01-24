package com.guru2.memody.model

data class CommunityDto(
    val userId: Long,
    val nickname: String,
    val userProfileUrl: String?,
    val records: List<CommunityResponseDto>
)