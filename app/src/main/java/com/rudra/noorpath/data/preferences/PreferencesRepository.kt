package com.rudra.noorpath.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noorpath_preferences")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        private val CALCULATION_METHOD = intPreferencesKey("calculation_method")
        private val LATITUDE = doublePreferencesKey("latitude")
        private val LONGITUDE = doublePreferencesKey("longitude")
        private val LOCATION_NAME = stringPreferencesKey("location_name")
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        private val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        private val CUSTOM_ADHAN_SOUND = stringPreferencesKey("custom_adhan_sound")
        private val SILENT_MODE = booleanPreferencesKey("silent_mode")
        private val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        private val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        private val DHIKR_COUNT = intPreferencesKey("dhikr_count")
        private val PRAYER_STREAK = intPreferencesKey("prayer_streak")
        // Manual prayer time settings
        private val USE_MANUAL_TIMES = booleanPreferencesKey("use_manual_times")
        private val MANUAL_FAJR = stringPreferencesKey("manual_fajr")
        private val MANUAL_SUNRISE = stringPreferencesKey("manual_sunrise")
        private val MANUAL_DHUHR = stringPreferencesKey("manual_dhuhr")
        private val MANUAL_ASR = stringPreferencesKey("manual_asr")
        private val MANUAL_MAGHRIB = stringPreferencesKey("manual_maghrib")
        private val MANUAL_ISHA = stringPreferencesKey("manual_isha")
    }

    val calculationMethod: Flow<Int> = dataStore.data.map { it[CALCULATION_METHOD] ?: 2 }
    val latitude: Flow<Double> = dataStore.data.map { it[LATITUDE] ?: 0.0 }
    val longitude: Flow<Double> = dataStore.data.map { it[LONGITUDE] ?: 0.0 }
    val locationName: Flow<String> = dataStore.data.map { it[LOCATION_NAME] ?: "" }
    val darkMode: Flow<Boolean> = dataStore.data.map { it[DARK_MODE] ?: false }
    val notificationsEnabled: Flow<Boolean> = dataStore.data.map { it[NOTIFICATIONS_ENABLED] ?: true }
    val reminderEnabled: Flow<Boolean> = dataStore.data.map { it[REMINDER_ENABLED] ?: true }
    val vibrationEnabled: Flow<Boolean> = dataStore.data.map { it[VIBRATION_ENABLED] ?: true }
    val customAdhanSound: Flow<String> = dataStore.data.map { it[CUSTOM_ADHAN_SOUND] ?: "" }
    val silentMode: Flow<Boolean> = dataStore.data.map { it[SILENT_MODE] ?: false }
    val lastReadSurah: Flow<Int> = dataStore.data.map { it[LAST_READ_SURAH] ?: 1 }
    val lastReadAyah: Flow<Int> = dataStore.data.map { it[LAST_READ_AYAH] ?: 1 }
    val dhikrCount: Flow<Int> = dataStore.data.map { it[DHIKR_COUNT] ?: 0 }
    val prayerStreak: Flow<Int> = dataStore.data.map { it[PRAYER_STREAK] ?: 0 }
    
    // Manual prayer time preferences
    val useManualPrayerTimes: Flow<Boolean> = dataStore.data.map { it[USE_MANUAL_TIMES] ?: false }
    val manualFajrTime: Flow<String?> = dataStore.data.map { it[MANUAL_FAJR] }
    val manualSunriseTime: Flow<String?> = dataStore.data.map { it[MANUAL_SUNRISE] }
    val manualDhuhrTime: Flow<String?> = dataStore.data.map { it[MANUAL_DHUHR] }
    val manualAsrTime: Flow<String?> = dataStore.data.map { it[MANUAL_ASR] }
    val manualMaghribTime: Flow<String?> = dataStore.data.map { it[MANUAL_MAGHRIB] }
    val manualIshaTime: Flow<String?> = dataStore.data.map { it[MANUAL_ISHA] }

    suspend fun getSavedLocation(): Pair<Double, Double> {
        return Pair(
            dataStore.data.first()[LATITUDE] ?: 0.0,
            dataStore.data.first()[LONGITUDE] ?: 0.0
        )
    }

    suspend fun getCalculationMethod(): Int {
        return dataStore.data.first()[CALCULATION_METHOD] ?: 2
    }

    suspend fun getPrayerNotificationsEnabled(): Boolean {
        return dataStore.data.first()[NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun setCalculationMethod(method: Int) {
        dataStore.edit { it[CALCULATION_METHOD] = method }
    }

    suspend fun setLocation(lat: Double, lng: Double, name: String) {
        dataStore.edit {
            it[LATITUDE] = lat
            it[LONGITUDE] = lng
            it[LOCATION_NAME] = name
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[REMINDER_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[VIBRATION_ENABLED] = enabled }
    }

    suspend fun setCustomAdhanSound(soundPath: String) {
        dataStore.edit { it[CUSTOM_ADHAN_SOUND] = soundPath }
    }

    suspend fun setSilentMode(enabled: Boolean) {
        dataStore.edit { it[SILENT_MODE] = enabled }
    }

    suspend fun setLastReadPosition(surahId: Int, ayahId: Int) {
        dataStore.edit {
            it[LAST_READ_SURAH] = surahId
            it[LAST_READ_AYAH] = ayahId
        }
    }

    suspend fun incrementDhikrCount() {
        dataStore.edit { prefs ->
            val current = prefs[DHIKR_COUNT] ?: 0
            prefs[DHIKR_COUNT] = current + 1
        }
    }

    suspend fun resetDhikrCount() {
        dataStore.edit { it[DHIKR_COUNT] = 0 }
    }

    suspend fun updatePrayerStreak(streak: Int) {
        dataStore.edit { it[PRAYER_STREAK] = streak }
    }

    // Manual prayer time setters
    suspend fun setUseManualTimes(useManual: Boolean) {
        dataStore.edit { it[USE_MANUAL_TIMES] = useManual }
    }

    suspend fun setManualFajrTime(time: String) {
        dataStore.edit { it[MANUAL_FAJR] = time }
    }

    suspend fun setManualSunriseTime(time: String) {
        dataStore.edit { it[MANUAL_SUNRISE] = time }
    }

    suspend fun setManualDhuhrTime(time: String) {
        dataStore.edit { it[MANUAL_DHUHR] = time }
    }

    suspend fun setManualAsrTime(time: String) {
        dataStore.edit { it[MANUAL_ASR] = time }
    }

    suspend fun setManualMaghribTime(time: String) {
        dataStore.edit { it[MANUAL_MAGHRIB] = time }
    }

    suspend fun setManualIshaTime(time: String) {
        dataStore.edit { it[MANUAL_ISHA] = time }
    }

    // Save all manual times at once
    suspend fun setAllManualTimes(
        fajr: String,
        sunrise: String,
        dhuhr: String,
        asr: String,
        maghrib: String,
        isha: String
    ) {
        dataStore.edit {
            it[USE_MANUAL_TIMES] = true
            it[MANUAL_FAJR] = fajr
            it[MANUAL_SUNRISE] = sunrise
            it[MANUAL_DHUHR] = dhuhr
            it[MANUAL_ASR] = asr
            it[MANUAL_MAGHRIB] = maghrib
            it[MANUAL_ISHA] = isha
        }
    }
}
