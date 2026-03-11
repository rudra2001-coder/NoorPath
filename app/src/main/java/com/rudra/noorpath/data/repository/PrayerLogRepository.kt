package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.PrayerLogDao
import com.rudra.noorpath.data.database.entity.PrayerLogEntity
import com.rudra.noorpath.domain.models.PrayerLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrayerLogRepository @Inject constructor(
    private val prayerLogDao: PrayerLogDao
) {
    suspend fun getPrayerLogByDate(date: String): PrayerLog? = prayerLogDao.getPrayerLogByDate(date)?.toDomain()

    fun getRecentPrayerLogs(limit: Int): Flow<List<PrayerLog>> = prayerLogDao.getRecentPrayerLogs(limit).map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun savePrayerLog(prayerLog: PrayerLog) {
        prayerLogDao.insertOrUpdate(prayerLog.toEntity())
    }

    suspend fun getCompletedDaysCount(): Int = prayerLogDao.getCompletedDaysCount()

    private fun PrayerLogEntity.toDomain() = PrayerLog(
        date = date,
        fajr = fajr,
        dhuhr = dhuhr,
        asr = asr,
        maghrib = maghrib,
        isha = isha
    )

    private fun PrayerLog.toEntity() = PrayerLogEntity(
        date = date,
        fajr = fajr,
        dhuhr = dhuhr,
        asr = asr,
        maghrib = maghrib,
        isha = isha
    )
}
