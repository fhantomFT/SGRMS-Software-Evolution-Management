package com.example.grademanager.data.repository

import com.example.grademanager.data.dao.GradeDao
import com.example.grademanager.data.entity.Grade

class GradeRepository(
    private val gradeDao: GradeDao
) {

    val allGrades =
        gradeDao.getAllGrades()

    suspend fun insertGrade(
        grade: Grade
    ) {

        gradeDao.insertGrade(
            grade
        )
    }

    suspend fun updateGrade(
        grade: Grade
    ) {

        gradeDao.updateGrade(
            grade
        )
    }

    suspend fun deleteGrade(
        grade: Grade
    ) {

        gradeDao.deleteGrade(
            grade
        )
    }

    suspend fun getGradeById(
        id: Int
    ): Grade? {

        return gradeDao.getGradeById(
            id
        )
    }
}