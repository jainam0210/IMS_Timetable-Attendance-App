package com.example.imsprototype.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.imsprototype.data.ReportType
import com.example.imsprototype.data.UserRole
import com.example.imsprototype.ui.MainViewModel
import com.example.imsprototype.ui.components.AttendanceCircle
import com.example.imsprototype.ui.theme.AtelierBlue
import com.example.imsprototype.ui.theme.AtelierBlueLight
import com.example.imsprototype.ui.theme.AtelierGreen
import com.example.imsprototype.ui.theme.AtelierGreenLight
import com.example.imsprototype.ui.theme.AtelierOnSurface
import com.example.imsprototype.ui.theme.AtelierOnSurfaceVar
import com.example.imsprototype.ui.theme.AtelierPrimary
import com.example.imsprototype.ui.theme.AtelierRed
import com.example.imsprototype.ui.theme.AtelierRedLight
import com.example.imsprototype.ui.theme.AtelierTeal
import com.example.imsprototype.ui.theme.AtelierTealContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AttendanceView { HUB, CALENDAR, MARK_SETUP, MARK_ROSTER }

@Composable
fun AttendanceScreen(viewModel: MainViewModel, role: UserRole = UserRole.ADMIN) {
    var currentView by remember { mutableStateOf(
        if (role == UserRole.STUDENT) AttendanceView.HUB else AttendanceView.HUB
    ) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (currentView) {
            AttendanceView.HUB -> AttendanceHub(
                viewModel = viewModel,
                role = role,
                onSubjectClick = { subj -> selectedSubject = subj; currentView = AttendanceView.CALENDAR },
                onMarkClick = { currentView = AttendanceView.MARK_SETUP }
            )
            AttendanceView.CALENDAR -> AttendanceCalendar(
                viewModel = viewModel,
                subject = selectedSubject ?: "DASS",
                onBack = { currentView = AttendanceView.HUB }
            )
            AttendanceView.MARK_SETUP -> MarkAttendanceSetup(
                onProceed = { currentView = AttendanceView.MARK_ROSTER },
                onBack = { currentView = AttendanceView.HUB }
            )
            AttendanceView.MARK_ROSTER -> MarkAttendanceRoster(
                viewModel = viewModel,
                onBack = { currentView = AttendanceView.MARK_SETUP }
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  ATTENDANCE HUB (Figma page 10)
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun AttendanceHub(
    viewModel: MainViewModel,
    role: UserRole,
    onSubjectClick: (String) -> Unit,
    onMarkClick: () -> Unit
) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val reportType by viewModel.reportType.collectAsStateWithLifecycle()

    // Use real data if available, otherwise use hardcoded Figma data
    val hasRealData = allRecords.isNotEmpty()
    val presentCount = if (hasRealData) allRecords.count { it.isPresent } else 128
    val absentCount = if (hasRealData) allRecords.size - presentCount else 12
    val leaveCount = 4
    val percent = if (hasRealData && allRecords.isNotEmpty()) (presentCount * 100) / allRecords.size else 85

    // Hardcoded subjects matching Figma page 10
    val demoSubjects = listOf(
        SubjectInfo("DASS", "Prof. Y. Raghu Reddy", 92, "Σ"),
        SubjectInfo("IHS", "Dr. Ashwini Jayanthi", 88, "Δ"),
        SubjectInfo("Science 2", "Prof. Prabhakar B", 92, "📐"),
        SubjectInfo("MDL", "Prof. P. Parachuri", 95, "📊")
    )
    val subjectGroups = remember(allRecords) { allRecords.groupBy { it.subject } }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header – "Attendance Hub" with avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(AtelierGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text("JM", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Text("Attendance Hub", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary, modifier = Modifier.weight(1f))
                if (role != UserRole.STUDENT) {
                    IconButton(onClick = onMarkClick) {
                        Text("✏️", fontSize = 20.sp)
                    }
                } else {
                    Text("⚙️", fontSize = 20.sp)
                }
            }
        }

        // Tab row: Daily / Monthly / Subject-wise
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TabButton("Daily", reportType == ReportType.DAILY) { viewModel.setReportType(ReportType.DAILY) }
                    TabButton("Monthly", reportType == ReportType.MONTHLY) { viewModel.setReportType(ReportType.MONTHLY) }
                    TabButton("Subject-wise", reportType == ReportType.SUBJECT) { viewModel.setReportType(ReportType.SUBJECT) }
                }
            }
        }

        // Large circular chart – vivid blue
        item {
            Spacer(Modifier.height(24.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AttendanceCircle(percentage = percent, ringColor = AtelierBlue, size = 220.dp, strokeWidth = 18.dp)
            }
        }

        // Stats row: Present | Absent | Leave
        item {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatBlock("PRESENT", presentCount.toString(), AtelierOnSurface)
                VerticalDivider()
                StatBlock("ABSENT", absentCount.toString(), AtelierRed)
                VerticalDivider()
                StatBlock("LEAVE", leaveCount.toString(), AtelierOnSurfaceVar)
            }
        }

        // Subject Details section
        item {
            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Subject Details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = {}) { Text("VIEW ALL", color = AtelierBlue, fontWeight = FontWeight.Bold) }
            }
        }

        // Show real data subjects if available, otherwise hardcoded
        if (subjectGroups.isNotEmpty()) {
            items(subjectGroups.entries.toList()) { (subjectName, subjectRecords) ->
                val subjPresent = subjectRecords.count { it.isPresent }
                val subjPercent = if (subjectRecords.isEmpty()) 0 else (subjPresent * 100) / subjectRecords.size
                SubjectDetailRow(
                    icon = subjectName.take(1),
                    subject = subjectName,
                    professor = "Faculty",
                    percentage = subjPercent,
                    onClick = { onSubjectClick(subjectName) }
                )
            }
        }

        // Always show demo data for visual completeness
        if (subjectGroups.isEmpty()) {
            items(demoSubjects) { info ->
                SubjectDetailRow(
                    icon = info.icon,
                    subject = info.name,
                    professor = info.professor,
                    percentage = info.percentage,
                    onClick = { onSubjectClick(info.name) }
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  SUBJECT CALENDAR (Figma page 11)
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun AttendanceCalendar(viewModel: MainViewModel, subject: String, onBack: () -> Unit) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val subjectRecords = remember(allRecords, subject) { allRecords.filter { it.subject.equals(subject, ignoreCase = true) } }

    // Use real data or hardcoded defaults
    val hasData = subjectRecords.isNotEmpty()
    val presentCount = if (hasData) subjectRecords.count { it.isPresent } else 23
    val absentCount = if (hasData) subjectRecords.size - presentCount else 2
    val percent = if (hasData && subjectRecords.isNotEmpty()) (presentCount * 100) / subjectRecords.size else 92

    var monthOffset by remember { mutableIntStateOf(0) }
    val calendar = remember(monthOffset) {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.YEAR, 2023)
        cal.set(java.util.Calendar.MONTH, java.util.Calendar.OCTOBER)
        cal.add(java.util.Calendar.MONTH, monthOffset)
        cal
    }
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
    val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    val currentYearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.time)

    val dateStatusMap = remember(subjectRecords) {
        subjectRecords.associate { it.date to it.isPresent }
    }

    // If no real data, generate hardcoded calendar data matching Figma page 11
    val hardcodedPresent = setOf(1, 2, 3, 4, 6, 9, 10, 11, 12, 13, 16, 17, 18, 20, 23, 24, 25, 26, 27, 30, 31)
    val hardcodedAbsent = setOf(5, 19)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Back + title
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierOnSurface) }
                Spacer(Modifier.weight(1f))
                Text(subject.uppercase(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.size(48.dp)) // balance
            }
        }

        // Overall attendance
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("OVERALL ATTENDANCE", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$percent", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                            Text(" %", style = MaterialTheme.typography.headlineMedium, color = AtelierOnSurfaceVar, modifier = Modifier.padding(bottom = 8.dp))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AtelierGreen))
                                Spacer(Modifier.width(4.dp))
                                Text("Present: $presentCount", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AtelierRed))
                                Spacer(Modifier.width(4.dp))
                                Text("Absent: ${String.format("%02d", absentCount)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // Month navigation
        item {
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(monthName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = { monthOffset-- }) { Icon(Icons.Default.KeyboardArrowLeft, "Previous") }
                    IconButton(onClick = { monthOffset++ }) { Icon(Icons.Default.KeyboardArrowRight, "Next") }
                }
            }
        }

        // Calendar grid
        item {
            // Day headers
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { day ->
                    Text(day, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f), color = AtelierOnSurfaceVar)
                }
            }
            Spacer(Modifier.height(8.dp))

            val cal = calendar.clone() as java.util.Calendar
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
            val firstDayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                var dayCounter = 1
                for (week in 0..5) {
                    if (dayCounter > daysInMonth) break
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (dow in 0..6) {
                            if ((week == 0 && dow < firstDayOfWeek) || dayCounter > daysInMonth) {
                                // Empty placeholder with greyed-out adjacent month day
                                Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp))
                            } else {
                                val dateStr = String.format("%s-%02d", currentYearMonth, dayCounter)
                                val realStatus = dateStatusMap[dateStr]

                                // Use hardcoded status if no real data
                                val dayNum = dayCounter
                                val status = realStatus ?: when {
                                    !hasData && dayNum in hardcodedPresent -> true
                                    !hasData && dayNum in hardcodedAbsent -> false
                                    else -> null
                                }

                                val bgColor = when (status) {
                                    true -> AtelierGreenLight
                                    false -> AtelierRedLight
                                    null -> Color.Transparent
                                }
                                val textColor = when (status) {
                                    true -> AtelierGreen
                                    false -> AtelierRed
                                    null -> AtelierOnSurface
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(bgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        dayCounter.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (status != null) FontWeight.Bold else FontWeight.Normal,
                                        color = textColor
                                    )
                                }
                                dayCounter++
                            }
                        }
                    }
                }
            }
        }

        // Legend
        item {
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                LegendDot(AtelierGreenLight, "Present")
                LegendDot(AtelierRedLight, "Absent")
                LegendDot(MaterialTheme.colorScheme.surfaceVariant, "No Session")
            }
        }

        // Session Analysis
        item {
            Spacer(Modifier.height(20.dp))
            Text("SESSION ANALYSIS", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(AtelierBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📈", fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Consistent Performance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Your attendance has increased by 4% compared to last month.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                    }
                }
            }
        }

        // Show real records if available
        if (subjectRecords.isNotEmpty()) {
            item {
                Spacer(Modifier.height(16.dp))
                Text("Recent Records", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
            }
            items(subjectRecords.take(5)) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(if (record.isPresent) AtelierGreenLight else AtelierRedLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (record.isPresent) Icons.Default.Check else Icons.Default.Close,
                                "Status",
                                tint = if (record.isPresent) AtelierGreen else AtelierRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${record.studentName} • ${record.date}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(if (record.isPresent) "Present" else "Absent", style = MaterialTheme.typography.bodySmall, color = if (record.isPresent) AtelierGreen else AtelierRed)
                        }
                    }
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  MARK ATTENDANCE - SETUP (Figma page 13)
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun MarkAttendanceSetup(onProceed: () -> Unit, onBack: () -> Unit) {
    var selectedBatch by remember { mutableStateOf("UG2k24") }
    var selectedSubject by remember { mutableStateOf("Intro to Algo Engineering") }
    var selectedDate by remember { mutableStateOf("14/04/2026") }
    var errorText by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(AtelierOnSurfaceVar), contentAlignment = Alignment.Center) {
                    Text("👤", fontSize = 18.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text("Mark Daily Attendance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AtelierTeal)
                Spacer(Modifier.weight(1f))
                Text("🔍", fontSize = 20.sp)
            }
        }

        // Title
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("SETUP SESSION", style = MaterialTheme.typography.labelMedium, color = AtelierTeal, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text("Configure Log", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Box(modifier = Modifier.width(60.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(AtelierBlue))
            }
        }

        // SELECT BATCH
        item {
            Spacer(Modifier.height(24.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("SELECT BATCH", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = selectedBatch,
                    onValueChange = { selectedBatch = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { Text("⌄", fontSize = 20.sp, color = AtelierOnSurfaceVar) },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, unfocusedBorderColor = Color.Transparent)
                )
            }
        }

        // SELECT SUBJECT
        item {
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("SELECT SUBJECT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = selectedSubject,
                    onValueChange = { selectedSubject = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { Text("◈", fontSize = 16.sp, color = AtelierOnSurfaceVar) },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, unfocusedBorderColor = Color.Transparent)
                )
            }
        }

        // SELECT DATE
        item {
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("SELECT DATE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = selectedDate,
                    onValueChange = { selectedDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { Text("📅", fontSize = 16.sp) },
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, unfocusedBorderColor = Color.Transparent)
                )
            }
        }

        // Expected Students info
        item {
            Spacer(Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(AtelierGreenLight), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, "Verified", tint = AtelierGreen, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Expected Students", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("48 Students", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text("Verified List", style = MaterialTheme.typography.bodySmall, color = AtelierGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Proceed button
        item {
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = {
                    errorText = when {
                        selectedSubject.isBlank() -> "Subject is required."
                        selectedDate.isBlank() -> "Date is required."
                        else -> null
                    }
                    if (errorText == null) onProceed()
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AtelierBlue)
            ) {
                Text("Proceed to Roster", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Text("→", fontSize = 18.sp, color = Color.White)
            }
        }

        if (errorText != null) {
            item { Text(errorText!!, color = AtelierRed, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text("Changes will be saved to the institutional cloud.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        }

        // Back button
        item {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) { Text("← Back to Hub") }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  MARK ATTENDANCE - ROSTER (Figma page 14)
// ═════════════════════════════════════════════════════════════════════════

private data class StudentEntry(val name: String, val rollNumber: String, val department: String, var isPresent: Boolean, val remark: String = "")

@Composable
private fun MarkAttendanceRoster(viewModel: MainViewModel, onBack: () -> Unit) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()

    // Hardcoded student list matching Figma page 14
    val hardcodedStudents = remember {
        listOf(
            StudentEntry("Jainam Modi", "2024101057", "COMPUTER SCIENCE", true),
            StudentEntry("Kartik Gupta", "2024101091", "COMPUTER SCIENCE", false),
            StudentEntry("John Wick", "2024101149", "COMPUTER SCIENCE", true),
            StudentEntry("Winston Scott", "2024101150", "COMPUTER SCIENCE", true, "Excused for medical appointment"),
            StudentEntry("Sahaj Chokshi", "2024101031", "COMPUTER SCIENCE", true)
        )
    }

    var students by remember { mutableStateOf(hardcodedStudents) }
    var markAllPresent by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierOnSurface) }
                Text("Batch A - Apr 14", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("📅", fontSize = 20.sp)
            }
        }

        // Mark All Present toggle
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AtelierBlueLight)
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(AtelierBlue), contentAlignment = Alignment.Center) {
                        Text("☑", fontSize = 16.sp, color = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mark All Present", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Quick action for full attendance", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                    }
                    Switch(
                        checked = markAllPresent,
                        onCheckedChange = { checked ->
                            markAllPresent = checked
                            students = students.map { it.copy(isPresent = checked) }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AtelierGreen)
                    )
                }
            }
        }

        // Students count + legend
        item {
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("STUDENTS (${students.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AtelierGreen))
                        Spacer(Modifier.width(4.dp))
                        Text("Present", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AtelierRed))
                        Spacer(Modifier.width(4.dp))
                        Text("Absent", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Student list
        items(students.size) { index ->
            val student = students[index]
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Avatar
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(AtelierOnSurfaceVar.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👤", fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${student.rollNumber} • ${student.department}", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        }
                        Switch(
                            checked = student.isPresent,
                            onCheckedChange = { checked ->
                                students = students.toMutableList().also {
                                    it[index] = student.copy(isPresent = checked)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AtelierGreen,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = AtelierOnSurfaceVar.copy(alpha = 0.3f)
                            )
                        )
                    }
                    // Remark
                    if (student.remark.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(student.remark, style = MaterialTheme.typography.bodySmall, color = AtelierTeal)
                    } else {
                        Spacer(Modifier.height(4.dp))
                        Text("Add optional note/remark", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // Submit button
        item {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    students.forEach { student ->
                        viewModel.addAttendance(
                            studentName = student.name,
                            subject = "Intro to Algo Engineering",
                            date = date,
                            present = student.isPresent,
                            notes = student.remark
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AtelierBlue)
            ) {
                Text("✓✓", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text("Submit Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  SHARED COMPOSABLES
// ═════════════════════════════════════════════════════════════════════════

private data class SubjectInfo(val name: String, val professor: String, val percentage: Int, val icon: String)

@Composable
private fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) AtelierBlue else AtelierOnSurfaceVar
        )
    }
}

@Composable
private fun SubjectDetailRow(icon: String, subject: String, professor: String, percentage: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(AtelierTealContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(icon, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(professor, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                }
                Text("$percentage%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierBlue)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { percentage / 100f },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = AtelierBlue,
                trackColor = AtelierBlueLight,
            )
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AtelierOnSurfaceVar)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun VerticalDivider() {
    Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant))
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
    }
}
