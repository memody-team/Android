package com.guru2.memody.onboarding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.guru2.memody.R

class ArtistGridAdapter(
    private val onSelectionChanged: (selectedCount: Int) -> Unit
) : RecyclerView.Adapter<ArtistGridAdapter.VH>() {

    private val items = mutableListOf<ArtistItem>()

    // 선택 상태는 position 대신 id 기준으로 관리
    private val selectedIds = linkedSetOf<String>()

    fun submit(list: List<ArtistItem>) {
        items.clear()
        items.addAll(list)
        selectedIds.clear()
        notifyDataSetChanged()
        onSelectionChanged(selectedIds.size)
    }

    // 선택된 아티스트 id 목록을 서버 전달용 CSV로 반환
    fun getSelectedIdsCsv(): String = selectedIds.joinToString(",")

    // 서버 요청 포맷: 선택된 name에서 공백 제거 후 CSV로 전송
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

            // 이미지가 없는 경우를 고려해 기본 리소스로 안전하게 처리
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

            updateSelectionUI(isSelected)

            // 클릭 시 선택 상태만 토글, 리스트 전체 갱신은 하지 않음
            itemView.setOnClickListener {
                val id = item.id
                val wasSelected = selectedIds.contains(id)

                if (wasSelected) selectedIds.remove(id) else selectedIds.add(id)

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
