package com.example.memody.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.model.RecentListUiItem
import com.example.memody.databinding.ItemRecentDateHeaderBinding
import com.example.memody.databinding.ItemRecentRowBinding

class RecentListAdapter(
    private val items: List<RecentListUiItem>,
    private val onClick: (RecentListUiItem.TrackItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_DATE = 0
        private const val TYPE_ROW = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is RecentListUiItem.DateHeader -> TYPE_DATE
            is RecentListUiItem.TrackItem -> TYPE_ROW
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {

            TYPE_DATE -> {
                val binding = ItemRecentDateHeaderBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                DateVH(binding)
            }

            else -> {
                val binding = ItemRecentRowBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                RowVH(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {

            is RecentListUiItem.DateHeader -> {
                (holder as DateVH).bind(item)
            }

            is RecentListUiItem.TrackItem -> {
                (holder as RowVH).bind(item)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    inner class DateVH(private val binding: ItemRecentDateHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RecentListUiItem.DateHeader) {
            binding.tvDate.text = item.date
        }
    }

    inner class RowVH(private val binding: ItemRecentRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RecentListUiItem.TrackItem) {
            binding.imgCover.setImageResource(item.coverResId)
            binding.tvSong.text = item.title
            binding.tvArtist.text = item.artist
            binding.tvTag.text = item.tag

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }
}