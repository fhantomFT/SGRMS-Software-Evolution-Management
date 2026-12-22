package com.example.grademanager.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(

    @PrimaryKey(autoGenerate = true)
    val subjectId: Int = 0,

    val subjectCode: String,

    val subjectName: String,

    val description: String = "",

    @ColumnInfo(name = "credit_hours", defaultValue = "3")
    val creditHours: Int = 3
) {
    init {
        require(creditHours in 1..6)
    }
}