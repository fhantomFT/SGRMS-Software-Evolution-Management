package com.example.grademanager.modules.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.viewmodel.GradeViewModel
import com.example.grademanager.viewmodel.StudentViewModel
import com.example.grademanager.viewmodel.SubjectViewModel
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassReportScreen(
    className: String,
    gradeViewModel: GradeViewModel,
    studentViewModel: StudentViewModel,
    subjectViewModel: SubjectViewModel
) {

    val students by
    studentViewModel.students.collectAsState()

    val grades by
    gradeViewModel.grades.collectAsState()

    val subjects by
    subjectViewModel.subjects.collectAsState()

    val classStudents =
        students.filter {
            it.className == className
        }

    val classStudentIds =
        classStudents.map {
            it.studentId
        }

    val classGrades =
        grades.filter {
            it.studentId in classStudentIds
        }

    val classAverage =
        classGrades.map { it.score }
            .average()
            .takeIf { !it.isNaN() }
            ?: 0.0

    val studentRankings =
        classStudents.map { student ->

            val studentGrades =
                classGrades.filter {
                    it.studentId == student.studentId
                }

            val average =
                studentGrades
                    .map { it.score }
                    .average()
                    .takeIf { !it.isNaN() }
                    ?: 0.0

            student.studentName to average
        }
            .sortedByDescending {
                it.second
            }

    Scaffold(
        containerColor = BackgroundGray
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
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

                Text(
                    text = "$className Report",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Performance analytics and rankings",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )
            val highestStudent =
                studentRankings.firstOrNull()

            val lowestStudent =
                studentRankings.lastOrNull()

            Card(
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            PrimaryNavy
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Class Statistics",
                        color = Color.White,
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    StatisticItem(
                        "Class Average",
                        String.format("%.1f", classAverage)
                    )

                    StatisticItem(
                        "Highest Student",
                        highestStudent?.first ?: "-"
                    )

                    StatisticItem(
                        "Highest Average",
                        highestStudent?.second
                            ?.let {
                                String.format("%.1f", it)
                            } ?: "-"
                    )

                    StatisticItem(
                        "Lowest Student",
                        lowestStudent?.first ?: "-"
                    )

                    StatisticItem(
                        "Lowest Average",
                        lowestStudent?.second
                            ?.let {
                                String.format("%.1f", it)
                            } ?: "-"
                    )

                    StatisticItem(
                        "Students",
                        classStudents.size.toString()
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            val chartLabels =
                subjects.map {
                    it.subjectName
                }

            val chartAverages =
                subjects.map { subject ->

                    val subjectGrades =
                        classGrades.filter {
                            it.subjectId ==
                                    subject.subjectId
                        }

                    subjectGrades
                        .map { it.score }
                        .average()
                        .takeIf { !it.isNaN() }
                        ?: 0.0
                }

            Card(
                shape = RoundedCornerShape(20.dp),
                elevation =
                    CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    SectionTitle(
                        "Subject Average Chart"
                    )

                    SubjectAverageChart(
                        labels = chartLabels,
                        averages = chartAverages
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                elevation =
                    CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    SectionTitle(
                        "Subject Average Chart"
                    )

                    SubjectAverageChart(
                        labels = chartLabels,
                        averages = chartAverages
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )

            SectionTitle(
                "Grade Distribution"
            )

            val gradeA =
                classGrades.count {
                    it.score >= 90
                }

            val gradeB =
                classGrades.count {
                    it.score >= 80 &&
                            it.score < 90
                }

            val gradeC =
                classGrades.count {
                    it.score >= 70 &&
                            it.score < 80
                }

            val gradeD =
                classGrades.count {
                    it.score < 70
                }

            ReportRow(
                "A (90-100)",
                gradeA.toString()
            )

            ReportRow(
                "B (80-89)",
                gradeB.toString()
            )

            ReportRow(
                "C (70-79)",
                gradeC.toString()
            )

            ReportRow(
                "D (<70)",
                gradeD.toString()
            )

            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )

            SectionTitle(
                "Top 5 Students Overall"
            )

            studentRankings
                .take(5)
                .forEachIndexed { index, item ->

                    ReportRow(
                        "${index + 1}. ${item.first}",
                        String.format(
                            "%.1f",
                            item.second
                        )
                    )
                }

            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )

            subjects.forEach { subject ->

                val subjectGrades =
                    classGrades.filter {
                        it.subjectId ==
                                subject.subjectId
                    }

                val ranking =
                    subjectGrades
                        .sortedByDescending {
                            it.score
                        }
                        .take(5)

                SectionTitle(
                    "${subject.subjectName} Top 5"
                )

                ranking.forEachIndexed { index, grade ->

                    val studentName =
                        students.find {
                            it.studentId ==
                                    grade.studentId
                        }?.studentName
                            ?: "Unknown"

                    ReportRow(
                        "${index + 1}. $studentName",
                        grade.score.toString()
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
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
                .padding(vertical = 6.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(label)

        Text(
            value,
            fontWeight =
                FontWeight.Bold
        )
    }
}

@Composable
private fun SubjectAverageChart(
    labels: List<String>,
    averages: List<Double>
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),

        horizontalArrangement =
            Arrangement.SpaceEvenly,

        verticalAlignment =
            Alignment.Bottom
    ) {

        labels.zip(averages).forEach { (label, average) ->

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
                        (average / 100.0 * chartHeight)
                            .toFloat()

                    val color =
                        when {

                            average >= 90 ->
                                Color(0xFF4CAF50)

                            average >= 80 ->
                                Color(0xFF2196F3)

                            average >= 70 ->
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

@Composable
private fun StatisticItem(
    label: String,
    value: String
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            color = Color.White
        )

        Text(
            text = value,
            color = Color.White,
            fontWeight =
                FontWeight.Bold
        )
    }
}