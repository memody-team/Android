package com.example.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.R
import com.example.memody.databinding.ItemGenreCardBinding

class GenreAdapter(
    private val items: List<String>,
    private val selectedSet: MutableSet<String>,
    private val onSelectionChanged: (Set<String>) -> Unit
) : RecyclerView.Adapter<GenreAdapter.VH>() {

    inner class VH(val binding: ItemGenreCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemGenreCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val genre = items[position]
        val isSelected = selectedSet.contains(genre)

        holder.binding.tvGenre.text = genre

        // 이미지 통일
        holder.binding.imgGenre.setImageResource(R.drawable.dummy_cover_1)

        // 선택 UI (핑크 테두리)
        holder.binding.cardRoot.setBackgroundResource(
            if (isSelected) R.drawable.bg_genre_card_selected
            else R.drawable.bg_genre_card
        )

        holder.binding.cardRoot.setOnClickListener {
            if (selectedSet.contains(genre)) selectedSet.remove(genre)
            else selectedSet.add(genre)

            notifyItemChanged(position)
            onSelectionChanged(selectedSet)
        }
    }

    override fun getItemCount(): Int = items.size
}
