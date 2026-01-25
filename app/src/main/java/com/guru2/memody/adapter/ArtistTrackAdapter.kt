package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemArtistTrackBinding
import com.guru2.memody.model.ArtistMusicDto

class ArtistTrackAdapter(
    private val items: List<ArtistMusicDto>
) : RecyclerView.Adapter<ArtistTrackAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemArtistTrackBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemArtistTrackBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ArtistMusicDto) {
            binding.tvTitle.text = item.name
            binding.tvArtist.text = item.artist

            Glide.with(itemView.context)
                .load(item.thumbnailUrl)
                .placeholder(R.drawable.img_album_art_placeholder)
                .error(android.R.color.darker_gray)
                .centerCrop()
                .into(binding.ivThumb)
        }
    }
}