package com.waterreminder.app.util

import java.time.LocalDate
import java.util.Locale

fun todayString(): String = LocalDate.now().toString() // yyyy-MM-dd

fun formatMinutes(minutes: Int): String =
    String.format(Locale.getDefault(), "%02d:%02d", minutes / 60, minutes % 60)
