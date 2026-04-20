package com.example.imsprototype.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imsprototype.data.UserRole
import com.example.imsprototype.ui.DashboardStats
import com.example.imsprototype.ui.components.AtelierTopBar
import com.example.imsprototype.ui.components.QuickActionCard
import com.example.imsprototype.ui.theme.AtelierAmber
import com.example.imsprototype.ui.theme.AtelierBlueLight
import com.example.imsprototype.ui.theme.AtelierGreen
import com.example.imsprototype.ui.theme.AtelierGreenLight
import com.example.imsprototype.ui.theme.AtelierOnSurfaceVar
import com.example.imsprototype.ui.theme.AtelierPrimary
import com.example.imsprototype.ui.theme.AtelierRed
import com.example.imsprototype.ui.theme.AtelierTeal
import com.example.imsprototype.ui.theme.AtelierTealContainer

/** Delegates to the role-specific dashboard composable based on [role]. */
@Composable
fun DashboardScreen(
    role: UserRole,
    stats: DashboardStats,
    query: String,
    onQueryChange: (String) -> Unit,
    onAttendanceClick: () -> Unit,
    onTimetableClick: () -> Unit,
    onRoleSwitch: () -> Unit
) {
    when (role) {
        UserRole.ADMIN   -> AdminDashboard(stats, query, onQueryChange, onAttendanceClick, onTimetableClick)
        UserRole.FACULTY -> FacultyDashboard(stats, query, onQueryChange, onAttendanceClick, onTimetableClick)
        UserRole.STUDENT -> StudentDashboard(stats, query, onQueryChange, onAttendanceClick, onTimetableClick)
    }
}

// ─────────────────── Student Dashboard (Figma page 2) ───────────────────
/**
 * Student-facing dashboard (Figma page 2).
 *
 * Displays a search bar, campus news (filtered by [query]), quick-action
 * cards for attendance and timetable, degree progress, and recent academic
 * activity. A gear icon opens [SystemSettingsDialog] for language/currency
 * configuration.
 *
 * @param stats            aggregate attendance and timetable statistics.
 * @param query            current search-bar text used to filter campus news.
 * @param onQueryChange    callback when the search text changes.
 * @param onAttendanceClick callback to navigate to the Attendance module.
 * @param onTimetableClick  callback to navigate to the Timetable module.
 */
