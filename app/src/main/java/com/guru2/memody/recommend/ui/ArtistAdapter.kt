package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemArtistRowBinding

class ArtistAdapter(
    private val items: List<String>,
    // 선택 상태는 외부에서 관리, Adapter는 UI 반영만 담당
    private val selectedSet: MutableSet<String>,
    // 선택 변경 시 상위에서 다음 동작을 결정하도록 콜백으로 전달
    private val onSelectionChanged: (Set<String>) -> Unit
) : RecyclerView.Adapter<ArtistAdapter.VH>() {

    inner class VH(val binding: ItemArtistRowBinding) :
        RecyclerView.ViewHolder(binding.root)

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

        // 선택 상태에 따라 배경만 변경
        holder.binding.itemRoot.setBackgroundResource(
            if (isSelected) R.drawable.bg_artist_check_box_selected
            else R.drawable.bg_artist_check_box
        )

        holder.binding.itemRoot.setOnClickListener {
            // 클릭 시 선택 상태 토글
            if (selectedSet.contains(name)) selectedSet.remove(name)
            else selectedSet.add(name)

            // 전체 갱신 대신 해당 아이템만 갱신
            notifyItemChanged(position)

            // 변경된 선택 상태를 상위로 전달
            onSelectionChanged(selectedSet)
        }
    }

    override fun getItemCount(): Int = items.size
}