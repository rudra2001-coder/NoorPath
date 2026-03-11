package com.rudra.noorpath.ramadan

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class RamadanState(
    val isRamadan: Boolean = false,
    val currentDay: Int = 0,
    val totalDays: Int = 30,
    val daysRemaining: Int = 30,
    val suhoorTime: String = "",
    val iftarTime: String = "",
    val iftarCountdown: String = "",
    val taraweehTracker: TaraweehTracker = TaraweehTracker(),
    val dailyQuranGoal: QuranGoal = QuranGoal(),
    val currentHijriDate: String = ""
)

data class TaraweehTracker(
    val completedNights: Int = 0,
    val totalNights: Int = 30,
    val lastCompletedDate: Long = 0
)

data class QuranGoal(
    val dailyPages: Int = 5,
    val completedPages: Int = 0,
    val totalPagesInQuran: Int = 604,
    val progressPercentage: Float = 0f
)

class RamadanManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("ramadan_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val RAMADAN_START_KEY = "ramadan_start"
        private const val RAMADAN_END_KEY = "ramadan_end"
        private const val IS_TARAWEEH_ENABLED = "taraweeh_enabled"
        private const val TARAWEEH_COMPLETED = "taraweeh_completed"
        private const val DAILY_QURAN_PAGES = "daily_quran_pages"
        private const val QURAN_PAGES_COMPLETED = "quran_pages_completed"
        
        private val hijriMonths = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qidah", "Dhu al-Hijjah"
        )
    }

    fun getRamadanState(): RamadanState {
        val calendar = Calendar.getInstance()
        val hijriDate = getCurrentHijriDate()
        val isRamadan = hijriDate.month == 9
        
        return if (isRamadan) {
            val dayOfRamadan = hijriDate.day
            val totalRamadanDays = 30
            val daysRemaining = totalRamadanDays - dayOfRamadan
            
            val suhoorTime = calculateSuhoorTime(calendar)
            val iftarTime = calculateIftarTime(calendar)
            val iftarCountdown = calculateIftarCountdown(calendar)
            
            RamadanState(
                isRamadan = true,
                currentDay = dayOfRamadan,
                totalDays = totalRamadanDays,
                daysRemaining = daysRemaining,
                suhoorTime = suhoorTime,
                iftarTime = iftarTime,
                iftarCountdown = iftarCountdown,
                taraweehTracker = getTaraweehTracker(),
                dailyQuranGoal = getQuranGoal(),
                currentHijriDate = "${hijriDate.day} ${hijriMonths[hijriDate.month - 1]} ${hijriDate.year}"
            )
        } else {
            RamadanState(isRamadan = false, currentHijriDate = "${hijriDate.day} ${hijriMonths[hijriDate.month - 1]} ${hijriDate.year}")
        }
    }

    private fun getCurrentHijriDate(): HijriDateInfo {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        return calculateHijriDate(year, month, day)
    }

    private fun calculateHijriDate(year: Int, month: Int, day: Int): HijriDateInfo {
        val jd = julianDay(year, month, day)
        val hijriYear = ((jd - 1948440.5) / 354.367).toInt() + 1
        val hijriDayOfYear = ((jd - 1948440.5) % 354.367).toInt() + 1
        val hijriMonth = ((hijriDayOfYear - 1) / 29.5).toInt() + 1
        val hijriDay = hijriDayOfYear - ((hijriMonth - 1) * 29.5).toInt()
        
        return HijriDateInfo(hijriYear, hijriMonth, hijriDay)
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

    private fun calculateSuhoorTime(calendar: Calendar): String {
        return "4:30 AM"
    }

    private fun calculateIftarTime(calendar: Calendar): String {
        return "6:45 PM"
    }

    private fun calculateIftarCountdown(calendar: Calendar): String {
        val now = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 18)
        calendar.set(Calendar.MINUTE, 45)
        calendar.set(Calendar.SECOND, 0)
        
        val iftarTime = calendar.timeInMillis
        val diff = iftarTime - now
        
        if (diff > 0) {
            val hours = (diff / (1000 * 60 * 60)) % 24
            val minutes = (diff / (1000 * 60)) % 60
            return "${hours}h ${minutes}m until Iftar"
        }
        return "Iftar time has passed"
    }

    fun getTaraweehTracker(): TaraweehTracker {
        val completed = prefs.getInt(TARAWEEH_COMPLETED, 0)
        val lastDate = prefs.getLong("taraweeh_last_date", 0)
        return TaraweehTracker(
            completedNights = completed,
            lastCompletedDate = lastDate
        )
    }

    fun markTaraweehCompleted() {
        val current = prefs.getInt(TARAWEEH_COMPLETED, 0)
        prefs.edit()
            .putInt(TARAWEEH_COMPLETED, current + 1)
            .putLong("taraweeh_last_date", System.currentTimeMillis())
            .apply()
    }

    fun resetTaraweeh() {
        prefs.edit()
            .putInt(TARAWEEH_COMPLETED, 0)
            .putLong("taraweeh_last_date", 0)
            .apply()
    }

    fun getQuranGoal(): QuranGoal {
        val dailyPages = prefs.getInt(DAILY_QURAN_PAGES, 5)
        val completedPages = prefs.getInt(QURAN_PAGES_COMPLETED, 0)
        val progress = (completedPages.toFloat() / 604f) * 100f
        
        return QuranGoal(
            dailyPages = dailyPages,
            completedPages = completedPages,
            progressPercentage = progress
        )
    }

    fun setDailyQuranGoal(pages: Int) {
        prefs.edit().putInt(DAILY_QURAN_PAGES, pages).apply()
    }

    fun updateQuranProgress(pagesRead: Int) {
        val current = prefs.getInt(QURAN_PAGES_COMPLETED, 0)
        prefs.edit().putInt(QURAN_PAGES_COMPLETED, current + pagesRead).apply()
    }

    fun resetQuranProgress() {
        prefs.edit().putInt(QURAN_PAGES_COMPLETED, 0).apply()
    }

    fun scheduleRamadanNotifications() {
        val state = getRamadanState()
        if (state.isRamadan) {
            scheduleSuhoorReminder()
            scheduleIftarReminder()
        }
    }

    private fun scheduleSuhoorReminder() {
        // Schedule 30 minutes before suhoor
    }

    private fun scheduleIftarReminder() {
        // Schedule iftar notification
    }
}

data class HijriDateInfo(
    val year: Int,
    val month: Int,
    val day: Int
)
