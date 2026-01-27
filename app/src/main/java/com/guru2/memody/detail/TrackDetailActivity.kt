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

        // 음악 id가 없을 때 토스트 메시지 출력
        if (musicId == 0L) {
            Toast.makeText(this, "잘못된 접근입니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initListeners()
        fetchMusicDetail()
    }

    // 버튼 리스너
    private fun initListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLike.setOnClickListener {
            toggleLike()
        }
    }

    // rest api 요청 메서드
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

    // 음악 정보 수신 후 화면 업데이트 메서드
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

    // 음악 좋아요 토글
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

    // 좋아요 누를 시 이미지 변경 메서드
    private fun updateLikeIconUI() {
        val iconRes = if (isLiked) R.drawable.ic_fill else R.drawable.ic_unfill

         binding.musicDetailLike.setImageResource(iconRes)

    }

    // 외부 링크 (스포티파이, 애플 뮤직) 연결 메서드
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