package com.vitalflow.app.utils

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.*

object DatePickerUtils {

    fun showDatePicker(
        context: Context,
        onDateSelected: (String) -> Unit
    ) {
        val today = Calendar.getInstance()
        val hundredYearsAgo = Calendar.getInstance().apply { add(Calendar.YEAR, -100) }

        val constraints = CalendarConstraints.Builder()
            .setStart(hundredYearsAgo.timeInMillis)
            .setEnd(today.timeInMillis)
            .build()

        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Date of Birth")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .setCalendarConstraints(constraints)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            calendar.timeInMillis = selection

//            val age = getAgeFromDate(calendar.time)
/*
            if (age < 17) {
                Toast.makeText(context, "You must be at least 17 years old", Toast.LENGTH_SHORT).show()
                return@addOnPositiveButtonClickListener
            }*/

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val formattedDate = sdf.format(calendar.time)

            onDateSelected(formattedDate)
        }

        (context as? FragmentActivity)?.supportFragmentManager?.let { fm ->
            datePicker.show(fm, "DATE_PICKER")
        } ?: run {
            Toast.makeText(context, "Unable to show date picker", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getAgeFromDate(date: Date): Int {
        val dob = Calendar.getInstance().apply { time = date }
        val today = Calendar.getInstance()

        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        return age
    }
}

