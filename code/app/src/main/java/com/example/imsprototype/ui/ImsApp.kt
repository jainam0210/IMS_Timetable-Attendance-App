package com.example.imsprototype.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.imsprototype.data.UserRole
import com.example.imsprototype.ui.components.AtelierBottomNavBar
import com.example.imsprototype.ui.components.NavItem
import com.example.imsprototype.ui.screens.AttendanceScreen
import com.example.imsprototype.ui.screens.DashboardScreen
import com.example.imsprototype.ui.screens.LoginScreen
import com.example.imsprototype.ui.screens.TimetableScreen

private const val ROUTE_LOGIN = "login"
private const val ROUTE_DASHBOARD = "dashboard"
private const val ROUTE_ATTENDANCE = "attendance"
private const val ROUTE_TIMETABLE = "timetable"

/** Root composable that manages login state, bottom navigation, and role switching for the IMS app. */
@Composable
fun ImsApp(viewModel: MainViewModel) {
    val role by viewModel.role.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val query by viewModel.dashboardQuery.collectAsStateWithLifecycle()

    var currentRoute by remember { mutableStateOf(ROUTE_LOGIN) }
    var isLoggedIn by remember { mutableStateOf(false) }

    val navItems = listOf(
        NavItem(ROUTE_DASHBOARD, "Home", Icons.Default.Home),
        NavItem(ROUTE_TIMETABLE, "Timetable", Icons.Default.DateRange),
        NavItem(ROUTE_ATTENDANCE, "Attendance", Icons.Default.CheckCircle)
    )

    if (!isLoggedIn) {
        LoginScreen(onLoginSuccess = {
            isLoggedIn = true
            currentRoute = ROUTE_DASHBOARD
        })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Role switch button (top-right)
            Box(modifier = Modifier.padding(end = 8.dp, top = 4.dp)) {
                TextButton(onClick = {
                    val nextRole = when (role) {
                        UserRole.STUDENT -> UserRole.ADMIN
                        UserRole.ADMIN -> UserRole.FACULTY
                        UserRole.FACULTY -> UserRole.STUDENT
                    }
                    viewModel.setRole(nextRole)
                }) {
                    Text(
                        "Current View: ${
                            when (role) {
                                UserRole.ADMIN -> "Admin"
                                UserRole.FACULTY -> "Faculty"
                                UserRole.STUDENT -> "Student"
                            }
                        }",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Main content
            Box(modifier = Modifier.weight(1f)) {
                when (currentRoute) {
                    ROUTE_DASHBOARD -> DashboardScreen(
                        role = role,
                        stats = stats,
                        query = query,
                        onQueryChange = viewModel::setDashboardQuery,
                        onAttendanceClick = { currentRoute = ROUTE_ATTENDANCE },
                        onTimetableClick = { currentRoute = ROUTE_TIMETABLE },
                        onRoleSwitch = {
                            val nextRole = when (role) {
                                UserRole.STUDENT -> UserRole.ADMIN
                                UserRole.ADMIN -> UserRole.FACULTY
                                UserRole.FACULTY -> UserRole.STUDENT
                            }
                            viewModel.setRole(nextRole)
                        }
                    )
                    ROUTE_ATTENDANCE -> AttendanceScreen(viewModel = viewModel, role = role)
                    ROUTE_TIMETABLE -> TimetableScreen(viewModel = viewModel, role = role)
                }
            }

            // Bottom navigation
            AtelierBottomNavBar(
                items = navItems,
                currentRoute = currentRoute,
                onNavigate = { route -> currentRoute = route }
            )
        }
    }
}
