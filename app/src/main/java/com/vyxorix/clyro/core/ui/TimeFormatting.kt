package com.vyxorix.clyro.core.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Formats timestamps into concise human-readable labels for cards and details.
 */
fun formatRelativeTimestamp(
    timestampMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): String {
    val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour

    return when {
        diff < minute -> "Just now"
        diff < hour -> "${diff / minute}m ago"
        diff < day -> "${diff / hour}h ago"
        diff < 7 * day -> "${diff / day}d ago"
        else -> {
            val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val itemCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
            val pattern = if (nowCal.get(Calendar.YEAR) == itemCal.get(Calendar.YEAR)) {
                "MMM d"
            } else {
                "MMM d, yyyy"
            }
            SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestampMillis))
        }
    }
}
