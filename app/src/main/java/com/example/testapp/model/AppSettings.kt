package com.example.testapp.model

data class AppSettings(
    val hydrationReminderEnabled: Boolean = true,
    val hydrationReminderInterval: Int = 60, // minutes
    val hydrationReminderStartTime: String = "08:00",
    val hydrationReminderEndTime: String = "22:00",
    val stepCountingEnabled: Boolean = true,
    val shakeDetectionEnabled: Boolean = true,
    val widgetEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true
)
