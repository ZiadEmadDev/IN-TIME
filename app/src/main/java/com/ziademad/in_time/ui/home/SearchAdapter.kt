package com.ziademad.in_time.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.ziademad.in_time.R
import com.ziademad.in_time.network.tasks.Task
import com.ziademad.in_time.ui.tasks.task.TaskPage
import java.text.SimpleDateFormat
import java.util.Locale

class SearchAdapter(private val context: Context, private var tasks: ArrayList<Task>) :
    RecyclerView.Adapter<SearchAdapter.TasksViewHolder>() {

    class TasksViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val taskCard: MaterialCardView = itemView.findViewById(R.id.taskCard)
        val taskIndicator: View = itemView.findViewById(R.id.taskIndicator)
        val taskEndDate: TextView = itemView.findViewById(R.id.taskEndDate)
        val taskName: TextView = itemView.findViewById(R.id.taskName)
        val taskTag: TextView = itemView.findViewById(R.id.taskTag)
        val taskDescription: TextView = itemView.findViewById(R.id.taskDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TasksViewHolder {
        return TasksViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.layout_linear_task_card, parent, false)
        )
    }

    override fun onBindViewHolder(holder: TasksViewHolder, position: Int) {

        val task = tasks[position]

//        val color = when (taskType) {
//            "In Progress" -> R.color.color_card_task_outline
//            "Completed" -> R.color.green
//            else -> R.color.red
//        }
//        holder.taskCard.strokeColor = context.getColor(color)
//        holder.taskIndicator.setBackgroundColor(context.getColor(color))

        holder.taskName.text = task.name
        holder.taskTag.text = task.tag?.name?.ifEmpty { "No Tag" } ?: ""
        holder.taskDescription.text = task.disc.ifEmpty { "" }

        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("HH:mm dd MMM yyyy", Locale.getDefault())

        val formattedDate = runCatching {
            task.endAt.let { inputFormat.parse(it) }?.let {
                outputFormat.format(it)
            }
        }.getOrNull()

        holder.taskEndDate.text = context.getString(
            R.string.end_at,
            formattedDate ?: "--"
        )

        holder.taskCard.setOnClickListener {
            val intent = Intent(context, TaskPage::class.java)
            intent.putExtra("task", task)
            context.startActivity(intent)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newTasks: List<Task>) {
        tasks = newTasks as ArrayList<Task>
        notifyDataSetChanged()
    }

    override fun getItemCount() = tasks.size
}