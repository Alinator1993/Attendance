package com.example.attendance.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.attendance.data.model.AttendanceRecord
import com.example.attendance.data.model.AttendanceStatus
import com.example.attendance.data.model.User
import com.example.attendance.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val records: List<AttendanceRecord> = emptyList(),
    val filteredRecords: List<AttendanceRecord> = emptyList(),
    val isLoading: Boolean = false,
    val totalPresent: Int = 0,
    val totalLate: Int = 0,
    val totalAbsent: Int = 0,
    val searchQuery: String = ""
)

class AdminViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val user: User
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState

    init {
        loadAllAttendance()
    }

    private fun loadAllAttendance() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val records = attendanceRepository.getAllAttendance(user.organizationId)
            _uiState.value = _uiState.value.copy(
                records = records,
                filteredRecords = records,
                isLoading = false,
                totalPresent = records.count { it.status == AttendanceStatus.PRESENT },
                totalLate = records.count { it.status == AttendanceStatus.LATE },
                totalAbsent = records.count { it.status == AttendanceStatus.ABSENT }
            )
        }
    }

    fun search(query: String) {
        val filtered = if (query.isBlank()) _uiState.value.records
        else _uiState.value.records.filter {
            it.userName.contains(query, ignoreCase = true)
        }
        _uiState.value = _uiState.value.copy(filteredRecords = filtered, searchQuery = query)
    }
}

class AdminViewModelFactory(
    private val attendanceRepository: AttendanceRepository,
    private val user: User
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AdminViewModel(attendanceRepository, user) as T
    }
}
