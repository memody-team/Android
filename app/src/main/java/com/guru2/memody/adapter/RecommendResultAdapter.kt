package com.guru2.memody.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.imageview.ShapeableImageView
import com.guru2.memody.R
import com.guru2.memody.recommend.ui.ResultTrackItem

class RecommendResultAdapter(
    private val items: List<ResultTrackItem>,
    private val onItemClick: (ResultTrackItem) -> Unit
) : RecyclerView.Adapter<RecommendResultAdapter.VH>() {

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivCover: ShapeableImageView = itemView.findViewById(R.id.ivCover)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvArtist: TextView = itemView.findViewById(R.id.tvArtist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_result_track, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.ivCover.load(item.thumbnailUrl) {
            placeholder(R.drawable.dummy_cover_1)
            error(R.drawable.dummy_cover_1)
            crossfade(true)
        }

        holder.tvTitle.text = item.title
        holder.tvArtist.text = item.artist

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
