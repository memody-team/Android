package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemRecentHeaderBinding
import com.guru2.memody.databinding.ItemRecentMusicBinding
import com.guru2.memody.model.RecentListItem

class RecentMusicAdapter(
    private val items: List<RecentListItem>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is RecentListItem.DateHeader -> TYPE_HEADER
            is RecentListItem.MusicItem -> TYPE_ITEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> {
                val binding = ItemRecentHeaderBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding)
            }
            else -> {
                val binding = ItemRecentMusicBinding.inflate(inflater, parent, false)
                MusicViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is RecentListItem.DateHeader -> (holder as HeaderViewHolder).bind(item)
            is RecentListItem.MusicItem -> (holder as MusicViewHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    inner class HeaderViewHolder(private val binding: ItemRecentHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RecentListItem.DateHeader) {
            binding.tvDateHeader.text = item.date
        }
    }

    inner class MusicViewHolder(private val binding: ItemRecentMusicBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RecentListItem.MusicItem) {
            binding.tvTitle.text = item.title
            binding.tvArtist.text = item.artist
            binding.tvRegion.text = item.region

            Glide.with(itemView.context)
                .load(item.thumbnailUrl)
                .placeholder(R.drawable.img_album_art_placeholder)
                .error(android.R.color.darker_gray)
                .centerCrop()
                .into(binding.ivThumb)

        }
    }
}