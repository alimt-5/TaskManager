package com.example.taskmanager.tasks.presentation.component

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TaskDateFormatter {

    private val dateFormatter = SimpleDateFormat(
        "MMM dd, yyyy",
        Locale.ENGLISH
    )

    private val dateTimeFormatter = SimpleDateFormat(
        "MMM dd, yyyy 'at' hh:mm a",
        Locale.ENGLISH
    )

    fun formatDate(timestamp: Long): String {
        return dateFormatter.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return dateTimeFormatter.format(Date(timestamp))
    }
}