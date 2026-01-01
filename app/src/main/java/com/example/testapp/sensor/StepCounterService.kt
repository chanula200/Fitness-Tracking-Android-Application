package com.example.testapp.sensor

import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.util.Log
import com.example.testapp.data.DataManager

class StepCounterService : Service(), SensorEventListener {
    
    private lateinit var sensorManager: SensorManager
    private var stepDetector: Sensor? = null
    private lateinit var dataManager: DataManager
    
    private var stepCount = 0
    private var lastStepTime = 0L
    
    companion object {
        private const val TAG = "StepCounterService"
        private const val STEP_THRESHOLD_MS = 500L // Minimum time between steps
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        dataManager = DataManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            stepDetector?.let { sensor ->
                sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                Log.d(TAG, "Step counter started")
            } ?: run {
                Log.w(TAG, "Step detector not available")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting step counter", e)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            sensorManager.unregisterListener(this)
            Log.d(TAG, "Step counter stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping step counter", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onSensorChanged(event: SensorEvent?) {
        try {
            if (event?.sensor?.type == Sensor.TYPE_STEP_DETECTOR) {
                val currentTime = System.currentTimeMillis()
                
                // Prevent duplicate step detection
                if (currentTime - lastStepTime > STEP_THRESHOLD_MS) {
                    stepCount++
                    lastStepTime = currentTime
                    
                    // Update daily steps in DataManager
                    dataManager.addSteps(1)
                    
                    Log.d(TAG, "Step detected. Total steps: $stepCount")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing step detection", e)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for step detector
    }
}
