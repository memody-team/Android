package com.guru2.memody.adapter

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class GridSpacingItemDecoration(
    private val spanCount: Int, // 한 줄에 배치되는 아이템 개수
    private val spacing: Int    // 아이템 간 간격
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return

        val column = position % spanCount

        // 좌우 간격을 column 기준으로 분배하여 균등하게 보이도록 처리
        outRect.left = spacing - column * spacing / spanCount
        outRect.right = (column + 1) * spacing / spanCount

        // 첫 줄을 제외한 아이템에만 위쪽 간격 적용
        outRect.top = if (position >= spanCount) spacing else 0
        outRect.bottom = 0
    }
}