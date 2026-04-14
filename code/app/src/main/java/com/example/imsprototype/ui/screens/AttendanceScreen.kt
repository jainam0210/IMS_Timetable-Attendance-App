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

private enum class AttendanceTab { HUB, CALENDAR, MARK }

@Composable
fun AttendanceScreen(viewModel: MainViewModel, role: UserRole = UserRole.ADMIN) {
    var currentTab by remember { mutableStateOf(AttendanceTab.HUB) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (currentTab) {
            AttendanceTab.HUB -> AttendanceHub(
                viewModel = viewModel,
                role = role,
                onSubjectClick = { subj -> selectedSubject = subj; currentTab = AttendanceTab.CALENDAR },
                onMarkClick = { if (role != UserRole.STUDENT) currentTab = AttendanceTab.MARK }
            )
            AttendanceTab.CALENDAR -> AttendanceCalendar(
                viewModel = viewModel,
                subject = selectedSubject ?: "Mathematics",
                onBack = { currentTab = AttendanceTab.HUB }
            )
            AttendanceTab.MARK -> MarkAttendanceScreen(
                viewModel = viewModel,
                onBack = { currentTab = AttendanceTab.HUB }
            )
        }
    }
}

// ─────────────────── Attendance Hub (Figma page 10) ─────────────────────
@Composable
private fun AttendanceHub(viewModel: MainViewModel, role: UserRole, onSubjectClick: (String) -> Unit, onMarkClick: () -> Unit) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val records by viewModel.filteredAttendance.collectAsStateWithLifecycle()
    val reportType by viewModel.reportType.collectAsStateWithLifecycle()

    val presentCount = allRecords.count { it.isPresent }
    val absentCount = allRecords.size - presentCount
    val percent = if (allRecords.isEmpty()) 0 else (presentCount * 100) / allRecords.size

    // Group by subject for breakdown
    val subjectGroups = remember(allRecords) { allRecords.groupBy { it.subject } }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(AtelierPrimary), contentAlignment = Alignment.Center) { Text("📊", fontSize = 18.sp) }
                Spacer(Modifier.width(10.dp))
                Text("Attendance Hub", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary, modifier = Modifier.weight(1f))
                if (role != UserRole.STUDENT) {
                    IconButton(onClick = onMarkClick) {
                        Text("✏️", fontSize = 20.sp)
                    }
                }
            }
        }

        // Report type filter chips
        item {
            Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = reportType == ReportType.DAILY, onClick = { viewModel.setReportType(ReportType.DAILY) }, label = { Text("Daily") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
                FilterChip(selected = reportType == ReportType.MONTHLY, onClick = { viewModel.setReportType(ReportType.MONTHLY) }, label = { Text("Monthly") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
                FilterChip(selected = reportType == ReportType.SUBJECT, onClick = { viewModel.setReportType(ReportType.SUBJECT) }, label = { Text("Subject-wise") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
            }
        }

        // Large circular chart
        item {
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                AttendanceCircle(percentage = percent, ringColor = AtelierPrimary, size = 200.dp, strokeWidth = 16.dp)
            }
        }

        // Stats row
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatBlock("PRESENT", presentCount.toString(), AtelierOnSurface)
                VerticalDivider()
                StatBlock("ABSENT", absentCount.toString(), AtelierRed)
                VerticalDivider()
                StatBlock("LEAVE", "0", AtelierOnSurfaceVar)
            }
        }

        // Subject Details
        item {
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Subject Details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = {}) { Text("VIEW ALL", color = AtelierTeal, fontWeight = FontWeight.Bold) }
            }
        }

        if (subjectGroups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("No attendance records yet. Mark attendance to see subject details.", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
                }
            }
        }

        items(subjectGroups.entries.toList()) { (subjectName, subjectRecords) ->
            val subjPresent = subjectRecords.count { it.isPresent }
            val subjPercent = if (subjectRecords.isEmpty()) 0 else (subjPresent * 100) / subjectRecords.size
            SubjectDetailRow(
                subject = subjectName,
                professor = "Faculty",
                percentage = subjPercent,
                onClick = { onSubjectClick(subjectName) }
            )
        }

        // Demo data if empty
        if (subjectGroups.isEmpty()) {
            val demoSubjects = listOf("Mathematics" to 92, "Physics" to 88, "History" to 75, "Comp. Science" to 96)
            items(demoSubjects) { (subj, pct) ->
                SubjectDetailRow(subject = subj, professor = "Prof. Demo", percentage = pct, onClick = { onSubjectClick(subj) })
            }
        }
    }
}

