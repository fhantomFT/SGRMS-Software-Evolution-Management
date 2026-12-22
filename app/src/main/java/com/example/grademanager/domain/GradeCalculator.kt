package com.example.grademanager.domain

/**
 -> Centralised grading logic for student performance ratings.

 -> CR-01: Preventive refactoring to eliminate duplicated
 -> performance-rating conditions across application screens.
 */
object GradeCalculator {


    fun rating(score: Double): String {
        return when {
            score >= 90 -> "Excellent"
            score >= 80 -> "Good"
            score >= 70 -> "Satisfactory"
            else -> "Needs Improvement"
        }
    }
}
