package com.example.mad_assignment

import android.app.Application
import com.example.mad_assignment.data.AppDatabase
import com.example.mad_assignment.data.User
import com.example.mad_assignment.data.UserRepository
import com.example.mad_assignment.data.WorkoutRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WorkoutApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val workoutRepository by lazy { WorkoutRepository(database.workoutDao()) }
    val userRepository by lazy { UserRepository(database.userDao()) }

    override fun onCreate() {
        super.onCreate()

        // Initialize default test account
        CoroutineScope(Dispatchers.IO).launch {
            createDefaultTestAccount()
        }
    }

    private suspend fun createDefaultTestAccount() {
        // Check if test user already exists
        val existingUser = database.userDao().getUserByUsername("TestUser1")

        if (existingUser == null) {
            // Create default test account
            val testUser = User(
                id = 0, // Auto-generate ID
                name = "TestUser1",
                password = "TestPassword1",
                email = "testuser1@fitnest.com",
                gender = "Prefer not to say",
                mobileNumber = "12345678",
                yearOfBirth = "1990",
                receiveUpdates = false
            )
            database.userDao().insertUser(testUser)
        }
    }
}