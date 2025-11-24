package com.example.mad_assignment.data

import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    // We will assume a single user for simplicity. The ID will be 1.
    val user: Flow<User?> = userDao.getFirstUser()

    fun getUserByIdFlow(userId: Int): Flow<User?> {
        return userDao.getUserById(userId)
    }

    suspend fun insertOrUpdate(user: User): Long {
        // If user has ID > 0, it exists and should be updated
        return if (user.id > 0) {
            try {
                userDao.updateUser(user)
                user.id.toLong()
            } catch (e: Exception) {
                // If update fails, insert with replace strategy
                userDao.insertUser(user)
            }
        } else {
            // New user, insert it and return generated ID
            userDao.insertUser(user)
        }
    }

    suspend fun authenticate(username: String, password: String): User? {
        val user = userDao.getUserByUsername(username)
        return if (user?.password == password) user else null
    }

    suspend fun getUserById(userId: Int): User? {
        return userDao.getUserByIdSync(userId)
    }
}