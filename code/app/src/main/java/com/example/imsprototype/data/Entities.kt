package com.example.imsprototype.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val studentName: String,
    val subject: String,
    val isPresent: Boolean,
    val notes: String = ""
)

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

enum class ReportType {
    DAILY,
    MONTHLY,
    SUBJECT
}

enum class UserRole {
    ADMIN,
    FACULTY,
    STUDENT
}
