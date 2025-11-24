package com.example.mad_assignment.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val password: String, // Store hashed password (for simplicity, storing plain text in this demo)
    val email: String,
    val gender: String,
    val mobileNumber: String,
    val yearOfBirth: String,
    val receiveUpdates: Boolean
)