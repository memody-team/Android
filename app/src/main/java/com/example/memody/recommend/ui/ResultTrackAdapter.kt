package com.example.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.databinding.ItemTrackResultBinding
import com.example.memody.recommend.TrackItem

class ResultTrackAdapter(
    private val items: List<TrackItem>
) : RecyclerView.Adapter<ResultTrackAdapter.VH>() {

    inner class VH(val binding: ItemTrackResultBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemTrackResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        // ✅ 여기 수정: imageResId로 맞추기
        holder.binding.imgCover.setImageResource(item.imageResId)
        holder.binding.tvTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        holder.binding.btnPlay.setOnClickListener {
            // TODO: 재생 기능 연결
        }
    }

    override fun getItemCount(): Int = items.size
}
