package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.model.HomeMusicItem
import com.example.memody.databinding.ItemHomeMusicBinding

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

        holder.binding.imgAlbum.setImageResource(item.coverResId)
        holder.binding.tvSongTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}