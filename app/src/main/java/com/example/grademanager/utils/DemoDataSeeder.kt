package com.example.grademanager.utils

import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Student
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.data.repository.GradeRepository
import com.example.grademanager.data.repository.StudentRepository
import com.example.grademanager.data.repository.SubjectRepository
import kotlin.random.Random

object DemoDataSeeder {

    suspend fun seedData(
        studentRepository: StudentRepository,
        subjectRepository: SubjectRepository,
        gradeRepository: GradeRepository
    ) {

        val existingStudents =
            studentRepository.getStudentCountRaw()

        if (existingStudents > 0) {
            return
        }

        val studentNames = listOf(
            "Ahmad Faiz",
            "Nur Aisyah",
            "Tan Wei Chen",
            "Priya Devi",
            "Muhammad Hakim",

            "Siti Hajar",
            "Jason Lim",
            "Alicia Tan",
            "Daniel Wong",
            "Farah Nabila",

            "Irfan Rizal",
            "Nadia Syakirah",
            "Bryan Lee",
            "Sarah Tan",
            "Kumar Raj",

            "Nur Izzati",
            "Adam Firdaus",
            "Melissa Chua",
            "Ravin Kumar",
            "Aina Sofea"
        )

        val classes = listOf(
            "Grade 7",
            "Grade 8",
            "Grade 9",
            "Grade 10"
        )

        studentNames.forEachIndexed { index, name ->

            val className =
                when (index) {
                    in 0..4 -> classes[0]
                    in 5..9 -> classes[1]
                    in 10..14 -> classes[2]
                    else -> classes[3]
                }

            studentRepository.insertStudent(

                Student(
                    studentCode =
                        "ST${(index + 1).toString().padStart(3, '0')}",

                    studentName = name,

                    gender =
                        if (index % 2 == 0)
                            "Male"
                        else
                            "Female",

                    className = className,

                    status = "Active"
                )
            )
        }

        val subjects = listOf(
            "Mathematics",
            "English",
            "Science",
            "History",
            "Geography",
            "ICT",
            "Physics",
            "Chemistry"
        )

        subjects.forEach { subject ->

            subjectRepository.insertSubject(

                Subject(
                    subjectCode =
                        subject.take(3)
                            .uppercase(),

                    subjectName = subject,

                    description =
                        "$subject Subject"
                )
            )
        }

        for (studentId in 1..20) {

            val className =
                when (studentId) {
                    in 1..5 -> "Grade 7"
                    in 6..10 -> "Grade 8"
                    in 11..15 -> "Grade 9"
                    else -> "Grade 10"
                }

            for (subjectId in 1..8) {

                val subjectName =
                    subjects[subjectId - 1]

                val score =
                    generateScore(
                        className = className,
                        subjectName = subjectName
                    )

                gradeRepository.insertGrade(

                    Grade(
                        studentId = studentId,
                        subjectId = subjectId,
                        score = score,
                        term = "1st Quarter",
                        schoolYear = "2025-2026"
                    )
                )
            }
        }
    }

    private fun generateScore(
        className: String,
        subjectName: String
    ): Double {

        return when (className) {

            "Grade 7" -> {

                when (subjectName) {

                    "English",
                    "History" ->
                        Random.nextInt(
                            75,
                            91
                        ).toDouble()

                    else ->
                        Random.nextInt(
                            60,
                            81
                        ).toDouble()
                }
            }

            "Grade 8" -> {

                Random.nextInt(
                    70,
                    86
                ).toDouble()
            }

            "Grade 9" -> {

                when (subjectName) {

                    "Science",
                    "ICT" ->
                        Random.nextInt(
                            80,
                            95
                        ).toDouble()

                    else ->
                        Random.nextInt(
                            72,
                            88
                        ).toDouble()
                }
            }

            "Grade 10" -> {

                when (subjectName) {

                    "Physics",
                    "Chemistry",
                    "Mathematics" ->
                        Random.nextInt(
                            85,
                            100
                        ).toDouble()

                    else ->
                        Random.nextInt(
                            75,
                            92
                        ).toDouble()
                }
            }

            else -> {

                Random.nextInt(
                    60,
                    100
                ).toDouble()
            }
        }
    }
}