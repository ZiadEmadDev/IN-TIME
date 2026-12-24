package com.ziademad.in_time.ui.utils.task_step

import android.content.Context
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import com.ziademad.in_time.R
import com.ziademad.in_time.network.tasks.Step

class StepsManager(private val context: Context, private val stepsLayout: LinearLayout) {

    fun addStep() {
        createStep()
    }

    fun setCurrentStep(step: Step) {
        createStep(step)
    }

    private fun createStep(step: Step? = null) {

        val view = LayoutInflater.from(context).inflate(R.layout.step_layout, stepsLayout, false)

        val editText = view.findViewById<EditText>(R.id.step)
        val deleteButton = view.findViewById<ImageView>(R.id.deleteStepButton)

        step?.let {
            editText.setText(it.stepDisc)
        }

        deleteButton.setOnClickListener {
            stepsLayout.removeView(view)
            updateStepHints()
        }

        stepsLayout.addView(view)
        updateStepHints()
    }

    private fun updateStepHints() {
        for (index in 0 until stepsLayout.childCount) {
            val editText = stepsLayout.getChildAt(index).findViewById<EditText>(R.id.step)
            editText.hint = context.getString(R.string.step, index + 1)
        }
    }

    fun getStepsList(): List<String> {

        val steps = mutableListOf<String>()

        for (index in 0 until stepsLayout.childCount) {
            val editText = stepsLayout.getChildAt(index).findViewById<EditText>(R.id.step)
            val value = editText.text.toString().trim()

            if (value.isNotEmpty()) {
                steps.add(value)
            }
        }

        return steps
    }
}