package com.mytvonline.app.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    fun formatTime(timestamp: Long): String = timeFormat.format(Date(timestamp))

    fun formatDate(timestamp: Long): String = dateFormat.format(Date(timestamp))

    fun formatDateTime(timestamp: Long): String = dateTimeFormat.format(Date(timestamp))

    fun formatDuration(durationMs: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
        return if (hours > 0) {
            String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
    }

    fun formatExpirationDate(expDate: String): String {
        return try {
            val timestamp = expDate.toLong() * 1000
            dateFormat.format(Date(timestamp))
        } catch (_: Exception) {
            expDate
        }
    }

    fun isExpired(expDate: String): Boolean {
        return try {
            val timestamp = expDate.toLong() * 1000
            timestamp < System.currentTimeMillis()
        } catch (_: Exception) {
            false
        }
    }

    fun getProgressPercent(startTime: Long, endTime: Long): Float {
        val now = System.currentTimeMillis()
        if (now < startTime) return 0f
        if (now > endTime) return 1f
        val total = endTime - startTime
        if (total <= 0) return 0f
        return ((now - startTime).toFloat() / total).coerceIn(0f, 1f)
    }
}
