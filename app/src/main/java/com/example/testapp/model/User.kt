package com.example.testapp.model

data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val height: String = "",
    val weight: String = "",
    val fitnessGoal: String = "",
    val activityLevel: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
