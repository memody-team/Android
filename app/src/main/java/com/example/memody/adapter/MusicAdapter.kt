package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.model.MusicItem
import com.example.memody.databinding.ItemMusicCardBinding

class MusicAdapter(
    private val items: List<MusicItem>,
    private val onClick: (MusicItem) -> Unit
) : RecyclerView.Adapter<MusicAdapter.MusicViewHolder>() {

    inner class MusicViewHolder(private val binding: ItemMusicCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MusicItem) {
            binding.tvTitle.text = item.title
            binding.tvArtist.text = item.artist
            binding.imgCover.setImageResource(item.coverResId)


            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MusicViewHolder {
        val binding = ItemMusicCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MusicViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MusicViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}