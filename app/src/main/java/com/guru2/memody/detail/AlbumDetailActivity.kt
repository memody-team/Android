package com.guru2.memody.detail

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.adapter.AlbumTrackAdapter
import com.guru2.memody.databinding.ActivityAlbumDetailBinding
import com.guru2.memody.model.AlbumDetailDto
import com.guru2.memody.model.AlbumTrackDto
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class AlbumDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlbumDetailBinding
    var albumId :Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlbumDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        albumId = intent.getLongExtra("albumId", 0)

        loadAlbumDetail()
    }

    // 앨범 수록곡 보기 API 호출
    private fun loadAlbumDetail() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getAlbumDetail(albumId)
                if(response.isSuccessful){
                    updateUI(response.body()!!)
                }else {
                    Toast.makeText(this@AlbumDetailActivity, "정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("TrackDetail", "Error", e)
                Toast.makeText(this@AlbumDetailActivity, "네트워크 오류", Toast.LENGTH_SHORT).show()
            }

        }


    }

    // 어댑터 연결
    private fun updateUI(data: AlbumDetailDto) {
        binding.tvAlbumTitle.text = data.albumName
        binding.tvAlbumArtist.text = data.artistName

        Glide.with(this)
            .load(data.thumbnailUrl)
            .placeholder(R.drawable.img_album_art_placeholder)
            .error(android.R.color.darker_gray)
            .centerCrop()
            .into(binding.ivAlbumCover)

        // 리스트 연결
        binding.rvTracks.apply {
            layoutManager = LinearLayoutManager(this@AlbumDetailActivity)
            adapter = AlbumTrackAdapter(data.musicList)
        }
    }
}