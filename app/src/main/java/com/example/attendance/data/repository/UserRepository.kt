package com.example.attendance.data.repository

import com.example.attendance.data.model.Organization
import com.example.attendance.data.model.User
import com.example.attendance.data.model.UserRole
import kotlinx.coroutines.delay

class UserRepository {

    private val mockOrganization = Organization(
        id = "org_001",
        name = "Springfield Academy",
        qrCode = "ATTEND_ORG001_SECURE",
        allowedLatitude = 37.7749,
        allowedLongitude = -122.4194,
        allowedRadiusMeters = 200.0
    )

    private val mockUsers = listOf(
        User(
            id = "user_001",
            name = "Allan Ntaate",
            email = "admin@school.com",
            password = "admin123",
            role = UserRole.ADMIN,
            organizationId = "org_001"
        ),
        User(
            id = "user_002",
            name = "Jane Smith",
            email = "jane@school.com",
            password = "pass123",
            role = UserRole.MEMBER,
            organizationId = "org_001"
        ),
        User(
            id = "user_003",
            name = "Mark Johnson",
            email = "mark@school.com",
            password = "pass123",
            role = UserRole.MEMBER,
            organizationId = "org_001"
        )
    )

    suspend fun login(email: String, password: String): Result<User> {
        delay(800)
        val user = mockUsers.find { it.email == email && it.password == password }
        return if (user != null) Result.success(user)
        else Result.failure(Exception("Invalid email or password"))
    }

    suspend fun signUp(name: String, email: String, password: String): Result<User> {
        delay(800)
        val existing = mockUsers.find { it.email == email }
        if (existing != null) return Result.failure(Exception("Email already registered"))
        val newUser = User(
            id = "user_${System.currentTimeMillis()}",
            name = name,
            email = email,
            password = password,
            role = UserRole.MEMBER,
            organizationId = "org_001"
        )
        return Result.success(newUser)
    }

    fun getOrganization(orgId: String): Organization = mockOrganization
}
