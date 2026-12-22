package com.example.grademanager.data.repository

import com.example.grademanager.data.dao.UserDao
import com.example.grademanager.data.entity.User
import com.example.grademanager.data.entity.UserRole
import com.example.grademanager.data.entity.UserSummary
import com.example.grademanager.utils.HashedPassword
import com.example.grademanager.utils.PasswordHasher
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class CreateUserResult(val message: String) {
    SUCCESS("Account created"),
    INVALID_USERNAME("Username must be 3-30 letters, numbers, dots, dashes or underscores"),
    WEAK_PASSWORD("Password must be at least 8 characters"),
    USERNAME_TAKEN("That username is already taken"),
    ALREADY_SET_UP("An admin account already exists")
}

class AuthRepository(
    private val userDao: UserDao
) {

    val users = userDao.getAllUsers()

    suspend fun hasAccounts(): Boolean = userDao.countUsers() > 0

    /** Returns the account when the credentials are correct, otherwise null. */
    suspend fun login(username: String, password: String): UserSummary? {

        val user = userDao.findByUsername(normalise(username))

        // Hashing is slow on purpose, so keep it off the main thread.
        val valid = withContext(Dispatchers.Default) {

            if (user == null) {
                // Do the same work, so timing does not reveal which usernames exist.
                PasswordHasher.hash(password)
                false
            } else {
                PasswordHasher.verify(
                    password,
                    HashedPassword(
                        user.passwordHash,
                        user.salt,
                        user.iterations,
                        user.algorithm
                    )
                )
            }
        }

        return if (valid && user != null) {
            UserSummary(user.userId, user.username, user.role)
        } else {
            null
        }
    }

    /** First run only. There is no default password anywhere in the app. */
    suspend fun createFirstAdmin(
        username: String,
        password: String
    ): CreateUserResult =
        validate(username, password)
            ?: if (userDao.insertFirstUser(buildUser(username, password, UserRole.ADMIN))) {
                CreateUserResult.SUCCESS
            } else {
                CreateUserResult.ALREADY_SET_UP
            }

    suspend fun createUser(
        username: String,
        password: String,
        role: UserRole
    ): CreateUserResult =
        validate(username, password)
            ?: if (userDao.insertUser(buildUser(username, password, role)) != -1L) {
                CreateUserResult.SUCCESS
            } else {
                CreateUserResult.USERNAME_TAKEN
            }

    suspend fun deleteUser(userId: Int) = userDao.deleteUser(userId)

    private fun validate(username: String, password: String): CreateUserResult? =
        when {
            !USERNAME.matches(normalise(username)) -> CreateUserResult.INVALID_USERNAME
            password.length < MIN_PASSWORD_LENGTH -> CreateUserResult.WEAK_PASSWORD
            else -> null
        }

    private suspend fun buildUser(
        username: String,
        password: String,
        role: UserRole
    ): User {

        val hashed = withContext(Dispatchers.Default) {
            PasswordHasher.hash(password)
        }

        return User(
            username = normalise(username),
            role = role,
            passwordHash = hashed.hash,
            salt = hashed.salt,
            iterations = hashed.iterations,
            algorithm = hashed.algorithm
        )
    }

    private fun normalise(username: String) =
        username.trim().lowercase(Locale.ROOT)

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
        val USERNAME = Regex("[a-z0-9._-]{3,30}")
    }
}
