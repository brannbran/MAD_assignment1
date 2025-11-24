package com.example.mad_assignment.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int = 1, // Links workout to user (default to 1 for single-user app)
    val name: String,
    val category: String,
    val duration: String?,
    val date: String?,
    val time: String?,
    val enjoymentRating: String,
    val comments: String?
)