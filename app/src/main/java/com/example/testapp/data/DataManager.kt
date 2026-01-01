package com.example.testapp.data

import android.content.Context
import android.content.SharedPreferences
import com.example.testapp.model.AppSettings
import com.example.testapp.model.Habit
import com.example.testapp.model.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

class DataManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("wellness_app", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_HABITS = "habits"
        private const val KEY_MOODS = "moods"
        private const val KEY_SETTINGS = "settings"
        private const val KEY_DAILY_STEPS = "daily_steps"
        private const val KEY_LAST_STEP_RESET = "last_step_reset"
    }

    // Habits Management
    fun saveHabits(habits: List<Habit>) {
        try {
            val habitsJson = gson.toJson(habits)
            prefs.edit().putString(KEY_HABITS, habitsJson).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getHabits(): List<Habit> {
        return try {
            val habitsJson = prefs.getString(KEY_HABITS, null)
            if (habitsJson != null) {
                val type = object : TypeToken<List<Habit>>() {}.type
                gson.fromJson(habitsJson, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun addHabit(habit: Habit): Habit {
        val habits = getHabits().toMutableList()
        val newHabit = habit.copy(id = UUID.randomUUID().toString())
        habits.add(newHabit)
        saveHabits(habits)
        return newHabit
    }

    fun updateHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            saveHabits(habits)
        }
    }

    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
    }

    fun toggleHabitCompletion(habitId: String, date: String) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habitId }
        if (index != -1) {
            habits[index] = habits[index].toggleCompletionForDate(date)
            saveHabits(habits)
        }
    }

    // Moods Management
    fun saveMoods(moods: List<MoodEntry>) {
        try {
            val moodsJson = gson.toJson(moods)
            prefs.edit().putString(KEY_MOODS, moodsJson).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getMoods(): List<MoodEntry> {
        return try {
            val moodsJson = prefs.getString(KEY_MOODS, null)
            if (moodsJson != null) {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                gson.fromJson(moodsJson, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun addMood(mood: MoodEntry): MoodEntry {
        val moods = getMoods().toMutableList()
        val newMood = mood.copy(id = UUID.randomUUID().toString())
        moods.add(newMood)
        saveMoods(moods)
        return newMood
    }

    fun getMoodsForDate(date: String): List<MoodEntry> {
        return getMoods().filter { it.date == date }
    }

    fun getMoodsForDateRange(startDate: String, endDate: String): List<MoodEntry> {
        return getMoods().filter { it.date >= startDate && it.date <= endDate }
    }

    // Settings Management
    fun saveSettings(settings: AppSettings) {
        try {
            val settingsJson = gson.toJson(settings)
            prefs.edit().putString(KEY_SETTINGS, settingsJson).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getSettings(): AppSettings {
        return try {
            val settingsJson = prefs.getString(KEY_SETTINGS, null)
            if (settingsJson != null) {
                gson.fromJson(settingsJson, AppSettings::class.java) ?: AppSettings()
            } else {
                AppSettings()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            AppSettings()
        }
    }

    // Steps Management
    fun getDailySteps(): Int {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val lastReset = prefs.getString(KEY_LAST_STEP_RESET, "")
        
        if (lastReset != today) {
            // Reset steps for new day
            prefs.edit().putInt(KEY_DAILY_STEPS, 0).apply()
            prefs.edit().putString(KEY_LAST_STEP_RESET, today).apply()
            return 0
        }
        
        return prefs.getInt(KEY_DAILY_STEPS, 0)
    }

    fun addSteps(steps: Int) {
        val currentSteps = getDailySteps()
        prefs.edit().putInt(KEY_DAILY_STEPS, currentSteps + steps).apply()
    }

    fun setSteps(steps: Int) {
        prefs.edit().putInt(KEY_DAILY_STEPS, steps).apply()
    }

    // Utility methods
    fun getTodayHabitCompletionPercentage(): Float {
        val habits = getHabits().filter { it.isActive }
        if (habits.isEmpty()) return 0f
        
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val completedHabits = habits.count { it.isCompletedForDate(today) }
        return (completedHabits.toFloat() / habits.size) * 100f
    }

    fun clearAllData() {
        prefs.edit().clear().apply()
    }
}
