package com.example.testapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.testapp.data.DataManager

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Restart hydration reminders after device boot
            try {
                val dataManager = DataManager(context)
                val settings = dataManager.getSettings()
                val notificationScheduler = NotificationScheduler(context)
                notificationScheduler.scheduleHydrationReminders(settings)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
