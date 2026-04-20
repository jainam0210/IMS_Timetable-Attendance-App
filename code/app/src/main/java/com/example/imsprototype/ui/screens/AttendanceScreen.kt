package com.example.imsprototype.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.imsprototype.data.AttendanceRecord
import com.example.imsprototype.data.ReportType
import com.example.imsprototype.data.TimetableEntry
import com.example.imsprototype.data.UserRole
import com.example.imsprototype.ui.MainViewModel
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class AttendanceView { HUB, CALENDAR, MARK_SETUP, MARK_ROSTER, REPORTS }

private data class AttendanceSessionSetup(
    val batch: String = "",
    val subject: String = "",
    val date: String = todayIsoDate(),
    val timeSlot: String = ""
)

// Hardcoded student name for student view
private const val STUDENT_NAME = "Aarav Mehta"

/**
 * Root composable for the Attendance module.
 */
@Composable
fun AttendanceScreen(viewModel: MainViewModel, role: UserRole = UserRole.ADMIN) {
    var currentView by remember { mutableStateOf(AttendanceView.HUB) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var setupConfig by remember { mutableStateOf(AttendanceSessionSetup()) }

    // Faculty: selected professor (dynamically from timetable)
    val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()
    val facultyNames = remember(timetableEntries) {
        timetableEntries.map { it.faculty }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedFaculty by remember(facultyNames) {
        mutableStateOf(facultyNames.firstOrNull().orEmpty())
    }

    LaunchedEffect(role, currentView) {
        if (role == UserRole.STUDENT && (currentView == AttendanceView.MARK_SETUP || currentView == AttendanceView.MARK_ROSTER || currentView == AttendanceView.REPORTS)) {
            currentView = AttendanceView.HUB
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (currentView) {
            AttendanceView.HUB -> AttendanceHub(
                viewModel = viewModel,
                role = role,
                selectedFaculty = selectedFaculty,
                onFacultyChange = { selectedFaculty = it },
                facultyNames = facultyNames,
                onSubjectClick = { subj -> selectedSubject = subj; currentView = AttendanceView.CALENDAR },
                onMarkClick = { currentView = AttendanceView.MARK_SETUP },
                onReportsClick = { currentView = AttendanceView.REPORTS }
            )
            AttendanceView.CALENDAR -> AttendanceCalendar(
                viewModel = viewModel,
                subject = selectedSubject.orEmpty(),
                role = role,
                selectedFaculty = selectedFaculty,
                onBack = { currentView = AttendanceView.HUB }
            )
            AttendanceView.MARK_SETUP -> MarkAttendanceSetup(
                viewModel = viewModel,
                initialConfig = setupConfig,
                role = role,
                selectedFaculty = selectedFaculty,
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
            AttendanceView.REPORTS -> AttendanceReportsView(
                viewModel = viewModel,
                role = role,
                selectedFaculty = selectedFaculty,
                onBack = { currentView = AttendanceView.HUB }
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  ATTENDANCE HUB
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun AttendanceHub(
    viewModel: MainViewModel,
    role: UserRole,
    selectedFaculty: String,
    onFacultyChange: (String) -> Unit,
    facultyNames: List<String>,
    onSubjectClick: (String) -> Unit,
    onMarkClick: () -> Unit,
    onReportsClick: () -> Unit = {}
) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()

    // Derive subjects from timetable (dynamic)
    val subjects = remember(timetableEntries, role, selectedFaculty) {
        when (role) {
            UserRole.FACULTY -> timetableEntries
                .filter { it.faculty.equals(selectedFaculty, ignoreCase = true) }
                .map { it.subject }
                .filter { it.isNotBlank() }
                .distinct().sorted()
            else -> timetableEntries.map { it.subject }
                .filter { it.isNotBlank() }
                .distinct().sorted()
        }
    }

    // For student, filter records to Aarav Mehta
    val relevantRecords = remember(allRecords, role) {
        if (role == UserRole.STUDENT) allRecords.filter { it.studentName.equals(STUDENT_NAME, ignoreCase = true) }
        else allRecords
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(AtelierGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when (role) {
                            UserRole.STUDENT -> "AM"
                            else -> "JM"
                        }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    when (role) {
                        UserRole.STUDENT -> "My Attendance"
                        UserRole.FACULTY -> "Faculty Attendance"
                        else -> "Attendance Hub"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = AtelierPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (role != UserRole.STUDENT) {
                    IconButton(onClick = onMarkClick) {
                        Text("➕", fontSize = 20.sp)
                    }
                }
            }
        }

        // Faculty: prof selector
        if (role == UserRole.FACULTY && facultyNames.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("SELECT PROFESSOR", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurfaceVar)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        facultyNames.forEach { faculty ->
                            FilterChip(
                                selected = selectedFaculty == faculty,
                                onClick = { onFacultyChange(faculty) },
                                label = { Text(faculty) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AtelierBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        // Mark Attendance card (admin/faculty only)
        if (role != UserRole.STUDENT) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierBlueLight)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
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
                        ) { Text("Start") }
                    }
                }
                Spacer(Modifier.height(8.dp))
                // Reports card
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierGreenLight)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reports & Export", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Filter attendance and export CSV", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        }
                        Button(
                            onClick = onReportsClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AtelierGreen)
                        ) { Text("Open") }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // Student: show student name
        if (role == UserRole.STUDENT) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierBlueLight)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(AtelierGreen), contentAlignment = Alignment.Center) {
                            Text("AM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(STUDENT_NAME, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Roll: 2024101057 • COMPUTER SCIENCE", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // Subject list header
        item {
            Text(
                "Subjects",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(4.dp))
        }

        if (subjects.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        if (role == UserRole.FACULTY) "No subjects found for the selected professor. Add timetable entries first."
                        else "No subjects in timetable yet. Add timetable entries first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(subjects) { subjectName ->
                // Find professor for this subject from timetable
                val professor = timetableEntries.firstOrNull {
                    it.subject.equals(subjectName, ignoreCase = true)
                }?.faculty ?: "—"

                // Compute attendance %
                val subjectRecords = relevantRecords.filter { it.subject.equals(subjectName, ignoreCase = true) }
                val subjPresent = subjectRecords.count { it.isPresent }
                val subjPercent = if (subjectRecords.isEmpty()) 0 else (subjPresent * 100) / subjectRecords.size

                SubjectDetailRow(
                    icon = subjectName.take(1).uppercase(),
                    subject = subjectName,
                    professor = professor,
                    percentage = subjPercent,
                    onClick = { onSubjectClick(subjectName) }
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  SUBJECT CALENDAR
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun AttendanceCalendar(
    viewModel: MainViewModel,
    subject: String,
    role: UserRole = UserRole.ADMIN,
    selectedFaculty: String = "",
    onBack: () -> Unit
) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()

    val isStudent = role == UserRole.STUDENT

    val subjectRecords = remember(allRecords, subject, isStudent) {
        val bySubject = allRecords.filter { it.subject.equals(subject, ignoreCase = true) }
        if (isStudent) bySubject.filter { it.studentName.equals(STUDENT_NAME, ignoreCase = true) }
        else bySubject
    }

    // Daily / Monthly toggle (above attendance bar)
    var viewMode by remember { mutableStateOf("Monthly") } // "Daily" or "Monthly"

    var monthOffset by remember { mutableIntStateOf(0) }
    val calendar = remember(monthOffset) {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, monthOffset)
        cal
    }
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentYearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.time)

    // Selected date for detail view
    var selectedDateStr by remember { mutableStateOf<String?>(null) }
    // Selected time slot for filtering within a date
    var selectedTimeSlot by remember { mutableStateOf<String?>(null) }

    // Compute day-of-week for selected date and find matching timetable time slots
    val availableTimeSlots = remember(selectedDateStr, timetableEntries, subject) {
        if (selectedDateStr == null) return@remember emptyList<String>()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayOfWeekFmt = SimpleDateFormat("EEEE", Locale.getDefault())
        val parsed = try { sdf.parse(selectedDateStr!!) } catch (_: Exception) { null }
            ?: return@remember emptyList<String>()
        val dayName = dayOfWeekFmt.format(parsed)
        timetableEntries
            .filter { it.subject.equals(subject, ignoreCase = true) && it.dayOfWeek.equals(dayName, ignoreCase = true) }
            .map { "${it.startTime} – ${it.endTime}" }
            .distinct()
    }

    // Date status map for calendar coloring
    val dateStatusMap = remember(subjectRecords) {
        subjectRecords.associate { it.date to it.isPresent }
    }

    // Compute stats based on view mode
    val monthRecords = remember(subjectRecords, currentYearMonth) {
        subjectRecords.filter { it.date.startsWith(currentYearMonth) }
    }
    val dailyRecords = remember(subjectRecords, selectedDateStr, selectedTimeSlot) {
        if (selectedDateStr == null) emptyList()
        else {
            val byDate = subjectRecords.filter { it.date == selectedDateStr }
            if (selectedTimeSlot != null) byDate.filter { it.timeSlot == selectedTimeSlot } else byDate
        }
    }

    val displayRecords = when (viewMode) {
        "Daily" -> dailyRecords
        else -> monthRecords
    }
    val presentCount = displayRecords.count { it.isPresent }
    val absentCount = displayRecords.size - presentCount
    val percent = if (displayRecords.isNotEmpty()) (presentCount * 100) / displayRecords.size else 0

    // Detail records for selected date (and time slot)
    val detailRecords = remember(subjectRecords, selectedDateStr, selectedTimeSlot) {
        if (selectedDateStr == null) emptyList()
        else {
            val byDate = subjectRecords.filter { it.date == selectedDateStr }
            if (selectedTimeSlot != null) byDate.filter { it.timeSlot == selectedTimeSlot } else byDate
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Back + title
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierOnSurface) }
                Spacer(Modifier.weight(1f))
                Text(if (subject.isBlank()) "ATTENDANCE" else subject.uppercase(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.size(48.dp))
            }
        }

        // Daily / Monthly toggle above attendance bar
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
                    TabButton("Daily", viewMode == "Daily") { viewMode = "Daily" }
                    TabButton("Monthly", viewMode == "Monthly") { viewMode = "Monthly" }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Overall attendance bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        if (viewMode == "Daily") "DAILY ATTENDANCE" else "MONTHLY ATTENDANCE",
                        style = MaterialTheme.typography.labelMedium,
                        color = AtelierOnSurfaceVar,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    if (viewMode == "Daily" && selectedDateStr == null) {
                        Spacer(Modifier.height(4.dp))
                        Text("Select a date below to see daily stats", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                    }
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
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { day ->
                    Text(day, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f), color = AtelierOnSurfaceVar)
                }
            }
            Spacer(Modifier.height(8.dp))

            val cal = calendar.clone() as Calendar
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1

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
                                        .clickable { selectedDateStr = dateStr; selectedTimeSlot = null },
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

        if (subjectRecords.isEmpty()) {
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

        // Time slot selection after picking a date
        if (selectedDateStr != null && availableTimeSlots.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                Text("SELECT TIME SLOT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurfaceVar, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "All Slots" chip
                    FilterChip(
                        selected = selectedTimeSlot == null,
                        onClick = { selectedTimeSlot = null },
                        label = { Text("All Slots") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AtelierBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                    availableTimeSlots.forEach { slot ->
                        FilterChip(
                            selected = selectedTimeSlot == slot,
                            onClick = { selectedTimeSlot = slot },
                            label = { Text(slot) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AtelierBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Detail records for the selected date
        if (selectedDateStr != null) {
            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Details for $selectedDateStr${if (selectedTimeSlot != null) " • $selectedTimeSlot" else ""}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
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
                                    if (record.notes.isNotBlank()) {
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
//  MARK ATTENDANCE - SETUP
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun MarkAttendanceSetup(
    viewModel: MainViewModel,
    initialConfig: AttendanceSessionSetup,
    role: UserRole = UserRole.ADMIN,
    selectedFaculty: String = "",
    onProceed: (AttendanceSessionSetup) -> Unit,
    onBack: () -> Unit
) {
    val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()

    // Subjects from timetable only (dynamic). For Faculty, filter to their subjects.
    val existingSubjects = remember(timetableEntries, role, selectedFaculty) {
        val entries = if (role == UserRole.FACULTY)
            timetableEntries.filter { it.faculty.equals(selectedFaculty, ignoreCase = true) }
        else timetableEntries
        entries.map { it.subject }.filter { it.isNotBlank() }.distinct().sorted()
    }

    var selectedBatch by remember { mutableStateOf(initialConfig.batch) }
    var selectedSubject by remember { mutableStateOf(initialConfig.subject) }
    var selectedDateSlot by remember { mutableStateOf(initialConfig.date) }
    var errorText by remember { mutableStateOf<String?>(null) }

    // Compute available date+time slots for the selected subject in the current week
    val dateSlotOptions = remember(selectedSubject, timetableEntries) {
        if (selectedSubject.isBlank()) return@remember emptyList<String>()
        val subjectEntries = timetableEntries.filter { it.subject.equals(selectedSubject, ignoreCase = true) }
        if (subjectEntries.isEmpty()) return@remember emptyList<String>()

        val dayOrder = mapOf(
            "Monday" to Calendar.MONDAY, "Tuesday" to Calendar.TUESDAY,
            "Wednesday" to Calendar.WEDNESDAY, "Thursday" to Calendar.THURSDAY,
            "Friday" to Calendar.FRIDAY, "Saturday" to Calendar.SATURDAY, "Sunday" to Calendar.SUNDAY
        )
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = Calendar.getInstance()
        // Get start of current week (Monday)
        val weekStart = today.clone() as Calendar
        weekStart.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        if (weekStart.after(today)) weekStart.add(Calendar.WEEK_OF_YEAR, -1)

        val slots = mutableListOf<String>()
        subjectEntries.forEach { entry ->
            val targetDayOfWeek = dayOrder[entry.dayOfWeek] ?: return@forEach
            val cal = weekStart.clone() as Calendar
            // Move to the target day
            while (cal.get(Calendar.DAY_OF_WEEK) != targetDayOfWeek) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            val dateStr = sdf.format(cal.time)
            slots.add("$dateStr (${entry.startTime} – ${entry.endTime})")
        }
        slots.distinct().sorted()
    }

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

        // SELECT SUBJECT (from timetable only)
        item {
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("SELECT SUBJECT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(8.dp))
                EditableDropdownInput(
                    value = selectedSubject,
                    onValueChange = { selectedSubject = it; selectedDateSlot = "" },
                    options = existingSubjects,
                    placeholder = "Select a subject from timetable"
                )
            }
        }

        // SELECT DATE + TIME SLOT (from timetable schedule)
        item {
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("SELECT DATE & TIME SLOT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(8.dp))
                if (selectedSubject.isBlank()) {
                    Text("Select a subject first to see available slots", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                } else if (dateSlotOptions.isEmpty()) {
                    Text("No timetable slots found for this subject", style = MaterialTheme.typography.bodySmall, color = AtelierRed)
                } else {
                    EditableDropdownInput(
                        value = selectedDateSlot,
                        onValueChange = { selectedDateSlot = it },
                        options = dateSlotOptions,
                        placeholder = "Select a date and time slot"
                    )
                }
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
                            Text("10 Students", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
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
                    // Extract just the date portion from the selected slot
                    val dateOnly = selectedDateSlot.take(10)
                    errorText = when {
                        selectedBatch.isBlank() -> "Batch is required."
                        selectedSubject.isBlank() -> "Subject is required."
                        !dateOnly.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) -> "Please select a valid date & time slot."
                        else -> null
                    }
                    if (errorText == null) {
                        // Extract time slot portion (everything after the date)
                        val timeSlotPart = if (selectedDateSlot.length > 11) selectedDateSlot.substring(11).trim().removeSurrounding("(", ")") else ""
                        onProceed(
                            AttendanceSessionSetup(
                                batch = selectedBatch.trim(),
                                subject = selectedSubject.trim(),
                                date = dateOnly.trim(),
                                timeSlot = timeSlotPart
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
//  MARK ATTENDANCE - ROSTER
// ═════════════════════════════════════════════════════════════════════════

private data class StudentEntry(val name: String, val rollNumber: String, val department: String, var isPresent: Boolean, val remark: String = "")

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
                            notes = student.remark,
                            timeSlot = setup.timeSlot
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
            filtered.take(8).forEach { option ->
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

// ═════════════════════════════════════════════════════════════════════════
//  ATTENDANCE REPORTS & CSV EXPORT (Admin/Faculty)
// ═════════════════════════════════════════════════════════════════════════
@Composable
private fun AttendanceReportsView(
    viewModel: MainViewModel,
    role: UserRole,
    selectedFaculty: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()

    // Derive available faculty list from timetable
    val allFaculty = remember(timetableEntries) {
        timetableEntries.map { it.faculty }.filter { it.isNotBlank() }.distinct().sorted()
    }

    // For FACULTY role, lock to their own name; for ADMIN, allow selection
    var filterFaculty by remember { mutableStateOf(
        if (role == UserRole.FACULTY && selectedFaculty.isNotBlank()) selectedFaculty else "All"
    ) }

    // Subjects filtered by selected faculty
    val subjects = remember(timetableEntries, filterFaculty) {
        val entries = if (filterFaculty == "All") timetableEntries
                      else timetableEntries.filter { it.faculty.equals(filterFaculty, ignoreCase = true) }
        entries.map { it.subject }.filter { it.isNotBlank() }.distinct().sorted()
    }

    // Faculty-specific subject names for record filtering
    val facultySubjectSet = remember(subjects) { subjects.toSet() }

    var filterSubject by remember { mutableStateOf("All") }
    var filterDateFrom by remember { mutableStateOf("") }
    var filterDateTo by remember { mutableStateOf("") }
    var filterStudentName by remember { mutableStateOf("") }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    // Helper to derive day-of-week from date string
    fun dayOfWeekFromDate(dateStr: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dayFmt = SimpleDateFormat("EEEE", Locale.getDefault())
            dayFmt.format(sdf.parse(dateStr)!!)
        } catch (_: Exception) { "" }
    }

    val filtered = remember(allRecords, filterSubject, filterDateFrom, filterDateTo, filterStudentName, filterFaculty, facultySubjectSet) {
        allRecords.filter { rec ->
            // Faculty scope: only show records for subjects this faculty teaches
            (filterFaculty == "All" || rec.subject in facultySubjectSet) &&
            (filterSubject == "All" || rec.subject.equals(filterSubject, ignoreCase = true)) &&
            (filterDateFrom.isBlank() || rec.date >= filterDateFrom) &&
            (filterDateTo.isBlank() || rec.date <= filterDateTo) &&
            (filterStudentName.isBlank() || rec.studentName.contains(filterStudentName, ignoreCase = true))
        }
    }

    val presentCount = filtered.count { it.isPresent }
    val absentCount = filtered.size - presentCount

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierOnSurface) }
                Text("Attendance Reports", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary, modifier = Modifier.weight(1f))
            }
        }

        // Filters
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FILTERS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurfaceVar)

                    // Faculty filter (Admin sees a chooser; Faculty is locked to their own name)
                    if (role == UserRole.ADMIN) {
                        Text("Faculty", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("All").plus(allFaculty).forEach { fac ->
                                FilterChip(
                                    selected = filterFaculty == fac,
                                    onClick = { filterFaculty = fac; filterSubject = "All" },
                                    label = { Text(fac, style = MaterialTheme.typography.bodySmall) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierBlue, selectedLabelColor = Color.White)
                                )
                            }
                        }
                    } else if (role == UserRole.FACULTY) {
                        Text("Faculty: $filterFaculty", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                    }

                    // Subject filter
                    Text("Subject", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All").plus(subjects).forEach { subj ->
                            FilterChip(
                                selected = filterSubject == subj,
                                onClick = { filterSubject = subj },
                                label = { Text(subj, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierBlue, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    // Date range
                    Text("Date Range", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = filterDateFrom,
                            onValueChange = { filterDateFrom = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("From (yyyy-mm-dd)", style = MaterialTheme.typography.bodySmall) },
                            textStyle = MaterialTheme.typography.bodySmall,
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = filterDateTo,
                            onValueChange = { filterDateTo = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("To (yyyy-mm-dd)", style = MaterialTheme.typography.bodySmall) },
                            textStyle = MaterialTheme.typography.bodySmall,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    // Student name filter
                    Text("Student Name", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = filterStudentName,
                        onValueChange = { filterStudentName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Search by student name...", style = MaterialTheme.typography.bodySmall) },
                        textStyle = MaterialTheme.typography.bodySmall,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        // Stats summary
        item {
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatBlock("RECORDS", "${filtered.size}", AtelierBlue)
                VerticalDivider()
                StatBlock("PRESENT", "$presentCount", AtelierGreen)
                VerticalDivider()
                StatBlock("ABSENT", "$absentCount", AtelierRed)
            }
            Spacer(Modifier.height(12.dp))
        }

        // Export CSV button
        item {
            Button(
                onClick = {
                    try {
                        val csv = buildString {
                            appendLine("Student,Subject,Date,Day,TimeSlot,Status,Notes")
                            filtered.forEach { r ->
                                val day = dayOfWeekFromDate(r.date)
                                appendLine("\"${r.studentName}\",\"${r.subject}\",\"${r.date}\",\"$day\",\"${r.timeSlot}\",\"${if (r.isPresent) "Present" else "Absent"}\",\"${r.notes}\"")
                            }
                        }
                        val file = File(context.cacheDir, "attendance_report.csv")
                        file.writeText(csv)
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Export Attendance CSV"))
                        exportMessage = "CSV exported (${filtered.size} records)"
                    } catch (e: Exception) {
                        exportMessage = "Export failed: ${e.message}"
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AtelierTeal)
            ) {
                Text("📤 Export CSV (${filtered.size} records)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            if (exportMessage != null) {
                Text(exportMessage!!, style = MaterialTheme.typography.bodySmall, color = AtelierGreen, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }
        }

        // Records table
        item {
            Spacer(Modifier.height(12.dp))
            Text("Records", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(4.dp))
        }

        if (filtered.isEmpty()) {
            item {
                Text("No records match the selected filters.", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
        }

        items(filtered.take(100), key = { it.id }) { rec ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (rec.isPresent) AtelierGreenLight.copy(alpha = 0.5f) else AtelierRedLight.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (rec.isPresent) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (rec.isPresent) AtelierGreen else AtelierRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        val dayName = dayOfWeekFromDate(rec.date)
                        Text(
                            "${rec.subject} • ${rec.date} ($dayName)${if (rec.timeSlot.isNotBlank()) " • ${rec.timeSlot}" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AtelierOnSurfaceVar
                        )
                    }
                    Text(
                        if (rec.isPresent) "P" else "A",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (rec.isPresent) AtelierGreen else AtelierRed
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) { Text("← Back to Hub") }
        }
    }
}
