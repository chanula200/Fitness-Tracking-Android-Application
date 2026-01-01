package com.example.testapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.testapp.R
import com.example.testapp.databinding.FragmentProfileBinding
import com.example.testapp.model.User
import com.example.testapp.utils.UserManager

class ProfileFragment : Fragment() {
    
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var userManager: UserManager
    private var currentUser: User? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        userManager = UserManager(requireContext())
        loadUserData()
        setupClickListeners()
    }
    
    private fun loadUserData() {
        currentUser = userManager.getCurrentUser()
        if (currentUser != null) {
            displayUserData(currentUser!!)
        } else {
            // If no user data, redirect to login
            redirectToLogin()
        }
    }
    
    private fun displayUserData(user: User) {
        // Personal Information
        binding.tvFullName.text = "${user.firstName} ${user.lastName}"
        binding.tvUsername.text = "@${user.username}"
        binding.tvEmail.text = user.email
        binding.tvDateOfBirth.text = user.dateOfBirth
        binding.tvGender.text = user.gender
        
        // Fitness Information
        binding.tvHeight.text = "${user.height} cm"
        binding.tvWeight.text = "${user.weight} kg"
        binding.tvFitnessGoal.text = user.fitnessGoal
        binding.tvActivityLevel.text = user.activityLevel
        
        // Account Information
        val joinDate = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(user.createdAt))
        binding.tvJoinDate.text = "Joined $joinDate"
        
        // Calculate BMI if height and weight are available
        calculateAndDisplayBMI(user.height, user.weight)
    }
    
    private fun calculateAndDisplayBMI(heightStr: String, weightStr: String) {
        try {
            val height = heightStr.toFloat() / 100 // Convert cm to meters
            val weight = weightStr.toFloat()
            val bmi = weight / (height * height)
            
            val bmiCategory = when {
                bmi < 18.5 -> "Underweight"
                bmi < 25 -> "Normal weight"
                bmi < 30 -> "Overweight"
                else -> "Obese"
            }
            
            binding.tvBmi.text = String.format("%.1f", bmi)
            binding.tvBmiCategory.text = bmiCategory
            
            // Set BMI category color
            val colorRes = when {
                bmi < 18.5 -> R.color.status_warning
                bmi < 25 -> R.color.status_success
                bmi < 30 -> R.color.status_warning
                else -> R.color.status_error
            }
            binding.tvBmiCategory.setTextColor(resources.getColor(colorRes, null))
            
        } catch (e: Exception) {
            binding.tvBmi.text = "N/A"
            binding.tvBmiCategory.text = "Unable to calculate"
        }
    }
    
    private fun setupClickListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
        
        binding.btnEditProfile.setOnClickListener {
            // TODO: Implement edit profile functionality
            Toast.makeText(requireContext(), "Edit profile feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out? You will need to sign in again to access your data.")
            .setPositiveButton("Log Out") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun performLogout() {
        try {
            // Log out the user using UserManager
            userManager.logout()
            
            // Navigate to LoginActivity
            val intent = android.content.Intent(requireContext(), com.example.testapp.LoginActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            
            // Finish the current activity
            requireActivity().finish()
            
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error logging out", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun redirectToLogin() {
        val intent = android.content.Intent(requireContext(), com.example.testapp.LoginActivity::class.java)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
