package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientSoundEngine
import com.example.audio.HapticHelper
import com.example.audio.VoiceGuideEngine
import com.example.data.AmbientSoundType
import com.example.data.ContextStat
import com.example.data.DailyChartPoint
import com.example.data.DreamBreakerContent
import com.example.data.DreamBreakerDatabase
import com.example.data.DreamBreakerRepository
import com.example.data.FocusExercise
import com.example.data.FocusLogEntity
import com.example.data.InterventionMethod
import com.example.data.LogType
import com.example.data.MethodEffectiveness
import com.example.data.ReminderScheduleEntity
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.VibrationPattern
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class SleepAudioState(
    val activeSound: AmbientSoundType? = null,
    val volume: Float = 0.65f,
    val timerMinutes: Int = 30,
    val remainingSeconds: Int = 0
) {
    val isPlaying: Boolean get() = activeSound != null
}

data class DreamBreakerUiState(
    val prefs: UserPreferences = UserPreferences(),
    val logs: List<FocusLogEntity> = emptyList(),
    val schedules: List<ReminderScheduleEntity> = emptyList(),
    val chartDays: Int = 7,
    val chartPoints: List<DailyChartPoint> = emptyList(),
    val methodStats: List<MethodEffectiveness> = emptyList(),
    val contextStats: List<ContextStat> = emptyList(),
    val todayDaydreams: Int = 0,
    val todayExercises: Int = 0,
    val activeScheduleNow: ReminderScheduleEntity? = null,
    val isInQuietHoursNow: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val sleepAudio: SleepAudioState = SleepAudioState(),
    val statusBannerMessage: String? = null
)

class DreamBreakerViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefsRepo = UserPreferencesRepository(appContext)
    private val database = DreamBreakerDatabase.getInstance(appContext)
    private val repository = DreamBreakerRepository(database.dao(), prefsRepo)

    val ambientEngine = AmbientSoundEngine()
    val voiceEngine = VoiceGuideEngine(appContext)

    private val chartDaysFlow = MutableStateFlow(7)
    private val permissionFlow = MutableStateFlow(ReminderScheduler.hasNotificationPermission(appContext))
    private val sleepAudioFlow = MutableStateFlow(SleepAudioState())
    private val bannerFlow = MutableStateFlow<String?>(null)

    private var sleepTimerJob: Job? = null

    private val _showQuickLogSheet = MutableStateFlow(false)
    val showQuickLogSheet: StateFlow<Boolean> = _showQuickLogSheet.asStateFlow()

    private val _activeExercise = MutableStateFlow<FocusExercise?>(null)
    val activeExercise: StateFlow<FocusExercise?> = _activeExercise.asStateFlow()

    private val combinedData = combine(
        prefsRepo.preferencesFlow,
        repository.allLogs,
        repository.schedules,
        chartDaysFlow
    ) { prefs, logs, schedules, chartDays ->
        Triple(prefs, logs, Pair(schedules, chartDays))
    }

    val uiState: StateFlow<DreamBreakerUiState> = combine(
        combinedData,
        permissionFlow,
        sleepAudioFlow,
        bannerFlow
    ) { (prefs, logs, schedPair), hasPerm, sleepAudio, banner ->
        val (schedules, chartDays) = schedPair
        val today = repository.todayKey()
        val todayLogs = logs.filter { it.dayKey == today }
        val todayDaydreams = todayLogs.count { it.type == LogType.DAYDREAM_ENTRY.name }
        val todayExercises = todayLogs.count {
            it.type == LogType.EXERCISE_COMPLETE.name ||
                it.type == LogType.INTERVENTION_USED.name ||
                it.type == LogType.SLEEP_SESSION.name
        }
        val now = Calendar.getInstance()
        DreamBreakerUiState(
            prefs = prefs,
            logs = logs,
            schedules = schedules,
            chartDays = chartDays,
            chartPoints = repository.buildChartSeries(logs, chartDays),
            methodStats = repository.computeMethodEffectiveness(logs),
            contextStats = repository.computeContextStats(logs),
            todayDaydreams = todayDaydreams,
            todayExercises = todayExercises,
            activeScheduleNow = ReminderScheduler.findActiveScheduleNow(now, schedules),
            isInQuietHoursNow = ReminderScheduler.isInSleepQuietHours(now, prefs),
            hasNotificationPermission = hasPerm,
            sleepAudio = sleepAudio,
            statusBannerMessage = banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DreamBreakerUiState()
    )

    init {
        viewModelScope.launch {
            ReminderScheduler.rescheduleNext(appContext)
        }
    }

    fun refreshNotificationPermission() {
        permissionFlow.value = ReminderScheduler.hasNotificationPermission(appContext)
    }

    fun clearBanner() {
        bannerFlow.value = null
    }

    fun setChartDays(days: Int) {
        chartDaysFlow.value = days
    }

    fun openQuickLogSheet() {
        _showQuickLogSheet.value = true
    }

    fun closeQuickLogSheet() {
        _showQuickLogSheet.value = false
    }

    fun startExercise(exercise: FocusExercise) {
        _activeExercise.value = exercise
    }

    fun startPreferredIntervention(methodOverride: InterventionMethod? = null) {
        val method = methodOverride ?: uiState.value.prefs.preferredMethod
        val exercise = DreamBreakerContent.defaultExerciseForMethod(method)
        _activeExercise.value = exercise
    }

    fun closeExercise() {
        voiceEngine.stop()
        _activeExercise.value = null
    }

    fun logDaydream(contextTag: String? = null, note: String? = null) {
        viewModelScope.launch {
            repository.logDaydream(contextTag, note)
            _showQuickLogSheet.value = false
            HapticHelper.gentlePulse(appContext, 40L, 60)
            bannerFlow.value = "Farkındalık anı kaydedildi. Ana döndün."
        }
    }

    fun completeExercise(exercise: FocusExercise, durationSeconds: Int, rating: Int?) {
        viewModelScope.launch {
            repository.logExerciseComplete(exercise, durationSeconds, rating)
            bannerFlow.value = "${exercise.title} tamamlandı."
        }
    }

    fun deleteLog(id: Long) {
        viewModelScope.launch {
            repository.deleteLog(id)
            bannerFlow.value = "Kayıt silindi."
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
            bannerFlow.value = "Tüm yerel takip kayıtları temizlendi."
        }
    }

    // ---- Preferences & Schedules ----

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setRemindersEnabled(enabled)
            ReminderScheduler.rescheduleNext(appContext)
            bannerFlow.value = if (enabled) "Otomatik hatırlatmalar aktif." else "Hatırlatmalar duraklatıldı."
        }
    }

    fun setGlobalIntervalMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setGlobalIntervalMinutes(minutes)
            ReminderScheduler.rescheduleNext(appContext)
        }
    }

    fun setVibrationPattern(pattern: VibrationPattern) {
        viewModelScope.launch {
            prefsRepo.setVibrationPattern(pattern)
            if (pattern != VibrationPattern.OFF) {
                HapticHelper.vibratePattern(appContext, pattern)
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(enabled)
            if (enabled) ambientEngine.playGentleChime()
        }
    }

    fun setVoiceGuidanceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setVoiceGuidanceEnabled(enabled)
            if (!enabled) voiceEngine.stop()
        }
    }

    fun setInterventionDurationSeconds(seconds: Int) {
        viewModelScope.launch {
            prefsRepo.setInterventionDurationSeconds(seconds)
        }
    }

    fun setPreferredMethod(method: InterventionMethod) {
        viewModelScope.launch {
            prefsRepo.setPreferredMethod(method)
        }
    }

    fun setSleepWindow(startMinute: Int, endMinute: Int) {
        viewModelScope.launch {
            prefsRepo.setSleepWindow(startMinute, endMinute)
            ReminderScheduler.rescheduleNext(appContext)
        }
    }

    fun setSleepSilenceActive(active: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSleepSilenceActive(active)
            ReminderScheduler.rescheduleNext(appContext)
            bannerFlow.value = if (active) {
                "Uyku sessizlik modu açık. Hatırlatmalar susturuldu."
            } else {
                "Uyku sessizlik modu kapatıldı."
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun setDailyFocusGoal(goal: Int) {
        viewModelScope.launch {
            prefsRepo.setDailyFocusGoal(goal)
        }
    }

    fun dismissWelcome() {
        viewModelScope.launch {
            prefsRepo.setWelcomeDismissed(true)
        }
    }

    fun saveSchedule(schedule: ReminderScheduleEntity) {
        viewModelScope.launch {
            repository.saveSchedule(schedule)
            ReminderScheduler.rescheduleNext(appContext)
            bannerFlow.value = "Hatırlatma programı kaydedildi."
        }
    }

    fun toggleSchedule(schedule: ReminderScheduleEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleSchedule(schedule, enabled)
            ReminderScheduler.rescheduleNext(appContext)
        }
    }

    fun deleteSchedule(schedule: ReminderScheduleEntity) {
        viewModelScope.launch {
            repository.deleteSchedule(schedule)
            ReminderScheduler.rescheduleNext(appContext)
            bannerFlow.value = "Program kaldırıldı."
        }
    }

    fun sendTestReminder() {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            ReminderScheduler.showReminderNotification(
                context = appContext,
                method = prefs.preferredMethod,
                soundEnabled = prefs.soundEnabled,
                vibrationEnabled = prefs.vibrationPattern != VibrationPattern.OFF,
                prefs = prefs,
                isTest = true
            )
            bannerFlow.value = "Örnek hatırlatma gönderildi."
        }
    }

    // ---- Sleep Ambient Audio ----

    fun toggleAmbientSound(sound: AmbientSoundType) {
        val current = sleepAudioFlow.value
        if (current.activeSound == sound) {
            stopAmbientSound()
        } else {
            val totalSeconds = current.timerMinutes * 60
            ambientEngine.play(sound, current.volume)
            sleepAudioFlow.value = current.copy(
                activeSound = sound,
                remainingSeconds = totalSeconds
            )
            startSleepCountdown(totalSeconds)
        }
    }

    fun setAmbientVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        ambientEngine.setVolume(clamped)
        sleepAudioFlow.value = sleepAudioFlow.value.copy(volume = clamped)
    }

    fun setSleepTimerMinutes(minutes: Int) {
        val current = sleepAudioFlow.value
        val newRemaining = if (current.isPlaying) minutes * 60 else 0
        sleepAudioFlow.value = current.copy(timerMinutes = minutes, remainingSeconds = newRemaining)
        if (current.isPlaying) {
            ambientEngine.setFadeMultiplier(1f)
            startSleepCountdown(newRemaining)
        }
    }

    fun stopAmbientSound() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        ambientEngine.stop()
        sleepAudioFlow.value = sleepAudioFlow.value.copy(
            activeSound = null,
            remainingSeconds = 0
        )
    }

    private fun startSleepCountdown(startSeconds: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = viewModelScope.launch {
            var remaining = startSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                if (remaining <= 20) {
                    // Smooth fade-out over the last 20 seconds
                    ambientEngine.setFadeMultiplier(remaining / 20f)
                }
                sleepAudioFlow.value = sleepAudioFlow.value.copy(remainingSeconds = remaining)
            }
            stopAmbientSound()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAmbientSound()
        voiceEngine.shutdown()
    }
}
