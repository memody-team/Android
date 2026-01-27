package com.guru2.memody.recommend.ui

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class GridSpaceDecoration(
    private val spanCount: Int,
    private val spacingPx: Int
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
        val half = spacingPx / 2

        // 좌우 간격을 반씩 나눠서 가장자리는 붙이고 내부만 띄움
        outRect.left = if (column == 0) 0 else half
        outRect.right = if (column == spanCount - 1) 0 else half

        // 첫 줄 제외하고 위쪽 간격만 적용
        outRect.top = if (position < spanCount) 0 else spacingPx
        outRect.bottom = 0
    }
}
