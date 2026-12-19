package com.example.grademanager.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.grademanager.data.dao.GradeDao
import com.example.grademanager.data.dao.StudentDao
import com.example.grademanager.data.dao.SubjectDao
import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Student
import com.example.grademanager.data.entity.Subject

@Database(
    entities = [
        Student::class,
        Subject::class,
        Grade::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    abstract fun subjectDao(): SubjectDao

    abstract fun gradeDao(): GradeDao
}