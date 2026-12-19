package com.example.grademanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.data.repository.SubjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubjectViewModel(
    private val repository: SubjectRepository
) : ViewModel() {

    val subjects =
        repository.allSubjects
            .stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        5000
                    ),
                initialValue =
                    emptyList()
            )

    fun addSubject(
        subject: Subject
    ) {

        viewModelScope.launch {

            repository.insertSubject(
                subject
            )
        }
    }

    fun updateSubject(
        subject: Subject
    ) {

        viewModelScope.launch {

            repository.updateSubject(
                subject
            )
        }
    }

    fun deleteSubject(
        subject: Subject
    ) {

        viewModelScope.launch {

            repository.deleteSubject(
                subject
            )
        }
    }

    suspend fun getSubjectById(
        id: Int
    ): Subject? {

        return repository.getSubjectById(
            id
        )
    }
}