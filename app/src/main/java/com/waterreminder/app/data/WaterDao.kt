package com.waterreminder.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Insert
    suspend fun insert(entry: WaterEntry)

    @Delete
    suspend fun delete(entry: WaterEntry)

    @Query("SELECT * FROM water_entries WHERE date = :date ORDER BY timestamp DESC")
    fun entriesForDay(date: String): Flow<List<WaterEntry>>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_entries WHERE date = :date")
    fun totalForDay(date: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_entries WHERE date = :date")
    suspend fun totalForDayOnce(date: String): Int

    @Query("SELECT date, SUM(amountMl) AS total FROM water_entries WHERE date >= :from GROUP BY date ORDER BY date")
    fun totalsSince(from: String): Flow<List<DayTotal>>
}
