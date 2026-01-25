package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.databinding.ItemCommunityRecordBinding
import com.guru2.memody.model.CommunityResponseDto
import com.guru2.memody.model.RecordDetailDto

class UserRecordAdapter(private val items: List<CommunityResponseDto>) :
    RecyclerView.Adapter<UserRecordAdapter.RecordViewHolder>() {

    inner class RecordViewHolder(val binding: ItemCommunityRecordBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CommunityResponseDto) {
            binding.tvTitle.text = item.musicName
            binding.tvArtist.text = item.artistName
            binding.tvContent.text = item.content
            binding.tvDate.text = item.regionName
            binding.tvLikeCount.text = item.likeCount.toString()

            Glide.with(binding.root.context)
                .load(item.thumbnailUrl)
                .centerCrop()
                .into(binding.ivAlbumArt)

            // 버튼 클릭 리스너들...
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