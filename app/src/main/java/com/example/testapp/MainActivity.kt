package com.example.testapp

import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.testapp.databinding.ActivityMainBinding
import com.example.testapp.viewmodel.WellnessViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity(), SensorEventListener {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: WellnessViewModel
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    
    companion object {
        private const val SHAKE_THRESHOLD = 15f
        private const val SHAKE_SLOP_TIME_MS = 500
        private const val PERMISSION_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
            
            setupViewModel()
            setupNavigation()
            setupSensors()
            requestPermissions()
        } catch (e: Exception) {
            e.printStackTrace()
            // If there's an error, show a simple toast and finish
            Toast.makeText(this, "Error initializing app", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupViewModel() {
        try {
            viewModel = ViewModelProvider(this)[WellnessViewModel::class.java]
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun setupNavigation() {
        try {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            navHostFragment?.let { fragment ->
                val navController = fragment.navController
                binding.bottomNavigation.setupWithNavController(navController)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun setupSensors() {
        try {
            sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            
            // Initialize sensor values
            if (accelerometer != null) {
                lastX = 0f
                lastY = 0f
                lastZ = 0f
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun requestPermissions() {
        try {
            val permissions = mutableListOf<String>()
            
            // Only request POST_NOTIFICATIONS if available (Android 13+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            
            // Only request ACTIVITY_RECOGNITION if available (Android 10+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                    permissions.add(android.Manifest.permission.ACTIVITY_RECOGNITION)
                }
            }
            
            // Only request SCHEDULE_EXACT_ALARM if available (Android 12+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.SCHEDULE_EXACT_ALARM) != PackageManager.PERMISSION_GRANTED) {
                    permissions.add(android.Manifest.permission.SCHEDULE_EXACT_ALARM)
                }
            }
            
            if (permissions.isNotEmpty()) {
                ActivityCompat.requestPermissions(
                    this,
                    permissions.toTypedArray(),
                    PERMISSION_REQUEST_CODE
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Continue without permissions if there's an error
        }
    }
    
    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            try {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            } catch (e: Exception) {
                // Handle sensor registration error
                e.printStackTrace()
            }
        }
    }
    
    override fun onPause() {
        super.onPause()
        try {
            sensorManager.unregisterListener(this)
        } catch (e: Exception) {
            // Handle sensor unregistration error
            e.printStackTrace()
        }
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER && event.values.size >= 3) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            
            val currentTime = System.currentTimeMillis()
            
            if (currentTime - lastShakeTime > SHAKE_SLOP_TIME_MS) {
                val deltaX = x - lastX
                val deltaY = y - lastY
                val deltaZ = z - lastZ
                
                val delta = kotlin.math.sqrt((deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ).toDouble()).toFloat()
                
                if (delta > SHAKE_THRESHOLD) {
                    onShakeDetected()
                    lastShakeTime = currentTime
                }
                
                lastX = x
                lastY = y
                lastZ = z
            }
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    
    private fun onShakeDetected() {
        // Quick mood entry on shake
        Toast.makeText(this, "Shake detected! Quick mood entry opened.", Toast.LENGTH_SHORT).show()
        // This could open a quick mood entry dialog
    }
    
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (!allGranted) {
                Toast.makeText(this, "Some permissions were denied. Some features may not work properly.", Toast.LENGTH_LONG).show()
            }
        }
    }
}