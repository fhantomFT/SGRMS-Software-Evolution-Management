package com.example.grademanager.domain

import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Subject
import java.util.Locale

enum class Letter(val points: Int) { A(4), B(3), C(2), D(1), F(0) }

data class CourseResult(val subject: Subject, val score: Double, val letter: Letter)

data class TermResult(val year: String, val term: String, val courses: List<CourseResult>) {
    val credits = courses.sumOf { it.subject.creditHours }
    val gpa = GradeCalculator.gpa(courses)
}

data class Transcript(val terms: List<TermResult>, val excluded: Int) {
    val credits = terms.sumOf { it.credits }
    val cgpa = GradeCalculator.cgpa(terms)
}

fun Double?.asPoints() = this?.let { String.format(Locale.US, "%.2f", it) } ?: "—"

/** CR-01 ratings and CR-02 transcript bands (Table 3.2a) share the same cutoffs. */
object GradeCalculator {
    private fun band(score: Double): Letter = when {
        score >= 90 -> Letter.A
        score >= 80 -> Letter.B
        score >= 70 -> Letter.C
        score >= 60 -> Letter.D
        else -> Letter.F
    }

    fun rating(score: Double): String = when (band(score)) {
        Letter.A -> "Excellent"
        Letter.B -> "Good"
        Letter.C -> "Satisfactory"
        Letter.D, Letter.F -> "Needs Improvement"
    }

    fun letter(score: Double): Letter? =
        if (score in 0.0..100.0) band(score) else null

    fun gradePoint(score: Double): Double? = letter(score)?.points?.toDouble()

    fun gpa(courses: List<CourseResult>): Double? {
        val credits = courses.sumOf { it.subject.creditHours }
        if (credits == 0) return null
        val points = courses.sumOf { it.subject.creditHours * it.letter.points }
        return points.toDouble() / credits
    }

    // Weight every course directly, even when terms carry different credit totals.
    fun cgpa(terms: List<TermResult>): Double? = gpa(terms.flatMap { it.courses })

    fun calculate(grades: List<Grade>, subjects: List<Subject>): Transcript {
        val byId = subjects.associateBy { it.subjectId }
        val terms = grades.groupBy { it.schoolYear.trim() to it.term.trim() }
            .mapNotNull { (period, records) ->
                val courses = records.mapNotNull course@ { grade ->
                    val subject = byId[grade.subjectId] ?: return@course null
                    val letter = letter(grade.score) ?: return@course null
                    CourseResult(subject, grade.score, letter)
                }.sortedBy { it.subject.subjectCode }
                if (courses.isEmpty()) null else TermResult(period.first, period.second, courses)
            }.sortedWith(compareBy({ it.year }, { it.term }))
        return Transcript(terms, grades.size - terms.sumOf { it.courses.size })
    }
}
