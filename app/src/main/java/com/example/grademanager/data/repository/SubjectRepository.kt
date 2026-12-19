package com.example.grademanager.data.repository

import com.example.grademanager.data.dao.SubjectDao
import com.example.grademanager.data.entity.Subject

class SubjectRepository(
    private val subjectDao: SubjectDao
) {

    val allSubjects =
        subjectDao.getAllSubjects()

    suspend fun insertSubject(
        subject: Subject
    ) {

        subjectDao.insertSubject(
            subject
        )
    }

    suspend fun updateSubject(
        subject: Subject
    ) {

        subjectDao.updateSubject(
            subject
        )
    }

    suspend fun deleteSubject(
        subject: Subject
    ) {

        subjectDao.deleteSubject(
            subject
        )
    }

    suspend fun getSubjectById(
        id: Int
    ): Subject? {

        return subjectDao.getSubjectById(
            id
        )
    }
}