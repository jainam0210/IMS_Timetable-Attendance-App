package com.example.imsprototype.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imsprototype.data.TimetableEntry
import com.example.imsprototype.data.UserRole
import com.example.imsprototype.ui.MainViewModel
import com.example.imsprototype.ui.theme.AtelierGreen
import com.example.imsprototype.ui.theme.AtelierOnSurface
import com.example.imsprototype.ui.theme.AtelierOnSurfaceVar
import com.example.imsprototype.ui.theme.AtelierPrimary
import com.example.imsprototype.ui.theme.AtelierRed
import com.example.imsprototype.ui.theme.AtelierRedLight
import com.example.imsprototype.ui.theme.AtelierSurfaceTint
import com.example.imsprototype.ui.theme.AtelierTeal
import com.example.imsprototype.ui.theme.AtelierTealContainer
import com.example.imsprototype.ui.theme.TimetableBlue
import com.example.imsprototype.ui.theme.TimetableGreen
import com.example.imsprototype.ui.theme.TimetablePink
import com.example.imsprototype.ui.theme.TimetablePurple
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private enum class TimetableTab { WEEKLY, CREATE, ROSTER }

@Composable
fun TimetableScreen(viewModel: MainViewModel, role: UserRole = UserRole.ADMIN) {
    val entries by viewModel.timetableEntries.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(TimetableTab.WEEKLY) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header
        TimetableHeader()

        when (currentTab) {
            TimetableTab.WEEKLY -> WeeklyGridView(entries, viewModel, role, onSwitchTab = { currentTab = it })
            TimetableTab.CREATE -> CreateTimetableView(viewModel, onBack = { currentTab = TimetableTab.WEEKLY })
            TimetableTab.ROSTER -> FacultyRosterView(entries, onBack = { currentTab = TimetableTab.WEEKLY })
        }
    }
}

@Composable
private fun TimetableHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(AtelierTeal), contentAlignment = Alignment.Center) { Text("📅", fontSize = 20.sp) }
        Spacer(Modifier.width(10.dp))
        Text("Timetable Pro", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary, modifier = Modifier.weight(1f))
        IconButton(onClick = {}) { Icon(Icons.Default.Settings, "Settings", tint = AtelierPrimary) }
    }
}

