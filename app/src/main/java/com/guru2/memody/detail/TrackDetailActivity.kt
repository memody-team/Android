package com.guru2.memody.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.adapter.PinUserAdapter
import com.guru2.memody.databinding.ActivityTrackDetailBinding // ★ 바인딩 이름 확인!
import com.guru2.memody.model.MusicDetailDto
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class TrackDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrackDetailBinding

    private var musicId: Long = 0L
    private var isLiked: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTrackDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        musicId = intent.getLongExtra("musicId", 0)

        if (musicId == 0L) {
            Toast.makeText(this, "잘못된 접근입니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initListeners()
        fetchMusicDetail()
    }

    private fun initListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLike.setOnClickListener {
            toggleLike()
        }
    }

    private fun fetchMusicDetail() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMusicDetail(musicId)

                if (response.isSuccessful && response.body() != null) {
                    updateUI(response.body()!!)
                } else {
                    Toast.makeText(this@TrackDetailActivity, "정보를 불러오지 못했습니다.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("TrackDetail", "Error", e)
                Toast.makeText(this@TrackDetailActivity, "네트워크 오류", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUI(data: MusicDetailDto) {
        binding.tvTitle.text = data.title

        binding.tvArtist.text = data.artistName

        Glide.with(this)
            .load(data.thumbnailUrl)
            .placeholder(R.drawable.img_album_art_placeholder)
            .error(R.color.bg_dark)
            .centerCrop()
            .into(binding.ivAlbumArt)

        isLiked = data.liked
        updateLikeIconUI()

        binding.btnSpotify.setOnClickListener { openUrl(data.spotifyMusicUrl) }
        binding.btnAppleMusic.setOnClickListener { openUrl(data.appleMusicUrl) }

        val recordList = data.record ?: emptyList()

        binding.rvPinUsers.apply {
            layoutManager = LinearLayoutManager(this@TrackDetailActivity)
            adapter = PinUserAdapter(recordList)
        }
    }

    private fun toggleLike() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.likeMusic(musicId)

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    isLiked = result.like
                    updateLikeIconUI()

                    val msg = if (isLiked) "좋아요를 남겼습니다." else "좋아요 취소"
                    Toast.makeText(this@TrackDetailActivity, msg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TrackDetailActivity, "통신 실패", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateLikeIconUI() {
        val iconRes = if (isLiked) R.drawable.ic_fill else R.drawable.ic_unfill

         binding.musicDetailLike.setImageResource(iconRes)

    }

    private fun openUrl(url: String?) {
        if (!url.isNullOrBlank()) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Toast.makeText(this, "링크를 열 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "링크 정보가 없습니다.", Toast.LENGTH_SHORT).show()
        }
    }
}