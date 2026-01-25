package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.recommend.ui.TrackItem
import com.guru2.memody.databinding.ItemResultTrackBinding
import kotlin.math.min

class ResultAdapter(
    private val items: List<TrackItem>,
    private val onClick: (TrackItem) -> Unit
) : RecyclerView.Adapter<ResultAdapter.VH>() {

    inner class VH(val binding: ItemResultTrackBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemResultTrackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        // 지금은 임시 로컬 이미지, 나중에 URL로 교체
        holder.binding.ivCover.setImageResource(item.imageResId)

        holder.binding.root.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = min(items.size, 12)
}
