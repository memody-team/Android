package com.guru2.memody.onboarding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.guru2.memody.R

class ArtistGridAdapter(
    private val onSelectionChanged: (selectedCount: Int) -> Unit
) : RecyclerView.Adapter<ArtistGridAdapter.VH>() {

    private val items = mutableListOf<ArtistItem>()
    private val selectedIds = linkedSetOf<String>() // 순서 유지

    fun submit(list: List<ArtistItem>) {
        items.clear()
        items.addAll(list)
        selectedIds.clear()
        notifyDataSetChanged()
        onSelectionChanged(selectedIds.size)
    }

    // [장르용] 선택된 ID(POP, KPOP 등)를 쉼표로 합쳐서 반환
    fun getSelectedIdsCsv(): String {
        return selectedIds.joinToString(",")
    }

    // [아티스트용] 선택된 아이템의 이름(아이유, 뉴진스 등)을 찾아서 쉼표로 합쳐서 반환
    fun getSelectedNamesCsv(): String {
        val selectedSet = selectedIds.toSet()
        return items.filter { selectedSet.contains(it.id) }
            .joinToString(",") { it.name }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_select_grid, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], selectedIds.contains(items[position].id))
    }

    override fun getItemCount(): Int = items.size

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val frame = itemView.findViewById<FrameLayout>(R.id.frameImage)
        private val iv = itemView.findViewById<ImageView>(R.id.iv)
        private val tv = itemView.findViewById<TextView>(R.id.tvTitle)

        fun bind(item: ArtistItem, selected: Boolean) {
            tv.text = item.name

            when {
                !item.imageUrl.isNullOrBlank() -> {
                    iv.load(item.imageUrl) {
                        crossfade(true)
                        placeholder(R.drawable.bg_tile_image_clip)
                        error(R.drawable.bg_tile_image_clip)
                    }
                }
                item.imageRes != null -> iv.setImageResource(item.imageRes)
                else -> iv.setImageResource(R.drawable.bg_tile_image_clip)
            }

            frame.setBackgroundResource(if (selected) R.drawable.bg_tile_selected else R.drawable.bg_tile_normal)
            tv.setTextColor(itemView.context.getColor(if (selected) R.color.primary_pink else R.color.gray_30))

            itemView.setOnClickListener {
                val id = item.id
                if (selectedIds.contains(id)) selectedIds.remove(id) else selectedIds.add(id)
                notifyItemChanged(bindingAdapterPosition)
                onSelectionChanged(selectedIds.size)
            }
        }
    }
}