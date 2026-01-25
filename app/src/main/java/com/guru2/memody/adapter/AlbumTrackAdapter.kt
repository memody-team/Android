package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemAlbumTrackBinding
import com.guru2.memody.model.AlbumTrackDto

class AlbumTrackAdapter(
    private val items: List<AlbumTrackDto>
) : RecyclerView.Adapter<AlbumTrackAdapter.TrackViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemAlbumTrackBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class TrackViewHolder(private val binding: ItemAlbumTrackBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AlbumTrackDto) {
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