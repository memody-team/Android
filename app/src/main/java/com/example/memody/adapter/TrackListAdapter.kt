package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.model.TrackItem
import com.example.memody.databinding.ItemRecentRowBinding

class TrackListAdapter(
    private val items: List<TrackItem>,
    private val onClick: (TrackItem) -> Unit
) : RecyclerView.Adapter<TrackListAdapter.VH>() {

    inner class VH(val binding: ItemRecentRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRecentRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.binding.imgCover.setImageResource(item.coverResId)
        holder.binding.tvSong.text = item.title
        holder.binding.tvArtist.text = item.artist

        // 날짜 화면에서만 쓰던 tag는 여기서는 숨김 처리
        holder.binding.tvTag.text = ""
        holder.binding.tvTag.visibility = View.GONE

        holder.binding.root.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}