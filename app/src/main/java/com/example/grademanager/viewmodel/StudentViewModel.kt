package com.example.grademanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grademanager.data.entity.Student
import com.example.grademanager.data.repository.StudentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(
    private val repository: StudentRepository
) : ViewModel() {

    val students =
        repository.allStudents
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun addStudent(
        student: Student
    ) {

        viewModelScope.launch {

            repository.insertStudent(
                student
            )
        }
    }

    fun updateStudent(
        student: Student
    ) {

        viewModelScope.launch {

            repository.updateStudent(
                student
            )
        }
    }

    fun deleteStudent(
        student: Student
    ) {

        viewModelScope.launch {

            repository.deleteStudent(
                student
            )
        }
    }

    suspend fun getStudentById(
        id: Int
    ): Student? {

        return repository.getStudentById(
            id
        )
    }

}
