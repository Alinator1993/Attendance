package com.example.attendance.data.repository

import com.example.attendance.data.model.AttendanceRecord
import com.example.attendance.data.model.AttendanceStatus
import com.example.attendance.data.model.NotificationItem
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class AttendanceRepository {

    private val mockRecords = mutableListOf(
        AttendanceRecord(
            id = "rec_001", userId = "user_002", userName = "Jane Smith",
            timestamp = System.currentTimeMillis() - 86400000L,
            status = AttendanceStatus.PRESENT, locationVerified = true,
            qrVerified = true, latitude = 37.7749, longitude = -122.4194,
            organizationId = "org_001"
        ),
        AttendanceRecord(
            id = "rec_002", userId = "user_003", userName = "Mark Johnson",
            timestamp = System.currentTimeMillis() - 86400000L,
            status = AttendanceStatus.LATE, locationVerified = true,
            qrVerified = true, latitude = 37.7749, longitude = -122.4194,
            organizationId = "org_001"
        ),
        AttendanceRecord(
            id = "rec_003", userId = "user_002", userName = "Jane Smith",
            timestamp = System.currentTimeMillis() - 172800000L,
            status = AttendanceStatus.ABSENT, locationVerified = false,
            qrVerified = false, latitude = 0.0, longitude = 0.0,
            organizationId = "org_001"
        ),
        AttendanceRecord(
            id = "rec_004", userId = "user_003", userName = "Mark Johnson",
            timestamp = System.currentTimeMillis() - 172800000L,
            status = AttendanceStatus.PRESENT, locationVerified = true,
            qrVerified = true, latitude = 37.7749, longitude = -122.4194,
            organizationId = "org_001"
        ),
        AttendanceRecord(
            id = "rec_005", userId = "user_002", userName = "Jane Smith",
            timestamp = System.currentTimeMillis() - 259200000L,
            status = AttendanceStatus.PRESENT, locationVerified = true,
            qrVerified = true, latitude = 37.7749, longitude = -122.4194,
            organizationId = "org_001"
        )
    )

    private val mockNotifications = mutableListOf(
        NotificationItem(
            id = "notif_001",
            title = "Attendance Marked",
            message = "Your attendance was successfully recorded for today.",
            timestamp = System.currentTimeMillis() - 3600000L,
            isRead = false
        ),
        NotificationItem(
            id = "notif_002",
            title = "Low Attendance Warning",
            message = "Your attendance rate has dropped below 75%. Please attend regularly.",
            timestamp = System.currentTimeMillis() - 86400000L,
            isRead = true
        ),
        NotificationItem(
            id = "notif_003",
            title = "Session Reminder",
            message = "Don't forget to mark attendance for today's session.",
            timestamp = System.currentTimeMillis() - 172800000L,
            isRead = true
        )
    )

    suspend fun getAttendanceForUser(userId: String): List<AttendanceRecord> {
        delay(500)
        return mockRecords.filter { it.userId == userId }.sortedByDescending { it.timestamp }
    }

    suspend fun getAllAttendance(orgId: String): List<AttendanceRecord> {
        delay(500)
        return mockRecords.filter { it.organizationId == orgId }.sortedByDescending { it.timestamp }
    }

    suspend fun markAttendance(
        userId: String,
        userName: String,
        orgId: String,
        latitude: Double,
        longitude: Double,
        qrVerified: Boolean,
        locationVerified: Boolean
    ): Result<AttendanceRecord> {
        delay(600)
        val now = System.currentTimeMillis()
        val calHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val status = when {
            calHour >= 9 -> AttendanceStatus.LATE
            else -> AttendanceStatus.PRESENT
        }
        val record = AttendanceRecord(
            id = "rec_${now}",
            userId = userId,
            userName = userName,
            timestamp = now,
            status = status,
            locationVerified = locationVerified,
            qrVerified = qrVerified,
            latitude = latitude,
            longitude = longitude,
            organizationId = orgId
        )
        mockRecords.add(record)
        mockNotifications.add(0,
            NotificationItem(
                id = "notif_${now}",
                title = "Attendance Marked",
                message = "You are marked as ${status.name} for today.",
                timestamp = now,
                isRead = false
            )
        )
        return Result.success(record)
    }

    fun isWithinAllowedRadius(
        userLat: Double, userLng: Double,
        allowedLat: Double, allowedLng: Double,
        radiusMeters: Double
    ): Boolean {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(allowedLat - userLat)
        val dLng = Math.toRadians(allowedLng - userLng)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(userLat)) * cos(Math.toRadians(allowedLat)) *
                sin(dLng / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val distance = earthRadius * c
        return distance <= radiusMeters
    }

    suspend fun getNotifications(userId: String): List<NotificationItem> {
        delay(300)
        return mockNotifications.toList()
    }

    suspend fun markNotificationRead(notifId: String) {
        val index = mockNotifications.indexOfFirst { it.id == notifId }
        if (index >= 0) {
            mockNotifications[index] = mockNotifications[index].copy(isRead = true)
        }
    }
}
