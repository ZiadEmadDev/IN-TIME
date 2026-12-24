package com.ziademad.in_time.ui.utils.date_time_picker

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.ziademad.in_time.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class DateTimePicker(
    private val activity: Activity,
    private val dialogTheme: Int = R.style.InTime_PickerDialogTheme,
    private val primaryColor: Int = R.color.color_primary,
    private val dateFormat: String = "HH:mm dd/MM/yyyy"
) {

    private val locale = Locale.getDefault()

    private fun formatter(): SimpleDateFormat {
        return SimpleDateFormat(dateFormat, locale)
    }

    fun pickStartDate(onDateSelected: (Date) -> Unit) {
        val now = Calendar.getInstance()

        showDatePicker(initialCalendar = now, minDate = now.timeInMillis) { selectedCalendar ->
            if (selectedCalendar.before(now)) {
                showMessage("Start date must be after current date")
                return@showDatePicker
            }
            onDateSelected(selectedCalendar.time)
        }
    }

    fun pickEndDate(startDate: Date, onDateSelected: (Date) -> Unit) {
        val startCalendar = Calendar.getInstance().apply {
            time = startDate
        }

        showDatePicker(
            initialCalendar = startCalendar,
            minDate = startCalendar.timeInMillis
        ) { selectedCalendar ->
            if (selectedCalendar.time.before(startDate)) {
                showMessage("End date must be after start date")
                return@showDatePicker
            }
            onDateSelected(selectedCalendar.time)
        }
    }

    private fun showDatePicker(
        initialCalendar: Calendar,
        minDate: Long? = null,
        onDateSelected: (Calendar) -> Unit
    ) {

        val calendar = initialCalendar.clone() as Calendar

        val datePickerDialog = DatePickerDialog(
            activity, dialogTheme, { _, year, month, day ->

                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)

                showTimePicker(calendar) { selectedCalendar ->
                    onDateSelected(selectedCalendar)
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        minDate?.let {
            datePickerDialog.datePicker.minDate = it
        }

        datePickerDialog.setOnShowListener { setDialogButtonsColor(datePickerDialog) }
        datePickerDialog.show()
    }

    private fun showTimePicker(initialCalendar: Calendar, onTimeSelected: (Calendar) -> Unit) {

        val calendar = initialCalendar.clone() as Calendar

        val timePickerDialog = TimePickerDialog(
            activity, dialogTheme, { _, hour, minute ->

                calendar.set(Calendar.HOUR_OF_DAY, hour)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                onTimeSelected(calendar)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true
        )

        timePickerDialog.setOnShowListener { setDialogButtonsColor(timePickerDialog) }
        timePickerDialog.show()
    }

    fun formatDate(date: Date): String {
        return formatter().format(date)
    }

    fun convertToISO8601(date: Date): String {
        val isoFormatter = SimpleDateFormat("'T'HH:mm:ss'Z'yyyy-MM-dd", Locale.US)
        isoFormatter.timeZone = TimeZone.getTimeZone("UTC")
        return isoFormatter.format(date)
    }

    private fun setDialogButtonsColor(dialog: android.app.Dialog) {
        val color = ContextCompat.getColor(activity, primaryColor)
        dialog.findViewById<android.widget.Button>(android.R.id.button1)?.setTextColor(color)
        dialog.findViewById<android.widget.Button>(android.R.id.button2)?.setTextColor(color)
    }

    private fun showMessage(message: String) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    }
}