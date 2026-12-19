package com.example.grademanager.data.dao

import androidx.room.*
import com.example.grademanager.data.entity.Subject
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Insert
    suspend fun insertSubject(
        subject: Subject
    )

    @Update
    suspend fun updateSubject(
        subject: Subject
    )

    @Delete
    suspend fun deleteSubject(
        subject: Subject
    )

    @Query(
        "SELECT * FROM subjects ORDER BY subjectName"
    )
    fun getAllSubjects():
            Flow<List<Subject>>

    @Query(
        "SELECT * FROM subjects WHERE subjectId = :id"
    )
    suspend fun getSubjectById(
        id: Int
    ): Subject?

    @Query(
        "SELECT COUNT(*) FROM subjects"
    )
    fun getSubjectCount(): Flow<Int>


}