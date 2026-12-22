package com.example.grademanager.modules.progress

import android.content.ActivityNotFoundException
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold
import com.example.grademanager.ui.theme.SuccessGreen
import com.example.grademanager.viewmodel.GradeViewModel
import com.example.grademanager.viewmodel.StudentViewModel
import com.example.grademanager.viewmodel.SubjectViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.grademanager.utils.PdfReportGenerator
import android.content.Intent
import com.example.grademanager.utils.GpaCalculator
import com.example.grademanager.utils.asPoints
import androidx.compose.runtime.remember
import androidx.compose.foundation.horizontalScroll
import androidx.core.content.FileProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentProgressDetailScreen(
    studentId: Int,
    studentViewModel: StudentViewModel,
    gradeViewModel: GradeViewModel,
    subjectViewModel: SubjectViewModel,
    onBack: () -> Unit
) {

    val students by
    studentViewModel.students.collectAsState()

    val grades by
    gradeViewModel.grades.collectAsState()

    val subjects by
    subjectViewModel.subjects.collectAsState()

    val context = LocalContext.current

    val student =
        students.find {
            it.studentId == studentId
        }

    if (student == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Text("Student not found")
        }

        return
    }

    val studentGrades =
        grades.filter {
            it.studentId == studentId
        }

    val transcript = remember(studentGrades, subjects) {
        GpaCalculator.calculate(studentGrades, subjects)
    }

    val averageScore =
        studentGrades
            .map { it.score }
            .average()
            .takeIf { !it.isNaN() }
            ?: 0.0

    val highestGrade =
        studentGrades.maxByOrNull {
            it.score
        }

    val lowestGrade =
        studentGrades.minByOrNull {
            it.score
        }

    val highestSubject =
        subjects.find {
            it.subjectId ==
                    highestGrade?.subjectId
        }?.subjectName ?: "-"

    val lowestSubject =
        subjects.find {
            it.subjectId ==
                    lowestGrade?.subjectId
        }?.subjectName ?: "-"

    val performanceRating =
        when {

            averageScore >= 90 ->
                "Excellent"

            averageScore >= 80 ->
                "Good"

            averageScore >= 70 ->
                "Satisfactory"

            else ->
                "Needs Improvement"
        }

    val ratingColor =
        when {

            averageScore >= 90 ->
                SuccessGreen

            averageScore >= 80 ->
                SecondaryGold

            averageScore >= 70 ->
                Color(0xFFFF9800)

            else ->
                Color.Red
        }

    Scaffold(
        containerColor = BackgroundGray
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(
                    rememberScrollState()
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryNavy)
                    .padding(24.dp)
            ) {

                IconButton(
                    onClick = onBack
                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,

                        contentDescription = null,

                        tint = Color.White
                    )
                }

                Text(
                    text = "Academic Report Card",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = student.studentName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = student.studentCode,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Text(
                    text = student.className,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Card(
                    shape =
                        RoundedCornerShape(20.dp),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                PrimaryNavy
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = "Average Score",

                            color = Color.White
                        )

                        Text(
                            text =
                                String.format(
                                    "%.1f",
                                    averageScore
                                ),

                            color = Color.White,

                            style =
                                MaterialTheme.typography.headlineLarge,

                            fontWeight =
                                FontWeight.Bold
                        )



                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        AssistChip(
                            onClick = {},

                            label = {
                                Text(
                                    performanceRating
                                )
                            },

                            colors =
                                AssistChipDefaults.assistChipColors(
                                    containerColor =
                                        ratingColor
                                )
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Card(
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        SectionTitle(
                            "Student Information"
                        )

                        ReportRow(
                            "Student Code",
                            student.studentCode
                        )

                        ReportRow(
                            "Gender",
                            student.gender
                        )

                        ReportRow(
                            "Class",
                            student.className
                        )

                        ReportRow(
                            "Status",
                            student.status
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Card(
                    shape =
                        RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(16.dp)
                    ) {

                        SectionTitle(
                            "Academic Standing"
                        )

                        ReportRow(
                            "Performance",
                            performanceRating
                        )

                        ReportRow(
                            "Highest Subject",
                            "$highestSubject (${highestGrade?.score ?: 0.0})"
                        )

                        ReportRow(
                            "Lowest Subject",
                            "$lowestSubject (${lowestGrade?.score ?: 0.0})"
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("Academic Transcript")
                    Text("CGPA  ${transcript.cgpa.asPoints()}   /   4.00",
                        color = PrimaryNavy, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                    Text("Total credit hours: ${transcript.credits}")
                    if (transcript.terms.isEmpty()) Text("No graded subjects available.")
                    if (transcript.excluded > 0) {
                        Text("${transcript.excluded} result(s) excluded due to missing subjects or invalid scores.",
                            color = MaterialTheme.colorScheme.error)
                    }
                    transcript.terms.forEach { period ->
                        HorizontalDivider(Modifier.padding(vertical = 12.dp))
                        Text("${period.year} • ${period.term}", fontWeight = FontWeight.Bold)
                        Text("GPA ${period.gpa.asPoints()}   •   ${period.credits} credit hours", color = PrimaryNavy)
                        period.courses.forEach { course ->
                            Spacer(Modifier.height(10.dp))
                            Text("${course.subject.subjectCode}  ${course.subject.subjectName}")
                            Text("${course.subject.creditHours} cr   •   ${course.score}   •   ${course.letter} (${course.letter.points.toDouble().asPoints()})",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            val chartLabels =
                    studentGrades.map { grade ->

                        subjects.find {
                            it.subjectId ==
                                    grade.subjectId
                        }?.subjectName ?: ""
                    }

                val chartScores =
                    studentGrades.map {
                        it.score
                    }

                Card(
                    shape =
                        RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(16.dp)
                    ) {

                        SectionTitle(
                            "Academic Performance"
                        )

                        Button(
                            onClick = {

                                try {

                                    val file =
                                        PdfReportGenerator.generateReportCard(
                                            context = context,
                                            student = student,
                                            transcript = transcript,
                                            averageScore = averageScore,
                                            performanceRating = performanceRating
                                        )

                                    val uri =
                                        FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.provider",
                                            file
                                        )

                                    val intent = Intent(
                                        Intent.ACTION_VIEW
                                    ).apply {

                                        setDataAndType(
                                            uri,
                                            "application/pdf"
                                        )

                                        addFlags(
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )

                                        addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                        )
                                    }

                                    context.startActivity(intent)

                                } catch (e: ActivityNotFoundException) {

                                    android.widget.Toast
                                        .makeText(
                                            context,
                                            "No PDF viewer installed",
                                            android.widget.Toast.LENGTH_LONG
                                        )
                                        .show()

                                } catch (e: Exception) {

                                    android.widget.Toast
                                        .makeText(
                                            context,
                                            "Export failed: ${e.message}",
                                            android.widget.Toast.LENGTH_LONG
                                        )
                                        .show()

                                    e.printStackTrace()
                                }

                            }
                        ) {

                            Text("Export PDF")
                        }

                        SubjectPerformanceChart(
                            labels = chartLabels,
                            scores = chartScores
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Card(
                    shape =
                        RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(16.dp)
                    ) {

                        SectionTitle(
                            "Subject Results"
                        )

                        studentGrades.forEach { grade ->

                            val subjectName =
                                subjects.find {
                                    it.subjectId ==
                                            grade.subjectId
                                }?.subjectName
                                    ?: "Unknown"

                            val rating = when {

                                grade.score >= 90 ->
                                    "Excellent"

                                grade.score >= 80 ->
                                    "Good"

                                grade.score >= 70 ->
                                    "Satisfactory"

                                else ->
                                    "Needs Improvement"
                            }

                            ReportRow(
                                subjectName,
                                "${grade.score} • $rating"
                            )

                            HorizontalDivider()
                        }
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )


            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String
) {

    Text(
        text = title,

        color = PrimaryNavy,

        style =
            MaterialTheme.typography.titleMedium,

        fontWeight =
            FontWeight.Bold
    )

    Spacer(
        modifier =
            Modifier.height(8.dp)
    )
}

@Composable
private fun ReportRow(
    label: String,
    value: String
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(label, modifier = Modifier.weight(1f))

        Text(
            text = value,
            fontWeight =
                FontWeight.Bold
        )
    }
}

@Composable
private fun SubjectPerformanceChart(
    labels: List<String>,
    scores: List<Double>
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .height(260.dp),

        horizontalArrangement =
            Arrangement.SpaceEvenly,

        verticalAlignment =
            Alignment.Bottom
    ) {

        labels.zip(scores).forEach { (label, score) ->

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Canvas(
                    modifier = Modifier
                        .height(200.dp)
                        .width(28.dp)
                ) {

                    val chartHeight =
                        size.height

                    val barHeight =
                        (score / 100.0 * chartHeight)
                            .toFloat()

                    val color =
                        when {

                            score >= 90 ->
                                SuccessGreen

                            score >= 80 ->
                                Color(0xFF2196F3)

                            score >= 70 ->
                                Color(0xFFFF9800)

                            else ->
                                Color(0xFFF44336)
                        }

                    drawRoundRect(
                        color = color,

                        topLeft = Offset(
                            0f,
                            chartHeight - barHeight
                        ),

                        size = Size(
                            size.width,
                            barHeight
                        ),

                        cornerRadius =
                            CornerRadius(
                                16f,
                                16f
                            ),

                        style = Fill
                    )
                }

                Text(
                    text = label.take(3)
                )
            }
        }
    }
}