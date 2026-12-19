package com.example.grademanager.data.dao

import androidx.room.*
import com.example.grademanager.data.entity.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert
    suspend fun insertStudent(
        student: Student
    )

    @Update
    suspend fun updateStudent(
        student: Student
    )

    @Delete
    suspend fun deleteStudent(
        student: Student
    )

    @Query(
        "SELECT * FROM students ORDER BY studentName ASC"
    )
    fun getAllStudents(): Flow<List<Student>>

    @Query(
        "SELECT * FROM students WHERE studentId = :id"
    )
    suspend fun getStudentById(
        id: Int
    ): Student?

    @Query(
        "SELECT COUNT(*) FROM students"
    )
    fun getStudentCount(): Flow<Int>

    @Query(
        "SELECT COUNT(*) FROM students"
    )
    suspend fun getStudentCountRaw(): Int

}
