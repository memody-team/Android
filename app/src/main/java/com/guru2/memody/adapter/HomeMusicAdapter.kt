package com.guru2.memody.adapter

import android.view.LayoutInflater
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

        // URL 이미지 로딩 (Coil)
        holder.binding.imgAlbum.load(item.thumbnailUrl) {
            placeholder(R.drawable.dummy_cover_1)
            error(R.drawable.dummy_cover_1)
            crossfade(true)
        }

        holder.binding.tvSongTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}
