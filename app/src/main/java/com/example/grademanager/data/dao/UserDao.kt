package com.example.grademanager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.grademanager.data.entity.User
import com.example.grademanager.data.entity.UserSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    /** Returns -1 when the username is already taken. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): User?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT userId, username, role FROM users ORDER BY role, username")
    fun getAllUsers(): Flow<List<UserSummary>>

    @Query("DELETE FROM users WHERE userId = :userId")
    suspend fun deleteUser(userId: Int)

    /** One transaction, so first-run setup can only ever create one admin. */
    @Transaction
    suspend fun insertFirstUser(user: User): Boolean =
        countUsers() == 0 && insertUser(user) != -1L
}
