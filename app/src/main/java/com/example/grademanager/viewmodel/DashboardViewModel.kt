package com.example.grademanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grademanager.data.dao.GradeDao
import com.example.grademanager.data.dao.StudentDao
import com.example.grademanager.data.dao.SubjectDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardStats(

    val studentCount: Int = 0,

    val subjectCount: Int = 0,

    val gradeCount: Int = 0,

    val averageScore: Double = 0.0,

    val highestScore: Double = 0.0,

    val lowestScore: Double = 0.0
)

class DashboardViewModel(

    studentDao: StudentDao,

    subjectDao: SubjectDao,

    gradeDao: GradeDao

) : ViewModel() {

    val stats =

        combine(

            studentDao.getStudentCount(),

            subjectDao.getSubjectCount(),

            gradeDao.getGradeCount(),

            gradeDao.getAverageScore(),

            gradeDao.getHighestScore(),

            gradeDao.getLowestScore()

        ) { values ->

            DashboardStats(

                studentCount =
                    values[0] as Int,

                subjectCount =
                    values[1] as Int,

                gradeCount =
                    values[2] as Int,

                averageScore =
                    (values[3] as Double?)
                        ?: 0.0,

                highestScore =
                    (values[4] as Double?)
                        ?: 0.0,

                lowestScore =
                    (values[5] as Double?)
                        ?: 0.0
            )
        }
            .stateIn(

                scope = viewModelScope,

                started =
                    SharingStarted.WhileSubscribed(
                        5000
                    ),

                initialValue =
                    DashboardStats()
            )
}