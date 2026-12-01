package com.waterreminder.app.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.waterreminder.app.data.PrefsManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val WORK_NAME = "water_reminder_work"

    /** Planifie ou annule les rappels selon les préférences. */
    fun apply(context: Context, prefs: PrefsManager) {
        val wm = WorkManager.getInstance(context)
        if (prefs.remindersEnabled) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(
                prefs.intervalMinutes.toLong(), TimeUnit.MINUTES
            ).build()
            wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        } else {
            wm.cancelUniqueWork(WORK_NAME)
        }
    }
}
