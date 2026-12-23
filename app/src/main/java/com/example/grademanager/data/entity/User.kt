package com.example.grademanager.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole(val label: String) {
    ADMIN("Admin"),
    TEACHER("Teacher")
}

/**
 * A login account. The password itself is never stored, only the PBKDF2 output
 * and the parameters needed to repeat the calculation at login.
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class User(

    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,

    val username: String,

    val role: UserRole,

    val passwordHash: String,

    val salt: String,

    val iterations: Int,

    val algorithm: String
)

/** What the UI is allowed to see: no hash and no salt. */
data class UserSummary(
    val userId: Int,
    val username: String,
    val role: UserRole
)