// ─────────────────── Calendar Detail (Figma page 11) ────────────────────
@Composable
private fun AttendanceCalendar(viewModel: MainViewModel, subject: String, onBack: () -> Unit) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val subjectRecords = remember(allRecords, subject) { allRecords.filter { it.subject.equals(subject, ignoreCase = true) } }
    val presentCount = subjectRecords.count { it.isPresent }
    val absentCount = subjectRecords.size - presentCount
    val percent = if (subjectRecords.isEmpty()) 0 else (presentCount * 100) / subjectRecords.size

    // Calendar state
    var monthOffset by remember { mutableIntStateOf(0) }
    val calendar = remember(monthOffset) {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.MONTH, monthOffset)
        cal
    }
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)
    val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    val currentYearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.time)

    // Map dates to present/absent
    val dateStatusMap = remember(subjectRecords) {
        subjectRecords.associate { it.date to it.isPresent }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Back + title
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierPrimary) }
                Text(subject, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary)
            }
        }

        // Overall attendance
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("OVERALL ATTENDANCE", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${percent}", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                    Text("%", style = MaterialTheme.typography.headlineMedium, color = AtelierPrimary, modifier = Modifier.padding(bottom = 6.dp))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AtelierGreen))
                        Spacer(Modifier.width(4.dp))
                        Text("Present: $presentCount", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AtelierRed))
                        Spacer(Modifier.width(4.dp))
                        Text("Absent: ${String.format("%02d", absentCount)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Month navigation
        item {
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(monthName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = { monthOffset-- }) { Icon(Icons.Default.KeyboardArrowLeft, "Previous") }
                    IconButton(onClick = { monthOffset++ }) { Icon(Icons.Default.KeyboardArrowRight, "Next") }
                }
            }
        }

        // Day headers
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { day ->
                    Text(day, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f), color = AtelierOnSurfaceVar)
                }
            }
        }

        // Calendar grid
        item {
            val cal = calendar.clone() as java.util.Calendar
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
            val firstDayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1 // 0-indexed

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                var dayCounter = 1
                for (week in 0..5) {
                    if (dayCounter > daysInMonth) break
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (dow in 0..6) {
                            if ((week == 0 && dow < firstDayOfWeek) || dayCounter > daysInMonth) {
                                Spacer(Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val dateStr = String.format("%s-%02d", currentYearMonth, dayCounter)
                                val status = dateStatusMap[dateStr]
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
                                    Text(dayCounter.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = if (status != null) FontWeight.Bold else FontWeight.Normal, color = textColor)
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
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(AtelierGreenLight, "Present")
                LegendDot(AtelierRedLight, "Absent")
                LegendDot(Color.Transparent, "No Session")
            }
        }

        // Session analysis
        item {
            Spacer(Modifier.height(12.dp))
            Text("SESSION ANALYSIS", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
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
                    TextButton(onClick = { }) { Text("Details", color = AtelierTeal) }
                }
            }
        }
    }
}

// ─────────────────── Mark Attendance (Figma pages 13-14) ────────────────

