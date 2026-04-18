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
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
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

private data class AttendanceSessionSetup(
    val batch: String = "",
    val subject: String = "",
    val date: String = todayIsoDate()
)

/**
 * Root composable for the Attendance module.
 *
 * Manages navigation between four sub-views: Hub, Calendar, Mark-Setup, and
 * Mark-Roster. Students are automatically redirected away from faculty-only
 * mark-attendance views.
 *
 * @param viewModel shared [MainViewModel] that backs all attendance data.
 * @param role      current user role; controls which views are accessible.
 */
@Composable
fun AttendanceScreen(viewModel: MainViewModel, role: UserRole = UserRole.ADMIN) {
    var currentView by remember { mutableStateOf(
        if (role == UserRole.STUDENT) AttendanceView.HUB else AttendanceView.HUB
    ) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var setupConfig by remember { mutableStateOf(AttendanceSessionSetup()) }

    LaunchedEffect(role, currentView) {
        if (role == UserRole.STUDENT && (currentView == AttendanceView.MARK_SETUP || currentView == AttendanceView.MARK_ROSTER)) {
            currentView = AttendanceView.HUB
        }
    }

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
                subject = selectedSubject.orEmpty(),
                role = role,
                onBack = { currentView = AttendanceView.HUB }
            )
            AttendanceView.MARK_SETUP -> MarkAttendanceSetup(
                viewModel = viewModel,
                initialConfig = setupConfig,
                onProceed = {
                    setupConfig = it
                    currentView = AttendanceView.MARK_ROSTER
                },
                onBack = { currentView = AttendanceView.HUB }
            )
            AttendanceView.MARK_ROSTER -> MarkAttendanceRoster(
                viewModel = viewModel,
                setup = setupConfig,
                onBack = { currentView = AttendanceView.MARK_SETUP }
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  ATTENDANCE HUB (Figma page 10)
// ═════════════════════════════════════════════════════════════════════════
/**
 * Attendance Hub dashboard (Figma page 10).
 *
 * Displays a circular attendance chart, present/absent/leave counters, and a
 * per-subject breakdown.  All statistics are driven by [MainViewModel.filteredAttendance]
 * so that switching between the Daily / Monthly / Subject-wise tabs updates the
 * displayed data in real time.
 *
 * @param viewModel    shared [MainViewModel] providing attendance data and filter state.
 * @param role         current user role; hides the "Mark New Attendance" CTA for students.
 * @param onSubjectClick callback invoked with the subject name when a subject row is tapped.
 * @param onMarkClick   callback invoked when the faculty taps the mark-attendance action.
 */
@Composable
private fun AttendanceHub(
    viewModel: MainViewModel,
    role: UserRole,
    onSubjectClick: (String) -> Unit,
    onMarkClick: () -> Unit
) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val reportType by viewModel.reportType.collectAsStateWithLifecycle()

    // ── Derive filtered list based on the currently active tab ──────────
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val currentMonth = remember { SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date()) }

    val filteredRecords = remember(allRecords, reportType, todayDate, currentMonth) {
        when (reportType) {
            ReportType.DAILY   -> allRecords.filter { it.date == todayDate }
            ReportType.MONTHLY -> allRecords.filter { it.date.startsWith(currentMonth) }
            else -> allRecords
        }
    }

    val presentCount = filteredRecords.count { it.isPresent }
    val absentCount  = filteredRecords.size - presentCount
    val leaveCount   = 0
    val percent = if (filteredRecords.isNotEmpty()) (presentCount * 100) / filteredRecords.size else 0

    val subjectGroups = remember(filteredRecords) { filteredRecords.groupBy { it.subject } }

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
                        Text("➕", fontSize = 20.sp)
                    }
                } else {
                    Text("⚙️", fontSize = 20.sp)
                }
            }
        }

        if (role != UserRole.STUDENT) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierBlueLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mark New Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Create today's attendance session in 2 steps", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        }
                        Button(
                            onClick = onMarkClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AtelierBlue)
                        ) {
                            Text("Start")
                        }
                    }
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

        if (subjectGroups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        "No attendance records yet. Use Mark New Attendance to add records.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(subjectGroups.entries.toList()) { (subjectName, subjectRecords) ->
                val subjPresent = subjectRecords.count { it.isPresent }
                val subjPercent = if (subjectRecords.isEmpty()) 0 else (subjPresent * 100) / subjectRecords.size
                SubjectDetailRow(
                    icon = subjectName.take(1).uppercase(),
                    subject = subjectName,
                    professor = "From saved records",
                    percentage = subjPercent,
                    onClick = { onSubjectClick(subjectName) }
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  SUBJECT CALENDAR (Figma page 11)
// ═════════════════════════════════════════════════════════════════════════
/**
 * Per-subject attendance calendar view (Figma page 11).
 *
 * Shows a month-navigable calendar grid colour-coded by attendance status,
 * an overall-attendance percentage card, and a list of the five most recent
 * attendance records for the given [subject].
 *
 * @param viewModel shared [MainViewModel] providing attendance records.
 * @param subject   the subject whose records are displayed.
 * @param onBack    callback invoked when the user presses the back button.
 */
@Composable
private fun AttendanceCalendar(viewModel: MainViewModel, subject: String, role: UserRole = UserRole.ADMIN, onBack: () -> Unit) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()

    // ── Student view: filter to only this student's records ──────────────
    val isStudent = role == UserRole.STUDENT
    val studentName = "Jainam Modi"  // hardcoded per requirement

    val subjectRecords = remember(allRecords, subject, isStudent) {
        val bySubject = allRecords.filter { it.subject.equals(subject, ignoreCase = true) }
        if (isStudent) bySubject.filter { it.studentName.equals(studentName, ignoreCase = true) }
        else bySubject
    }

    val hasData = subjectRecords.isNotEmpty()
    val presentCount = subjectRecords.count { it.isPresent }
    val absentCount = subjectRecords.size - presentCount
    val percent = if (subjectRecords.isNotEmpty()) (presentCount * 100) / subjectRecords.size else 0

    var monthOffset by remember { mutableIntStateOf(0) }
    val calendar = remember(monthOffset) {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.MONTH, monthOffset)
        cal
    }
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
    val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    val currentYearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.time)

    val dateStatusMap = remember(subjectRecords) {
        subjectRecords.associate { it.date to it.isPresent }
    }

    // ── Interactive calendar: selected date state ────────────────────────
    var selectedDateStr by remember { mutableStateOf<String?>(null) }

    // Records filtered by the selected date (all students for that date, or just the student)
    val detailRecords = remember(subjectRecords, selectedDateStr) {
        if (selectedDateStr == null) emptyList()
        else subjectRecords.filter { it.date == selectedDateStr }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Back + title
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierOnSurface) }
                Spacer(Modifier.weight(1f))
                Text(if (subject.isBlank()) "ATTENDANCE" else subject.uppercase(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AtelierPrimary)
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

        // Calendar grid — interactive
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
                                Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp))
                            } else {
                                val dateStr = String.format("%s-%02d", currentYearMonth, dayCounter)
                                val status = dateStatusMap[dateStr]
                                val isSelected = selectedDateStr == dateStr

                                val bgColor = when {
                                    isSelected -> AtelierBlue
                                    status == true -> AtelierGreenLight
                                    status == false -> AtelierRedLight
                                    else -> Color.Transparent
                                }
                                val textColor = when {
                                    isSelected -> Color.White
                                    status == true -> AtelierGreen
                                    status == false -> AtelierRed
                                    else -> AtelierOnSurface
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(bgColor)
                                        .clickable { selectedDateStr = dateStr },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        dayCounter.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (status != null || isSelected) FontWeight.Bold else FontWeight.Normal,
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

        if (!hasData) {
            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    "No attendance entries found for this subject yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtelierOnSurfaceVar,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // ── Detail records for the selected date ────────────────────────
        if (selectedDateStr != null) {
            item {
                Spacer(Modifier.height(16.dp))
                Text("Details for $selectedDateStr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
            }
            if (detailRecords.isEmpty()) {
                item {
                    Text(
                        "No records for this date.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            } else {
                items(detailRecords) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    // Show remark/note for absent records (especially for student view)
                                    if (!record.isPresent && record.notes.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text("Remark: ${record.notes}", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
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
/**
 * Mark Attendance – Session Setup screen (Figma page 13).
 *
 * Allows the faculty user to configure batch, subject, and date before
 * proceeding to the student roster. Validates that all required fields are
 * filled and the date is in ISO format (`yyyy-MM-dd`).
 *
 * @param viewModel     shared [MainViewModel] used to derive subject suggestions.
 * @param initialConfig previously entered setup values (restored on back-navigation).
 * @param onProceed     callback invoked with the validated [AttendanceSessionSetup].
 * @param onBack        callback invoked when the user presses the back button.
 */
@Composable
private fun MarkAttendanceSetup(
    viewModel: MainViewModel,
    initialConfig: AttendanceSessionSetup,
    onProceed: (AttendanceSessionSetup) -> Unit,
    onBack: () -> Unit
) {
    val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()

    val existingSubjects = remember(timetableEntries, attendanceRecords) {
        (timetableEntries.map { it.subject } + attendanceRecords.map { it.subject })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    var selectedBatch by remember { mutableStateOf(initialConfig.batch) }
    var selectedSubject by remember { mutableStateOf(initialConfig.subject) }
    var selectedDate by remember { mutableStateOf(initialConfig.date) }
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
                    placeholder = { Text("e.g. UG2k24") },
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
                EditableDropdownInput(
                    value = selectedSubject,
                    onValueChange = { selectedSubject = it },
                    options = existingSubjects,
                    placeholder = "Select existing subject or type new"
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
                    placeholder = { Text("yyyy-MM-dd") },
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
                        selectedBatch.isBlank() -> "Batch is required."
                        selectedSubject.isBlank() -> "Subject is required."
                        !selectedDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) -> "Date must be in yyyy-MM-dd format."
                        else -> null
                    }
                    if (errorText == null) {
                        onProceed(
                            AttendanceSessionSetup(
                                batch = selectedBatch.trim(),
                                subject = selectedSubject.trim(),
                                date = selectedDate.trim()
                            )
                        )
                    }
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

/**
 * Mark Attendance – Student Roster screen (Figma page 14).
 *
 * Renders an interactive list of students where the faculty can toggle each
 * student's present/absent status and enter an optional remark per student.
 * A "Mark All Present" quick-action switch is provided at the top.
 *
 * On submission, each student's attendance (including their remark) is
 * persisted via [MainViewModel.addAttendance].
 *
 * @param viewModel shared [MainViewModel] used to persist attendance records.
 * @param setup     the session configuration (batch, subject, date) from the setup step.
 * @param onBack    callback invoked when the user presses the back button.
 */
@Composable
private fun MarkAttendanceRoster(viewModel: MainViewModel, setup: AttendanceSessionSetup, onBack: () -> Unit) {
    val stubStudents = remember {
        listOf(
            StudentEntry("Aarav Mehta", "2024101001", "COMPUTER SCIENCE", true),
            StudentEntry("Ishita Rao", "2024101002", "COMPUTER SCIENCE", true),
            StudentEntry("Rohan Shah", "2024101003", "COMPUTER SCIENCE", true),
            StudentEntry("Diya Patel", "2024101004", "COMPUTER SCIENCE", true),
            StudentEntry("Kunal Verma", "2024101005", "COMPUTER SCIENCE", true),
            StudentEntry("Nisha Iyer", "2024101006", "COMPUTER SCIENCE", true),
            StudentEntry("Arjun Nair", "2024101007", "COMPUTER SCIENCE", true),
            StudentEntry("Sana Khan", "2024101008", "COMPUTER SCIENCE", true),
            StudentEntry("Yash Bansal", "2024101009", "COMPUTER SCIENCE", true),
            StudentEntry("Mira Desai", "2024101010", "COMPUTER SCIENCE", true)
        )
    }
    var students by remember { mutableStateOf(stubStudents) }
    var markAllPresent by remember { mutableStateOf(false) }
    var submissionMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierOnSurface) }
                Text("${setup.batch} - ${setup.date}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("📅", fontSize = 20.sp)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("SESSION", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AtelierOnSurfaceVar)
                    Text(setup.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Date: ${setup.date}", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                }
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
                    // Remark – editable input field
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = student.remark,
                        onValueChange = { newRemark ->
                            students = students.toMutableList().also {
                                it[index] = student.copy(remark = newRemark)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall,
                        placeholder = {
                            Text(
                                "Add optional note/remark",
                                style = MaterialTheme.typography.bodySmall,
                                color = AtelierOnSurfaceVar.copy(alpha = 0.5f)
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = AtelierTeal
                        )
                    )
                }
            }
        }

        // Submit button
        item {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (students.isEmpty()) {
                        submissionMessage = "Add at least one student before submitting attendance."
                        return@Button
                    }
                    submissionMessage = null
                    students.forEach { student ->
                        viewModel.addAttendance(
                            studentName = student.name,
                            subject = setup.subject,
                            date = setup.date,
                            present = student.isPresent,
                            notes = student.remark
                        )
                    }
                    submissionMessage = "Saved attendance for ${students.size} students in ${setup.subject}."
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

        if (submissionMessage != null) {
            item {
                Text(
                    submissionMessage!!,
                    color = AtelierGreen,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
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

@Composable
private fun EditableDropdownInput(
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>,
    placeholder: String
) {
    var showSuggestions by remember { mutableStateOf(false) }
    val filtered = remember(value, options) {
        if (value.isBlank()) options else options.filter { it.contains(value, ignoreCase = true) }
    }

    OutlinedTextField(
        value = value,
        onValueChange = {
            onValueChange(it)
            showSuggestions = true
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        placeholder = { Text(placeholder) },
        trailingIcon = {
            IconButton(
                onClick = { showSuggestions = !showSuggestions },
                colors = IconButtonDefaults.iconButtonColors(contentColor = AtelierOnSurfaceVar)
            ) {
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Toggle suggestions")
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedBorderColor = Color.Transparent
        )
    )

    if (showSuggestions && filtered.isNotEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            filtered.take(5).forEach { option ->
                TextButton(
                    onClick = {
                        onValueChange(option)
                        showSuggestions = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(option, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                }
            }
        }
    }
}

private fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
