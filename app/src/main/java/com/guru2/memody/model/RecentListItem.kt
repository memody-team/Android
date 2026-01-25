package com.guru2.memody.model

sealed class RecentListItem {

    data class DateHeader(
        val date: String
    ) : RecentListItem()

    data class MusicItem(
        val title: String,
        val artist: String,
        val thumbnailUrl: String,
        val region: String
    ) : RecentListItem()
}