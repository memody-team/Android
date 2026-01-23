package com.example.memody.model

sealed class RecentListUiItem {

    data class DateHeader(
        val date: String
    ) : RecentListUiItem()

    data class TrackItem(
        val title: String,
        val artist: String,
        val coverResId: Int,
        val tag: String
    ) : RecentListUiItem()
}