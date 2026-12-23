package com.example.grademanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grademanager.data.entity.UserRole
import com.example.grademanager.data.entity.UserSummary
import com.example.grademanager.data.repository.AuthRepository
import com.example.grademanager.data.repository.CreateUserResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    /** Null until the database has been checked. */
    val needsSetup: Boolean? = null,
    val currentUser: UserSummary? = null,
    val busy: Boolean = false,
    val message: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state = _state.asStateFlow()

    val users =
        repository.users.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            val needsSetup = !repository.hasAccounts()
            _state.update { it.copy(needsSetup = needsSetup) }
        }
    }

    fun login(username: String, password: String) = runExclusive {

        val user = repository.login(username, password)

        _state.update {
            it.copy(
                currentUser = user,
                message = if (user == null) "Invalid username or password" else null
            )
        }
    }

    fun createFirstAdmin(username: String, password: String) = runExclusive {

        val result = repository.createFirstAdmin(username, password)

        _state.update {
            it.copy(
                needsSetup = result != CreateUserResult.SUCCESS &&
                        result != CreateUserResult.ALREADY_SET_UP,
                message =
                    if (result == CreateUserResult.SUCCESS) "Admin account created. Please sign in."
                    else result.message
            )
        }
    }

    fun createUser(username: String, password: String, role: UserRole) = runExclusive {

        if (isAdmin()) {
            val result = repository.createUser(username, password, role)
            _state.update { it.copy(message = result.message) }
        }
    }

    /** Admins cannot delete themselves, so one admin always remains. */
    fun deleteUser(userId: Int) = runExclusive {

        if (isAdmin() && userId != _state.value.currentUser?.userId) {
            repository.deleteUser(userId)
            _state.update { it.copy(message = "Account deleted") }
        }
    }

    fun logout() {
        _state.update { it.copy(currentUser = null, message = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun isAdmin() =
        _state.value.currentUser?.role == UserRole.ADMIN

    /** Ignores repeat taps while a slow hash is still running. */
    private fun runExclusive(block: suspend () -> Unit) {

        if (_state.value.busy) return

        _state.update { it.copy(busy = true, message = null) }

        viewModelScope.launch {
            try {
                block()
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }
}
