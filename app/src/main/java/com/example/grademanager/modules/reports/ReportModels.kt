package com.example.grademanager.modules.reports

data class StudentReportItem(
    val studentName: String,
    val averageScore: Double
)

data class SubjectReportItem(
    val subjectName: String,
    val averageScore: Double
)

data class GradeDistribution(
    val aCount: Int,
    val bCount: Int,
    val cCount: Int,
    val dCount: Int
)