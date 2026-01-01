package com.example.testapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.testapp.databinding.ActivityLaunchBinding

class LaunchActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLaunchBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityLaunchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupAnimations()
        setupClickListeners()
    }
    
    private fun setupAnimations() {
        // Fade in animation for the logo
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        fadeIn.duration = 1000
        binding.ivAppLogo.startAnimation(fadeIn)
        
        // Slide up animation for the app name
        val slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideUp.duration = 800
        slideUp.startOffset = 300
        binding.tvAppName.startAnimation(slideUp)
        
        // Slide up animation for the tagline
        val slideUpDelayed = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideUpDelayed.duration = 800
        slideUpDelayed.startOffset = 500
        binding.tvAppTagline.startAnimation(slideUpDelayed)
        
        // Fade in animation for features
        val fadeInDelayed = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        fadeInDelayed.duration = 1000
        fadeInDelayed.startOffset = 700
        binding.llFeatures.startAnimation(fadeInDelayed)
        
        // Scale animation for the button
        val scaleUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        scaleUp.duration = 800
        scaleUp.startOffset = 1000
        binding.btnGetStarted.startAnimation(scaleUp)
    }
    
    private fun setupClickListeners() {
        binding.btnGetStarted.setOnClickListener {
            // Show loading indicator
            binding.progressBar.visibility = View.VISIBLE
            binding.btnGetStarted.isEnabled = false
            
            // Add a small delay for better UX
            Handler(Looper.getMainLooper()).postDelayed({
                navigateToMainActivity()
            }, 500)
        }
    }
    
    private fun navigateToMainActivity() {
        try {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            
            // Add smooth transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            
            // Finish this activity so user can't go back
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
            // Hide loading indicator on error
            binding.progressBar.visibility = View.GONE
            binding.btnGetStarted.isEnabled = true
        }
    }
    
    override fun onBackPressed() {
        // Disable back button on launch screen
        // This prevents users from going back to a blank screen
    }
}
