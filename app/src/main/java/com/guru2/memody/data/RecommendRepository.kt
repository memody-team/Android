package com.guru2.memody.data

import com.example.memody.recommend.OnboardingAnswer
import com.example.memody.recommend.Track
import com.guru2.memody.R
//import com.guru2.memody.recommend.Track

object RecommendRepository {

    // 더미 트랙 데이터 (네 dummy_cover 사용)
    private val tracks = listOf(
        Track("KPop Demon", "Hunters/Soundtrack", R.drawable.dummy_cover_1, "K-Pop", "신남", "운동"),
        Track("Midnight Walk", "JENNIE", R.drawable.dummy_cover_2, "Pop", "잔잔", "산책"),
        Track("Study Mode", "Lo-Fi Cats", R.drawable.dummy_cover_3, "Lo-Fi", "집중", "공부"),
        Track("Rainy Day", "Blue Mood", R.drawable.dummy_cover_1, "R&B", "우울", "휴식"),
        Track("Drive Fast", "Neon City", R.drawable.dummy_cover_2, "EDM", "신남", "드라이브"),
        Track("Coffee Time", "Acoustic Day", R.drawable.dummy_cover_3, "Acoustic", "잔잔", "카페"),
    )

    fun getAllArtists(): List<String> =
        tracks.map { it.artist }.distinct().sorted()

    fun getAllGenres(): List<String> =
        tracks.map { it.genre }.distinct().sorted()

    fun recommend(answer: OnboardingAnswer): List<Track> {
        val moment = answer.moment
        val mood = answer.mood
        val artists = answer.artists.toSet()
        val genres = answer.genres.toSet()

        // 필터 우선순위: 아티스트/장르/순간/기분 매칭 점수로 정렬
        return tracks
            .map { t ->
                var score = 0
                if (moment != null && t.moment == moment) score += 2
                if (mood != null && t.mood == mood) score += 2
                if (artists.isNotEmpty() && t.artist in artists) score += 3
                if (genres.isNotEmpty() && t.genre in genres) score += 3
                t to score
            }
            .sortedByDescending { it.second }
            .map { it.first }
    }
}