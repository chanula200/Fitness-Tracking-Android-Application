package com.example.testapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.testapp.data.DataManager
import com.example.testapp.model.AppSettings
import com.example.testapp.model.Habit
import com.example.testapp.model.MoodEntry
import com.example.testapp.notification.NotificationScheduler
import kotlinx.coroutines.launch

class WellnessViewModel(application: Application) : AndroidViewModel(application) {
    private val dataManager = DataManager(application)
    
    private val _habits = MutableLiveData<List<Habit>>()
    val habits: LiveData<List<Habit>> = _habits
    
    private val _moods = MutableLiveData<List<MoodEntry>>()
    val moods: LiveData<List<MoodEntry>> = _moods
    
    private val _settings = MutableLiveData<AppSettings>()
    val settings: LiveData<AppSettings> = _settings
    
    private val _dailySteps = MutableLiveData<Int>()
    val dailySteps: LiveData<Int> = _dailySteps
    
    private val _todayCompletionPercentage = MutableLiveData<Float>()
    val todayCompletionPercentage: LiveData<Float> = _todayCompletionPercentage
    
    init {
        loadData()
    }
    
    private fun loadData() {
        _habits.value = dataManager.getHabits()
        _moods.value = dataManager.getMoods()
        _settings.value = dataManager.getSettings()
        _dailySteps.value = dataManager.getDailySteps()
        _todayCompletionPercentage.value = dataManager.getTodayHabitCompletionPercentage()
    }
    
    fun addHabit(habit: Habit) {
        viewModelScope.launch {
            try {
                val newHabit = dataManager.addHabit(habit)
                _habits.value = dataManager.getHabits()
                updateTodayCompletion()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            try {
                dataManager.updateHabit(habit)
                _habits.value = dataManager.getHabits()
                updateTodayCompletion()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            try {
                dataManager.deleteHabit(habitId)
                _habits.value = dataManager.getHabits()
                updateTodayCompletion()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun toggleHabitCompletion(habitId: String, date: String) {
        viewModelScope.launch {
            try {
                dataManager.toggleHabitCompletion(habitId, date)
                _habits.value = dataManager.getHabits()
                updateTodayCompletion()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun addMood(mood: MoodEntry) {
        viewModelScope.launch {
            try {
                dataManager.addMood(mood)
                _moods.value = dataManager.getMoods()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun getMoodsForDate(date: String): List<MoodEntry> {
        return dataManager.getMoodsForDate(date)
    }
    
    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            try {
                dataManager.saveSettings(settings)
                _settings.value = settings
                
                // Schedule hydration reminders when settings are updated
                val notificationScheduler = NotificationScheduler(getApplication())
                notificationScheduler.scheduleHydrationReminders(settings)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun addSteps(steps: Int) {
        viewModelScope.launch {
            try {
                dataManager.addSteps(steps)
                _dailySteps.value = dataManager.getDailySteps()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun setSteps(steps: Int) {
        viewModelScope.launch {
            try {
                dataManager.setSteps(steps)
                _dailySteps.value = dataManager.getDailySteps()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun updateTodayCompletion() {
        _todayCompletionPercentage.value = dataManager.getTodayHabitCompletionPercentage()
    }
    
    fun refreshData() {
        loadData()
    }
}
