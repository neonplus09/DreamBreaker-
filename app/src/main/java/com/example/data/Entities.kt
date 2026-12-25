package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_logs")
data class FocusLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val dayKey: String,
    val type: String, // LogType.name
    val durationSeconds: Int = 0,
    val interventionMethod: String = InterventionMethod.GROUNDING_54321.name,
    val exerciseId: String? = null,
    val effectivenessRating: Int? = null, // 1..5
    val contextTag: String? = null, // e.g. WORK, FREE, COMMUTE, TIRED, BEDTIME, STRESS
    val note: String? = null
)

@Entity(tableName = "reminder_schedules")
data class ReminderScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val daysMask: Int, // bit 0 = Mon .. bit 6 = Sun
    val startMinute: Int,
    val endMinute: Int,
    val intervalMinutes: Int,
    val interventionMethod: String = InterventionMethod.GROUNDING_54321.name,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val isEnabled: Boolean = true
)
