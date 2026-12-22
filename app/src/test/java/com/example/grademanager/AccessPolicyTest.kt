package com.example.grademanager

import com.example.grademanager.data.entity.UserRole
import com.example.grademanager.utils.AccessPolicy
import org.junit.Assert.*
import org.junit.Test

class AccessPolicyTest {

    private val adminOnly = listOf("manage_users", "add_student",
        "edit_student/{studentId}", "add_subject", "edit_subject/{subjectId}")

    private val shared = listOf("dashboard", "students", "subjects", "grades",
        "add_grade", "edit_grade/{gradeId}", "reports", "progress", "more")

    @Test fun signedOutUsersOnlySeeSplashAndLogin() {
        assertTrue(AccessPolicy.canOpen(null, "splash"))
        assertTrue(AccessPolicy.canOpen(null, "login"))
        (adminOnly + shared).forEach { assertFalse(it, AccessPolicy.canOpen(null, it)) }
    }

    @Test fun teachersCannotOpenAdminScreens() {
        shared.forEach { assertTrue(it, AccessPolicy.canOpen(UserRole.TEACHER, it)) }
        adminOnly.forEach { assertFalse(it, AccessPolicy.canOpen(UserRole.TEACHER, it)) }
    }

    @Test fun adminsCanOpenEverything() {
        (adminOnly + shared).forEach { assertTrue(it, AccessPolicy.canOpen(UserRole.ADMIN, it)) }
    }
}
