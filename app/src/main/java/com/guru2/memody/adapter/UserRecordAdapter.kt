package com.guru2.memody.adapter

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemCommunityRecordBinding
import com.guru2.memody.model.CommunityResponseDto
import com.guru2.memody.model.RecordDetailDto
import com.guru2.memody.network.RetrofitClient
import kotlinx.coroutines.launch

class UserRecordAdapter(private val items: List<CommunityResponseDto>) :
    RecyclerView.Adapter<UserRecordAdapter.RecordViewHolder>() {

    inner class RecordViewHolder(val binding: ItemCommunityRecordBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CommunityResponseDto) {
            binding.tvTitle.text = item.musicName
            binding.tvArtist.text = item.artistName
            binding.tvContent.text = item.content
            binding.tvDate.text = item.recordDate + " · " + item.regionName.split(" ").drop(1).joinToString(" ")
            binding.tvLikeCount.text = item.likeCount.toString()

            fun updateLikeUI(isLiked: Boolean) {

                if (isLiked) {
                    binding.btnLike.setBackgroundResource(R.drawable.bg_btn_pink)
                    binding.ivLikeIcon.setColorFilter(Color.WHITE)
                } else {
                    binding.btnLike.setBackgroundResource(R.drawable.bg_tag_gray)
                    binding.ivLikeIcon.setColorFilter(Color.WHITE)
                }
            }

            updateLikeUI(item.isLiked)

            Glide.with(binding.root.context)
                .load(item.thumbnailUrl)
                .centerCrop()
                .into(binding.ivAlbumArt)

            binding.btnSpotify.setOnClickListener {
                Toast.makeText(it.context, "스포티파이로 이동합니다.", Toast.LENGTH_SHORT).show()
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.spotifyUrl))
                it.context.startActivity(intent)
            }

            binding.btnAppleMusic.setOnClickListener {
                Toast.makeText(it.context, "애플 뮤직으로 이동합니다.", Toast.LENGTH_SHORT).show()
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.appleMusicUrl))
                it.context.startActivity(intent)
            }

            binding.btnLike.setOnClickListener { view ->

                (view.context as? androidx.lifecycle.LifecycleOwner)?.lifecycleScope?.launch {
                    try {
                        val response = RetrofitClient.instance.likeRecord(item.recordId)

                        if (response.isSuccessful) {
                            val likeData = response.body()
                            if (likeData != null) {
                                updateLikeUI(likeData.like)

                                val msg = if (likeData.like) "좋아요! ❤️" else "좋아요 취소"
                                binding.tvLikeCount.text = likeData.likeCount.toString()

                                Toast.makeText(view.context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(view.context, "다시 시도해주세요.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val binding = ItemCommunityRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}