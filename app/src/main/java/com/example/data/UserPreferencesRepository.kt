package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dream_breaker_prefs"
)

data class UserPreferences(
    val remindersEnabled: Boolean = true,
    val globalIntervalMinutes: Int = 30,
    val vibrationPattern: VibrationPattern = VibrationPattern.GENTLE,
    val soundEnabled: Boolean = true,
    val voiceGuidanceEnabled: Boolean = true,
    val interventionDurationSeconds: Int = 60,
    val preferredMethod: InterventionMethod = InterventionMethod.GROUNDING_54321,
    val sleepStartMinute: Int = 23 * 60,
    val sleepEndMinute: Int = 7 * 60,
    val sleepSilenceActive: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dailyFocusGoal: Int = 3,
    val welcomeDismissed: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val GLOBAL_INTERVAL_MIN = intPreferencesKey("global_interval_min")
        val VIBRATION_PATTERN = stringPreferencesKey("vibration_pattern")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_GUIDANCE = booleanPreferencesKey("voice_guidance")
        val INTERVENTION_DURATION = intPreferencesKey("intervention_duration_sec")
        val PREFERRED_METHOD = stringPreferencesKey("preferred_method")
        val SLEEP_START_MIN = intPreferencesKey("sleep_start_min")
        val SLEEP_END_MIN = intPreferencesKey("sleep_end_min")
        val SLEEP_SILENCE_ACTIVE = booleanPreferencesKey("sleep_silence_active")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DAILY_FOCUS_GOAL = intPreferencesKey("daily_focus_goal")
        val WELCOME_DISMISSED = booleanPreferencesKey("welcome_dismissed")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            globalIntervalMinutes = prefs[Keys.GLOBAL_INTERVAL_MIN] ?: 30,
            vibrationPattern = VibrationPattern.fromKey(
                prefs[Keys.VIBRATION_PATTERN] ?: VibrationPattern.GENTLE.name
            ),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            voiceGuidanceEnabled = prefs[Keys.VOICE_GUIDANCE] ?: true,
            interventionDurationSeconds = prefs[Keys.INTERVENTION_DURATION] ?: 60,
            preferredMethod = InterventionMethod.fromKey(
                prefs[Keys.PREFERRED_METHOD] ?: InterventionMethod.GROUNDING_54321.name
            ),
            sleepStartMinute = prefs[Keys.SLEEP_START_MIN] ?: (23 * 60),
            sleepEndMinute = prefs[Keys.SLEEP_END_MIN] ?: (7 * 60),
            sleepSilenceActive = prefs[Keys.SLEEP_SILENCE_ACTIVE] ?: false,
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name),
            dailyFocusGoal = prefs[Keys.DAILY_FOCUS_GOAL] ?: 3,
            welcomeDismissed = prefs[Keys.WELCOME_DISMISSED] ?: false
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setGlobalIntervalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.GLOBAL_INTERVAL_MIN] = minutes.coerceIn(10, 120) }
    }

    suspend fun setVibrationPattern(pattern: VibrationPattern) {
        context.dataStore.edit { it[Keys.VIBRATION_PATTERN] = pattern.name }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVoiceGuidanceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_GUIDANCE] = enabled }
    }

    suspend fun setInterventionDurationSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.INTERVENTION_DURATION] = seconds }
    }

    suspend fun setPreferredMethod(method: InterventionMethod) {
        context.dataStore.edit { it[Keys.PREFERRED_METHOD] = method.name }
    }

    suspend fun setSleepWindow(startMinute: Int, endMinute: Int) {
        context.dataStore.edit {
            it[Keys.SLEEP_START_MIN] = startMinute
            it[Keys.SLEEP_END_MIN] = endMinute
        }
    }

    suspend fun setSleepSilenceActive(active: Boolean) {
        context.dataStore.edit { it[Keys.SLEEP_SILENCE_ACTIVE] = active }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDailyFocusGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_FOCUS_GOAL] = goal.coerceIn(1, 15) }
    }

    suspend fun setWelcomeDismissed(dismissed: Boolean) {
        context.dataStore.edit { it[Keys.WELCOME_DISMISSED] = dismissed }
    }
}
