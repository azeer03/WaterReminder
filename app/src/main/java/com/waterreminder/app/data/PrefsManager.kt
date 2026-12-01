package com.waterreminder.app.data

import android.content.Context
import androidx.core.content.edit

/** Paramètres simples sauvegardés dans SharedPreferences. */
class PrefsManager(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("water_prefs", Context.MODE_PRIVATE)

    var name: String
        get() = p.getString("name", "") ?: ""
        set(v) = p.edit { putString("name", v) }

    var weightKg: Int
        get() = p.getInt("weight", 0)
        set(v) = p.edit { putInt("weight", v) }

    var dailyGoalMl: Int
        get() = p.getInt("goal", 2500)
        set(v) = p.edit { putInt("goal", v) }

    var remindersEnabled: Boolean
        get() = p.getBoolean("reminders", true)
        set(v) = p.edit { putBoolean("reminders", v) }

    /** Minutes depuis minuit (480 = 08:00). */
    var startMinutes: Int
        get() = p.getInt("start", 480)
        set(v) = p.edit { putInt("start", v) }

    /** Minutes depuis minuit (1320 = 22:00). */
    var endMinutes: Int
        get() = p.getInt("end", 1320)
        set(v) = p.edit { putInt("end", v) }

    var intervalMinutes: Int
        get() = p.getInt("interval", 60)
        set(v) = p.edit { putInt("interval", v) }

    var onboardingDone: Boolean
        get() = p.getBoolean("onboarding_done", false)
        set(v) = p.edit { putBoolean("onboarding_done", v) }
}
