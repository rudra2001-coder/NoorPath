package com.rudra.noorpath.domain.models

data class PrayerQuality(
    val prayedOnTime: Boolean = false,
    val prayedLate: Boolean = false,
    val prayedInMosque: Boolean = false,
    val prayedWithJamaah: Boolean = false,
    val streak: Int = 0
)

data class DhikrReminder(
    val morningDhikr: Boolean = true,
    val eveningDhikr: Boolean = true,
    val afterPrayerDhikr: Boolean = true,
    val fridayDhikr: Boolean = true,
    val customDhikr: String = ""
)

data class QuranReadingProgress(
    val dailyAyahGoal: Int = 5,
    val weeklyPagesGoal: Int = 21,
    val khatamProgress: Float = 0.1f,
    val memorizedSurahs: List<Int> = emptyList(),
    val lastReadJuz: Int = 1,
    val readingStreak: Int = 0
)

data class IslamicEvent(
    val id: String,
    val title: String,
    val date: String,
    val type: EventType,
    val description: String
)

enum class EventType {
    RAMADAN,
    EID_AL_FITR,
    EID_AL_ADHA,
    HAJJ,
    ASHURA,
    OTHER
}

data class ZakatCalculation(
    val gold: Double = 0.0,
    val silver: Double = 0.0,
    val cash: Double = 0.0,
    val businessAssets: Double = 0.0,
    val crypto: Double = 0.0,
    val totalWealth: Double = 0.0,
    val zakatDue: Double = 0.0,
    val nisabThreshold: Double = 87.48 // Gold threshold for 2024
)

data class MosqueInfo(
    val id: String,
    val name: String,
    val address: String,
    val distance: Double,
    val prayerTimes: PrayerTimes,
    val rating: Float = 0.0f,
    val imageUrl: String? = null
)

data class HalalHabit(
    val name: String,
    val description: String,
    val targetDays: Int,
    val currentStreak: Int,
    val lastCompleted: String? = null,
    val category: HabitCategory
)

enum class HabitCategory {
    PRAYER,
    QURAN_READING,
    CHARITY,
    FASTING,
    DHIKR,
    OTHER
}
