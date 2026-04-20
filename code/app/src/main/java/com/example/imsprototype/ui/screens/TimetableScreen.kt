package com.example.imsprototype.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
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
import com.example.imsprototype.ui.theme.AtelierSurfaceTint
import com.example.imsprototype.ui.theme.AtelierTeal
import com.example.imsprototype.ui.theme.AtelierTealContainer
import com.example.imsprototype.ui.theme.TimetableBlue
import com.example.imsprototype.ui.theme.TimetableGreen
import com.example.imsprototype.ui.theme.TimetablePink
import com.example.imsprototype.ui.theme.TimetablePurple
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private enum class TimetableTab { WEEKLY, CREATE, ROSTER }

private const val FACULTY_WEEKLY_LIMIT_HOURS = 20.0
private const val STUDENT_SUBJECT_WEEKLY_LIMIT_HOURS = 10.0

@Composable
fun TimetableScreen(viewModel: MainViewModel, role: UserRole = UserRole.ADMIN) {
    when (role) {
        UserRole.ADMIN   -> AdminTimetableScreen(viewModel)
        UserRole.FACULTY -> FacultyScheduleScreen(viewModel)
        UserRole.STUDENT -> StudentScheduleScreen(viewModel)
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  ADMIN TIMETABLE (Figma pages 5-7)
// ═════════════════════════════════════════════════════════════════════════
/**
 * Admin Timetable management screen (Figma pages 5-7).
 *
 * Provides three tab views: a weekly grid for visualising the schedule, a
 * faculty roster showing workload per professor, and a creation form for
 * adding new timetable entries. All views share the same [MainViewModel]
 * timetable state and react to live Room database updates.
 *
 * @param viewModel shared [MainViewModel] providing timetable CRUD operations.
 */
@Composable
private fun AdminTimetableScreen(viewModel: MainViewModel) {
    val entries by viewModel.timetableEntries.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(TimetableTab.WEEKLY) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AdminTimetableHeader()

        when (currentTab) {
            TimetableTab.WEEKLY -> WeeklyGridView(entries, viewModel, onSwitchTab = { currentTab = it })
            TimetableTab.CREATE -> CreateTimetableView(viewModel, onBack = { currentTab = TimetableTab.WEEKLY })
            TimetableTab.ROSTER -> FacultyRosterView(entries, onBack = { currentTab = TimetableTab.WEEKLY })
        }
    }
}

@Composable
private fun AdminTimetableHeader() {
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

// ─────────────────── Weekly Grid (Figma page 5) ─────────────────────────
@Composable
private fun WeeklyGridView(entries: List<TimetableEntry>, viewModel: MainViewModel, onSwitchTab: (TimetableTab) -> Unit) {
    // Hoisted scroll state – persists across recompositions so drag start doesn't reset scroll
    val gridScrollState = rememberScrollState()
    val orderedEntries = remember(entries) {
        val order = mapOf("Monday" to 1, "Tuesday" to 2, "Wednesday" to 3, "Thursday" to 4, "Friday" to 5, "Saturday" to 6, "Sunday" to 7)
        entries.sortedWith(compareBy({ order[it.dayOfWeek] ?: 99 }, { it.startTime }))
    }
    val grouped = remember(orderedEntries) { orderedEntries.groupBy { it.dayOfWeek } }
    val shortDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT")
    val timeSlots = buildList { for (h in 8..17) for (m in 0..55 step 5) add(String.format("%02d:%02d", h, m)); add("18:00") }
    val blockColors = listOf(TimetableBlue, TimetableGreen, TimetablePink, TimetablePurple)
    var selectedTemplateId by remember { mutableStateOf<Int?>(null) }
    var repeatHint by remember { mutableStateOf<String?>(null) }

    val selectedTemplate = remember(selectedTemplateId, orderedEntries) {
        orderedEntries.firstOrNull { it.id == selectedTemplateId }
    }

    // ── Drag-and-drop state ──────────────────────────────────────────────
    var draggedTemplate by remember { mutableStateOf<TimetableEntry?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }
    // Grid cell bounds collected from onGloballyPositioned, keyed by "day|time"
    val cellBounds = remember { mutableMapOf<String, Rect>() }
    // Currently hovered cell key during a drag
    var hoveredCellKey by remember { mutableStateOf<String?>(null) }

    val subjectOverload = entries.groupBy { it.subject }.filter { (_, subjectEntries) ->
        subjectEntries.sumOf { durationHours(it) } > STUDENT_SUBJECT_WEEKLY_LIMIT_HOURS
    }
    val facultyOverload = entries.groupBy { it.faculty }.filter { (_, facultyEntries) ->
        facultyEntries.sumOf { durationHours(it) } > FACULTY_WEEKLY_LIMIT_HOURS
    }

    // Helper: attempt to drop the dragged template at the current pointer position
    fun performDrop(pointerPosition: Offset) {
        val template = draggedTemplate ?: return
        // Find which cell the pointer is over
        val targetCell = cellBounds.entries.firstOrNull { (_, bounds) ->
            bounds.contains(pointerPosition)
        }
        if (targetCell == null) {
            repeatHint = "Dropped outside the grid."
            return
        }
        val (key, _) = targetCell
        val parts = key.split("|")
        if (parts.size != 2) return
        val dayName = parts[0]
        val slotTime = parts[1]

        val startMinutes = parseTimeToMinutes(slotTime) ?: run {
            repeatHint = "Invalid drop time."
            return
        }
        val duration = max(1, durationMinutes(template))
        val endMinutes = startMinutes + duration
        if (endMinutes > 24 * 60) {
            repeatHint = "Cannot place slot beyond end of day."
            return
        }

        val conflict = entries.any { existing ->
            if (!existing.dayOfWeek.equals(dayName, ignoreCase = true)) return@any false
            val existingStart = parseTimeToMinutes(existing.startTime) ?: return@any false
            val existingEnd = parseTimeToMinutes(existing.endTime) ?: return@any false
            startMinutes < existingEnd && endMinutes > existingStart
        }

        if (conflict) {
            repeatHint = "Time conflict on $dayName at $slotTime."
            return
        }

        val candidate = TimetableEntry(
            dayOfWeek = dayName,
            startTime = slotTime,
            endTime = formatMinutes(endMinutes),
            subject = template.subject,
            faculty = template.faculty,
            room = template.room
        )

        val limitError = validateWorkloadLimits(entries, candidate)
        if (limitError != null) {
            repeatHint = limitError
            return
        }

        viewModel.addTimetable(candidate)
        repeatHint = "Added ${template.subject} on $dayName at $slotTime."
    }

    val density = LocalDensity.current

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("ACADEMIC YEAR 2026", style = MaterialTheme.typography.labelMedium, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Weekly Schedule", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                }
            }

            // Tab toggle
            item {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = true, onClick = {}, label = { Text("Week") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
                    FilterChip(selected = false, onClick = { onSwitchTab(TimetableTab.ROSTER) }, label = { Text("Roster") })
                    FilterChip(selected = false, onClick = { onSwitchTab(TimetableTab.CREATE) }, label = { Text("Create") })
                }
            }

            if (orderedEntries.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Current Courses (drag onto grid or click to select)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        orderedEntries.forEach { slot ->
                            // Each chip supports both click (select) and drag gestures
                            var chipRootOffset by remember { mutableStateOf(Offset.Zero) }
                            Box(
                                modifier = Modifier
                                    .onGloballyPositioned { coords ->
                                        chipRootOffset = coords.positionInRoot()
                                    }
                                    .pointerInput(slot.id) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { startOffset ->
                                                draggedTemplate = slot
                                                isDragging = true
                                                dragOffset = chipRootOffset + startOffset
                                                repeatHint = null
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffset += dragAmount
                                                // Update hovered cell
                                                hoveredCellKey = cellBounds.entries.firstOrNull { (_, bounds) ->
                                                    bounds.contains(dragOffset)
                                                }?.key
                                            },
                                            onDragEnd = {
                                                performDrop(dragOffset)
                                                isDragging = false
                                                draggedTemplate = null
                                                hoveredCellKey = null
                                            },
                                            onDragCancel = {
                                                isDragging = false
                                                draggedTemplate = null
                                                hoveredCellKey = null
                                            }
                                        )
                                    }
                            ) {
                                FilterChip(
                                    selected = selectedTemplateId == slot.id,
                                    onClick = {
                                        selectedTemplateId = if (selectedTemplateId == slot.id) null else slot.id
                                        repeatHint = null
                                    },
                                    label = { Text("${slot.subject} • ${slot.startTime}-${slot.endTime}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AtelierBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                    Text(
                        if (isDragging && draggedTemplate != null)
                            "Dragging: ${draggedTemplate!!.subject} — drop on a grid cell."
                        else if (selectedTemplate == null)
                            "Drag a chip onto the grid, or click to select then tap a cell."
                        else
                            "Drop mode: ${selectedTemplate.subject} (${selectedTemplate.startTime}-${selectedTemplate.endTime}) — tap target day/time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            if (repeatHint != null) {
                item {
                    Text(
                        repeatHint!!,
                        color = if (repeatHint!!.startsWith("Added")) AtelierGreen else AtelierRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            item {
                WeeklyGrid(
                    shortDays = shortDays,
                    timeSlots = timeSlots,
                    dynamicGrouped = grouped,
                    blockColors = blockColors,
                    repeatModeActive = selectedTemplate != null || isDragging,
                    hoveredCellKey = hoveredCellKey,
                    cellBoundsRegistry = cellBounds,
                    scrollState = gridScrollState,
                    onCellDrop = { dayName, slotTime ->
                        // Click-to-drop fallback (kept for accessibility)
                        val template = selectedTemplate ?: return@WeeklyGrid
                        val startMinutes = parseTimeToMinutes(slotTime) ?: run {
                            repeatHint = "Invalid drop time."
                            return@WeeklyGrid
                        }
                        val duration = max(1, durationMinutes(template))
                        val endMinutes = startMinutes + duration
                        if (endMinutes > 24 * 60) {
                            repeatHint = "Cannot place slot beyond end of day."
                            return@WeeklyGrid
                        }

                        val conflict = entries.any { existing ->
                            if (!existing.dayOfWeek.equals(dayName, ignoreCase = true)) return@any false
                            val existingStart = parseTimeToMinutes(existing.startTime) ?: return@any false
                            val existingEnd = parseTimeToMinutes(existing.endTime) ?: return@any false
                            startMinutes < existingEnd && endMinutes > existingStart
                        }

                        if (conflict) {
                            repeatHint = "Time conflict on $dayName at $slotTime."
                            return@WeeklyGrid
                        }

                        val candidate = TimetableEntry(
                            dayOfWeek = dayName,
                            startTime = slotTime,
                            endTime = formatMinutes(endMinutes),
                            subject = template.subject,
                            faculty = template.faculty,
                            room = template.room
                        )

                        val limitError = validateWorkloadLimits(entries, candidate)
                        if (limitError != null) {
                            repeatHint = limitError
                            return@WeeklyGrid
                        }

                        viewModel.addTimetable(candidate)
                        repeatHint = "Added ${template.subject} on $dayName at $slotTime."
                    }
                )
            }

            if (entries.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            "No timetable slots yet. Go to Create and add your first slot.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AtelierOnSurfaceVar,
                            modifier = Modifier.padding(16.dp)
                        )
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
                                    Text("Limit Exceeded: $s exceeds ${formatHours(STUDENT_SUBJECT_WEEKLY_LIMIT_HOURS)} hours/week.", style = MaterialTheme.typography.bodyMedium, color = AtelierRed, fontWeight = FontWeight.SemiBold)
                                }
                                facultyOverload.keys.forEach { f ->
                                    Text("$f has reached the weekly workload limit.", style = MaterialTheme.typography.bodyMedium, color = AtelierRed, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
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
                        showEdit = true,
                        showDelete = true,
                        onEdit = { },
                        onDelete = { viewModel.deleteTimetable(entry) }
                    )
                }
            }
        }

        // ── Floating drag overlay ────────────────────────────────────────
        if (isDragging && draggedTemplate != null) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(dragOffset.x.roundToInt() - 60, dragOffset.y.roundToInt() - 20) }
                    .zIndex(10f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AtelierBlue.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    "${draggedTemplate!!.subject} • ${draggedTemplate!!.startTime}-${draggedTemplate!!.endTime}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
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
    var selectedTerm by remember { mutableStateOf("") }
    var selectedBatch by remember { mutableStateOf("") }

    val dayOptions = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val subjectOptions = remember(entries) { entries.map { it.subject }.filter { it.isNotBlank() }.distinct().sorted() }
    val facultyOptions = remember(entries) { entries.map { it.faculty }.filter { it.isNotBlank() }.distinct().sorted() }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("ACADEMIC CONFIGURATION", style = MaterialTheme.typography.labelMedium, color = AtelierTeal, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Create Timetable", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Spacer(Modifier.height(2.dp))
                Box(modifier = Modifier.width(60.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(AtelierBlue))
                Spacer(Modifier.height(8.dp))
                Text("Initialize your schedule structure by selecting the target academic period and department batch.", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
            }
        }

        // Tab toggle
        item {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = false, onClick = onBack, label = { Text("Week") })
                FilterChip(selected = false, onClick = {}, label = { Text("Roster") })
                FilterChip(selected = true, onClick = {}, label = { Text("Create") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AtelierPrimary, selectedLabelColor = Color.White))
            }
        }

        // Term / Batch selectors (Figma page 7)
        item {
            Spacer(Modifier.height(8.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FormField("SELECT TERM", selectedTerm) { selectedTerm = it }
                FormField("SELECT BATCH", selectedBatch) { selectedBatch = it }
            }
        }

        // Caution box
        item {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AtelierBlueLight)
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

        // Day chips
        item {
            Spacer(Modifier.height(12.dp))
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
                EditableDropdownField(
                    label = "Subject",
                    value = subject,
                    options = subjectOptions,
                    onChange = { subject = it },
                    helperText = "Select an existing course or type a new one"
                )
                EditableDropdownField(
                    label = "Faculty",
                    value = faculty,
                    options = facultyOptions,
                    onChange = { faculty = it },
                    helperText = "Select an existing professor or type a new one"
                )
                FormField("Room", room) { room = it }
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
                        val otherEntries = if (editingId == null) entries else entries.filterNot { it.id == editingId }
                        val limitError = validateWorkloadLimits(otherEntries, entry)
                        if (limitError != null) {
                            errorText = limitError
                        } else {
                            if (editingId == null) viewModel.addTimetable(entry) else viewModel.updateTimetable(entry)
                            editingId = null
                            subject = ""
                            faculty = ""
                            room = ""
                            onBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AtelierBlue)
            ) {
                Text(if (editingId == null) "Proceed to Editor  →" else "Update Entry  →", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
            Text("Changes will be saved to the institutional cloud.", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        }

        // Existing entries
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
    val dynamicGroups = remember(entries) { entries.groupBy { it.faculty } }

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

        if (entries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        "No faculty workload data yet. Add timetable slots first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Dynamic faculty from DB
        items(dynamicGroups.entries.toList()) { (facultyName, slots) ->
            val initials = facultyName.split(" ").take(2).joinToString("") { it.take(1) }.uppercase()
            val totalHours = slots.sumOf { durationHours(it) }
            FacultyCard(FacultyData(facultyName, initials, slots.first().subject.uppercase(), totalHours, 20.0, totalHours > 20.0))
        }

    }
}

// ═════════════════════════════════════════════════════════════════════════
//  FACULTY SCHEDULE (Figma page 8)
// ═════════════════════════════════════════════════════════════════════════
/**
 * Faculty Schedule view (Figma page 8).
 *
 * Displays a faculty-centric timetable. The user selects a faculty member
 * from a chip row, and the screen shows that faculty's classes for today
 * as well as all their entries from the database. Depends on
 * [MainViewModel.timetableEntries] for live updates.
 *
 * @param viewModel shared [MainViewModel] providing timetable data.
 */
@Composable
private fun FacultyScheduleScreen(viewModel: MainViewModel) {
    val entries by viewModel.timetableEntries.collectAsStateWithLifecycle()
    val facultyNames = remember(entries) { entries.map { it.faculty }.filter { it.isNotBlank() }.distinct().sorted() }
    var selectedFaculty by remember(facultyNames) { mutableStateOf(facultyNames.firstOrNull().orEmpty()) }
    val filteredEntries = remember(entries, selectedFaculty) {
        if (selectedFaculty.isBlank()) emptyList() else entries.filter { it.faculty.equals(selectedFaculty, ignoreCase = true) }
    }

    val todayName = todayDayName()
    val todayClasses = remember(filteredEntries, todayName) {
        filteredEntries.filter { it.dayOfWeek.equals(todayName, ignoreCase = true) }
            .sortedBy { it.startTime }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(AtelierTeal), contentAlignment = Alignment.Center) {
                    Text("📅", fontSize = 20.sp)
                }
                Spacer(Modifier.width(10.dp))
                Text("My Teaching Schedule", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Default.Settings, "Settings", tint = AtelierPrimary) }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(todayName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Text("Select a faculty to view timetable", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
            }
        }

        if (facultyNames.isNotEmpty()) {
            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    facultyNames.forEach { faculty ->
                        FilterChip(
                            selected = selectedFaculty == faculty,
                            onClick = { selectedFaculty = faculty },
                            label = { Text(faculty) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AtelierBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        "No faculty timetable found yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Today's class blocks
        item {
            Spacer(Modifier.height(16.dp))
            Text("Today's Classes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
        }

        if (selectedFaculty.isNotBlank() && todayClasses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        "No classes scheduled for today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

    items(todayClasses, key = { "today-${it.id}" }) { cls ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AtelierBlueLight)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(AtelierBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📘", fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cls.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("⏰ ${cls.startTime} - ${cls.endTime}", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                        Text("📍 ${cls.room}", style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
                    }
                }
            }
        }

        // Dynamic entries from DB
        if (filteredEntries.isNotEmpty()) {
            item {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = AtelierSurfaceTint)
                Spacer(Modifier.height(8.dp))
                Text("All Entries from Database", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
            }
            items(filteredEntries, key = { "all-${it.id}" }) { entry ->
                TimetableEntryCard(entry = entry, showEdit = false, showDelete = false, onEdit = {}, onDelete = {})
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  STUDENT SCHEDULE (Figma page 9)
// ═════════════════════════════════════════════════════════════════════════
/**
 * Student Schedule view (Figma page 9).
 *
 * Shows all enrolled timetable slots in a weekly grid, an "Upcoming Class"
 * card that highlights the next class remaining today, and a daily-progress
 * indicator. Depends on [MainViewModel.timetableEntries] for live updates.
 *
 * The upcoming-class logic filters entries to the current day of the week
 * and finds the first class whose start time is strictly after the current
 * system time, falling back to `null` when no more classes remain today.
 *
 * @param viewModel shared [MainViewModel] providing timetable data.
 */
@Composable
private fun StudentScheduleScreen(viewModel: MainViewModel) {
    val entries by viewModel.timetableEntries.collectAsStateWithLifecycle()
    val grouped = remember(entries) { entries.groupBy { it.dayOfWeek } }
    val shortDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT")
    val timeSlots = buildList { for (h in 8..15) for (m in 0..55 step 5) add(String.format("%02d:%02d", h, m)); add("16:00") }

    // ── Correct upcoming-class: filter by today's day, then find the first
    //    class whose startTime is strictly after the current time. ────────
    val currentDayName = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()) }
    val currentTime    = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }

    val nextClass = remember(entries, currentDayName, currentTime) {
        entries
            .filter { it.dayOfWeek.equals(currentDayName, ignoreCase = true) }
            .sortedBy { it.startTime }
            .firstOrNull { it.startTime > currentTime }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(AtelierGreen), contentAlignment = Alignment.Center) {
                    Text("JM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Text("My Enrolled Classes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AtelierPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Default.Settings, "Settings", tint = AtelierPrimary) }
            }
        }

        // Semester info
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("My Timetable", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                Text("All enrolled slots shown from created timetable data", style = MaterialTheme.typography.bodyMedium, color = AtelierOnSurfaceVar)
            }
        }

        // Weekly grid
        item {
            Spacer(Modifier.height(12.dp))
            WeeklyGrid(shortDays, timeSlots, grouped, listOf(TimetableBlue, TimetableGreen, TimetablePink, TimetablePurple))
        }

        if (entries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        "No classes yet. Ask admin to add timetable slots.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurfaceVar,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Upcoming class
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Upcoming class card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AtelierPrimary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("UPCOMING", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(nextClass?.subject ?: "--", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            if (nextClass == null) "No upcoming class" else "${nextClass.startTime} · ${nextClass.room}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AtelierGreen
                        )
                    }
                }
                // Daily progress card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("DAILY PROGRESS", style = MaterialTheme.typography.labelSmall, color = AtelierOnSurfaceVar, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("${entries.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AtelierPrimary)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { if (entries.isEmpty()) 0f else 1f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = AtelierBlue,
                            trackColor = AtelierBlueLight,
                        )
                    }
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════
//  SHARED COMPOSABLES
// ═════════════════════════════════════════════════════════════════════════

private data class FacultyData(val name: String, val initials: String, val subject: String, val hours: Double, val maxHours: Double, val isOverloaded: Boolean)

@Composable
private fun WeeklyGrid(
    shortDays: List<String>,
    timeSlots: List<String>,
    dynamicGrouped: Map<String, List<TimetableEntry>>,
    blockColors: List<Color>,
    repeatModeActive: Boolean = false,
    hoveredCellKey: String? = null,
    cellBoundsRegistry: MutableMap<String, Rect>? = null,
    scrollState: ScrollState = rememberScrollState(),
    onCellDrop: ((dayName: String, slotTime: String) -> Unit)? = null
) {
    val slotHeight = 5.dp  // 5dp per 5-minute slot → 60dp per hour

    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).horizontalScroll(scrollState)) {
        // Time column
        Column {
            Spacer(Modifier.height(24.dp)) // header spacer
            timeSlots.forEach { time ->
                Box(modifier = Modifier.height(slotHeight).width(52.dp), contentAlignment = Alignment.TopStart) {
                    // Only show label on full-hour slots
                    if (time.endsWith(":00")) {
                        Text(time, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, fontSize = 8.sp)
                    }
                }
            }
        }
        // Day columns
        shortDays.forEachIndexed { _, dayLabel ->
            Column {
                // Day header
                Box(modifier = Modifier.width(80.dp).height(24.dp), contentAlignment = Alignment.Center) {
                    Text(dayLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AtelierOnSurface)
                }
                val fullDayName = when (dayLabel) {
                    "MON" -> "Monday"
                    "TUE" -> "Tuesday"
                    "WED" -> "Wednesday"
                    "THU" -> "Thursday"
                    "FRI" -> "Friday"
                    "SAT" -> "Saturday"
                    "SUN" -> "Sunday"
                    else -> dayLabel
                }

                val dayEntries = dynamicGrouped[fullDayName].orEmpty()
                val startMap = dayEntries.associateBy { entry ->
                    findStartIndex(entry, timeSlots)
                }
                val continuationIndexes = dayEntries.flatMap { entry ->
                    val startIndex = findStartIndex(entry, timeSlots)
                    val span = durationSlots(entry)
                    ((startIndex + 1) until (startIndex + span)).toList()
                }.toSet()

                var idx = 0
                while (idx < timeSlots.size) {
                    val slotTime = timeSlots[idx]
                    val dynamicEntry = startMap[idx]
                    val span = dynamicEntry?.let { durationSlots(it) } ?: 1
                    val dynamicColor = dynamicEntry?.let {
                        blockColors[kotlin.math.abs(it.subject.hashCode()) % blockColors.size]
                    }

                    if (idx in continuationIndexes) {
                        idx++
                        continue
                    }

                    val cellKey = "$fullDayName|$slotTime"
                    val isHovered = hoveredCellKey == cellKey

                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(slotHeight * span)
                            .border(
                                width = if (isHovered) 2.dp else 0.5.dp,
                                color = if (isHovered) AtelierBlue else AtelierSurfaceTint,
                                shape = if (isHovered) RoundedCornerShape(6.dp) else RoundedCornerShape(0.dp)
                            )
                            .then(
                                if (isHovered) Modifier.background(AtelierBlueLight.copy(alpha = 0.3f))
                                else Modifier
                            )
                            .onGloballyPositioned { coords ->
                                cellBoundsRegistry?.put(cellKey, coords.boundsInRoot())
                            }
                            .clickable(enabled = repeatModeActive && onCellDrop != null) {
                                onCellDrop?.invoke(fullDayName, slotTime)
                            }
                    ) {
                        if (dynamicEntry != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(1.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(dynamicColor ?: TimetableBlue)
                                    .padding(4.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(dynamicEntry.room.uppercase(), style = MaterialTheme.typography.labelSmall, color = AtelierOnSurface, fontWeight = FontWeight.Bold, fontSize = 8.sp)
                                        Text(dynamicEntry.subject, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        "${formatHours(durationHours(dynamicEntry))}h",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AtelierOnSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else if (repeatModeActive) {
                            Text(
                                if (isHovered) "⬇ Drop" else "Drop",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isHovered) AtelierBlue else AtelierOnSurfaceVar,
                                fontWeight = if (isHovered) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }

                    idx += span
                }
            }
        }
    }
}

@Composable
private fun FacultyCard(f: FacultyData) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (f.isOverloaded) AtelierRedLight else MaterialTheme.colorScheme.surface),
        border = if (f.isOverloaded) androidx.compose.foundation.BorderStroke(2.dp, AtelierRed) else null
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(if (f.isOverloaded) AtelierRed else AtelierTealContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(f.initials, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (f.isOverloaded) Color.White else AtelierPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(f.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${f.subject} • ${formatHours(f.hours)}H / ${formatHours(f.maxHours)}H",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (f.isOverloaded) AtelierRed else AtelierOnSurfaceVar,
                    fontWeight = if (f.isOverloaded) FontWeight.Bold else FontWeight.Normal
                )
                if (f.isOverloaded) {
                    Text("⚠ WORKLOAD VIOLATION", style = MaterialTheme.typography.labelSmall, color = AtelierRed, fontWeight = FontWeight.Bold)
                }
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
                    if (showEdit) { TextButton(onClick = onEdit) { Text("Edit", color = AtelierTeal) } }
                    if (showDelete) { TextButton(onClick = onDelete) { Text("Delete", color = AtelierRed) } }
                }
            }
        }
    }
}

@Composable
private fun EditableDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onChange: (String) -> Unit,
    helperText: String
) {
    var showSuggestions by remember { mutableStateOf(false) }
    val filtered = remember(value, options) {
        if (value.isBlank()) options else options.filter { it.contains(value, ignoreCase = true) }
    }

    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AtelierOnSurface)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = {
                onChange(it)
                showSuggestions = true
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(
                    onClick = { showSuggestions = !showSuggestions },
                    colors = IconButtonDefaults.iconButtonColors(contentColor = AtelierOnSurfaceVar)
                ) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Toggle suggestions")
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        if (showSuggestions && filtered.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                filtered.take(5).forEach { option ->
                    TextButton(
                        onClick = {
                            onChange(option)
                            showSuggestions = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(option, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                    }
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(helperText, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar)
    }
}

private fun todayDayName(): String = java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(java.util.Date())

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

private fun durationMinutes(entry: TimetableEntry): Int {
    val start = parseTimeToMinutes(entry.startTime) ?: return 60
    val end = parseTimeToMinutes(entry.endTime) ?: return 60
    return max(1, end - start)
}

private fun durationHours(entry: TimetableEntry): Double = durationMinutes(entry) / 60.0

private fun durationSlots(entry: TimetableEntry): Int = max(1, ceil(durationMinutes(entry) / 5.0).toInt())

private fun findStartIndex(entry: TimetableEntry, timeSlots: List<String>): Int {
    val start = parseTimeToMinutes(entry.startTime) ?: return 0
    var best = 0
    for ((i, slot) in timeSlots.withIndex()) {
        val slotMin = parseTimeToMinutes(slot) ?: 0
        if (slotMin <= start) best = i else break
    }
    return best
}

private fun formatMinutes(minutes: Int): String {
    val h = (minutes / 60) % 24
    val m = minutes % 60
    return String.format("%02d:%02d", h, m)
}

private fun formatHours(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value)
}

private fun validateWorkloadLimits(existingEntries: List<TimetableEntry>, candidate: TimetableEntry): String? {
    val facultyHours = existingEntries
        .filter { it.faculty.equals(candidate.faculty, ignoreCase = true) }
        .sumOf { durationHours(it) } + durationHours(candidate)
    if (facultyHours > FACULTY_WEEKLY_LIMIT_HOURS) {
        return "Cannot add slot: ${candidate.faculty} exceeds ${formatHours(FACULTY_WEEKLY_LIMIT_HOURS)} weekly hours."
    }

    val subjectHours = existingEntries
        .filter { it.subject.equals(candidate.subject, ignoreCase = true) }
        .sumOf { durationHours(it) } + durationHours(candidate)
    if (subjectHours > STUDENT_SUBJECT_WEEKLY_LIMIT_HOURS) {
        return "Cannot add slot: ${candidate.subject} exceeds ${formatHours(STUDENT_SUBJECT_WEEKLY_LIMIT_HOURS)} student load hours/week."
    }

    return null
}
