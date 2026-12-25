package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [FocusLogEntity::class, ReminderScheduleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DreamBreakerDatabase : RoomDatabase() {
    abstract fun dao(): DreamBreakerDao

    companion object {
        @Volatile
        private var INSTANCE: DreamBreakerDatabase? = null

        fun getInstance(context: Context): DreamBreakerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DreamBreakerDatabase::class.java,
                    "dream_breaker_local.db"
                )
                    .addCallback(SeedSchedulesCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedSchedulesCallback(private val appContext: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = getInstance(appContext).dao()
                    if (dao.getScheduleCount() == 0) {
                        // Seed sensible default reminder schedules only (no fake habit logs!)
                        dao.insertSchedule(
                            ReminderScheduleEntity(
                                title = "Hafta İçi Odak",
                                daysMask = 0b0011111, // Pzt-Cum
                                startMinute = 9 * 60,
                                endMinute = 18 * 60,
                                intervalMinutes = 30,
                                interventionMethod = InterventionMethod.GROUNDING_54321.name,
                                soundEnabled = true,
                                vibrationEnabled = true,
                                isEnabled = true
                            )
                        )
                        dao.insertSchedule(
                            ReminderScheduleEntity(
                                title = "Hafta Sonu Dengeli",
                                daysMask = 0b1100000, // Cmt-Paz
                                startMinute = 10 * 60 + 30,
                                endMinute = 20 * 60,
                                intervalMinutes = 45,
                                interventionMethod = InterventionMethod.BREATH_BOX.name,
                                soundEnabled = false,
                                vibrationEnabled = true,
                                isEnabled = true
                            )
                        )
                    }
                }
            }
        }
    }
}