// ─────────────────── Weekly Grid (Figma pages 5, 8-9) ───────────────────
@Composable
private fun WeeklyGridView(entries: List<TimetableEntry>, viewModel: MainViewModel, role: UserRole, onSwitchTab: (TimetableTab) -> Unit) {
    val orderedEntries = remember(entries) {
        val order = mapOf("Monday" to 1, "Tuesday" to 2, "Wednesday" to 3, "Thursday" to 4, "Friday" to 5, "Saturday" to 6, "Sunday" to 7)
        entries.sortedWith(compareBy({ order[it.dayOfWeek] ?: 99 }, { it.startTime }))
    }
    val grouped = remember(orderedEntries) { orderedEntries.groupBy { it.dayOfWeek } }
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    val shortDays = listOf("MON", "TUE", "WED", "THU", "FRI")
    val timeSlots = (8..18).map { h -> String.format("%02d:00", h) }
    val blockColors = listOf(TimetableBlue, TimetableGreen, TimetablePink, TimetablePurple)

    // Detect alerts
    val subjectOverload = entries.groupBy { it.subject }.filter { it.value.size > 5 }
    val facultyOverload = entries.groupBy { it.faculty }.filter { it.value.size > 20 }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("ACADEMIC YEAR 2024", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Weekly Schedule", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
            }
        }

        // Tab toggle: Week / Roster / Create
        item {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = true, onClick = {}, label = { Text("Week") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
                FilterChip(selected = false, onClick = { onSwitchTab(TimetableTab.ROSTER) }, label = { Text("Roster") })
                if (role != UserRole.STUDENT) {
                    FilterChip(selected = false, onClick = { onSwitchTab(TimetableTab.CREATE) }, label = { Text("Create") })
                }
            }
        }

        // Day headers
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState())) {
                Spacer(Modifier.width(52.dp))
                shortDays.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AtelierOnSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(80.dp)
                    )
                }
            }
        }

        // Time grid
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState())) {
                // Time column
                Column {
                    timeSlots.forEach { time ->
                        Box(modifier = Modifier.height(72.dp).width(52.dp), contentAlignment = Alignment.TopStart) {
                            Text(time, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        }
                    }
                }
                // Day columns
                days.forEachIndexed { dayIndex, day ->
                    Column {
                        timeSlots.forEach { time ->
                            val entry = grouped[day]?.find { it.startTime == time || (it.startTime <= time && it.endTime > time && it.startTime == findEntryStartTime(grouped[day], time)) }
                            val isStart = entry?.startTime == time

                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(72.dp)
                                    .border(0.5.dp, AtelierSurfaceTint)
                            ) {
                                if (entry != null && isStart) {
                                    val colorIndex = (entry.subject.hashCode().and(0x7FFFFFFF)) % blockColors.size
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(1.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(blockColors[colorIndex])
                                            .padding(4.dp)
                                    ) {
                                        Column {
                                            Text(entry.room.uppercase(), style = MaterialTheme.typography.labelSmall, color = AtelierOnSurface, fontWeight = FontWeight.Bold, fontSize = 8.sp)
                                            Text(entry.subject, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Text(entry.faculty, style = MaterialTheme.typography.labelSmall, color = AtelierOnSurfaceVar, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Alerts
        if (subjectOverload.isNotEmpty() || facultyOverload.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierRedLight)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, "Warning", tint = AtelierRed, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            subjectOverload.keys.forEach { s ->
                                Text("Limit Exceeded: $s exceeds 5 slots/week.", style = MaterialTheme.typography.bodyMedium, color = AtelierRed, fontWeight = FontWeight.SemiBold)
                            }
                            facultyOverload.keys.forEach { f ->
                                Text("$f has reached the weekly workload limit.", style = MaterialTheme.typography.bodyMedium, color = AtelierRed, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Unassigned subjects
        item {
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📋", fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("Unassigned Subjects & Teachers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text("${(6 - entries.size.coerceAtMost(6))} REMAINING", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(AtelierTealContainer).padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }

        // Entry list for editing
        if (orderedEntries.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                Text("All Entries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
            }
            items(orderedEntries, key = { it.id }) { entry ->
                TimetableEntryCard(
                    entry = entry,
                    showEdit = role != UserRole.STUDENT,
                    showDelete = role == UserRole.ADMIN,
                    onEdit = { /* handled in create tab */ },
                    onDelete = { viewModel.deleteTimetable(entry) }
                )
            }
        }
    }
}

@Composable
private fun TimetableEntryCard(entry: TimetableEntry, showEdit: Boolean = true, showDelete: Boolean = true, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("${entry.dayOfWeek} • ${entry.startTime} — ${entry.endTime}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = AtelierPrimary)
            Spacer(Modifier.height(4.dp))
            Text("${entry.subject} | ${entry.faculty} | Room ${entry.room}", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
            if (showEdit || showDelete) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showEdit) {
                        TextButton(onClick = onEdit) { Text("Edit", color = AtelierTeal) }
                    }
                    if (showDelete) {
                        TextButton(onClick = onDelete) { Text("Delete", color = AtelierRed) }
                    }
                }
            }
        }
    }
}

// ─────────────────── Create Timetable (Figma page 7) ────────────────────
@Composable
private fun CreateTimetableView(viewModel: MainViewModel, onBack: () -> Unit) {
    val entries by viewModel.timetableEntries.collectAsStateWithLifecycle()

    var editingId by remember { mutableStateOf<Int?>(null) }
    var dayOfWeek by remember { mutableStateOf("Monday") }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("10:00") }
    var subject by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val dayOptions = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("ACADEMIC CONFIGURATION", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Create Timetable", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(4.dp))
                Text("Initialize your schedule structure by selecting the target academic period and department batch.", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
            }
        }

        // Tab toggle back
        item {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = false, onClick = onBack, label = { Text("Week") })
                FilterChip(selected = false, onClick = {}, label = { Text("Roster") })
                FilterChip(selected = true, onClick = {}, label = { Text("Create") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
            }
        }

        // Day chips
        item {
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayOptions.forEach { day ->
                    FilterChip(
                        selected = dayOfWeek == day,
                        onClick = { dayOfWeek = day },
                        label = { Text(day.take(3)) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White)
                    )
                }
            }
        }

        // Form fields
        item {
            Spacer(Modifier.height(12.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FormField("Start Time (HH:mm)", startTime) { startTime = it }
                FormField("End Time (HH:mm)", endTime) { endTime = it }
                FormField("Subject", subject) { subject = it }
                FormField("Faculty", faculty) { faculty = it }
                FormField("Room", room) { room = it }
            }
        }

        // Smart Optimization card
        item {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡", fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Smart Optimization", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Our engine can flag schedule conflicts and over-allocate conflict zones for your selected batch.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                    }
                }
            }
        }

        // Action buttons
        item {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val validTime = parseTimeToMinutes(startTime) != null && parseTimeToMinutes(endTime) != null
                    errorText = when {
                        subject.isBlank() -> "Subject is required."
                        faculty.isBlank() -> "Faculty is required."
                        !validTime -> "Time must be HH:mm format."
                        parseTimeToMinutes(startTime)!! >= parseTimeToMinutes(endTime)!! -> "Start time must be before end time."
                        else -> null
                    }
                    if (errorText == null) {
                        val entry = TimetableEntry(id = editingId ?: 0, dayOfWeek = dayOfWeek, startTime = startTime.trim(), endTime = endTime.trim(), subject = subject.trim(), faculty = faculty.trim(), room = room.trim())
                        if (editingId == null) viewModel.addTimetable(entry) else viewModel.updateTimetable(entry)
                        editingId = null; subject = ""; faculty = ""; room = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AtelierPrimary)
            ) {
                Text(if (editingId == null) "Add Entry  →" else "Update Entry  →", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            if (editingId != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { editingId = null; subject = ""; faculty = ""; room = "" },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) { Text("Cancel Edit") }
            }
        }

        if (errorText != null) {
            item {
                Text(errorText!!, color = AtelierRed, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text("You can save drafts and return later.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Existing entries to edit
        if (entries.isNotEmpty()) {
            item { HorizontalDivider(modifier = Modifier.padding(16.dp), color = AtelierSurfaceTint) }
            item { Text("Existing Entries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp)) }
            items(entries, key = { it.id }) { entry ->
                TimetableEntryCard(
                    entry = entry,
                    onEdit = { editingId = entry.id; dayOfWeek = entry.dayOfWeek; startTime = entry.startTime; endTime = entry.endTime; subject = entry.subject; faculty = entry.faculty; room = entry.room },
                    onDelete = { viewModel.deleteTimetable(entry) }
                )
            }
        }
    }
}

// ─────────────────── Faculty Roster (Figma page 6) ──────────────────────
@Composable
private fun FacultyRosterView(entries: List<TimetableEntry>, onBack: () -> Unit) {
    val facultyGroups = remember(entries) { entries.groupBy { it.faculty } }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Academic Schedule", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Text("Faculty Roster", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierOnSurfaceVar)
            }
        }

        item {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = false, onClick = onBack, label = { Text("Week") })
                FilterChip(selected = true, onClick = {}, label = { Text("Roster") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
                FilterChip(selected = false, onClick = {}, label = { Text("Create") })
            }
        }

        // Workload violations
        val overloaded = facultyGroups.filter { it.value.size > 20 }
        if (overloaded.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierRedLight)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, "Warning", tint = AtelierRed)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            overloaded.forEach { (name, slots) ->
                                Text("Limit Exceeded: $name has reached the ${slots.size}-hour weekly workload limit.", style = MaterialTheme.typography.bodyMedium, color = AtelierRed, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        OutlinedButton(onClick = {}, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) { Text("Dismiss", color = AtelierRed, style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }

        // Faculty list
        items(facultyGroups.entries.toList()) { (facultyName, slots) ->
            val initials = facultyName.split(" ").take(2).joinToString("") { it.take(1) }.uppercase()
            val hours = slots.size
            val maxHours = 20
            val isOver = hours > maxHours

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = if (isOver) AtelierRedLight else MaterialTheme.colorScheme.surface),
                border = if (isOver) androidx.compose.foundation.BorderStroke(2.dp, AtelierRed) else null
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(if (isOver) AtelierRed else AtelierTealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (isOver) Color.White else AtelierPrimary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(facultyName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${slots.first().subject.uppercase()} • ${hours}H / ${maxHours}H",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOver) AtelierRed else AtelierOnSurfaceVar,
                            fontWeight = if (isOver) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isOver) {
                            Text("⚠ WORKLOAD VIOLATION", style = MaterialTheme.typography.labelSmall, color = AtelierRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Global capacity
        item {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AtelierPrimary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("GLOBAL CAPACITY", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("92%", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text("📈", fontSize = 24.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.92f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = AtelierGreen,
                        trackColor = Color.White.copy(alpha = 0.2f),
                    )
                }
            }
        }
    }
}

// ─────────────────── Helpers ────────────────────────────────────────────
@Composable
private fun FormField(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AtelierOnSurface)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }
}

private fun findEntryStartTime(dayEntries: List<TimetableEntry>?, time: String): String? {
    if (dayEntries == null) return null
    return dayEntries.find { it.startTime <= time && it.endTime > time }?.startTime
}

private fun parseTimeToMinutes(value: String): Int? {
    val parts = value.trim().split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}
