package com.guru2.memody.model

data class RecommendRequest(
    val moment: String,
    val mood: String,
    val artistNames: List<String>,
    val genreNames: List<String>
)