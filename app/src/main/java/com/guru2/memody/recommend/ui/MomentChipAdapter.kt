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

    // 단일 선택만 허용 (재클릭 시 선택 해제)
    private var selectedPos = RecyclerView.NO_POSITION

    class VH(val binding: ItemChoiceChipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChoiceChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        // 칩은 row 폭을 꽉 채우는 규칙으로 고정
        val lp = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        binding.root.layoutParams = lp

        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        // 그리드 간격은 ItemDecoration 대신 margin으로 통일 적용
        val col = position % spanCount
        val row = position / spanCount

        val left = if (col == 0) 0 else gapPx
        val top = if (row == 0) 0 else gapPx

        val lp = holder.binding.root.layoutParams as RecyclerView.LayoutParams
        lp.setMargins(left, top, 0, 0)
        holder.binding.root.layoutParams = lp

        val chip = holder.binding.chipItem
        chip.text = items[position]

        // 색상은 화면별 테마 차이를 위해 외부에서 주입
        if (chipBg != null) chip.chipBackgroundColor = chipBg
        if (chipText != null) chip.setTextColor(chipText)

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
