package com.example.attendance.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.attendance.data.model.AttendanceRecord
import com.example.attendance.data.model.User
import com.example.attendance.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HistoryUiState(
    val records: List<AttendanceRecord> = emptyList(),
    val isLoading: Boolean = false,
    val filter: String = "ALL"
)

class HistoryViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val user: User
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState

    private var allRecords: List<AttendanceRecord> = emptyList()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            allRecords = attendanceRepository.getAttendanceForUser(user.id)
            _uiState.value = _uiState.value.copy(records = allRecords, isLoading = false)
        }
    }

    fun applyFilter(filter: String) {
        val filtered = if (filter == "ALL") allRecords
        else allRecords.filter { it.status.name == filter }
        _uiState.value = _uiState.value.copy(records = filtered, filter = filter)
    }
}

class HistoryViewModelFactory(
    private val attendanceRepository: AttendanceRepository,
    private val user: User
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HistoryViewModel(attendanceRepository, user) as T
    }
}
