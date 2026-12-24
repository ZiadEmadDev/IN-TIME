package com.ziademad.in_time.ui.utils.priority

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ziademad.in_time.R

class PriorityAdapter(context: Context, private val onPrioritySelected: (Int) -> Unit) :
    RecyclerView.Adapter<PriorityAdapter.PriorityViewHolder>() {
    private val priorities = listOf(0, 1, 2, 3)
    private val priorityColors = PriorityColors(context).colors

    class PriorityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val priority: View = itemView.findViewById(R.id.priority)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PriorityViewHolder {
        return PriorityViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.priority_circle, parent, false)
        )
    }

    override fun onBindViewHolder(holder: PriorityViewHolder, position: Int) {
        holder.priority.backgroundTintList = ColorStateList.valueOf(priorityColors[position])
        holder.itemView.setOnClickListener {
            onPrioritySelected(priorities[position])
        }
    }

    override fun getItemCount() = priorities.size
}