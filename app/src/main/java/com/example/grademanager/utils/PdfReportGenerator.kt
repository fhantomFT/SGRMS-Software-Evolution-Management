package com.example.grademanager.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.text.TextUtils
import android.text.TextPaint
import com.example.grademanager.data.entity.Student
import com.example.grademanager.domain.Transcript
import com.example.grademanager.domain.asPoints
import java.io.File

object PdfReportGenerator {
    fun generateReportCard(
        context: Context,
        student: Student,
        transcript: Transcript,
        averageScore: Double,
        performanceRating: String
    ): File {
        val directory = requireNotNull(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS))
        val file = File(directory, "Transcript_${student.studentId}.pdf")
        val pdf = PdfDocument()
        try {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG)
            val navy = Color.rgb(22, 46, 78)
            var number = 0
            fun newPage() = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, ++number).create())
            var page = newPage()
            var y = 0

            fun text(value: String, x: Int, width: Int, size: Float = 11f, bold: Boolean = false) {
                paint.color = navy
                paint.textSize = size
                paint.isFakeBoldText = bold
                val line = TextUtils.ellipsize(value.replace('\n', ' '), paint, width.toFloat(), TextUtils.TruncateAt.END)
                page.canvas.drawText(line.toString(), x.toFloat(), y.toFloat(), paint)
            }

            fun header() {
                y = 48
                text("SGRMS   /   Academic Transcript", 36, 450, 21f, true)
                text("Page $number", 500, 65)
                y += 29
                text(student.studentName, 36, 320, 14f, true)
                text(student.studentCode, 370, 190)
                y += 20
                text("Class: ${student.className}     Gender: ${student.gender}", 36, 520)
                y += 22
                text("Average score: ${averageScore.asPoints()}     Performance: $performanceRating", 36, 520)
                y += 26
                text("CGPA  ${transcript.cgpa.asPoints()} / 4.00      |      Total credit hours  ${transcript.credits}", 36, 520, 14f, true)
                y += 20
                if (transcript.excluded > 0) {
                    text("Excluded ${transcript.excluded} result(s): missing subjects or invalid scores.", 36, 520)
                    y += 20
                }
                paint.color = Color.rgb(201, 157, 54)
                page.canvas.drawRect(36f, y.toFloat(), 559f, y + 2f, paint)
                y += 26
            }

            fun nextPage() {
                pdf.finishPage(page)
                page = newPage()
                header()
            }

            fun columns(values: List<String>, bold: Boolean) {
                val positions = listOf(36, 114, 313, 376, 438, 500, 565)
                values.forEachIndexed { i, value ->
                    text(value, positions[i], positions[i + 1] - positions[i] - 5, bold = bold)
                }
                y += 21
            }

            header()
            if (transcript.terms.isEmpty()) text("No graded subjects available.", 36, 520)
            for (period in transcript.terms) {
                fun termHeader() {
                    text("${period.year}   /   ${period.term}", 36, 320, 13f, true)
                    text("${period.credits} cr     GPA ${period.gpa.asPoints()}", 376, 183, 12f, true)
                    y += 23
                    columns(listOf("Code", "Subject", "Credits", "Score", "Grade", "Points"), true)
                }
                if (y + 44 > 794) nextPage()
                termHeader()
                for (course in period.courses) {
                    if (y > 794) {
                        nextPage()
                        termHeader()
                    }
                    columns(listOf(course.subject.subjectCode, course.subject.subjectName,
                        course.subject.creditHours.toString(), course.score.toString(),
                        course.letter.name, course.letter.points.toDouble().asPoints()), false)
                }
                y += 14
            }
            pdf.finishPage(page)
            file.outputStream().use { pdf.writeTo(it) }
        } finally {
            pdf.close()
        }
        return file
    }
}
