package com.guru2.memody.recommend.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.R
import com.guru2.memody.databinding.ItemGenreCardBinding

class GenreAdapter(
    private val items: List<String>,
    // 장르는 이름(String) 기준으로 선택 상태를 관리한다
    private val selectedSet: MutableSet<String>,
    // 선택 결과는 외부(Fragment)에서 버튼 상태/다음 단계 제어에 사용된다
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

        // 장르 이미지는 현재 단계에서는 공통 이미지로 통일
        holder.binding.imgGenre.setImageResource(R.drawable.dummy_cover_1)

        // 선택 상태는 배경 리소스로만 표현
        holder.binding.cardRoot.setBackgroundResource(
            if (isSelected) R.drawable.bg_genre_card_selected
            else R.drawable.bg_genre_card
        )

        holder.binding.cardRoot.setOnClickListener {
            // 선택/해제는 Set 기준으로만 토글
            if (selectedSet.contains(genre)) selectedSet.remove(genre)
            else selectedSet.add(genre)

            // 해당 아이템만 갱신
            notifyItemChanged(position)
            onSelectionChanged(selectedSet)
        }
    }

    override fun getItemCount(): Int = items.size
}