package com.example.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.databinding.ItemArtistRowBinding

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

        // ⭐ 선택 상태 UI 반영
        holder.binding.root.isSelected = isSelected
        holder.binding.box.setBackgroundResource(
            if (isSelected) com.example.memody.R.drawable.bg_artist_check_box_selected
            else com.example.memody.R.drawable.bg_artist_check_box
        )

        holder.binding.root.setOnClickListener {
            if (selectedSet.contains(name)) selectedSet.remove(name)
            else selectedSet.add(name)

            notifyItemChanged(position)
            onSelectionChanged(selectedSet)
        }
    }

    override fun getItemCount(): Int = items.size
}
