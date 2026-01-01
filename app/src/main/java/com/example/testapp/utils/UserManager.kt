package com.example.testapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.testapp.model.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class UserManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_data", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_CURRENT_USER = "current_user"
        private const val KEY_USERS = "users"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
    
    fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        prefs.edit().putString(KEY_CURRENT_USER, userJson).apply()
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply()
        
        // Also save to users list
        val users = getAllUsers().toMutableList()
        val existingUserIndex = users.indexOfFirst { it.id == user.id }
        if (existingUserIndex != -1) {
            users[existingUserIndex] = user
        } else {
            users.add(user)
        }
        val usersJson = gson.toJson(users)
        prefs.edit().putString(KEY_USERS, usersJson).apply()
    }
    
    fun getCurrentUser(): User? {
        val userJson = prefs.getString(KEY_CURRENT_USER, null)
        return if (userJson != null) {
            gson.fromJson(userJson, User::class.java)
        } else null
    }
    
    fun getAllUsers(): List<User> {
        val usersJson = prefs.getString(KEY_USERS, "[]")
        val type = object : TypeToken<List<User>>() {}.type
        return gson.fromJson(usersJson, type)
    }
    
    fun login(username: String, password: String): User? {
        val users = getAllUsers()
        return users.find { it.username == username && it.password == password }
    }
    
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
    
    fun logout() {
        prefs.edit().remove(KEY_CURRENT_USER).apply()
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }
    
    fun isUsernameAvailable(username: String): Boolean {
        val users = getAllUsers()
        return users.none { it.username == username }
    }
    
    fun isEmailAvailable(email: String): Boolean {
        val users = getAllUsers()
        return users.none { it.email == email }
    }
    
    fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }
}
