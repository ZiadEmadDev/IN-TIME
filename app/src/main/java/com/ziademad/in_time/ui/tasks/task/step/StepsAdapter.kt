package com.ziademad.in_time.ui.tasks.task.step

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ItemStepBinding
import com.ziademad.in_time.network.tasks.Step

class StepsAdapter(
    private val stepsList: MutableList<Step>,
    private val onStepClick: (position: Int, step: Step) -> Unit
) : RecyclerView.Adapter<StepsAdapter.StepViewHolder>() {

    class StepViewHolder(val binding: ItemStepBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StepViewHolder {
        return StepViewHolder(
            ItemStepBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: StepViewHolder, position: Int) {
        val step = stepsList[position]
        val context = holder.itemView.context

        with(holder.binding) {
            val (background, statusIcon, textColor, isStrikeThru) = if (step.completed) {
                val greenColor = ContextCompat.getColor(context, R.color.green)
                Quadruple(
                    R.drawable.background_completed_step,
                    R.drawable.ic_checked,
                    greenColor,
                    true
                )
            } else {
                val secondaryColor = ContextCompat.getColor(context, R.color.color_text_secondary)
                Quadruple(
                    R.drawable.background_step,
                    R.drawable.ic_unchecked,
                    secondaryColor,
                    false
                )
            }

            stepContainer.setBackgroundResource(background)
            stepStatus.setImageResource(statusIcon)

            with(stepTextView) {
                text = step.stepDisc
                setTextColor(textColor)

                paintFlags = if (isStrikeThru) {
                    paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                }

            }
        }

        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                onStepClick(currentPosition, stepsList[currentPosition])
            }
        }
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    override fun getItemCount(): Int = stepsList.size
}