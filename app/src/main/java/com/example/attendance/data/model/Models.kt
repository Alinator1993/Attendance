package com.example.attendance.data.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val organizationId: String
)

enum class UserRole { ADMIN, MEMBER }

data class AttendanceRecord(
    val id: String,
    val userId: String,
    val userName: String,
    val timestamp: Long,
    val status: AttendanceStatus,
    val locationVerified: Boolean,
    val qrVerified: Boolean,
    val latitude: Double,
    val longitude: Double,
    val organizationId: String
)

enum class AttendanceStatus { PRESENT, ABSENT, LATE }

data class Organization(
    val id: String,
    val name: String,
    val qrCode: String,
    val allowedLatitude: Double,
    val allowedLongitude: Double,
    val allowedRadiusMeters: Double
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean
)
