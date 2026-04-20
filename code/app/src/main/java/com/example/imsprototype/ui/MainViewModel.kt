package com.example.imsprototype.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.imsprototype.data.AttendanceRecord
import com.example.imsprototype.data.ImsRepository
import com.example.imsprototype.data.ReportType
import com.example.imsprototype.data.TimetableEntry
import com.example.imsprototype.data.UserRole
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Aggregated dashboard metrics: total attendance count/percent, timetable size, and today's class count. */
data class DashboardStats(
    val attendanceCount: Int = 0,
    val attendancePercent: Int = 0,
    val timetableCount: Int = 0,
    val todayClassCount: Int = 0
)

/** Central ViewModel exposing reactive attendance/timetable data, filtering, and CRUD operations. */
class MainViewModel(private val repository: ImsRepository) : ViewModel() {
    private val _role = MutableStateFlow(UserRole.ADMIN)
    val role: StateFlow<UserRole> = _role

    private val _dashboardQuery = MutableStateFlow("")
    val dashboardQuery: StateFlow<String> = _dashboardQuery

    private val _reportType = MutableStateFlow(ReportType.DAILY)
    val reportType: StateFlow<ReportType> = _reportType

    private val _reportFilter = MutableStateFlow(today())
    val reportFilter: StateFlow<String> = _reportFilter

    val attendanceRecords: StateFlow<List<AttendanceRecord>> = repository.observeAttendance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val timetableEntries: StateFlow<List<TimetableEntry>> = repository.observeTimetable()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = combine(attendanceRecords, timetableEntries) { attendance, timetable ->
        val present = attendance.count { it.isPresent }
        val percent = if (attendance.isEmpty()) 0 else (present * 100) / attendance.size
        DashboardStats(
            attendanceCount = attendance.size,
            attendancePercent = percent,
            timetableCount = timetable.size,
            todayClassCount = timetable.count { it.dayOfWeek.equals(todayDayName(), ignoreCase = true) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardStats())

    val filteredAttendance: StateFlow<List<AttendanceRecord>> = combine(
        attendanceRecords,
        _reportType,
        _reportFilter
    ) { records, reportType, filter ->
        val normalizedFilter = filter.trim()
        when (reportType) {
            ReportType.DAILY -> {
                if (normalizedFilter.isBlank()) records
                else records.filter { it.date == normalizedFilter }
            }

            ReportType.MONTHLY -> {
                if (normalizedFilter.isBlank()) records
                else records.filter { it.date.startsWith(normalizedFilter) }
            }

            ReportType.SUBJECT -> {
                if (normalizedFilter.isBlank()) records
                else records.filter { it.subject.contains(normalizedFilter, ignoreCase = true) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setRole(nextRole: UserRole) {
        _role.value = nextRole
    }

    fun setDashboardQuery(query: String) {
        _dashboardQuery.value = query
    }

    fun setReportType(type: ReportType) {
        _reportType.value = type
        if (type == ReportType.DAILY && _reportFilter.value.length != 10) {
            _reportFilter.value = today()
        }
        if (type == ReportType.MONTHLY && _reportFilter.value.length != 7) {
            _reportFilter.value = month()
        }
    }

    fun setReportFilter(value: String) {
        _reportFilter.value = value
    }

    fun addAttendance(studentName: String, subject: String, date: String, present: Boolean, notes: String = "", timeSlot: String = "") {
        viewModelScope.launch {
            repository.addAttendance(
                AttendanceRecord(
                    studentName = studentName.trim(),
                    subject = subject.trim(),
                    date = date.trim(),
                    isPresent = present,
                    notes = notes.trim(),
                    timeSlot = timeSlot.trim()
                )
            )
        }
    }

    fun deleteAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.deleteAttendance(record)
        }
    }

    fun addTimetable(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.addTimetable(entry)
        }
    }

    fun updateTimetable(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.updateTimetable(entry)
        }
    }

    fun deleteTimetable(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.deleteTimetable(entry)
        }
    }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private fun month(): String = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

    private fun todayDayName(): String = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date())
}

/** Factory providing [ImsRepository] to [MainViewModel] for dependency injection. */
class MainViewModelFactory(private val repository: ImsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
