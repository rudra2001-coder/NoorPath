package com.rudra.noorpath.analytics

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

data class AppAnalytics(
    val totalOpens: Int = 0,
    val dailyActiveUsers: Int = 0,
    val weeklyActiveUsers: Int = 0,
    val featureUsage: Map<String, Int> = emptyMap(),
    val averageQuranReadingMinutes: Float = 0f,
    val averagePrayerSessionMinutes: Float = 0f
)

data class FeatureUsage(
    val featureName: String,
    val usageCount: Int,
    val lastUsed: Long
)

class LocalAnalytics(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("analytics", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOTAL_OPENS = "total_opens"
        private const val KEY_TODAY_OPENS = "today_opens"
        private const val KEY_LAST_OPEN_DATE = "last_open_date"
        private const val KEY_FEATURE_USAGE = "feature_usage"
        private const val KEY_QRAN_READ_TIME = "quran_read_time"
        private const val KEY_PRAYER_VIEW_TIME = "prayer_view_time"
        
        private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    }

    fun trackAppOpen() {
        val today = dateFormat.format(Date())
        val lastOpen = prefs.getString(KEY_LAST_OPEN_DATE, "")
        
        val totalOpens = prefs.getInt(KEY_TOTAL_OPENS, 0)
        val todayOpens = prefs.getInt(KEY_TODAY_OPENS, 0)
        
        if (lastOpen != today) {
            prefs.edit()
                .putInt(KEY_TODAY_OPENS, 1)
                .putString(KEY_LAST_OPEN_DATE, today)
                .putInt(KEY_TOTAL_OPENS, totalOpens + 1)
                .apply()
        } else {
            prefs.edit()
                .putInt(KEY_TODAY_OPENS, todayOpens + 1)
                .apply()
        }
    }

    fun trackFeatureUsage(featureName: String) {
        val usageJson = prefs.getString(KEY_FEATURE_USAGE, "[]") ?: "[]"
        val usageArray = JSONArray(usageJson)
        
        var found = false
        for (i in 0 until usageArray.length()) {
            val obj = usageArray.getJSONObject(i)
            if (obj.getString("name") == featureName) {
                obj.put("count", obj.getInt("count") + 1)
                obj.put("lastUsed", System.currentTimeMillis())
                found = true
                break
            }
        }
        
        if (!found) {
            val newObj = JSONObject().apply {
                put("name", featureName)
                put("count", 1)
                put("lastUsed", System.currentTimeMillis())
            }
            usageArray.put(newObj)
        }
        
        prefs.edit().putString(KEY_FEATURE_USAGE, usageArray.toString()).apply()
    }

    fun trackQuranReadingTime(minutes: Int) {
        val currentTotal = prefs.getInt(KEY_QRAN_READ_TIME, 0)
        val currentSessions = prefs.getInt("quran_sessions", 0)
        
        prefs.edit()
            .putInt(KEY_QRAN_READ_TIME, currentTotal + minutes)
            .putInt("quran_sessions", currentSessions + 1)
            .apply()
    }

    fun trackPrayerViewTime(minutes: Int) {
        val currentTotal = prefs.getInt(KEY_PRAYER_VIEW_TIME, 0)
        
        prefs.edit()
            .putInt(KEY_PRAYER_VIEW_TIME, currentTotal + minutes)
            .apply()
    }

    fun getAnalytics(): AppAnalytics {
        val usageJson = prefs.getString(KEY_FEATURE_USAGE, "[]") ?: "[]"
        val usageArray = JSONArray(usageJson)
        val featureUsage = mutableMapOf<String, Int>()
        
        for (i in 0 until usageArray.length()) {
            val obj = usageArray.getJSONObject(i)
            featureUsage[obj.getString("name")] = obj.getInt("count")
        }
        
        val quranTime = prefs.getInt(KEY_QRAN_READ_TIME, 0)
        val quranSessions = prefs.getInt("quran_sessions", 1)
        val avgQuranTime = if (quranSessions > 0) quranTime.toFloat() / quranSessions else 0f
        
        val prayerTime = prefs.getInt(KEY_PRAYER_VIEW_TIME, 0)
        val avgPrayerTime = prayerTime.toFloat() / maxOf(1, prefs.getInt(KEY_TODAY_OPENS, 1))

        return AppAnalytics(
            totalOpens = prefs.getInt(KEY_TOTAL_OPENS, 0),
            dailyActiveUsers = prefs.getInt(KEY_TODAY_OPENS, 0),
            featureUsage = featureUsage,
            averageQuranReadingMinutes = avgQuranTime,
            averagePrayerSessionMinutes = avgPrayerTime
        )
    }

    fun getMostUsedFeatures(limit: Int = 5): List<FeatureUsage> {
        val usageJson = prefs.getString(KEY_FEATURE_USAGE, "[]") ?: "[]"
        val usageArray = JSONArray(usageJson)
        val features = mutableListOf<FeatureUsage>()
        
        for (i in 0 until usageArray.length()) {
            val obj = usageArray.getJSONObject(i)
            features.add(
                FeatureUsage(
                    featureName = obj.getString("name"),
                    usageCount = obj.getInt("count"),
                    lastUsed = obj.getLong("lastUsed")
                )
            )
        }
        
        return features.sortedByDescending { it.usageCount }.take(limit)
    }

    fun getWeeklyActivity(): List<Pair<String, Int>> {
        val result = mutableListOf<Pair<String, Int>>()
        val calendar = Calendar.getInstance()
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val day = dateFormat.format(calendar.time)
            
            val dayOpens = if (prefs.getString(KEY_LAST_OPEN_DATE, "") == day) {
                prefs.getInt(KEY_TODAY_OPENS, 0)
            } else {
                0
            }
            
            result.add(day to dayOpens)
        }
        
        return result
    }

    fun resetAnalytics() {
        prefs.edit().clear().apply()
    }
}
