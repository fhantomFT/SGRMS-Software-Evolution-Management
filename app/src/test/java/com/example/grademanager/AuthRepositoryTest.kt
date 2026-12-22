package com.example.grademanager

import com.example.grademanager.data.dao.UserDao
import com.example.grademanager.data.entity.User
import com.example.grademanager.data.entity.UserRole
import com.example.grademanager.data.entity.UserSummary
import com.example.grademanager.data.repository.AuthRepository
import com.example.grademanager.data.repository.CreateUserResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AuthRepositoryTest {

    private val dao = FakeUserDao()
    private val repository = AuthRepository(dao)

    @Test fun oldHardcodedCredentialNoLongerWorks() = runBlocking {
        assertFalse(repository.hasAccounts())
        assertNull(repository.login("admin", "admin123"))
    }

    @Test fun firstAdminCanSignInAndSetupRunsOnlyOnce() = runBlocking {
        assertEquals(CreateUserResult.SUCCESS, repository.createFirstAdmin("Head", "long-password"))
        assertEquals(UserRole.ADMIN, repository.login(" HEAD ", "long-password")?.role)
        assertNull(repository.login("head", "wrong-password"))
        assertEquals(
            CreateUserResult.ALREADY_SET_UP,
            repository.createFirstAdmin("intruder", "long-password")
        )
        assertEquals(1, dao.rows.size)
    }

    @Test fun teacherKeepsTeacherRole() = runBlocking {
        repository.createUser("cikgu.ali", "long-password", UserRole.TEACHER)
        assertEquals(UserRole.TEACHER, repository.login("cikgu.ali", "long-password")?.role)
    }

    @Test fun rejectsBadInputAndDuplicates() = runBlocking {
        assertEquals(CreateUserResult.INVALID_USERNAME, repository.createUser("a b", "long-password", UserRole.TEACHER))
        assertEquals(CreateUserResult.WEAK_PASSWORD, repository.createUser("teacher", "short", UserRole.TEACHER))
        assertEquals(CreateUserResult.SUCCESS, repository.createUser("teacher", "long-password", UserRole.TEACHER))
        assertEquals(CreateUserResult.USERNAME_TAKEN, repository.createUser("TEACHER", "long-password", UserRole.TEACHER))
    }

    @Test fun plainPasswordIsNeverStored() = runBlocking {
        repository.createUser("teacher", "long-password", UserRole.TEACHER)
        assertFalse(dao.rows.single().toString().contains("long-password"))
    }

    private class FakeUserDao : UserDao {
        val rows = mutableListOf<User>()

        override suspend fun insertUser(user: User): Long {
            if (rows.any { it.username == user.username }) return -1
            rows += user.copy(userId = rows.size + 1)
            return rows.size.toLong()
        }

        override suspend fun findByUsername(username: String) = rows.find { it.username == username }
        override suspend fun countUsers() = rows.size
        override fun getAllUsers(): Flow<List<UserSummary>> = flowOf(emptyList())
        override suspend fun deleteUser(userId: Int) { rows.removeAll { it.userId == userId } }
    }
}
