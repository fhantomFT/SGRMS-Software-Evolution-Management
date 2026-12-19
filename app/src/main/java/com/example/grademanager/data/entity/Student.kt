package com.example.grademanager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(

    @PrimaryKey(autoGenerate = true)
    val studentId: Int = 0,

    val studentCode: String,

    val studentName: String,

    val gender: String,

    val className: String,

    val status: String
)