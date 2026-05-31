package com.example.attendance.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.attendance.data.model.User
import com.example.attendance.data.repository.AttendanceRepository
import com.example.attendance.data.repository.UserRepository
import com.example.attendance.ui.admin.AdminDashboardScreen
import com.example.attendance.ui.admin.AdminViewModel
import com.example.attendance.ui.admin.AdminViewModelFactory
import com.example.attendance.ui.history.AttendanceHistoryScreen
import com.example.attendance.ui.history.HistoryViewModel
import com.example.attendance.ui.history.HistoryViewModelFactory
import com.example.attendance.ui.home.HomeScreen
import com.example.attendance.ui.home.HomeViewModel
import com.example.attendance.ui.home.HomeViewModelFactory
import com.example.attendance.ui.login.LoginScreen
import com.example.attendance.ui.login.LoginViewModel
import com.example.attendance.ui.login.LoginViewModelFactory
import com.example.attendance.ui.notifications.NotificationsScreen
import com.example.attendance.ui.notifications.NotificationsViewModel
import com.example.attendance.ui.notifications.NotificationsViewModelFactory
import com.example.attendance.ui.qr.QRScanScreen
import com.example.attendance.ui.qr.QRViewModel
import com.example.attendance.ui.qr.QRViewModelFactory
import com.example.attendance.ui.signup.SignUpScreen
import com.example.attendance.ui.signup.SignUpViewModel
import com.example.attendance.ui.signup.SignUpViewModelFactory

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object QRScan : Screen("qr_scan")
    object AttendanceHistory : Screen("attendance_history")
    object AdminDashboard : Screen("admin_dashboard")
    object Notifications : Screen("notifications")
}

@Composable
fun AttendanceNavGraph(
    navController: NavHostController,
    userRepository: UserRepository,
    attendanceRepository: AttendanceRepository
) {
    var currentUser: User? = null

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            val vm: LoginViewModel = viewModel(factory = LoginViewModelFactory(userRepository))
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = { user ->
                    currentUser = user
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        composable(Screen.SignUp.route) {
            val vm: SignUpViewModel = viewModel(factory = SignUpViewModelFactory(userRepository))
            SignUpScreen(
                viewModel = vm,
                onSignUpSuccess = { user ->
                    currentUser = user
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            val user = currentUser ?: return@composable
            val vm: HomeViewModel = viewModel(factory = HomeViewModelFactory(attendanceRepository, userRepository, user))
            HomeScreen(
                viewModel = vm,
                onNavigateToQR = { navController.navigate(Screen.QRScan.route) },
                onNavigateToHistory = { navController.navigate(Screen.AttendanceHistory.route) },
                onNavigateToAdmin = { navController.navigate(Screen.AdminDashboard.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                onLogout = {
                    currentUser = null
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.QRScan.route) {
            val user = currentUser ?: return@composable
            val vm: QRViewModel = viewModel(factory = QRViewModelFactory(attendanceRepository, userRepository, user))
            QRScanScreen(
                viewModel = vm,
                onAttendanceMarked = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AttendanceHistory.route) {
            val user = currentUser ?: return@composable
            val vm: HistoryViewModel = viewModel(factory = HistoryViewModelFactory(attendanceRepository, user))
            AttendanceHistoryScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdminDashboard.route) {
            val user = currentUser ?: return@composable
            val vm: AdminViewModel = viewModel(factory = AdminViewModelFactory(attendanceRepository, user))
            AdminDashboardScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            val user = currentUser ?: return@composable
            val vm: NotificationsViewModel = viewModel(factory = NotificationsViewModelFactory(attendanceRepository, user))
            NotificationsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
