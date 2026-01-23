package com.example.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.memody.databinding.ItemChoiceChipBinding

class TrackAdapter(
    private val items: List<String>,
    private val selectedSet: MutableSet<String>
) : RecyclerView.Adapter<TrackAdapter.VH>() {

    inner class VH(val binding: ItemChoiceChipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChoiceChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val text = items[position]

        holder.binding.tvChip.text = text

        // ⭐ 핵심: 선택 상태 반영 -> selector가 작동함
        val isSelected = selectedSet.contains(text)
        holder.binding.tvChip.isSelected = isSelected

        holder.binding.tvChip.setOnClickListener {
            if (selectedSet.contains(text)) {
                selectedSet.remove(text)
            } else {
                selectedSet.add(text)
            }
            notifyItemChanged(position) // UI 갱신
        }
    }

    override fun getItemCount(): Int = items.size
}