@Composable
private fun StudentDashboard(
    stats: DashboardStats,
    query: String,
    onQueryChange: (String) -> Unit,
    onAttendanceClick: () -> Unit,
    onTimetableClick: () -> Unit
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    if (showSettingsDialog) { SystemSettingsDialog(onDismiss = { showSettingsDialog = false }) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AtelierTopBar(
                title = "IMS Portal",
                avatarInitials = "JM",
                avatarColor = AtelierGreen
            )
            // Settings gear row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { showSettingsDialog = true }) {
                    Icon(Icons.Default.Settings, "Settings", tint = AtelierPrimary)
                }
            }
        }

        // Search
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Search courses, faculty, or news...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = AtelierPrimary
                )
            )
        }

        // Search-to-navigate suggestions
        if (query.isNotBlank()) {
            val qLower = query.lowercase()
            val showAttendance = "attendance".contains(qLower) || qLower in "my attendance"
            val showTimetable = "timetable".contains(qLower) || "schedule".contains(qLower) || qLower in "my timetable"
            if (showAttendance || showTimetable) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showAttendance) {
                            FilterChip(
                                selected = false,
                                onClick = onAttendanceClick,
                                label = { Text("→ Go to Attendance") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = AtelierGreenLight)
                            )
                        }
                        if (showTimetable) {
                            FilterChip(
                                selected = false,
                                onClick = onTimetableClick,
                                label = { Text("→ Go to Timetable") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = AtelierBlueLight)
                            )
                        }
                    }
                }
            }
        }

        // Welcome greeting
        item {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AtelierTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👤", fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Aarav Mehta",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = AtelierPrimary
                    )
                    Text(
                        "Roll: 2024101057",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierOnSurfaceVar
                    )
                    Text(
                        "ROLE: STUDENT",
                        style = MaterialTheme.typography.labelMedium,
                        color = AtelierPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AtelierTealContainer)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Campus News Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Latest Campus News",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { }) {
                    Text("View Archive", color = AtelierTeal)
                }
            }
        }

        // ── Filtered campus news: only show cards matching the search query ──
        item {
            val waterTitle = "Drinking Water issues continue at OBH, TDS of water coolers in dangerous ranges"
            val waterDesc  = "The response from authorities is not satisfying as the issue stretches for more than a week"
            val matchesQuery = query.isBlank() ||
                waterTitle.contains(query, ignoreCase = true) ||
                waterDesc.contains(query, ignoreCase = true)

            if (matchesQuery) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(AtelierTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💧", fontSize = 48.sp)
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ISSUE · APR 14", style = MaterialTheme.typography.labelSmall, color = AtelierTeal, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(waterTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 3)
                        Spacer(Modifier.height(4.dp))
                        Text(waterDesc, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, maxLines = 2)
                    }
                }
            }
        }

        // Student Services
        item {
            Spacer(Modifier.height(16.dp))
            Text(
                "Student Services",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Default.CheckCircle,
                    title = "My Attendance",
                    subtitle = "${stats.attendancePercent}% Average",
                    onClick = onAttendanceClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Default.DateRange,
                    title = "My Timetable",
                    subtitle = "Next: Phil-102",
                    onClick = onTimetableClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Default.Info,
                    title = "Fee Status",
                    subtitle = "Paid In Full",
                    onClick = { },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Default.Star,
                    title = "Exam Results",
                    subtitle = "Semester 2 Final",
                    onClick = { },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Degree progress – Figma: 37.5%, 59 credits
        item {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Degree Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("37.5%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierTeal)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.375f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = AtelierPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("59 Credits completed.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                }
            }
        }

        // Academic activity – Figma page 2 items
        item {
            Spacer(Modifier.height(16.dp))
            Text(
                "Academic Activity",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        item { ActivityRow("Assignment Released: IBC Assignment 4", "2 hours ago", AtelierPrimary) }
        item { ActivityRow("Submission Received: IBC Assignment 3", "Yesterday", AtelierTeal, showCheck = true) }
        item { ActivityRow("Library: Book Overdue Reminder", "3 days ago", AtelierPrimary, showWarning = true) }
    }
}

// ─────────────────── Admin Dashboard (Figma page 3) ─────────────────────
/**
 * Admin dashboard (Figma page 3).
 *
 * Provides institution-wide controls: campus news (filtered by [query]),
 * administrative quick-action cards, and live-insight metrics. The
 * "System Config" card opens [SystemSettingsDialog] for language/currency
 * configuration.
 *
 * @param stats            aggregate attendance and timetable statistics.
 * @param query            current search-bar text used to filter campus news.
 * @param onQueryChange    callback when the search text changes.
 * @param onAttendanceClick callback to navigate to the Attendance module.
 * @param onTimetableClick  callback to navigate to the Timetable module.
 */
@Composable
private fun AdminDashboard(
    stats: DashboardStats,
    query: String,
    onQueryChange: (String) -> Unit,
    onAttendanceClick: () -> Unit,
    onTimetableClick: () -> Unit
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    if (showSettingsDialog) { SystemSettingsDialog(onDismiss = { showSettingsDialog = false }) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AtelierTopBar(
                title = "IMS Portal",
                avatarInitials = "",
                avatarColor = AtelierTeal
            )
            // Settings gear row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { showSettingsDialog = true }) {
                    Icon(Icons.Default.Settings, "Settings", tint = AtelierPrimary)
                }
            }
        }

        // Search
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Search resources, students, or reports...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = AtelierPrimary
                )
            )
        }

        // Search-to-navigate suggestions
        if (query.isNotBlank()) {
            val qLower = query.lowercase()
            val showAttendance = "attendance".contains(qLower) || "reports".contains(qLower)
            val showTimetable = "timetable".contains(qLower) || "schedule".contains(qLower) || "master timetable".contains(qLower)
            if (showAttendance || showTimetable) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showAttendance) {
                            FilterChip(
                                selected = false,
                                onClick = onAttendanceClick,
                                label = { Text("→ Go to Attendance") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = AtelierGreenLight)
                            )
                        }
                        if (showTimetable) {
                            FilterChip(
                                selected = false,
                                onClick = onTimetableClick,
                                label = { Text("→ Go to Timetable") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = AtelierBlueLight)
                            )
                        }
                    }
                }
            }
        }

        // Welcome
        item {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AtelierTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👤", fontSize = 24.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Welcome, Dr. Reddy", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                    Text(
                        "ID: ADM-2024-001",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierOnSurfaceVar
                    )
                    Text(
                        "ROLE: ADMIN",
                        style = MaterialTheme.typography.labelMedium,
                        color = AtelierPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AtelierTealContainer)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Campus news
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Latest Campus News", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = {}) { Text("View Archive", color = AtelierTeal) }
            }
        }

        // ── Filtered campus news cards ──────────────────────────────────────
        item {
            val newsTitle1 = "New Research Wing to be inaugurated this Friday."
            val newsDesc1  = "The Dean will be presiding over the opening ceremony of the CDiTH Lab..."
            if (query.isBlank() || newsTitle1.contains(query, ignoreCase = true) || newsDesc1.contains(query, ignoreCase = true)) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ACADEMIC UPDATE", style = MaterialTheme.typography.labelSmall, color = AtelierTeal, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(newsTitle1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(newsDesc1, style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
                    }
                }
            }
        }

        item {
            val newsTitle2 = "Updated Entrance Regulations for Staff."
            val newsDesc2  = "2 hours ago"
            if (query.isBlank() || newsTitle2.contains(query, ignoreCase = true) || newsDesc2.contains(query, ignoreCase = true)) {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(AtelierTealContainer),
                            contentAlignment = Alignment.Center
                        ) { Text("🏛️", fontSize = 24.sp) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("LOGISTICS", style = MaterialTheme.typography.labelSmall, color = AtelierTeal, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text(newsTitle2, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(newsDesc2, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        }
                    }
                }
            }
        }

        // Administrative Controls
        item {
            Spacer(Modifier.height(20.dp))
            Text("Administrative Controls", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(12.dp))
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(icon = Icons.Default.Settings, title = "System Config", subtitle = "Core parameters", onClick = { showSettingsDialog = true }, modifier = Modifier.weight(1f))
                QuickActionCard(icon = Icons.Default.Create, title = "Manage Courses", subtitle = "Curriculum & Credits", onClick = {}, modifier = Modifier.weight(1f), isHighlighted = true)
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(icon = Icons.Default.Person, title = "Admissions", subtitle = "Intake 2024", onClick = {}, modifier = Modifier.weight(1f))
                QuickActionCard(icon = Icons.Default.ExitToApp, title = "Graduation", subtitle = "Certification & Alumni", onClick = {}, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(icon = Icons.Default.List, title = "Master Timetable", subtitle = "Scheduling Engine", onClick = onTimetableClick, modifier = Modifier.weight(1f))
                QuickActionCard(icon = Icons.Default.Favorite, title = "Attendance Reports", subtitle = "Audit logs", onClick = onAttendanceClick, modifier = Modifier.weight(1f))
            }
        }

        // Live Insights – Figma: 2,500
        item {
            Spacer(Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AtelierPrimary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Live Insights", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("ACTIVE USERS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("2,500", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.85f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = AtelierGreen,
                        trackColor = Color.White.copy(alpha = 0.2f),
                    )
                }
            }
        }
    }
}

