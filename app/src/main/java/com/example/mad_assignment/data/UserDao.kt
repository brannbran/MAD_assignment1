package com.example.mad_assignment.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    // Using OnConflictStrategy.REPLACE means if we insert a user with an existing ID, it will be replaced.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long // Returns the generated ID

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM user WHERE id = :id")
    fun getUserById(id: Int): Flow<User?>

    @Query("SELECT * FROM user WHERE id = :id")
    suspend fun getUserByIdSync(id: Int): User?

    // A helper to get the very first user, since we'll only have one.
    @Query("SELECT * FROM user ORDER BY id ASC LIMIT 1")
    fun getFirstUser(): Flow<User?>

    // Authentication queries
    @Query("SELECT * FROM user WHERE name = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?
}