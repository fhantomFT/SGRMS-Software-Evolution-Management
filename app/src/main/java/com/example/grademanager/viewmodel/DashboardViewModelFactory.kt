package com.example.grademanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.grademanager.data.dao.GradeDao
import com.example.grademanager.data.dao.StudentDao
import com.example.grademanager.data.dao.SubjectDao

class DashboardViewModelFactory(

    private val studentDao: StudentDao,

    private val subjectDao: SubjectDao,

    private val gradeDao: GradeDao

) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                DashboardViewModel::class.java
            )
        ) {

            @Suppress(
                "UNCHECKED_CAST"
            )

            return DashboardViewModel(

                studentDao,

                subjectDao,

                gradeDao

            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}