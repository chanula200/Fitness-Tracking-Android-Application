package com.example.testapp.model

import java.util.Date

data class Habit(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val emoji: String = "",
    val targetCount: Int = 1,
    val unit: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val completedDates: List<String> = emptyList()
) {
    fun isCompletedForDate(date: String): Boolean {
        return completedDates.contains(date)
    }
    
    fun getCompletionPercentageForDate(date: String): Float {
        return if (isCompletedForDate(date)) 100f else 0f
    }
    
    fun getCompletionPercentageForToday(): Float {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(Date())
        return getCompletionPercentageForDate(today)
    }
    
    fun toggleCompletionForDate(date: String): Habit {
        val newCompletedDates = if (completedDates.contains(date)) {
            completedDates.filter { it != date }
        } else {
            completedDates + date
        }
        return copy(completedDates = newCompletedDates)
    }
}
