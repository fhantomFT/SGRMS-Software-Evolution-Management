package com.example.grademanager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(

    @PrimaryKey(autoGenerate = true)
    val subjectId: Int = 0,

    val subjectCode: String,

    val subjectName: String,

    val description: String = ""
)