package com.example.grademanager.utils

import com.example.grademanager.data.entity.UserRole

/** The single place that says what each role may open. */
object AccessPolicy {

    private val publicRoutes = setOf("splash", "login")

    private val adminRoutes = setOf(
        "manage_users",
        "add_student",
        "edit_student",
        "add_subject",
        "edit_subject"
    )

    fun isPublic(route: String): Boolean = route in publicRoutes

    /** [route] may be a pattern such as "edit_student/{studentId}". */
    fun canOpen(role: UserRole?, route: String): Boolean =
        when (role) {
            null -> isPublic(route)
            UserRole.ADMIN -> true
            UserRole.TEACHER -> route.substringBefore("/") !in adminRoutes
        }
}
