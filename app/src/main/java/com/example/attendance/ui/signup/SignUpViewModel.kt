package com.example.attendance.ui.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.attendance.data.model.User
import com.example.attendance.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SignUpUiState {
    object Idle : SignUpUiState()
    object Loading : SignUpUiState()
    data class Success(val user: User) : SignUpUiState()
    data class Error(val message: String) : SignUpUiState()
}

class SignUpViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<SignUpUiState>(SignUpUiState.Idle)
    val uiState: StateFlow<SignUpUiState> = _uiState

    fun signUp(name: String, email: String, password: String, confirmPassword: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = SignUpUiState.Error("All fields are required")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = SignUpUiState.Error("Passwords do not match")
            return
        }
        if (password.length < 6) {
            _uiState.value = SignUpUiState.Error("Password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            _uiState.value = SignUpUiState.Loading
            val result = userRepository.signUp(name, email, password)
            _uiState.value = result.fold(
                onSuccess = { SignUpUiState.Success(it) },
                onFailure = { SignUpUiState.Error(it.message ?: "Sign up failed") }
            )
        }
    }

    fun resetState() {
        _uiState.value = SignUpUiState.Idle
    }
}

class SignUpViewModelFactory(private val userRepository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return SignUpViewModel(userRepository) as T
    }
}
