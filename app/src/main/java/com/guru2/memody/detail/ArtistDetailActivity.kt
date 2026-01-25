package com.guru2.memody.detail

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.guru2.memody.adapter.ArtistTrackAdapter
import com.guru2.memody.databinding.ActivityArtistDetailBinding
import com.guru2.memody.model.ArtistRecommendDto
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class ArtistDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArtistDetailBinding
    private var currentArtistId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArtistDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.btnBack.setOnClickListener { finish() }

        loadArtistDetail()

    }

    private fun loadArtistDetail() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getArtistToday()

                if (response.isSuccessful) {
                    response.body()?.let { updateUI(it) }
                } else {
                    Toast.makeText(this@ArtistDetailActivity, "정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("ArtistDetail", "Error", e)
                Toast.makeText(this@ArtistDetailActivity, "네트워크 오류", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUI(data: ArtistRecommendDto) {
        binding.tvHeaderTitle.text = data.artistName

        binding.rvArtistTracks.apply {
            layoutManager = LinearLayoutManager(this@ArtistDetailActivity)
            adapter = ArtistTrackAdapter(data.musicList)
        }
    }
}