package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.View // ★ View import 필수
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemHomeMusicBinding
import com.guru2.memody.model.HomeMusicItem

class HomeMusicAdapter(
    private val items: List<HomeMusicItem>,
    private val onItemClick: (HomeMusicItem) -> Unit
) : RecyclerView.Adapter<HomeMusicAdapter.VH>() {

    inner class VH(val binding: ItemHomeMusicBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHomeMusicBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.binding.imgAlbum.load(item.thumbnailUrl) {
            placeholder(R.drawable.dummy_cover_1)
            error(R.drawable.dummy_cover_1)
            crossfade(true)
        }

        holder.binding.tvSongTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        if (item.region.isNullOrEmpty()) {
            holder.binding.tvLocation.visibility = View.GONE
        } else {
            holder.binding.tvLocation.visibility = View.VISIBLE
            holder.binding.tvLocation.text = item.region
        }

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}