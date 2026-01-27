package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.recommend.ui.TrackItem
import com.guru2.memody.databinding.ItemTrackRowBinding

class TrackAdapter(
    // 화면 표시용 데이터만 전달받음
    private val items: List<TrackItem>
) : RecyclerView.Adapter<TrackAdapter.VH>() {

    inner class VH(val binding: ItemTrackRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemTrackRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        // 결과 리스트는 읽기 전용이라 바인딩만 수행
        holder.binding.tvTitle.text = item.title
        holder.binding.tvArtist.text = item.artist
        holder.binding.ivCover.setImageResource(item.imageResId)
    }

    override fun getItemCount(): Int = items.size
}