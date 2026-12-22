package com.example.grademanager

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import com.example.grademanager.data.database.AppDatabase
import com.example.grademanager.data.database.DatabaseProvider
import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Student
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.domain.GradeCalculator
import com.example.grademanager.utils.PdfReportGenerator
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class TranscriptTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper = MigrationTestHelper(instrumentation, AppDatabase::class.java)

    @Test fun preserveRecordsAndDefaultCreditHours() {
        val name = "migration-test"
        helper.createDatabase(name, 3).apply {
            execSQL("INSERT INTO students VALUES (7, 'S7', 'Alex', 'M', '6A', 'Active')")
            execSQL("INSERT INTO subjects VALUES (8, 'CS', 'Computing', 'Core')")
            execSQL("INSERT INTO grades VALUES (9, 7, 8, 88.5, 'Term 1', '2026')")
            close()
        }
        helper.runMigrationsAndValidate(name, 4, true, DatabaseProvider.MIGRATION_3_4).use { db ->
            db.query("""SELECT studentCode, subjectName, score, credit_hours FROM grades
                JOIN students USING(studentId) JOIN subjects USING(subjectId) WHERE gradeId = 9""").use {
                assertTrue(it.moveToFirst())
                assertEquals("S7", it.getString(0))
                assertEquals("Computing", it.getString(1))
                assertEquals(88.5, it.getDouble(2), 0.0)
                assertEquals(3, it.getInt(3))
            }
        }
    }

    @Test fun transcriptSpansMultiplePages() {
        val subjects = (1..65).map { Subject(it, "CS$it", "Computing and Information Systems $it") }
        val grades = subjects.map { Grade(it.subjectId, 7, it.subjectId, 88.5, "Term 1", "2026") }
        val file = PdfReportGenerator.generateReportCard(instrumentation.targetContext,
            Student(7, "S7", "Alex", "M", "6A", "Active"),
            GradeCalculator.calculate(grades, subjects), 88.5, "Good")
        PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use {
            assertEquals(3, it.pageCount)
        }
    }
}
