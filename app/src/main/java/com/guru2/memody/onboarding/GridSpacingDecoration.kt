package com.guru2.memody.onboarding

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class GridSpacingDecoration(
    private val spanCount: Int,
    private val horizontalPx: Int,
    private val verticalPx: Int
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

        // 열 위치에 따라 좌우 간격을 분배하여 그리드 정렬 유지
        outRect.left = horizontalPx * column / spanCount
        outRect.right = horizontalPx * (spanCount - 1 - column) / spanCount

        // 세로 간격 모든 동일하게 적용
        outRect.top = verticalPx
    }
}
