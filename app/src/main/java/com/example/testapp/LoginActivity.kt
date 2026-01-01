package com.example.testapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.testapp.databinding.ActivityLoginBinding
import com.example.testapp.utils.UserManager

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var userManager: UserManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        userManager = UserManager(this)
        
        setupAnimations()
        setupClickListeners()
        
        // Check if user is already logged in
        if (userManager.isLoggedIn()) {
            navigateToMainActivity()
        }
    }
    
    private fun setupAnimations() {
        // Fade in animation for the logo
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        fadeIn.duration = 1000
        binding.ivAppLogo.startAnimation(fadeIn)
        
        // Slide up animation for the title
        val slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideUp.duration = 800
        slideUp.startOffset = 300
        binding.tvLoginTitle.startAnimation(slideUp)
        
        // Slide up animation for the subtitle
        val slideUpDelayed = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideUpDelayed.duration = 800
        slideUpDelayed.startOffset = 500
        binding.tvLoginSubtitle.startAnimation(slideUpDelayed)
        
        // Fade in animation for the form
        val fadeInDelayed = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        fadeInDelayed.duration = 1000
        fadeInDelayed.startOffset = 700
        binding.llLoginForm.startAnimation(fadeInDelayed)
        
        // Scale animation for the buttons
        val scaleUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        scaleUp.duration = 800
        scaleUp.startOffset = 1000
        binding.btnLogin.startAnimation(scaleUp)
        binding.btnCreateAccount.startAnimation(scaleUp)
    }
    
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }
        
        binding.btnCreateAccount.setOnClickListener {
            navigateToRegistration()
        }
        
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
    }
    
    private fun attemptLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        
        if (validateInput(username, password)) {
            showLoading(true)
            
            // Simulate network delay for better UX
            binding.root.postDelayed({
                val user = userManager.login(username, password)
                if (user != null) {
                    userManager.saveUser(user)
                    Toast.makeText(this, "Welcome back, ${user.firstName}!", Toast.LENGTH_SHORT).show()
                    navigateToMainActivity()
                } else {
                    showLoading(false)
                    Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
                }
            }, 1000)
        }
    }
    
    private fun validateInput(username: String, password: String): Boolean {
        var isValid = true
        
        if (username.isEmpty()) {
            binding.tilUsername.error = "Username is required"
            isValid = false
        } else {
            binding.tilUsername.error = null
        }
        
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }
        
        return isValid
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
        binding.btnCreateAccount.isEnabled = !show
    }
    
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
    
    private fun navigateToRegistration() {
        val intent = Intent(this, RegistrationActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}
