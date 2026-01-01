package com.example.testapp.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.testapp.model.AppSettings
import java.util.*

class NotificationScheduler(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    fun scheduleHydrationReminders(settings: AppSettings) {
        try {
            if (!settings.hydrationReminderEnabled || !settings.notificationsEnabled) {
                cancelHydrationReminders()
                return
            }
            
            val intent = Intent(context, HydrationNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Calculate start time
            val calendar = Calendar.getInstance()
            val timeParts = settings.hydrationReminderStartTime.split(":")
            if (timeParts.size >= 2) {
                calendar.set(Calendar.HOUR_OF_DAY, timeParts[0].toIntOrNull() ?: 8)
                calendar.set(Calendar.MINUTE, timeParts[1].toIntOrNull() ?: 0)
                calendar.set(Calendar.SECOND, 0)
                
                // If the time has already passed today, start tomorrow
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_MONTH, 1)
                }
                
                // Schedule repeating alarm
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        settings.hydrationReminderInterval * 60 * 1000L, // Convert minutes to milliseconds
                        pendingIntent
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun cancelHydrationReminders() {
        try {
            val intent = Intent(context, HydrationNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.cancel(pendingIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
