package com.rudra.noorpath.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rudra.noorpath.data.database.entity.PrayerLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_log WHERE date = :date")
    suspend fun getPrayerLogByDate(date: String): PrayerLogEntity?

    @Query("SELECT * FROM prayer_log ORDER BY date DESC LIMIT :limit")
    fun getRecentPrayerLogs(limit: Int): Flow<List<PrayerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(prayerLog: PrayerLogEntity)

    @Update
    suspend fun update(prayerLog: PrayerLogEntity)

    @Query("SELECT COUNT(*) FROM prayer_log WHERE fajr = 1 AND dhuhr = 1 AND asr = 1 AND maghrib = 1 AND isha = 1")
    suspend fun getCompletedDaysCount(): Int
}
