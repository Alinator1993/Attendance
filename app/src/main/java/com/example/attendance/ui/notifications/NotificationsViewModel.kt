package com.example.attendance.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.attendance.data.model.NotificationItem
import com.example.attendance.data.model.User
import com.example.attendance.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class NotificationsUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val isLoading: Boolean = false
)

class NotificationsViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val user: User
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val notifications = attendanceRepository.getNotifications(user.id)
            _uiState.value = _uiState.value.copy(notifications = notifications, isLoading = false)
        }
    }

    fun markAsRead(notifId: String) {
        viewModelScope.launch {
            attendanceRepository.markNotificationRead(notifId)
            val updated = _uiState.value.notifications.map {
                if (it.id == notifId) it.copy(isRead = true) else it
            }
            _uiState.value = _uiState.value.copy(notifications = updated)
        }
    }
}

class NotificationsViewModelFactory(
    private val attendanceRepository: AttendanceRepository,
    private val user: User
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return NotificationsViewModel(attendanceRepository, user) as T
    }
}
