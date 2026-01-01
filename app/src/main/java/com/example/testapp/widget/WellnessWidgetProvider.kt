package com.example.testapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.testapp.MainActivity
import com.example.testapp.R
import com.example.testapp.data.DataManager

class WellnessWidgetProvider : AppWidgetProvider() {
    
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    override fun onEnabled(context: Context) {
        // Called when the first widget is created
    }
    
    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
    }
    
    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            try {
                val dataManager = DataManager(context)
                val completionPercentage = dataManager.getTodayHabitCompletionPercentage()
                val dailySteps = dataManager.getDailySteps()
                
                val views = RemoteViews(context.packageName, R.layout.widget_wellness)
                
                // Update progress
                views.setProgressBar(R.id.widget_progress, 100, completionPercentage.toInt(), false)
                views.setTextViewText(R.id.widget_percentage, "${completionPercentage.toInt()}%")
                views.setTextViewText(R.id.widget_steps, "$dailySteps steps")
                
                // Set click intent
                val intent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
                
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
