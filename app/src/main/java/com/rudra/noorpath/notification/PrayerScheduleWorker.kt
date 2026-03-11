package com.rudra.noorpath.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.rudra.noorpath.data.preferences.PreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

@HiltWorker
class PrayerScheduleWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferencesRepository: PreferencesRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val notificationsEnabled = preferencesRepository.getPrayerNotificationsEnabled()
            if (!notificationsEnabled) {
                return Result.success()
            }

            val location = preferencesRepository.getSavedLocation()
            if (location == null) {
                return Result.success()
            }

            val prayerTimes = calculatePrayerTimes(
                location.first,
                location.second,
                preferencesRepository.getCalculationMethod()
            )

            val notificationManager = PrayerNotificationManager(applicationContext)
            notificationManager.cancelAllAlarms()

            prayerTimes.forEach { (prayerName, timeInMillis) ->
                if (notificationsEnabled) {
                    notificationManager.schedulePrayerAlarm(prayerName, timeInMillis, false)
                    
                    val reminderTime = timeInMillis - (10 * 60 * 1000)
                    if (reminderTime > System.currentTimeMillis()) {
                        notificationManager.schedulePrayerAlarm(prayerName, reminderTime, true)
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun calculatePrayerTimes(latitude: Double, longitude: Double, method: Int): Map<String, Long> {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val prayerTimes = mutableMapOf<String, Long>()
        
        val times = doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0)
        calculatePrayerTimes(latitude, longitude, year, month, day, method, times)

        val baseCalendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val prayers = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        prayers.forEachIndexed { index, name ->
            val prayerCalendar = baseCalendar.clone() as Calendar
            val hours = times[index].toInt()
            val minutes = ((times[index] - hours) * 60).toInt()
            prayerCalendar.set(Calendar.HOUR_OF_DAY, hours)
            prayerCalendar.set(Calendar.MINUTE, minutes)
            prayerTimes[name] = prayerCalendar.timeInMillis
        }

        return prayerTimes
    }

    private fun calculatePrayerTimes(
        latitude: Double,
        longitude: Double,
        year: Int,
        month: Int,
        day: Int,
        method: Int,
        times: DoubleArray
    ) {
        val jd = julianDay(year, month, day)
        val sunDeclination = sunDeclination(jd + times[0])
        
        val FajrAngle = when (method) {
            0 -> 18.0
            1 -> 15.0
            2 -> 19.0
            3 -> 19.5
            else -> 18.0
        }
        
        val IshaAngle = when (method) {
            0 -> 17.0
            1 -> 15.0
            2 -> 19.0
            3 -> 19.5
            else -> 17.0
        }

        val FajrTime = timeAngle(latitude, sunDeclination, FajrAngle, 1)
        val Sunrise = timeAngle(latitude, sunDeclination, 0.833, 4)
        val Dhuhr = noon(latitude, sunDeclination)
        val Asr = asrTime(latitude, sunDeclination, 1)
        val Maghrib = timeAngle(latitude, sunDeclination, 0.833, 7)
        val Isha = timeAngle(latitude, sunDeclination, IshaAngle, 7)

        times[0] = FajrTime
        times[1] = Dhuhr
        times[2] = Asr
        times[3] = Maghrib
        times[4] = Isha
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = (y / 100).toInt()
        val b = 2 - a + (a / 4).toInt()
        return (365.25 * (y + 4716)).toInt() + (30.6001 * (m + 1)).toInt() + day + b - 1524.5
    }

    private fun sunDeclination(jd: Double): Double {
        val d = jd - 2451545.0
        val g = (357.529 + 0.98560028 * d) % 360
        val q = (280.459 + 0.98564736 * d) % 360
        val l = q + 1.915 * Math.sin(Math.toRadians(g)) + 0.020 * Math.sin(Math.toRadians(2 * g))
        val e = 23.439 - 0.00000036 * d
        return Math.toDegrees(Math.asin(Math.sin(Math.toRadians(e)) * Math.sin(Math.toRadians(l))))
    }

    private fun timeAngle(latitude: Double, declination: Double, angle: Double, time: Int): Double {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(declination)
        val angleRad = Math.toRadians(angle)
        
        val cosHourAngle = (Math.cos(angleRad) - Math.sin(latRad) * Math.sin(declRad)) /
                          (Math.cos(latRad) * Math.cos(declRad))
        
        if (cosHourAngle > 1 || cosHourAngle < -1) return 0.0
        
        val hourAngle = Math.toDegrees(Math.acos(cosHourAngle))
        return when (time) {
            1 -> 24 - (12 + hourAngle) / 15
            4 -> (12 - hourAngle) / 15
            7 -> if (time == 7) (12 + hourAngle) / 15 else 0.0
            else -> 0.0
        }
    }

    private fun noon(latitude: Double, declination: Double): Double {
        return 12.0 - Math.toDegrees(Math.atan2(
            Math.tan(Math.toRadians(90.833 - latitude)) * Math.tan(Math.toRadians(declination)),
            1.0
        )) / 15.0
    }

    private fun asrTime(latitude: Double, declination: Double, factor: Int): Double {
        val latRad = Math.toRadians(latitude)
        val declRad = Math.toRadians(declination)
        
        val d = Math.tan(Math.toRadians(90 - latitude + 57.3 / factor)) *
                Math.tan(Math.toRadians(declination))
        
        return 12.0 - Math.toDegrees(Math.acos(d) / Math.cos(latRad)) / 15.0
    }

    companion object {
        const val WORK_NAME = "prayer_schedule_work"

        fun schedulePeriodicWork(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<PrayerScheduleWorker>(
                12, TimeUnit.HOURS,
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        fun cancelWork(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
