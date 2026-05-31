package com.example.attendance.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendance.data.model.AttendanceRecord
import com.example.attendance.data.model.AttendanceStatus
import com.example.attendance.ui.login.AccentTeal
import com.example.attendance.ui.login.ElectricBlue
import com.example.attendance.ui.login.Navy
import com.example.attendance.ui.login.SoftWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToQR: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy, Color(0xFF112244))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Welcome back,", fontSize = 14.sp, color = SoftWhite.copy(alpha = 0.6f))
                    Text(state.user.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SoftWhite)
                }
                Row {
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = AccentTeal)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = SoftWhite.copy(alpha = 0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2E4A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Attendance Overview", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AccentTeal)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "Present", value = "${state.presentCount}", color = AccentTeal)
                        StatItem(label = "Total", value = "${state.totalCount}", color = ElectricBlue)
                        val rate = if (state.totalCount > 0)
                            "${(state.presentCount * 100 / state.totalCount)}%" else "N/A"
                        StatItem(label = "Rate", value = rate, color = Color(0xFFFFD700))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = SoftWhite)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard(
                    label = "Scan QR",
                    icon = Icons.Default.DateRange,
                    color = ElectricBlue,
                    onClick = onNavigateToQR,
                    modifier = Modifier.weight(1f)
                )
                ActionCard(
                    label = "History",
                    icon = Icons.Default.DateRange,
                    color = AccentTeal,
                    onClick = onNavigateToHistory,
                    modifier = Modifier.weight(1f)
                )
            }

            if (state.isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))
                ActionCard(
                    label = "Admin Dashboard",
                    icon = Icons.Default.Settings,
                    color = Color(0xFFFFD700),
                    onClick = onNavigateToAdmin,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Recent Activity", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = SoftWhite)
            Spacer(modifier = Modifier.height(12.dp))

            if (state.recentRecords.isEmpty()) {
                Text("No attendance records yet", fontSize = 14.sp, color = SoftWhite.copy(alpha = 0.5f))
            } else {
                state.recentRecords.forEach { record ->
                    AttendanceRecordItem(record = record)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 13.sp, color = SoftWhite.copy(alpha = 0.6f))
    }
}

@Composable
fun ActionCard(label: String, icon: ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2E4A)),
        modifier = modifier
            .clickable(onClick = onClick)
            .height(90.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SoftWhite)
        }
    }
}

@Composable
fun AttendanceRecordItem(record: AttendanceRecord) {
    val statusColor = when (record.status) {
        AttendanceStatus.PRESENT -> AccentTeal
        AttendanceStatus.LATE -> Color(0xFFFFD700)
        AttendanceStatus.ABSENT -> Color(0xFFFF4D6D)
    }
    val dateFormat = SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2E4A)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(dateFormat.format(Date(record.timestamp)), fontSize = 13.sp, color = SoftWhite)
                Text(
                    "GPS: ${if (record.locationVerified) "✓" else "✗"}  QR: ${if (record.qrVerified) "✓" else "✗"}",
                    fontSize = 12.sp,
                    color = SoftWhite.copy(alpha = 0.5f)
                )
            }
            Text(record.status.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = statusColor)
        }
    }
}
