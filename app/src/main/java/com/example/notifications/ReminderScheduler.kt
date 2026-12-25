package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AmbientSoundEngine
import com.example.audio.HapticHelper
import com.example.data.DreamBreakerContent
import com.example.data.DreamBreakerDatabase
import com.example.data.InterventionMethod
import com.example.data.ReminderScheduleEntity
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.dayBitForCalendarDay
import com.example.data.isMinuteInWindow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.random.Random

object ReminderScheduler {
    const val CHANNEL_ID = "dream_breaker_reminders"
    const val ACTION_TRIGGER_REMINDER = "com.example.action.TRIGGER_REMINDER"
    const val EXTRA_ACTION_ROUTE = "extra_action_route"
    const val ROUTE_ACTION_FOCUS = "focus"
    const val ROUTE_ACTION_LOG = "log"
    const val EXTRA_METHOD_KEY = "extra_method_key"
    private const val ALARM_REQUEST_CODE = 4021
    private const val NOTIFICATION_ID = 4022

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_reminder_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notif_channel_reminder_desc)
                    enableVibration(false) // Handled by HapticHelper for customizable patterns
                    setSound(null, null)   // Handled cleanly by user preference
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    suspend fun rescheduleNext(context: Context) = withContext(Dispatchers.IO) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return@withContext
        val prefs = UserPreferencesRepository(context).getSnapshot()
        val schedules = DreamBreakerDatabase.getInstance(context).dao().getEnabledSchedulesSync()

        if (!prefs.remindersEnabled) {
            cancelScheduled(context)
            return@withContext
        }

        val nowCal = Calendar.getInstance()
        val nextTriggerMillis = computeNextTriggerMillis(nowCal, schedules, prefs)
            ?: return@withContext

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTriggerMillis,
                pi
            )
        }
    }

    fun cancelScheduled(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
        }
    }

    fun findActiveScheduleNow(
        cal: Calendar,
        schedules: List<ReminderScheduleEntity>
    ): ReminderScheduleEntity? {
        val dayBit = dayBitForCalendarDay(cal.get(Calendar.DAY_OF_WEEK))
        val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return schedules.firstOrNull { schedule ->
            schedule.isEnabled &&
                (schedule.daysMask and dayBit) != 0 &&
                isMinuteInWindow(minuteOfDay, schedule.startMinute, schedule.endMinute)
        }
    }

    fun isInSleepQuietHours(cal: Calendar, prefs: UserPreferences): Boolean {
        if (prefs.sleepSilenceActive) return true
        val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return isMinuteInWindow(minuteOfDay, prefs.sleepStartMinute, prefs.sleepEndMinute)
    }

    fun computeNextTriggerMillis(
        nowCal: Calendar,
        schedules: List<ReminderScheduleEntity>,
        prefs: UserPreferences
    ): Long? {
        val activeNow = findActiveScheduleNow(nowCal, schedules)
        val baseIntervalMin = (activeNow?.intervalMinutes ?: prefs.globalIntervalMinutes).coerceIn(10, 120)

        // Search up to 7 days ahead in 1-interval / short step increments
        val candidate = nowCal.clone() as Calendar
        candidate.add(Calendar.MINUTE, baseIntervalMin)
        candidate.set(Calendar.SECOND, 0)
        candidate.set(Calendar.MILLISECOND, 0)

        if (schedules.isEmpty()) {
            // Fallback to global interval while respecting sleep quiet window
            var tries = 0
            while (tries < 200) {
                if (!isInSleepQuietHours(candidate, prefs)) {
                    return candidate.timeInMillis
                }
                candidate.add(Calendar.MINUTE, 15)
                tries++
            }
            return candidate.timeInMillis
        }

        // Check up to 7 days in 5-minute steps starting from the next interval
        var minutesChecked = 0
        while (minutesChecked < 7 * 24 * 60) {
            val active = findActiveScheduleNow(candidate, schedules)
            val inSleep = isInSleepQuietHours(candidate, prefs)
            if (active != null && !inSleep) {
                return candidate.timeInMillis
            }
            candidate.add(Calendar.MINUTE, 5)
            minutesChecked += 5
        }
        return null
    }

    fun showReminderNotification(
        context: Context,
        method: InterventionMethod,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        prefs: UserPreferences,
        isTest: Boolean = false
    ) {
        ensureNotificationChannel(context)

        if (vibrationEnabled) {
            HapticHelper.vibratePattern(context, prefs.vibrationPattern)
        }
        if (soundEnabled) {
            runCatching {
                AmbientSoundEngine().playGentleChime()
            }.onFailure {
                runCatching {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    RingtoneManager.getRingtone(context, uri)?.play()
                }
            }
        }

        if (!hasNotificationPermission(context)) return

        val focusIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_ROUTE, ROUTE_ACTION_FOCUS)
            putExtra(EXTRA_METHOD_KEY, method.name)
        }
        val focusPi = PendingIntent.getActivity(
            context,
            101,
            focusIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val logIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACTION_ROUTE, ROUTE_ACTION_LOG)
        }
        val logPi = PendingIntent.getActivity(
            context,
            102,
            logIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = if (isTest) {
            method.notificationPrompt
        } else {
            if (Random.nextBoolean()) {
                method.notificationPrompt
            } else {
                DreamBreakerContent.gentleReminderMessages.random()
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(if (isTest) "Dream Breaker • Önizleme" else "Şimdiki Ana Dön")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(focusPi)
            .addAction(0, context.getString(R.string.notif_action_focus), focusPi)
            .addAction(0, context.getString(R.string.notif_action_log), logPi)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(if (isTest) NOTIFICATION_ID + 1 else NOTIFICATION_ID, notification)
    }
}
