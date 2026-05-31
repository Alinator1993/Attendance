package com.example.attendance.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.attendance.data.model.AttendanceRecord
import com.example.attendance.data.model.User
import com.example.attendance.data.model.UserRole
import com.example.attendance.data.repository.AttendanceRepository
import com.example.attendance.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val user: User,
    val recentRecords: List<AttendanceRecord> = emptyList(),
    val presentCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = false,
    val isAdmin: Boolean = false
)

class HomeViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val userRepository: UserRepository,
    private val user: User
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(user = user, isAdmin = user.role == UserRole.ADMIN))
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val records = attendanceRepository.getAttendanceForUser(user.id)
            val present = records.count { it.status.name == "PRESENT" || it.status.name == "LATE" }
            _uiState.value = _uiState.value.copy(
                recentRecords = records.take(3),
                presentCount = present,
                totalCount = records.size,
                isLoading = false
            )
        }
    }
}

class HomeViewModelFactory(
    private val attendanceRepository: AttendanceRepository,
    private val userRepository: UserRepository,
    private val user: User
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HomeViewModel(attendanceRepository, userRepository, user) as T
    }
}
