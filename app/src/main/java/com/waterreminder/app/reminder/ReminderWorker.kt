package com.waterreminder.app.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.waterreminder.app.data.AppDatabase
import com.waterreminder.app.data.PrefsManager
import com.waterreminder.app.util.todayString
import java.time.LocalTime

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = PrefsManager(applicationContext)
        if (!prefs.remindersEnabled) return Result.success()

        // Uniquement dans la plage horaire choisie
        val now = LocalTime.now()
        val minutes = now.hour * 60 + now.minute
        if (minutes < prefs.startMinutes || minutes > prefs.endMinutes) return Result.success()

        // Pas de rappel si l'objectif est déjà atteint
        val total = AppDatabase.get(applicationContext).waterDao().totalForDayOnce(todayString())
        val remaining = prefs.dailyGoalMl - total
        if (remaining > 0) NotificationHelper.show(applicationContext, remaining)

        return Result.success()
    }
}
