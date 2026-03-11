package com.rudra.noorpath.ui.prayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rudra.noorpath.data.preferences.PreferencesRepository
import com.rudra.noorpath.data.repository.PrayerLogRepository
import com.rudra.noorpath.domain.models.PrayerLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PrayerTimeDisplay(
    val name: String,
    val time: String,
    val isCompleted: Boolean
)

data class PrayerUiState(
    val locationName: String = "",
    val date: String = "",
    val prayerTimes: List<PrayerTimeDisplay> = emptyList(),
    val streak: Int = 0,
    val isLoading: Boolean = true
)

class PrayerViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val prayerLogRepository: PrayerLogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrayerUiState())
    val uiState: StateFlow<PrayerUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val today = dateFormat.format(Date())
            val displayDate = displayDateFormat.format(Date())
            val locationName = preferencesRepository.locationName.first()
            val streak = preferencesRepository.prayerStreak.first()

            val prayerLog = prayerLogRepository.getPrayerLogByDate(today)

            val prayerTimes = listOf(
                PrayerTimeDisplay("Fajr", "05:15", prayerLog?.fajr ?: false),
                PrayerTimeDisplay("Sunrise", "06:30", false),
                PrayerTimeDisplay("Dhuhr", "12:30", prayerLog?.dhuhr ?: false),
                PrayerTimeDisplay("Asr", "15:45", prayerLog?.asr ?: false),
                PrayerTimeDisplay("Maghrib", "18:15", prayerLog?.maghrib ?: false),
                PrayerTimeDisplay("Isha", "19:45", prayerLog?.isha ?: false)
            )

            _uiState.value = PrayerUiState(
                locationName = locationName,
                date = displayDate,
                prayerTimes = prayerTimes,
                streak = streak,
                isLoading = false
            )
        }
    }

    fun togglePrayer(prayerName: String) {
        viewModelScope.launch {
            val today = dateFormat.format(Date())
            val currentLog = prayerLogRepository.getPrayerLogByDate(today) ?: PrayerLog(date = today)

            val updatedLog = when (prayerName) {
                "Fajr" -> currentLog.copy(fajr = !currentLog.fajr)
                "Dhuhr" -> currentLog.copy(dhuhr = !currentLog.dhuhr)
                "Asr" -> currentLog.copy(asr = !currentLog.asr)
                "Maghrib" -> currentLog.copy(maghrib = !currentLog.maghrib)
                "Isha" -> currentLog.copy(isha = !currentLog.isha)
                else -> currentLog
            }

            prayerLogRepository.savePrayerLog(updatedLog)
            loadData()
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val prayerLogRepository: PrayerLogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrayerViewModel(preferencesRepository, prayerLogRepository) as T
        }
    }
}
