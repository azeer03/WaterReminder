package com.waterreminder.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un ajout d'eau. [date] est au format ISO yyyy-MM-dd. */
@Entity(tableName = "water_entries")
data class WaterEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountMl: Int,
    val timestamp: Long,
    val date: String
)

/** Total journalier (résultat d'un GROUP BY). */
data class DayTotal(val date: String, val total: Int)
