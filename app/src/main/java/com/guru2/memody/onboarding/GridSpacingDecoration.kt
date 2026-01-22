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
        outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return

        val column = position % spanCount

        outRect.left = horizontalPx * column / spanCount
        outRect.right = horizontalPx * (spanCount - 1 - column) / spanCount

        outRect.top = verticalPx
    }
}
