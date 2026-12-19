package com.example.grademanager.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.grademanager.data.entity.Grade
import kotlinx.coroutines.flow.Flow

@Dao
interface GradeDao {

    @Insert
    suspend fun insertGrade(
        grade: Grade
    )

    @Update
    suspend fun updateGrade(
        grade: Grade
    )

    @Delete
    suspend fun deleteGrade(
        grade: Grade
    )

    @Query(
        "SELECT * FROM grades"
    )
    fun getAllGrades():
            Flow<List<Grade>>

    @Query(
        "SELECT * FROM grades WHERE gradeId = :id"
    )
    suspend fun getGradeById(
        id: Int
    ): Grade?

    @Query(
        "SELECT COUNT(*) FROM grades"
    )
    fun getGradeCount(): Flow<Int>

    @Query(
        "SELECT AVG(score) FROM grades"
    )
    fun getAverageScore(): Flow<Double?>

    @Query(
        "SELECT MAX(score) FROM grades"
    )
    fun getHighestScore(): Flow<Double?>

    @Query(
        "SELECT MIN(score) FROM grades"
    )
    fun getLowestScore(): Flow<Double?>




}