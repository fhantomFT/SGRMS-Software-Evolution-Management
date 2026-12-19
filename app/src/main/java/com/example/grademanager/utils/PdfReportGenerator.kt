package com.example.grademanager.utils

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Student
import com.example.grademanager.data.entity.Subject
import java.io.File
import android.os.Environment
object PdfReportGenerator {


    fun generateReportCard(
        context: Context,
        student: Student,
        grades: List<Grade>,
        subjects: List<Subject>,
        averageScore: Double,
        performanceRating: String
    ): File {

        android.util.Log.d(
            "PDF_EXPORT",
            "Generating PDF for ${student.studentCode}"
        )

        val document = PdfDocument()

        val pageInfo =
            PdfDocument.PageInfo.Builder(
                595,
                842,
                1
            ).create()

        val page =
            document.startPage(pageInfo)

        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
        }

        val headerPaint = Paint().apply {
            textSize = 16f
            isFakeBoldText = true
        }

        val textPaint = Paint().apply {
            textSize = 12f
        }

        var y = 50

        canvas.drawText(
            "SGRMS",
            40f,
            y.toFloat(),
            titlePaint
        )

        y += 30

        canvas.drawText(
            "Academic Report Card",
            40f,
            y.toFloat(),
            headerPaint
        )

        y += 40

        canvas.drawText(
            "Student Name: ${student.studentName}",
            40f,
            y.toFloat(),
            textPaint
        )

        y += 20

        canvas.drawText(
            "Student Code: ${student.studentCode}",
            40f,
            y.toFloat(),
            textPaint
        )

        y += 20

        canvas.drawText(
            "Class: ${student.className}",
            40f,
            y.toFloat(),
            textPaint
        )

        y += 20

        canvas.drawText(
            "Gender: ${student.gender}",
            40f,
            y.toFloat(),
            textPaint
        )

        y += 40

        canvas.drawText(
            "Average Score: ${
                String.format("%.1f", averageScore)
            }",
            40f,
            y.toFloat(),
            textPaint
        )

        y += 20

        canvas.drawText(
            "Performance: $performanceRating",
            40f,
            y.toFloat(),
            textPaint
        )

        y += 40

        canvas.drawText(
            "Subject Results",
            40f,
            y.toFloat(),
            headerPaint
        )

        y += 25

        grades.forEach { grade ->

            val subjectName =
                subjects.find {
                    it.subjectId ==
                            grade.subjectId
                }?.subjectName ?: "Unknown"

            canvas.drawText(
                "$subjectName : ${grade.score}",
                40f,
                y.toFloat(),
                textPaint
            )

            y += 20
        }

        document.finishPage(page)


        val documentsDir =
            context.getExternalFilesDir(
                Environment.DIRECTORY_DOCUMENTS
            )

        documentsDir?.mkdirs()

        val file = File(
            documentsDir,
            "${student.studentCode}_ReportCard.pdf"
        )

        file.createNewFile()

        document.writeTo(
            file.outputStream()
        )

        document.close()

        android.util.Log.d(
            "PDF_EXPORT",
            "Saved PDF: ${file.absolutePath}"
        )

        return file
    }
}