package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.model.MusicInfo
import com.example.memody.databinding.ItemPinSearchRowBinding

class MusicSearchAdapter(
    private val items: List<MusicInfo>,
    private val onClick: (MusicInfo) -> Unit
) : RecyclerView.Adapter<MusicSearchAdapter.VH>() {

    inner class VH(val binding: ItemPinSearchRowBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: MusicInfo) {
            binding.tvTitle.text = item.title
            binding.tvArtist.text = item.artist

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPinSearchRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
