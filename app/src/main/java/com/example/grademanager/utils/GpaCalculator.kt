package com.example.grademanager.utils

import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Subject
import java.util.Locale

enum class Letter(val points: Int) { A(4), B(3), C(2), D(1), F(0) }

data class CourseResult(val subject: Subject, val score: Double, val letter: Letter)

data class TermResult(val year: String, val term: String, val courses: List<CourseResult>) {
    val credits = courses.sumOf { it.subject.creditHours }
    val qualityPoints = courses.sumOf { it.subject.creditHours * it.letter.points }
    val gpa = qualityPoints.toDouble() / credits
}

data class Transcript(val terms: List<TermResult>, val excluded: Int) {
    val credits = terms.sumOf { it.credits }
    val cgpa = if (credits == 0) null else terms.sumOf { it.qualityPoints }.toDouble() / credits
}

fun Double?.asPoints() = this?.let { String.format(Locale.US, "%.2f", it) } ?: "—"

object GpaCalculator {
    // CR-02 Table 3.2a. Delegate this mapping to CR-01 when integrated.
    fun letter(score: Double): Letter? = when {
        score !in 0.0..100.0 -> null
        score >= 90 -> Letter.A
        score >= 80 -> Letter.B
        score >= 70 -> Letter.C
        score >= 60 -> Letter.D
        else -> Letter.F
    }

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
