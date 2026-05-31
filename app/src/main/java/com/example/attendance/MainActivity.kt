package com.example.attendance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.attendance.data.repository.AttendanceRepository
import com.example.attendance.data.repository.UserRepository
import com.example.attendance.navigation.AttendanceNavGraph
import com.example.attendance.ui.theme.AttendanceTheme

class MainActivity : ComponentActivity() {

    private val userRepository = UserRepository()
    private val attendanceRepository = AttendanceRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AttendanceTheme {
                val navController = rememberNavController()
                AttendanceNavGraph(
                    navController = navController,
                    userRepository = userRepository,
                    attendanceRepository = attendanceRepository
                )
            }
        }
    }
}