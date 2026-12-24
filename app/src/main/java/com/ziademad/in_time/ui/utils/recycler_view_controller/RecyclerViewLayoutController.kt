package com.ziademad.in_time.ui.utils.recycler_view_controller

import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ziademad.in_time.R

class RecyclerViewLayoutController(
    private val recyclerView: RecyclerView,
    private val toggleButton: ImageView,
    private val adapter: LayoutSwitchableAdapter,
    private val gridSpanCount: Int = 2,
    initialLayout: RecyclerViewLayout = RecyclerViewLayout.LINEAR
) {

    private var currentLayout = initialLayout

    init {
        require(gridSpanCount >= 1)

        recyclerView.adapter = adapter as RecyclerView.Adapter<*>

        applyLayout()

        toggleButton.setOnClickListener {
            currentLayout = when (currentLayout) {
                RecyclerViewLayout.LINEAR -> RecyclerViewLayout.GRID
                RecyclerViewLayout.GRID -> RecyclerViewLayout.LINEAR
            }

            applyLayout()
        }
    }

    private fun applyLayout() {

        val isGrid = currentLayout == RecyclerViewLayout.GRID

        recyclerView.layoutManager = if (isGrid) {
            GridLayoutManager(recyclerView.context, gridSpanCount)
        } else {
            LinearLayoutManager(recyclerView.context)
        }

        adapter.setLayoutMode(isGrid)

        toggleButton.setImageResource(
            if (isGrid) R.drawable.ic_linear_layout
            else R.drawable.ic_grid_layout
        )
    }
}

enum class RecyclerViewLayout { LINEAR, GRID }

interface LayoutSwitchableAdapter {
    fun setLayoutMode(isGrid: Boolean)
}