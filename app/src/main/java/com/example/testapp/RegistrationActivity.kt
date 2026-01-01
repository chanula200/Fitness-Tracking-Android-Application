package com.example.testapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.testapp.databinding.ActivityRegistrationBinding
import com.example.testapp.model.User
import com.example.testapp.utils.UserManager

class RegistrationActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegistrationBinding
    private lateinit var userManager: UserManager
    
    private val fitnessGoals = listOf("Weight Loss", "Muscle Gain", "General Fitness", "Endurance", "Flexibility")
    private val activityLevels = listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active", "Extremely Active")
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        userManager = UserManager(this)
        
        setupAnimations()
        setupSpinners()
        setupClickListeners()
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
        binding.tvRegistrationTitle.startAnimation(slideUp)
        
        // Slide up animation for the subtitle
        val slideUpDelayed = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideUpDelayed.duration = 800
        slideUpDelayed.startOffset = 500
        binding.tvRegistrationSubtitle.startAnimation(slideUpDelayed)
        
        // Fade in animation for the form
        val fadeInDelayed = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        fadeInDelayed.duration = 1000
        fadeInDelayed.startOffset = 700
        binding.llRegistrationForm.startAnimation(fadeInDelayed)
        
        // Scale animation for the button
        val scaleUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        scaleUp.duration = 800
        scaleUp.startOffset = 1000
        binding.btnCreateAccount.startAnimation(scaleUp)
    }
    
    private fun setupSpinners() {
        // Fitness Goals Spinner
        val fitnessGoalsAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, fitnessGoals)
        fitnessGoalsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFitnessGoal.adapter = fitnessGoalsAdapter
        
        // Activity Level Spinner
        val activityLevelAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, activityLevels)
        activityLevelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerActivityLevel.adapter = activityLevelAdapter
        
        // Gender Spinner
        val genderOptions = listOf("Male", "Female", "Other", "Prefer not to say")
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genderOptions)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGender.adapter = genderAdapter
    }
    
    private fun setupClickListeners() {
        binding.btnCreateAccount.setOnClickListener {
            attemptRegistration()
        }
        
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
    }
    
    private fun attemptRegistration() {
        if (validateInput()) {
            showLoading(true)
            
            // Simulate network delay for better UX
            binding.root.postDelayed({
                val user = createUser()
                userManager.saveUser(user)
                Toast.makeText(this, "Account created successfully! Welcome, ${user.firstName}!", Toast.LENGTH_SHORT).show()
                navigateToMainActivity()
            }, 1500)
        }
    }
    
    private fun createUser(): User {
        return User(
            id = userManager.generateUserId(),
            username = binding.etUsername.text.toString().trim(),
            email = binding.etEmail.text.toString().trim(),
            password = binding.etPassword.text.toString().trim(),
            firstName = binding.etFirstName.text.toString().trim(),
            lastName = binding.etLastName.text.toString().trim(),
            dateOfBirth = binding.etDateOfBirth.text.toString().trim(),
            gender = binding.spinnerGender.selectedItem.toString(),
            height = binding.etHeight.text.toString().trim(),
            weight = binding.etWeight.text.toString().trim(),
            fitnessGoal = binding.spinnerFitnessGoal.selectedItem.toString(),
            activityLevel = binding.spinnerActivityLevel.selectedItem.toString()
        )
    }
    
    private fun validateInput(): Boolean {
        var isValid = true
        
        // Username validation
        val username = binding.etUsername.text.toString().trim()
        if (username.isEmpty()) {
            binding.tilUsername.error = "Username is required"
            isValid = false
        } else if (username.length < 3) {
            binding.tilUsername.error = "Username must be at least 3 characters"
            isValid = false
        } else if (!userManager.isUsernameAvailable(username)) {
            binding.tilUsername.error = "Username already exists"
            isValid = false
        } else {
            binding.tilUsername.error = null
        }
        
        // Email validation
        val email = binding.etEmail.text.toString().trim()
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Please enter a valid email"
            isValid = false
        } else if (!userManager.isEmailAvailable(email)) {
            binding.tilEmail.error = "Email already exists"
            isValid = false
        } else {
            binding.tilEmail.error = null
        }
        
        // Password validation
        val password = binding.etPassword.text.toString().trim()
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }
        
        // Confirm Password validation
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = "Please confirm your password"
            isValid = false
        } else if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        } else {
            binding.tilConfirmPassword.error = null
        }
        
        // First Name validation
        val firstName = binding.etFirstName.text.toString().trim()
        if (firstName.isEmpty()) {
            binding.tilFirstName.error = "First name is required"
            isValid = false
        } else {
            binding.tilFirstName.error = null
        }
        
        // Last Name validation
        val lastName = binding.etLastName.text.toString().trim()
        if (lastName.isEmpty()) {
            binding.tilLastName.error = "Last name is required"
            isValid = false
        } else {
            binding.tilLastName.error = null
        }
        
        // Date of Birth validation
        val dateOfBirth = binding.etDateOfBirth.text.toString().trim()
        if (dateOfBirth.isEmpty()) {
            binding.tilDateOfBirth.error = "Date of birth is required"
            isValid = false
        } else {
            binding.tilDateOfBirth.error = null
        }
        
        // Height validation
        val height = binding.etHeight.text.toString().trim()
        if (height.isEmpty()) {
            binding.tilHeight.error = "Height is required"
            isValid = false
        } else {
            binding.tilHeight.error = null
        }
        
        // Weight validation
        val weight = binding.etWeight.text.toString().trim()
        if (weight.isEmpty()) {
            binding.tilWeight.error = "Weight is required"
            isValid = false
        } else {
            binding.tilWeight.error = null
        }
        
        return isValid
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnCreateAccount.isEnabled = !show
    }
    
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}
