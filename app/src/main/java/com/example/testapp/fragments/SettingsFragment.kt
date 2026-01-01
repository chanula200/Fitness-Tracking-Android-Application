package com.example.testapp.fragments

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.testapp.R
import com.example.testapp.databinding.FragmentSettingsBinding
import com.example.testapp.model.AppSettings
import com.example.testapp.utils.UserManager
import com.example.testapp.viewmodel.WellnessViewModel
import java.text.SimpleDateFormat
import java.util.*

class SettingsFragment : Fragment() {
    
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: WellnessViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupClickListeners()
        observeData()
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(requireActivity())[WellnessViewModel::class.java]
    }
    
    private fun setupClickListeners() {
        // Notification switches
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            updateSettings { it.copy(notificationsEnabled = isChecked) }
        }
        
        binding.switchHydrationReminders.setOnCheckedChangeListener { _, isChecked ->
            updateSettings { it.copy(hydrationReminderEnabled = isChecked) }
        }
        
        // Sensor switches
        binding.switchStepCounting.setOnCheckedChangeListener { _, isChecked ->
            updateSettings { it.copy(stepCountingEnabled = isChecked) }
        }
        
        binding.switchShakeDetection.setOnCheckedChangeListener { _, isChecked ->
            updateSettings { it.copy(shakeDetectionEnabled = isChecked) }
        }
        
        // Widget switch
        binding.switchWidget.setOnCheckedChangeListener { _, isChecked ->
            updateSettings { it.copy(widgetEnabled = isChecked) }
        }
        
        
        // Data management buttons
        binding.btnExportData.setOnClickListener {
            exportData()
        }
        
        binding.btnClearData.setOnClickListener {
            showClearDataDialog()
        }
        
        // Logout button
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
        
        // Time picker buttons
        binding.btnStartTime.setOnClickListener {
            showTimePicker(true)
        }
        
        binding.btnEndTime.setOnClickListener {
            showTimePicker(false)
        }
        
        // Handle reminder interval input
        binding.etReminderInterval.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val intervalText = binding.etReminderInterval.text.toString()
                val interval = intervalText.toIntOrNull() ?: 60
                updateSettings { it.copy(hydrationReminderInterval = interval) }
            }
        }
    }
    
    private fun observeData() {
        viewModel.settings.observe(viewLifecycleOwner) { settings ->
            updateUI(settings)
        }
    }
    
    private fun updateUI(settings: AppSettings) {
        binding.switchNotifications.isChecked = settings.notificationsEnabled
        binding.switchHydrationReminders.isChecked = settings.hydrationReminderEnabled
        binding.switchStepCounting.isChecked = settings.stepCountingEnabled
        binding.switchShakeDetection.isChecked = settings.shakeDetectionEnabled
        binding.switchWidget.isChecked = settings.widgetEnabled
        
        // Update time picker buttons
        binding.btnStartTime.text = settings.hydrationReminderStartTime
        binding.btnEndTime.text = settings.hydrationReminderEndTime
        binding.etReminderInterval.setText(settings.hydrationReminderInterval.toString())
    }
    
    private fun updateSettings(update: (AppSettings) -> AppSettings) {
        val currentSettings = viewModel.settings.value ?: AppSettings()
        val newSettings = update(currentSettings)
        viewModel.updateSettings(newSettings)
    }
    
    private fun exportData() {
        val context = requireContext()
        try {
            val dataManager = com.example.testapp.data.DataManager(context)
            val habits = dataManager.getHabits()
            val moods = dataManager.getMoods()
            val settings = dataManager.getSettings()
            
            val exportData = """
                Wellness Tracker Data Export
                ===========================
                
                Habits (${habits.size}):
                ${habits.joinToString("\n") { "- ${it.name}: ${it.description}" }}
                
                Moods (${moods.size}):
                ${moods.joinToString("\n") { "- ${it.date} ${it.getFormattedTime()}: ${it.emoji} ${it.note}" }}
                
                Settings:
                - Notifications: ${settings.notificationsEnabled}
                - Hydration Reminders: ${settings.hydrationReminderEnabled}
                - Step Counting: ${settings.stepCountingEnabled}
                
                Export Date: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}
            """.trimIndent()
            
            // Create a share intent
            val shareIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, exportData)
                putExtra(android.content.Intent.EXTRA_SUBJECT, "Wellness Tracker Data Export")
            }
            
            startActivity(android.content.Intent.createChooser(shareIntent, "Export Data"))
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error exporting data", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showClearDataDialog() {
        val context = requireContext()
        AlertDialog.Builder(context)
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all your wellness data? This action cannot be undone.")
            .setPositiveButton("Clear") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun clearAllData() {
        val context = requireContext()
        try {
            // Clear all data using DataManager
            val dataManager = com.example.testapp.data.DataManager(context)
            dataManager.clearAllData()
            
            // Refresh the view model data
            viewModel.refreshData()
            
            Toast.makeText(context, "All data cleared!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error clearing data", Toast.LENGTH_SHORT).show()
        }
    }
    
    
    private fun showLogoutDialog() {
        val context = requireContext()
        AlertDialog.Builder(context)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out? You will need to sign in again to access your data.")
            .setPositiveButton("Log Out") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun performLogout() {
        val context = requireContext()
        try {
            // Log out the user using UserManager
            val userManager = UserManager(context)
            userManager.logout()
            
            // Navigate to LoginActivity
            val intent = android.content.Intent(context, com.example.testapp.LoginActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            
            // Finish the current activity
            requireActivity().finish()
            
            Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error logging out", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showTimePicker(isStartTime: Boolean) {
        val currentTime = if (isStartTime) {
            val timeParts = binding.btnStartTime.text.toString().split(":")
            Pair(timeParts[0].toIntOrNull() ?: 8, timeParts[1].toIntOrNull() ?: 0)
        } else {
            val timeParts = binding.btnEndTime.text.toString().split(":")
            Pair(timeParts[0].toIntOrNull() ?: 22, timeParts[1].toIntOrNull() ?: 0)
        }
        
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                val timeString = String.format("%02d:%02d", hourOfDay, minute)
                if (isStartTime) {
                    binding.btnStartTime.text = timeString
                    updateSettings { it.copy(hydrationReminderStartTime = timeString) }
                } else {
                    binding.btnEndTime.text = timeString
                    updateSettings { it.copy(hydrationReminderEndTime = timeString) }
                }
            },
            currentTime.first,
            currentTime.second,
            true // 24-hour format
        )
        
        timePickerDialog.setTitle(if (isStartTime) "Set Start Time" else "Set End Time")
        timePickerDialog.show()
    }
    
    private fun restartActivity() {
        try {
            val intent = requireActivity().intent
            requireActivity().finish()
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
