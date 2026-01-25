package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemLibraryLikedBinding
import com.guru2.memody.model.MusicListResponseDto

class LikedMusicAdapter(
    private val items: List<MusicListResponseDto>,
    private val onRemoveClick: (MusicListResponseDto) -> Unit // 삭제 버튼 클릭 이벤트
) : RecyclerView.Adapter<LikedMusicAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemLibraryLikedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MusicListResponseDto) {
            binding.tvTitle.text = item.name
            binding.tvArtist.text = item.artist

            Glide.with(itemView.context)
                .load(item.thumbnailUrl)
                .placeholder(R.drawable.img_album_art_placeholder) // 플레이스홀더 없으면 R.color.darker_gray 등 사용
                .centerCrop()
                .into(binding.ivThumb)

            binding.btnRemove.setOnClickListener {
                onRemoveClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLibraryLikedBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}