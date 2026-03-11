package com.rudra.noorpath.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rudra.noorpath.data.repository.HadithRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PrayerTimeItem(
    val name: String,
    val time: String,
    val isCompleted: Boolean
)

data class HomeUiState(
    val nextPrayer: String = "Maghrib",
    val countdown: String = "1h 20m",
    val prayerTimes: List<PrayerTimeItem> = emptyList(),
    val dailyHadith: String = "Loading...",
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val hadithRepository: HadithRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                val hadith = hadithRepository.getRandomHadith()
                val prayerTimes = listOf(
                    PrayerTimeItem("Fajr", "05:15", false),
                    PrayerTimeItem("Sunrise", "06:30", false),
                    PrayerTimeItem("Dhuhr", "12:30", false),
                    PrayerTimeItem("Asr", "15:45", false),
                    PrayerTimeItem("Maghrib", "18:15", false),
                    PrayerTimeItem("Isha", "19:45", false)
                )

                _uiState.value = HomeUiState(
                    nextPrayer = "Maghrib",
                    countdown = "1h 20m",
                    prayerTimes = prayerTimes,
                    dailyHadith = hadith?.hadithText ?: "Verily, those who have believed and done righteous deeds.",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    dailyHadith = "Verily, those who have believed and done righteous deeds.",
                    isLoading = false
                )
            }
        }
    }

    class Factory(private val hadithRepository: HadithRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(hadithRepository) as T
        }
    }
}
