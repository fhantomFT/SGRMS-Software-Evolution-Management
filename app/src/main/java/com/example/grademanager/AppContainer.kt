package com.example.grademanager

import android.content.Context
import com.example.grademanager.data.database.DatabaseProvider
import com.example.grademanager.data.repository.AuthRepository
import com.example.grademanager.data.repository.GradeRepository
import com.example.grademanager.data.repository.StudentRepository
import com.example.grademanager.data.repository.SubjectRepository

object AppContainer {

    fun provideAuthRepository(
        context: Context
    ): AuthRepository {

        val database =
            DatabaseProvider.getDatabase(
                context
            )

        return AuthRepository(
            database.userDao()
        )
    }

    fun provideStudentRepository(
        context: Context
    ): StudentRepository {

        val database =
            DatabaseProvider.getDatabase(
                context
            )

        return StudentRepository(
            database.studentDao()
        )
    }

    fun provideSubjectRepository(
        context: Context
    ): SubjectRepository {

        val database =
            DatabaseProvider.getDatabase(
                context
            )

        return SubjectRepository(
            database.subjectDao()
        )
    }

    fun provideGradeRepository(
        context: Context
    ): GradeRepository {

        val database =
            DatabaseProvider.getDatabase(
                context
            )

        return GradeRepository(
            database.gradeDao()
        )
    }
}