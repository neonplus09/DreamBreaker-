package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyChartPoint(
    val dayKey: String,
    val label: String,
    val daydreamCount: Int,
    val exerciseCount: Int
)

data class MethodEffectiveness(
    val method: InterventionMethod,
    val usageCount: Int,
    val averageRating: Float
)

data class ContextStat(
    val contextKey: String,
    val label: String,
    val count: Int
)

class DreamBreakerRepository(
    private val dao: DreamBreakerDao,
    val preferences: UserPreferencesRepository
) {
    val allLogs: Flow<List<FocusLogEntity>> = dao.observeAllLogs()
    val schedules: Flow<List<ReminderScheduleEntity>> = dao.observeSchedules()

    private val dayFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val shortLabelFormatter = SimpleDateFormat("d MMM", Locale.forLanguageTag("tr-TR"))
    private val weekDayFormatter = SimpleDateFormat("EEE", Locale.forLanguageTag("tr-TR"))

    fun todayKey(): String = dayFormatter.format(Date())

    suspend fun logDaydream(contextTag: String? = null, note: String? = null) {
        dao.insertLog(
            FocusLogEntity(
                timestamp = System.currentTimeMillis(),
                dayKey = todayKey(),
                type = LogType.DAYDREAM_ENTRY.name,
                contextTag = contextTag,
                note = note?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
    }

    suspend fun logExerciseComplete(
        exercise: FocusExercise,
        durationSeconds: Int,
        rating: Int?
    ) {
        val type = if (exercise.isSleepRoutine) LogType.SLEEP_SESSION else LogType.EXERCISE_COMPLETE
        dao.insertLog(
            FocusLogEntity(
                timestamp = System.currentTimeMillis(),
                dayKey = todayKey(),
                type = type.name,
                durationSeconds = durationSeconds,
                interventionMethod = exercise.method.name,
                exerciseId = exercise.id,
                effectivenessRating = rating
            )
        )
    }

    suspend fun deleteLog(id: Long) = dao.deleteLogById(id)

    suspend fun clearAllLogs() = dao.clearAllLogs()

    suspend fun saveSchedule(schedule: ReminderScheduleEntity): Long {
        return if (schedule.id == 0L) {
            dao.insertSchedule(schedule)
        } else {
            dao.updateSchedule(schedule)
            schedule.id
        }
    }

    suspend fun toggleSchedule(schedule: ReminderScheduleEntity, enabled: Boolean) {
        dao.updateSchedule(schedule.copy(isEnabled = enabled))
    }

    suspend fun deleteSchedule(schedule: ReminderScheduleEntity) {
        dao.deleteSchedule(schedule)
    }

    suspend fun getEnabledSchedulesSync(): List<ReminderScheduleEntity> =
        dao.getEnabledSchedulesSync()

    fun buildChartSeries(logs: List<FocusLogEntity>, days: Int): List<DailyChartPoint> {
        val grouped = logs.groupBy { it.dayKey }
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1))

        val points = mutableListOf<DailyChartPoint>()
        repeat(days) {
            val date = cal.time
            val key = dayFormatter.format(date)
            val label = if (days <= 7) {
                weekDayFormatter.format(date).replaceFirstChar { it.uppercase() }.take(3)
            } else {
                shortLabelFormatter.format(date)
            }
            val dayLogs = grouped[key].orEmpty()
            val daydreams = dayLogs.count { it.type == LogType.DAYDREAM_ENTRY.name }
            val exercises = dayLogs.count {
                it.type == LogType.EXERCISE_COMPLETE.name ||
                    it.type == LogType.INTERVENTION_USED.name ||
                    it.type == LogType.SLEEP_SESSION.name
            }
            points.add(DailyChartPoint(key, label, daydreams, exercises))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return points
    }

    fun computeMethodEffectiveness(logs: List<FocusLogEntity>): List<MethodEffectiveness> {
        return logs
            .filter {
                it.type == LogType.EXERCISE_COMPLETE.name ||
                    it.type == LogType.INTERVENTION_USED.name ||
                    it.type == LogType.SLEEP_SESSION.name
            }
            .groupBy { InterventionMethod.fromKey(it.interventionMethod) }
            .map { (method, items) ->
                val ratings = items.mapNotNull { it.effectivenessRating }
                val avg = if (ratings.isNotEmpty()) ratings.average().toFloat() else 0f
                MethodEffectiveness(method, items.size, avg)
            }
            .sortedWith(compareByDescending<MethodEffectiveness> { it.averageRating }.thenByDescending { it.usageCount })
    }

    fun computeContextStats(logs: List<FocusLogEntity>): List<ContextStat> {
        val labelMap = DreamBreakerContent.contextOptions.associate { it.key to it.label }
        return logs
            .filter { it.type == LogType.DAYDREAM_ENTRY.name && !it.contextTag.isNullOrBlank() }
            .groupBy { it.contextTag!! }
            .map { (key, list) ->
                ContextStat(key, labelMap[key] ?: key, list.size)
            }
            .sortedByDescending { it.count }
    }
}
