package com.guru2.memody.onboarding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.guru2.memody.R

/**
 * 온보딩 화면에서 아티스트 선택을 위한 그리드 어댑터
 * @param onSelectionChanged 선택된 아이템 개수 변경 시 콜백
 */
class ArtistGridAdapter(
    private val onSelectionChanged: (selectedCount: Int) -> Unit
) : RecyclerView.Adapter<ArtistGridAdapter.VH>() {

    private val items = mutableListOf<ArtistItem>()
    private val selectedIds = linkedSetOf<String>()

    /**
     * 새로운 아티스트 리스트를 설정하고 상태를 초기화
     */
    fun submit(list: List<ArtistItem>) {
        items.clear()
        items.addAll(list)
        selectedIds.clear()
        notifyDataSetChanged()
        onSelectionChanged(selectedIds.size)
    }

    /**
     * 선택된 아티스트들의 고유 ID를 쉼표로 구분하여 반환
     */
    fun getSelectedIdsCsv(): String = selectedIds.joinToString(",")

    /**
     * 선택된 아티스트들의 이름을 공백 없이(예: TaylorSwift) 쉼표로 구분하여 반환
     * 백엔드 요구사항: 이름 내 모든 공백 제거
     */
    fun getSelectedNamesCsv(): String {
        val selectedSet = selectedIds.toSet()
        return items.filter { selectedSet.contains(it.id) }
            .joinToString(",") { it.name.replace(" ", "") }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_select_grid, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.bind(item, selectedIds.contains(item.id))
    }

    override fun getItemCount(): Int = items.size

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivArtist = itemView.findViewById<ImageView>(R.id.iv)
        private val tvArtistName = itemView.findViewById<TextView>(R.id.tvTitle)
        private val viewSelectionBorder = itemView.findViewById<View>(R.id.viewBorder)

        fun bind(item: ArtistItem, isSelected: Boolean) {
            tvArtistName.text = item.name

            // 아티스트 이미지 로딩 로직 (URL 우선, 없을 시 Resource 사용)
            when {
                !item.imageUrl.isNullOrBlank() -> {
                    ivArtist.load(item.imageUrl) {
                        crossfade(true)
                        placeholder(R.drawable.bg_tile_image_clip)
                        error(R.drawable.bg_tile_image_clip)
                    }
                }
                item.imageRes != null -> {
                    ivArtist.setImageResource(item.imageRes)
                }
                else -> {
                    ivArtist.setImageResource(R.drawable.bg_tile_image_clip)
                }
            }

            // 선택 상태에 따른 UI 업데이트
            updateSelectionUI(isSelected)

            // 아이템 클릭 시 선택 상태 토글
            itemView.setOnClickListener {
                val currentId = item.id
                val wasSelected = selectedIds.contains(currentId)

                if (wasSelected) {
                    selectedIds.remove(currentId)
                } else {
                    selectedIds.add(currentId)
                }

                // 즉각적인 UI 반영을 위해 상태값 직접 전달
                updateSelectionUI(!wasSelected)
                onSelectionChanged(selectedIds.size)
            }
        }

        private fun updateSelectionUI(selected: Boolean) {
            viewSelectionBorder.visibility = if (selected) View.VISIBLE else View.GONE
            val colorRes = if (selected) R.color.primary_pink else R.color.gray_30
            tvArtistName.setTextColor(itemView.context.getColor(colorRes))
        }
    }
}