package com.ziademad.in_time.ui.utils.priority

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ziademad.in_time.R

class PrioritySpinner(
    private val context: Context,
    private val anchor: View,
    private val onPrioritySelected: (Int) -> Unit
) {
    private var selectedPriority = 0

    @SuppressLint("InflateParams")
    fun show() {
        val popupView = LayoutInflater.from(context).inflate(R.layout.popup_priority, null)
        popupWindow.contentView = popupView
        val recyclerView = popupView.findViewById<RecyclerView>(R.id.priorityRecyclerView)
        recyclerView.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = PriorityAdapter(context) { priority ->
            selectedPriority = priority
            onPrioritySelected(priority)
            popupWindow.dismiss()
        }
        popupWindow.showAsDropDown(anchor)
    }

    private val popupWindow: PopupWindow by lazy {
        PopupWindow(context).apply {
            isOutsideTouchable = true
            isFocusable = true
            elevation = 8f
            width = WindowManager.LayoutParams.WRAP_CONTENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
        }
    }
}