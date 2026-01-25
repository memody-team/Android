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

        binding.btnBack.setOnClickListener { finish() }

        fetchRecentMusic()
    }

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

    private fun setupRecyclerView(items: List<RecentListItem>) {
        binding.rvRecentMusic.apply {
            layoutManager = LinearLayoutManager(this@RecentMusicActivity)
            adapter = RecentMusicAdapter(items)
        }
    }

    private fun mapDtoToDisplayItem(dtos: List<PinnedListDto>): List<RecentListItem> {
        val result = mutableListOf<RecentListItem>()

        for (group in dtos) {
            result.add(RecentListItem.DateHeader(group.pinnedDate))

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