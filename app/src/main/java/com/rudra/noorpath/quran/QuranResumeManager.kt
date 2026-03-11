package com.rudra.noorpath.quran

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class QuranReadingPosition(
    val surahId: Int,
    val ayahNumber: Int,
    val scrollPosition: Float = 0f,
    val lastReadTimestamp: Long = System.currentTimeMillis()
)

class QuranResumeManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("quran_resume", Context.MODE_PRIVATE)

    companion object {
        private const val LAST_SURAH = "last_surah"
        private const val LAST_AYAH = "last_ayah"
        private const val SCROLL_POSITION = "scroll_position"
        private const val LAST_TIMESTAMP = "last_timestamp"
        
        private const val READING_HISTORY = "reading_history"
        private const val CURRENT_STREAK = "current_streak"
        private const val LONGEST_STREAK = "longest_streak"
        private const val LAST_READ_DATE = "last_read_date"
        private const val TOTAL_PAGES_READ = "total_pages"
        private const val DAILY_GOAL_PAGES = "daily_goal"
    }

    fun saveReadingPosition(surahId: Int, ayahNumber: Int, scrollPosition: Float = 0f) {
        prefs.edit()
            .putInt(LAST_SURAH, surahId)
            .putInt(LAST_AYAH, ayahNumber)
            .putFloat(SCROLL_POSITION, scrollPosition)
            .putLong(LAST_TIMESTAMP, System.currentTimeMillis())
            .apply()
        
        updateReadingStreak()
    }

    fun getReadingPosition(): QuranReadingPosition {
        return QuranReadingPosition(
            surahId = prefs.getInt(LAST_SURAH, 1),
            ayahNumber = prefs.getInt(LAST_AYAH, 1),
            scrollPosition = prefs.getFloat(SCROLL_POSITION, 0f),
            lastReadTimestamp = prefs.getLong(LAST_TIMESTAMP, 0)
        )
    }

    fun clearReadingPosition() {
        prefs.edit()
            .remove(LAST_SURAH)
            .remove(LAST_AYAH)
            .remove(SCROLL_POSITION)
            .remove(LAST_TIMESTAMP)
            .apply()
    }

    private fun updateReadingStreak() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        val lastRead = prefs.getString(LAST_READ_DATE, "")
        
        val currentStreak = prefs.getInt(CURRENT_STREAK, 0)
        val longestStreak = prefs.getInt(LONGEST_STREAK, 0)
        
        val newStreak = if (lastRead != today) {
            currentStreak + 1
        } else {
            currentStreak
        }
        
        prefs.edit()
            .putInt(CURRENT_STREAK, newStreak)
            .putInt(LONGEST_STREAK, maxOf(longestStreak, newStreak))
            .putString(LAST_READ_DATE, today)
            .apply()
    }

    fun getCurrentStreak(): Int = prefs.getInt(CURRENT_STREAK, 0)
    
    fun getLongestStreak(): Int = prefs.getInt(LONGEST_STREAK, 0)
    
    fun getLastReadDate(): String = prefs.getString(LAST_READ_DATE, "") ?: ""

    fun addPagesRead(pages: Int) {
        val total = prefs.getInt(TOTAL_PAGES_READ, 0)
        prefs.edit()
            .putInt(TOTAL_PAGES_READ, total + pages)
            .apply()
    }

    fun getTotalPagesRead(): Int = prefs.getInt(TOTAL_PAGES_READ, 0)

    fun setDailyGoal(pages: Int) {
        prefs.edit()
            .putInt(DAILY_GOAL_PAGES, pages)
            .apply()
    }

    fun getDailyGoal(): Int = prefs.getInt(DAILY_GOAL_PAGES, 20)

    fun getTodayPagesRead(): Int {
        val lastRead = prefs.getString(LAST_READ_DATE, "")
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        
        return if (lastRead == today) {
            prefs.getInt("today_pages", 0)
        } else {
            0
        }
    }

    fun addTodayPages(pages: Int) {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        val lastRead = prefs.getString(LAST_READ_DATE, "")
        
        if (lastRead == today) {
            val current = prefs.getInt("today_pages", 0)
            prefs.edit().putInt("today_pages", current + pages).apply()
        } else {
            prefs.edit().putInt("today_pages", pages).apply()
        }
    }

    fun shouldShowResumeDialog(): Boolean {
        val position = getReadingPosition()
        if (position.surahId == 1 && position.ayahNumber == 1) return false
        
        val lastReadDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date(position.lastReadTimestamp))
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        
        return lastReadDate != today && position.lastReadTimestamp > 0
    }
}
