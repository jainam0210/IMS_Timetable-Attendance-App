package com.example.imsprototype.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Persisted attendance record linking a student, subject, date, and present/absent status. */
@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val studentName: String,
    val subject: String,
    val isPresent: Boolean,
    val notes: String = "",
    val timeSlot: String = ""
)

/** Persisted timetable slot with day, time range, subject, faculty, and room. */
@Entity(tableName = "timetable_entries")
data class TimetableEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val faculty: String,
    val room: String
)

/** Filter mode for attendance reports: daily, monthly, or subject-wise. */
enum class ReportType {
    DAILY,
    MONTHLY,
    SUBJECT
}

/** Application user role determining UI access and permissions. */
enum class UserRole {
    ADMIN,
    FACULTY,
    STUDENT
}
