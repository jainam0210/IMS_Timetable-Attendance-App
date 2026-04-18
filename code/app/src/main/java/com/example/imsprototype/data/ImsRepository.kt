package com.example.imsprototype.data

import kotlinx.coroutines.flow.Flow

/** Single-source-of-truth repository delegating attendance and timetable persistence to Room DAOs. */
class ImsRepository(
    private val attendanceDao: AttendanceDao,
    private val timetableDao: TimetableDao
) {
    fun observeAttendance(): Flow<List<AttendanceRecord>> = attendanceDao.observeAll()

    suspend fun addAttendance(record: AttendanceRecord) = attendanceDao.insert(record)

    suspend fun deleteAttendance(record: AttendanceRecord) = attendanceDao.delete(record)

    fun observeTimetable(): Flow<List<TimetableEntry>> = timetableDao.observeAll()

    suspend fun addTimetable(entry: TimetableEntry) = timetableDao.insert(entry)

    suspend fun updateTimetable(entry: TimetableEntry) = timetableDao.update(entry)

    suspend fun deleteTimetable(entry: TimetableEntry) = timetableDao.delete(entry)
}
