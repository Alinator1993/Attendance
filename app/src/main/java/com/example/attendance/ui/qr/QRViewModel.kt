package com.example.attendance.ui.qr

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.attendance.data.model.AttendanceRecord
import com.example.attendance.data.model.User
import com.example.attendance.data.repository.AttendanceRepository
import com.example.attendance.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class QRUiState {
    object Idle : QRUiState()
    object Scanning : QRUiState()
    object FetchingLocation : QRUiState()
    object MarkingAttendance : QRUiState()
    data class Success(val record: AttendanceRecord) : QRUiState()
    data class Error(val message: String) : QRUiState()
    object InvalidQR : QRUiState()
    object LocationOutOfRange : QRUiState()
}

class QRViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val userRepository: UserRepository,
    private val user: User
) : ViewModel() {

    private val _uiState = MutableStateFlow<QRUiState>(QRUiState.Idle)
    val uiState: StateFlow<QRUiState> = _uiState

    private val organization = userRepository.getOrganization(user.organizationId)

    fun startScanning() {
        _uiState.value = QRUiState.Scanning
    }

    fun onQRCodeScanned(context: Context, qrCode: String) {
        if (qrCode != organization.qrCode) {
            _uiState.value = QRUiState.InvalidQR
            return
        }
        _uiState.value = QRUiState.FetchingLocation
        fetchLocationAndMark(context)
    }

    private fun fetchLocationAndMark(context: Context) {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFineLocation) {
            _uiState.value = QRUiState.Error("Location permission required")
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled && !isNetworkEnabled) {
            _uiState.value = QRUiState.Error("Please enable GPS/Location services")
            return
        }

        try {
            val provider = if (isGpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER

            @Suppress("MissingPermission")
            val location = locationManager.getLastKnownLocation(provider)

            if (location == null) {
                _uiState.value = QRUiState.Error("Unable to get location. Please try again outdoors.")
                return
            }

            val isWithinRange = attendanceRepository.isWithinAllowedRadius(
                userLat = location.latitude,
                userLng = location.longitude,
                allowedLat = organization.allowedLatitude,
                allowedLng = organization.allowedLongitude,
                radiusMeters = organization.allowedRadiusMeters
            )

            if (!isWithinRange) {
                _uiState.value = QRUiState.LocationOutOfRange
                return
            }

            _uiState.value = QRUiState.MarkingAttendance
            viewModelScope.launch {
                val result = attendanceRepository.markAttendance(
                    userId = user.id,
                    userName = user.name,
                    orgId = user.organizationId,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    qrVerified = true,
                    locationVerified = true
                )
                _uiState.value = result.fold(
                    onSuccess = { QRUiState.Success(it) },
                    onFailure = { QRUiState.Error(it.message ?: "Failed to mark attendance") }
                )
            }
        } catch (e: Exception) {
            _uiState.value = QRUiState.Error("Location error: ${e.message}")
        }
    }

    fun resetState() {
        _uiState.value = QRUiState.Idle
    }
}

class QRViewModelFactory(
    private val attendanceRepository: AttendanceRepository,
    private val userRepository: UserRepository,
    private val user: User
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return QRViewModel(attendanceRepository, userRepository, user) as T
    }
}
