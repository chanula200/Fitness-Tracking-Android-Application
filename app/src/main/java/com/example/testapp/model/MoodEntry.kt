package com.example.testapp.model

import java.util.Date

data class MoodEntry(
    val id: String = "",
    val emoji: String = "",
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(Date())
) {
    fun getFormattedTime(): String {
        val date = Date(timestamp)
        return java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(date)
    }
    
    fun getFormattedDate(): String {
        val date = Date(timestamp)
        return java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(date)
    }
}
