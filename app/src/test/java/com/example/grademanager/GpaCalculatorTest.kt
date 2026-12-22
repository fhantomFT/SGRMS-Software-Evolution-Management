package com.example.grademanager

import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.domain.GradeCalculator
import com.example.grademanager.domain.Letter
import com.example.grademanager.domain.asPoints
import org.junit.Assert.*
import org.junit.Test

class GpaCalculatorTest {
    private val subjects = listOf(Subject(1, "A", "Math", creditHours = 1),
        Subject(2, "B", "English", creditHours = 3))

    private fun grade(id: Int, score: Double, term: String = "1", year: String = "2025") =
        Grade(0, 1, id, score, term, year)

    @Test fun boundaries() {
        listOf(0 to Letter.F, 59 to Letter.F, 60 to Letter.D, 69 to Letter.D,
            70 to Letter.C, 79 to Letter.C, 80 to Letter.B, 89 to Letter.B,
            90 to Letter.A, 100 to Letter.A).forEach { (score, expected) ->
            assertEquals(expected, GradeCalculator.letter(score.toDouble()))
        }
        assertEquals(Letter.B, GradeCalculator.letter(89.99))
        assertEquals(listOf(4, 3, 2, 1, 0), Letter.values().map { it.points })
    }

    @Test fun decimalScoresUseTheSameBandsForRatingsAndPoints() {
        listOf(
            Triple(59.99, "Needs Improvement", 0.0),
            Triple(60.0, "Needs Improvement", 1.0),
            Triple(69.99, "Needs Improvement", 1.0),
            Triple(70.0, "Satisfactory", 2.0),
            Triple(79.99, "Satisfactory", 2.0),
            Triple(80.0, "Good", 3.0),
            Triple(89.99, "Good", 3.0),
            Triple(90.0, "Excellent", 4.0)
        ).forEach { (score, rating, points) ->
            assertEquals(rating, GradeCalculator.rating(score))
            assertEquals(points, GradeCalculator.gradePoint(score)!!, 0.0)
        }
        assertNull(GradeCalculator.gradePoint(Double.NaN))
        assertNull(GradeCalculator.gradePoint(100.01))
    }

    @Test fun defaultAndLimits() {
        assertEquals(3, Subject(1, "A", "Math").creditHours)
        for (hours in 0..7) assertEquals(hours in 1..6,
            runCatching { subjects.first().copy(creditHours = hours) }.isSuccess)
    }

    @Test fun weightedTerm() {
        val report = GradeCalculator.calculate(listOf(grade(1, 90.0), grade(2, 70.0)), subjects)
        assertEquals(2.5, report.terms.single().gpa!!, 0.00001)
        assertEquals("2.50", report.cgpa.asPoints())
    }

    @Test fun differentYearsAndTermsWeightedAcrossAllCredits() {
        val report = GradeCalculator.calculate(listOf(grade(1, 90.0), grade(2, 50.0, "2"),
            grade(2, 80.0, year = "2026")), subjects)
        assertEquals(3, report.terms.size)
        assertEquals(7, report.credits)
        assertEquals(13.0 / 7, report.cgpa!!, 0.00001)
        assertEquals("1.86", report.cgpa.asPoints())
    }

    @Test fun emptyIsNotFailure() {
        assertNull(GradeCalculator.calculate(emptyList(), subjects).cgpa)
        assertEquals("0.00", GradeCalculator.calculate(listOf(grade(1, 0.0)), subjects).cgpa.asPoints())
    }

    @Test fun invalidAndOrphanedRecordsAreReported() {
        val report = GradeCalculator.calculate(listOf(grade(3, 88.0), grade(1, -1.0),
            grade(1, Double.NaN), grade(1, 101.0), grade(2, 60.0)), subjects)
        assertEquals(4, report.excluded)
        assertEquals("1.00", report.cgpa.asPoints())
    }
}
