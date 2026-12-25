package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.DreamBreakerDatabase
import com.example.data.InterventionMethod
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_TRIGGER_REMINDER) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context).getSnapshot()
                if (!prefs.remindersEnabled) return@launch

                val now = Calendar.getInstance()
                val schedules = DreamBreakerDatabase.getInstance(context).dao().getEnabledSchedulesSync()
                val activeSchedule = ReminderScheduler.findActiveScheduleNow(now, schedules)
                val inSleepQuiet = ReminderScheduler.isInSleepQuietHours(now, prefs)

                if (!inSleepQuiet && (activeSchedule != null || schedules.isEmpty())) {
                    val method = activeSchedule?.let { InterventionMethod.fromKey(it.interventionMethod) }
                        ?: prefs.preferredMethod
                    val soundOn = activeSchedule?.soundEnabled ?: prefs.soundEnabled
                    val vibrateOn = activeSchedule?.vibrationEnabled ?: (prefs.vibrationPattern.pattern.isNotEmpty())
                    ReminderScheduler.showReminderNotification(
                        context = context,
                        method = method,
                        soundEnabled = soundOn,
                        vibrationEnabled = vibrateOn,
                        prefs = prefs
                    )
                }

                ReminderScheduler.rescheduleNext(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
