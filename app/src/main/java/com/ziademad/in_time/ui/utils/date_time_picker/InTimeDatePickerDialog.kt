package com.ziademad.in_time.ui.utils.date_time_picker

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.Toast
import com.applandeo.materialcalendarview.CalendarDay
import com.applandeo.materialcalendarview.listeners.OnCalendarDayClickListener
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.DialogDatePickerBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class InTimeDatePickerDialog(private val context: Context) {

    private val dialog = Dialog(context)
    private val binding = DialogDatePickerBinding.inflate(LayoutInflater.from(context))

    private val selectedCalendar: Calendar = Calendar.getInstance()
    private var minDate: Date = Date()
    private var isPmSelected = false
    private var onDateTimeSelected: ((Date) -> Unit)? = null

    init {
        setupDialog()
        setupTimePickers()
        setupCalendarListener()
        setupAmPm()
        setupButtons()
    }

    fun show(
        initialDate: Date? = null,
        minDate: Date = Date(),
        onDateTimeSelected: (Date) -> Unit
    ) {
        this.minDate = minDate
        this.onDateTimeSelected = onDateTimeSelected
        selectedCalendar.time = initialDate ?: minDate

        applyMinDateToCalendar()
        applyStateToViews()
        dialog.show()
    }

    private fun setupDialog() {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)
        dialog.setCancelable(true)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun setupTimePickers() {
        binding.hourPicker.apply {
            minValue = 1
            maxValue = 12
            wrapSelectorWheel = true
            setFormatter { String.format(Locale.getDefault(), "%02d", it) }
            (getChildAt(0) as? EditText)?.filters = emptyArray()
        }
        binding.minutePicker.apply {
            minValue = 0
            maxValue = 59
            wrapSelectorWheel = true
            setFormatter { String.format(Locale.getDefault(), "%02d", it) }
            (getChildAt(0) as? EditText)?.filters = emptyArray()
        }
    }

    private fun setupCalendarListener() {
        binding.calendarView.setOnCalendarDayClickListener(object : OnCalendarDayClickListener {
            override fun onClick(calendarDay: CalendarDay) {
                val c = calendarDay.calendar
                selectedCalendar.set(
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
                )
            }
        })
    }

    private fun applyMinDateToCalendar() {
        val minCal = Calendar.getInstance().apply {
            time = minDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        binding.calendarView.setMinimumDate(minCal)
    }

    private fun applyStateToViews() {
        val hour24 = selectedCalendar.get(Calendar.HOUR_OF_DAY)
        isPmSelected = hour24 >= 12
        binding.hourPicker.value = if (hour24 % 12 == 0) 12 else hour24 % 12
        binding.minutePicker.value = selectedCalendar.get(Calendar.MINUTE)

        val shown = selectedCalendar.clone() as Calendar
        runCatching {
            binding.calendarView.setDate(shown)
            binding.calendarView.selectedDates = listOf(shown)
        }
        updateAmPmSelection()
    }

    private fun setupAmPm() {
        binding.am.setOnClickListener { isPmSelected = false; updateAmPmSelection() }
        binding.pm.setOnClickListener { isPmSelected = true; updateAmPmSelection() }
    }

    private fun updateAmPmSelection() {
        if (isPmSelected) {
            binding.am.setTextAppearance(R.style.TextView_AmPm_Unselected_InTime)
            binding.pm.setTextAppearance(R.style.TextView_AmPm_Selected_InTime)
        } else {
            binding.am.setTextAppearance(R.style.TextView_AmPm_Selected_InTime)
            binding.pm.setTextAppearance(R.style.TextView_AmPm_Unselected_InTime)
        }
    }

    private fun setupButtons() {
        binding.cancelButton.setOnClickListener { dialog.dismiss() }

        binding.confirmButton.setOnClickListener {
            updateSelectedTime()

            if (selectedCalendar.time.before(minDate)) {
                Toast.makeText(context, "Selected time is too early", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            onDateTimeSelected?.invoke(selectedCalendar.time)
            dialog.dismiss()
        }
    }

    private fun updateSelectedTime() {
        val picked = binding.hourPicker.value
        val hour24 = (picked % 12) + if (isPmSelected) 12 else 0

        selectedCalendar.set(Calendar.HOUR_OF_DAY, hour24)
        selectedCalendar.set(Calendar.MINUTE, binding.minutePicker.value)
        selectedCalendar.set(Calendar.SECOND, 0)
        selectedCalendar.set(Calendar.MILLISECOND, 0)
    }

    fun convertToISO8601(date: Date): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(date)
    }
}