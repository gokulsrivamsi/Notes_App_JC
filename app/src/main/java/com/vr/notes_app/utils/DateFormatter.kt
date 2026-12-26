package com.vr.notes_app.utils

import android.icu.text.DateFormat
import java.text.SimpleDateFormat
import java.util.concurrent.TimeUnit
import java.util.logging.SimpleFormatter


object DateFormatter {
    private val millsInHour = TimeUnit.HOURS.toMillis(1)
    private val millsInDay = TimeUnit.DAYS.toMillis(1)
    private val formatter = SimpleDateFormat.getDateInstance(DateFormat.SHORT)

    fun formateDateToString(timeStamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timeStamp

        return when {
            diff < millsInHour -> "Just Now"
            diff < millsInDay -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "$hours h ago"
            }

            else -> {
                formatter.format(timeStamp)
            }
        }
    }
}