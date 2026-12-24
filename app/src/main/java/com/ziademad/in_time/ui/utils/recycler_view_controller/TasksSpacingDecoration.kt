package com.ziademad.in_time.ui.utils.recycler_view_controller

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TasksSpacingDecoration(private val spacing: Int) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {

        val layoutManager = parent.layoutManager

        if (layoutManager is GridLayoutManager) {
            val position = parent.getChildAdapterPosition(view)
            if (position == RecyclerView.NO_POSITION) return

            val spanCount = layoutManager.spanCount
            val column = position % spanCount

            outRect.left = spacing - (column * spacing / spanCount)
            outRect.right = ((column + 1) * spacing / spanCount)
        } else {
            outRect.left = spacing
            outRect.right = spacing
        }
        outRect.top = spacing / 4
        outRect.bottom = spacing / 4
    }
}