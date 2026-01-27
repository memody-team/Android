package com.guru2.memody.detail

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.guru2.memody.adapter.RecentMusicAdapter
import com.guru2.memody.databinding.ActivityRecentMusicBinding
import com.guru2.memody.model.PinnedListDto
import com.guru2.memody.model.PinnedMusicDto
import com.guru2.memody.model.RecentListItem
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecentMusicActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecentMusicBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecentMusicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 뒤로가기 버튼 클릭 시 화면 종료
        binding.btnBack.setOnClickListener { finish() }


        // 화면 진입 시 데이터 로드
        fetchRecentMusic()
    }

    // 최근 저장한 곡 API 호출
    private fun fetchRecentMusic() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val response = RetrofitClient.instance.getPinnedMusics()

                if(response.isSuccessful){
                    val data = response.body()
                    val displayList = mapDtoToDisplayItem(dtos = data ?: emptyList())
                    setupRecyclerView(displayList)
                }


            } catch (e: Exception) {
                Toast.makeText(this@RecentMusicActivity, "오류 발생", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 변환된 데이터를 리스트 어댑터에 연결
    private fun setupRecyclerView(items: List<RecentListItem>) {
        binding.rvRecentMusic.apply {
            layoutManager = LinearLayoutManager(this@RecentMusicActivity)
            adapter = RecentMusicAdapter(items)
        }
    }

    // 서버에서 받은 '날짜별 그룹 데이터(Nested)'를 RecyclerView에서 보여줄 '일자형 리스트(Flat)'로 변환
    private fun mapDtoToDisplayItem(dtos: List<PinnedListDto>): List<RecentListItem> {
        val result = mutableListOf<RecentListItem>()

        for (group in dtos) {
            // 날짜 헤더 추가
            result.add(RecentListItem.DateHeader(group.pinnedDate))

            // 해당 날짜의 음악 리스트 추가
            for (music in group.musicList) {
                result.add(
                    RecentListItem.MusicItem(
                        title = music.title,
                        artist = music.artist,
                        thumbnailUrl = music.thumbnailUrl,
                        region = music.region
                    )
                )
            }
        }
        return result
    }
}