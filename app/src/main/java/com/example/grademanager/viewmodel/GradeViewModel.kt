package com.example.grademanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.repository.GradeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GradeViewModel(
    private val repository: GradeRepository
) : ViewModel() {

    val grades =
        repository.allGrades
            .stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        5000
                    ),
                initialValue =
                    emptyList()
            )

    fun addGrade(
        grade: Grade
    ) {

        viewModelScope.launch {

            repository.insertGrade(
                grade
            )
        }
    }

    fun updateGrade(
        grade: Grade
    ) {

        viewModelScope.launch {

            repository.updateGrade(
                grade
            )
        }
    }

    fun deleteGrade(
        grade: Grade
    ) {

        viewModelScope.launch {

            repository.deleteGrade(
                grade
            )
        }
    }

    suspend fun getGradeById(
        id: Int
    ): Grade? {

        return repository.getGradeById(
            id
        )
    }
}