
package com.example.grademanager.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GradeCalculatorTest {

    @Test
    fun rating_below70_returnsNeedsImprovement() {
        assertEquals("Needs Improvement", GradeCalculator.rating(59.0))
        assertEquals("Needs Improvement", GradeCalculator.rating(60.0))
        assertEquals("Needs Improvement", GradeCalculator.rating(69.0))
    }

    @Test
    fun rating_70to79_returnsSatisfactory() {
        assertEquals("Satisfactory", GradeCalculator.rating(70.0))
        assertEquals("Satisfactory", GradeCalculator.rating(79.0))
    }

    @Test
    fun rating_80to89_returnsGood() {
        assertEquals("Good", GradeCalculator.rating(80.0))
        assertEquals("Good", GradeCalculator.rating(89.0))
    }

    @Test
    fun rating_90to100_returnsExcellent() {
        assertEquals("Excellent", GradeCalculator.rating(90.0))
        assertEquals("Excellent", GradeCalculator.rating(100.0))
    }
}