// ─────────────────── Faculty Dashboard (Figma page 4) ───────────────────
/**
 * Faculty dashboard (Figma page 4).
 *
 * Shows a personalised greeting, campus news (filtered by [query]),
 * quick-action cards for attendance and timetable, and a "Happening Now"
 * card. The settings gear icon in the header opens [SystemSettingsDialog]
 * for language/currency configuration.
 *
 * @param stats            aggregate attendance and timetable statistics.
 * @param query            current search-bar text used to filter campus news.
 * @param onQueryChange    callback when the search text changes.
 * @param onAttendanceClick callback to navigate to the Attendance module.
 * @param onTimetableClick  callback to navigate to the Timetable module.
 */
@Composable
private fun FacultyDashboard(
    stats: DashboardStats,
    query: String,
    onQueryChange: (String) -> Unit,
    onAttendanceClick: () -> Unit,
    onTimetableClick: () -> Unit
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    if (showSettingsDialog) { SystemSettingsDialog(onDismiss = { showSettingsDialog = false }) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Top bar with avatar + role on left, search icon on right
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(AtelierTeal), contentAlignment = Alignment.Center) { Text("🎓", fontSize = 18.sp) }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("IMS Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                    Text("ROLE: FACULTY", style = MaterialTheme.typography.labelSmall, color = AtelierOnSurfaceVar)
                }
                IconButton(onClick = { showSettingsDialog = true }) {
                    Icon(Icons.Default.Settings, "Settings", tint = AtelierPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Welcome
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Good morning,", style = MaterialTheme.typography.bodyLarge, color = AtelierOnSurfaceVar)
                Text("Professor Gupta", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                Text("ID: FAC-2024-001", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                Spacer(Modifier.height(2.dp))
                Text("Your academic summary for today.", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
            }
        }

        // Search
        item {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Search courses, students, or resources...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = AtelierPrimary
                )
            )
        }

        // Search-to-navigate suggestions
        if (query.isNotBlank()) {
            val qLower = query.lowercase()
            val showAttendance = "attendance".contains(qLower) || "mark".contains(qLower)
            val showTimetable = "timetable".contains(qLower) || "schedule".contains(qLower) || "teaching schedule".contains(qLower)
            if (showAttendance || showTimetable) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showAttendance) {
                            FilterChip(
                                selected = false,
                                onClick = onAttendanceClick,
                                label = { Text("→ Go to Attendance") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = AtelierGreenLight)
                            )
                        }
                        if (showTimetable) {
                            FilterChip(
                                selected = false,
                                onClick = onTimetableClick,
                                label = { Text("→ Go to Timetable") },
                                colors = FilterChipDefaults.filterChipColors(containerColor = AtelierBlueLight)
                            )
                        }
                    }
                }
            }
        }

        // Campus News
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Latest Campus News", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = {}) { Text("View All", color = AtelierTeal) }
            }
        }

        // ── Filtered campus news cards ──────────────────────────────────────
        item {
            data class FacultyNews(val category: String, val title: String, val subtitle: String)
            val allNews = listOf(
                FacultyNews("ANNOUNCEMENT", "New Faculty Research Grants for Autumn 2026", "Applications are now open for the multidisciplinary research excellenc..."),
                FacultyNews("CAMPUS EVENT", "Digital Symposium", "Join global experts for our annual showcase...")
            )
            val filtered = if (query.isBlank()) allNews else allNews.filter {
                it.title.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
            }
            if (filtered.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered.size) { idx ->
                        NewsCard(category = filtered[idx].category, title = filtered[idx].title, subtitle = filtered[idx].subtitle)
                    }
                }
            } else {
                Text("No news matching your search.", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // Quick Actions
        item {
            Spacer(Modifier.height(20.dp))
            Text("Quick Actions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(12.dp))
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(icon = Icons.Default.CheckCircle, title = "Mark Daily Attendance", subtitle = "", onClick = onAttendanceClick, modifier = Modifier.weight(1f))
                QuickActionCard(icon = Icons.Default.DateRange, title = "My Teaching Schedule", subtitle = "", onClick = onTimetableClick, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(icon = Icons.Default.Face, title = "Search Students", subtitle = "", onClick = {}, modifier = Modifier.weight(1f))
                QuickActionCard(icon = Icons.Default.Build, title = "Leave Requests", subtitle = "", onClick = {}, modifier = Modifier.weight(1f))
            }
        }

        // Happening Now – Figma: DASS, 10:00 AM - 11:30 AM, H105
        item {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AtelierPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("HAPPENING NOW", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("DASS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text("⏰ 10:00 AM - 11:30 AM", style = MaterialTheme.typography.labelMedium, color = AtelierGreen, fontWeight = FontWeight.Bold)
                    Text("📍 H105", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    }
}

// ─────────────────── System Settings Dialog ─────────────────────────────

/**
 * Modal dialog for system-level configuration.
 *
 * Presents two radio-button groups: **Language** (English, Hindi, French)
 * and **Currency** (INR, USD). Selections are stored in local composable
 * state to demonstrate the configuration UI; no backend persistence is
 * required.
 *
 * @param onDismiss callback invoked when the dialog is closed.
 */
@Composable
private fun SystemSettingsDialog(onDismiss: () -> Unit) {
    val languageOptions = listOf("English", "Hindi", "French")
    val currencyOptions = listOf("INR", "USD")
    var selectedLanguage by remember { mutableStateOf(languageOptions[0]) }
    var selectedCurrency by remember { mutableStateOf(currencyOptions[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Save", color = AtelierPrimary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AtelierOnSurfaceVar) }
        },
        title = {
            Text("System Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                // Language selector
                Text("LANGUAGE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierTeal)
                Spacer(Modifier.height(4.dp))
                languageOptions.forEach { lang ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang }
                        )
                        Text(lang, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Currency selector
                Text("CURRENCY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierTeal)
                Spacer(Modifier.height(4.dp))
                currencyOptions.forEach { cur ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedCurrency == cur,
                            onClick = { selectedCurrency = cur }
                        )
                        Text(cur, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

// ─────────────────── Shared Composables ─────────────────────────────────

/** Horizontal-scroll news card used in the Faculty dashboard. */
@Composable
private fun NewsCard(category: String, title: String, subtitle: String) {
    Card(
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        // Placeholder image area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(AtelierTealContainer),
            contentAlignment = Alignment.Center
        ) {
            Text("🏛️", fontSize = 40.sp)
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(category, style = MaterialTheme.typography.labelSmall, color = AtelierTeal, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, maxLines = 2)
        }
    }
}

/** Single row displaying an academic activity event with a coloured dot and optional status icon. */
@Composable
private fun ActivityRow(
    title: String,
    badge: String,
    dotColor: Color,
    showCheck: Boolean = false,
    showWarning: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colored dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(badge, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
            }
            if (showCheck) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = AtelierTeal, modifier = Modifier.size(20.dp))
            }
            if (showWarning) {
                Icon(Icons.Default.Warning, contentDescription = "Warning", tint = AtelierAmber, modifier = Modifier.size(20.dp))
            }
        }
    }
}
