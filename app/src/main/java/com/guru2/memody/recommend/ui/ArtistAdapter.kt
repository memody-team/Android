package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemArtistRowBinding

class ArtistAdapter(
    private val items: List<String>,
    private val selectedSet: MutableSet<String>,
    private val onSelectionChanged: (Set<String>) -> Unit
) : RecyclerView.Adapter<ArtistAdapter.VH>() {

    inner class VH(val binding: ItemArtistRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemArtistRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val name = items[position]
        val isSelected = selectedSet.contains(name)

        holder.binding.tvName.text = name

        // 여기서 box 대신 itemRoot에 배경 적용
        holder.binding.itemRoot.setBackgroundResource(
            if (isSelected) R.drawable.bg_artist_check_box_selected
            else R.drawable.bg_artist_check_box
        )

        holder.binding.itemRoot.setOnClickListener {
            if (selectedSet.contains(name)) selectedSet.remove(name)
            else selectedSet.add(name)

            notifyItemChanged(position)
            onSelectionChanged(selectedSet)
        }
    }

    override fun getItemCount(): Int = items.size
}
