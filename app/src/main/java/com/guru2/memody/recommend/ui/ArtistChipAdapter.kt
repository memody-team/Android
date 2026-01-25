package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.databinding.ItemArtistAddBinding
import com.guru2.memody.databinding.ItemArtistChipBinding

class ArtistChipAdapter(
    private val onAddClick: () -> Unit,
    private val onRemoveClick: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val artists = mutableListOf<String>()
    private var addCount = 2

    fun submit(list: List<String>) {
        artists.clear()
        artists.addAll(list)

        // 선택 0명 → + 2개 / 선택 있으면 + 1개
        addCount = if (artists.isEmpty()) 2 else 1

        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = artists.size + addCount

    override fun getItemViewType(position: Int): Int {
        return if (position < artists.size) VIEW_ARTIST else VIEW_ADD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_ARTIST) {
            ArtistVH(ItemArtistChipBinding.inflate(inflater, parent, false))
        } else {
            AddVH(ItemArtistAddBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ArtistVH) holder.bind(artists[position])
    }

    inner class ArtistVH(
        private val binding: ItemArtistChipBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(name: String) {
            binding.tvName.text = name
            binding.ivRemove.setOnClickListener { onRemoveClick(name) }
        }
    }

    inner class AddVH(
        binding: ItemArtistAddBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener { onAddClick() }
        }
    }

    companion object {
        private const val VIEW_ARTIST = 1
        private const val VIEW_ADD = 2
    }
}
