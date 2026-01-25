package com.guru2.memody.recommend.ui

import android.content.res.ColorStateList
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.guru2.memody.databinding.ItemChoiceChipBinding

class MomentChipAdapter(
    private val spanCount: Int,
    private val gapPx: Int,
    private val items: List<String>,
    private val chipBg: ColorStateList?,
    private val chipText: ColorStateList?,
    private val onSelected: (String?) -> Unit
) : RecyclerView.Adapter<MomentChipAdapter.VH>() {

    private var selectedPos = RecyclerView.NO_POSITION

    class VH(val binding: ItemChoiceChipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChoiceChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        // "안 변함" 방지를 위해 LayoutParams를 여기서 강제로 RecyclerView.LayoutParams로 갈아끼움
        val lp = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        binding.root.layoutParams = lp

        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        // 간격 8dp를 margin으로 강제 적용 (ItemDecoration 의존 X)
        val col = position % spanCount
        val row = position / spanCount

        val left = if (col == 0) 0 else gapPx
        val top = if (row == 0) 0 else gapPx

        val lp = holder.binding.root.layoutParams as RecyclerView.LayoutParams
        lp.setMargins(left, top, 0, 0)
        holder.binding.root.layoutParams = lp

        val chip = holder.binding.chipItem
        chip.text = items[position]

        // 칩 스타일 통일(배경/텍스트 selector)
        if (chipBg != null) chip.chipBackgroundColor = chipBg
        if (chipText != null) chip.setTextColor(chipText)

        // 내부 패딩은 XML(상하 6 / 좌우 16)을 그대로 사용
        // 코드로 setPadding을 섞으면 Material Chip 계산이 꼬일 수 있어서 건드리지 않음

        chip.isChecked = (position == selectedPos)

        chip.setOnClickListener {
            val prev = selectedPos
            selectedPos = if (selectedPos == position) RecyclerView.NO_POSITION else position

            if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev)
            notifyItemChanged(position)

            onSelected(if (selectedPos == RecyclerView.NO_POSITION) null else items[selectedPos])
        }
    }

    override fun getItemCount(): Int = items.size

    private fun dpToPx(view: View, dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            view.resources.displayMetrics
        ).toInt()
    }
}