@Composable
private fun MarkAttendanceScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val allRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val reportFilter by viewModel.reportFilter.collectAsStateWithLifecycle()

    var studentName by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var isPresent by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showRoster by remember { mutableStateOf(false) }
    var studentSearch by remember { mutableStateOf("") }

    val dateRegex = remember { Regex("^\\d{4}-\\d{2}-\\d{2}$") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = AtelierPrimary) }
                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(AtelierPrimary), contentAlignment = Alignment.Center) { Text("✏️", fontSize = 14.sp) }
                Spacer(Modifier.width(8.dp))
                Text("Mark Daily Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
            }
        }

        if (!showRoster) {
            // Setup screen (Figma page 13)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("SETUP CONFIGURATION", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Configure Log", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                }
            }

            // Subject field
            item {
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("SELECT SUBJECT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. Advanced Mathematics") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            }

            // Date field
            item {
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("SELECT DATE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("yyyy-MM-dd") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            }

            // Quick date buttons
            item {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = false, onClick = { date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }, label = { Text("Today") })
                    FilterChip(selected = false, onClick = { date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() - 86_400_000L)) }, label = { Text("Yesterday") })
                }
            }

            // Expected students
            item {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(AtelierGreenLight), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Check, "Verified", tint = AtelierGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Expected Students", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("64 Students", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Text("Verified List", style = MaterialTheme.typography.bodySmall, color = AtelierGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Proceed button
            item {
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        errorText = when {
                            subject.isBlank() -> "Subject is required."
                            !dateRegex.matches(date.trim()) -> "Date must be yyyy-MM-dd."
                            else -> null
                        }
                        if (errorText == null) showRoster = true
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AtelierPrimary)
                ) {
                    Text("Proceed to Roster  →", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            if (errorText != null) {
                item { Text(errorText!!, color = AtelierRed, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text("Changes will be saved to the institutional cloud.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, modifier = Modifier.padding(horizontal = 16.dp))
            }
        } else {
            // Roster screen (Figma page 14)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("ATTENDANCE ROSTER", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("$subject • $date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = AtelierPrimary)
                }
            }

            // Mark all present
            item {
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mark individually below", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
                    TextButton(onClick = {}) { Text("Mark All Present", color = AtelierGreen, fontWeight = FontWeight.Bold) }
                }
            }

            // Student name input + save
            item {
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Student Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            }

            // Notes/Remarks field
            item {
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Notes / Remarks (optional)") },
                        placeholder = { Text("e.g. Late arrival, medical leave...") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(if (isPresent) "Present" else "Absent", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = if (isPresent) AtelierGreen else AtelierRed)
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isPresent,
                        onCheckedChange = { isPresent = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AtelierGreen, uncheckedThumbColor = Color.White, uncheckedTrackColor = AtelierRed)
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            errorText = when {
                                studentName.isBlank() -> "Student name is required."
                                else -> null
                            }
                            if (errorText == null) {
                                viewModel.addAttendance(studentName, subject, date.trim(), isPresent, notes)
                                studentName = ""
                                notes = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AtelierPrimary)
                    ) { Text("Save") }
                }
            }

            if (errorText != null) {
                item { Text(errorText!!, color = AtelierRed, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
            }

            // Search existing records
            item {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = studentSearch,
                    onValueChange = { studentSearch = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    placeholder = { Text("Search by student name...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, unfocusedBorderColor = Color.Transparent, focusedBorderColor = AtelierPrimary)
                )
            }

            // Recent records for this session
            val sessionRecords = allRecords.filter { it.subject.equals(subject, ignoreCase = true) && it.date == date.trim() && (studentSearch.isBlank() || it.studentName.contains(studentSearch, ignoreCase = true)) }

            if (sessionRecords.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    Text("Session Records (${sessionRecords.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
                }

                items(sessionRecords, key = { it.id }) { record ->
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
                                Text(if (record.isPresent) "✓" else "✗", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (record.isPresent) AtelierGreen else AtelierRed)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(if (record.isPresent) "Present" else "Absent", style = MaterialTheme.typography.bodySmall, color = if (record.isPresent) AtelierGreen else AtelierRed)
                                if (record.notes.isNotBlank()) {
                                    Text("📝 ${record.notes}", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                                }
                            }
                            TextButton(onClick = { viewModel.deleteAttendance(record) }) { Text("Delete", color = AtelierRed, style = MaterialTheme.typography.labelMedium) }
                        }
                    }
                }
            }

            // Back to setup
            item {
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showRoster = false },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) { Text("← Back to Setup") }
            }
        }
    }
}

// ─────────────────── Shared Composables ─────────────────────────────────
@Composable
private fun SubjectDetailRow(subject: String, professor: String, percentage: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(AtelierTealContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(subject.take(1), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(professor, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
            }
            Text("${percentage}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AtelierPrimary)
        }
        // Progress bar
        LinearProgressIndicator(
            progress = { percentage / 100f },
            modifier = Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 14.dp).clip(RoundedCornerShape(2.dp)),
            color = AtelierPrimary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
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
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color).then(if (color == Color.Transparent) Modifier.background(MaterialTheme.colorScheme.surfaceVariant) else Modifier))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
    }
}

