package com.example.mad_assignment.auth

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages user authentication state across the app
 */
object AuthManager {
    private const val PREFS_NAME = "FitNestAuth"
    private const val KEY_USER_ID = "current_user_id"
    private const val KEY_USERNAME = "current_username"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Save the current logged-in user
     */
    fun login(context: Context, userId: Int, username: String) {
        getPrefs(context).edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    /**
     * Clear the current user session
     */
    fun logout(context: Context) {
        getPrefs(context).edit().apply {
            remove(KEY_USER_ID)
            remove(KEY_USERNAME)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }

    /**
     * Get the current logged-in user ID
     */
    fun getCurrentUserId(context: Context): Int {
        return getPrefs(context).getInt(KEY_USER_ID, -1)
    }

    /**
     * Get the current logged-in username
     */
    fun getCurrentUsername(context: Context): String? {
        return getPrefs(context).getString(KEY_USERNAME, null)
    }

    /**
     * Check if a user is logged in
     */
    fun isLoggedIn(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
            && getCurrentUserId(context) != -1
    }
}

