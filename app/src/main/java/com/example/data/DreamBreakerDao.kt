package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DreamBreakerDao {

    @Query("SELECT * FROM focus_logs ORDER BY timestamp DESC")
    fun observeAllLogs(): Flow<List<FocusLogEntity>>

    @Query("SELECT * FROM focus_logs WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun observeLogsSince(sinceTimestamp: Long): Flow<List<FocusLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: FocusLogEntity): Long

    @Delete
    suspend fun deleteLog(log: FocusLogEntity)

    @Query("DELETE FROM focus_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long)

    @Query("DELETE FROM focus_logs")
    suspend fun clearAllLogs()

    @Query("SELECT * FROM reminder_schedules ORDER BY id ASC")
    fun observeSchedules(): Flow<List<ReminderScheduleEntity>>

    @Query("SELECT * FROM reminder_schedules WHERE isEnabled = 1 ORDER BY id ASC")
    suspend fun getEnabledSchedulesSync(): List<ReminderScheduleEntity>

    @Query("SELECT COUNT(*) FROM reminder_schedules")
    suspend fun getScheduleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ReminderScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: ReminderScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: ReminderScheduleEntity)
}
