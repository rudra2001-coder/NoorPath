package com.rudra.noorpath.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.rudra.noorpath.data.preferences.PreferencesRepository
import com.rudra.noorpath.data.repository.HadithRepository
import com.rudra.noorpath.domain.CountdownInfo
import com.rudra.noorpath.domain.HijriDateInfo
import com.rudra.noorpath.domain.PrayerTimesManager
import com.rudra.noorpath.domain.PrayerTimesResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class PrayerTimeDisplay(
    val name: String,
    val time: String,
    val isCurrent: Boolean = false,
    val isNext: Boolean = false
)

data class HomeUiState(
    val currentPrayer: String = "Maghrib",
    val nextPrayer: String = "Isha",
    val countdown: String = "01:20",
    val totalSeconds: Int = 4800,
    val prayerTimes: List<PrayerTimeDisplay> = emptyList(),
    val hijriDate: String = "09 Muharram, 1444",
    val locationName: String = "Loading...",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val dailyHadith: String = "Loading...",
    val isLoading: Boolean = true,
    val isUsingManualTimes: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val hadithRepository: HadithRepository,
    private val preferencesRepository: PreferencesRepository,
    private val fusedLocationClient: FusedLocationProviderClient,
    private val prayerTimesManager: PrayerTimesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null

    // Default location (Sylhet, Bangladesh)
    private var defaultLatitude = 24.8949
    private var defaultLongitude = 91.8687

    init {
        loadData()
    }

    @SuppressLint("MissingPermission")
    private fun loadData() {
        viewModelScope.launch {
            try {
                // Get saved location first
                val savedLat = preferencesRepository.latitude.first()
                val savedLng = preferencesRepository.longitude.first()
                val savedLocationName = preferencesRepository.locationName.first()
                val useManualTimes = preferencesRepository.useManualPrayerTimes.first()

                // Try to get current location
                getCurrentLocation { lat, lng ->
                    viewModelScope.launch {
                        val actualLat = if (lat != null && lng != null) lat else savedLat
                        val actualLng = if (lat != null && lng != null) lng else savedLng
                        
                        // Save location if we got it
                        if (lat != null && lng != null) {
                            preferencesRepository.setLocation(lat, lng, savedLocationName)
                        }

                        loadPrayerData(
                            latitude = actualLat,
                            longitude = actualLng,
                            savedLocationName = savedLocationName,
                            useManualTimes = useManualTimes
                        )
                    }
                }
            } catch (e: Exception) {
                // Fallback to default location
                loadPrayerData(
                    latitude = defaultLatitude,
                    longitude = defaultLongitude,
                    savedLocationName = "Sylhet",
                    useManualTimes = false
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(onLocationReceived: (Double?, Double?) -> Unit) {
        try {
            val cancellationToken = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location: Location? ->
                if (location != null) {
                    onLocationReceived(location.latitude, location.longitude)
                } else {
                    onLocationReceived(null, null)
                }
            }.addOnFailureListener {
                onLocationReceived(null, null)
            }
        } catch (e: SecurityException) {
            onLocationReceived(null, null)
        }
    }

    private suspend fun loadPrayerData(
        latitude: Double,
        longitude: Double,
        savedLocationName: String,
        useManualTimes: Boolean
    ) {
        try {
            // Get daily hadith
            val hadith = hadithRepository.getRandomHadith()

            // Get prayer times
            val prayerTimes: PrayerTimesResult
            val countdown: CountdownInfo
            val hijriDate: HijriDateInfo

            if (useManualTimes) {
                prayerTimes = prayerTimesManager.getPrayerTimes(latitude, longitude)
                countdown = CountdownInfo(
                    currentPrayer = "Maghrib",
                    nextPrayer = "Isha",
                    countdown = calculateCountdown(prayerTimes),
                    totalSeconds = 4800
                )
            } else {
                prayerTimes = prayerTimesManager.getPrayerTimes(latitude, longitude)
                countdown = prayerTimesManager.getCountdownToNextPrayer(latitude, longitude)
            }

            hijriDate = prayerTimesManager.getHijriDate()

            // Determine current and next prayer
            val currentPrayer = countdown.currentPrayer
            val nextPrayer = countdown.nextPrayer

            // Create prayer times list with current/next indicators
            val prayerTimesList = listOf(
                PrayerTimeDisplay("Fajr", prayerTimes.fajr, currentPrayer == "Fajr", nextPrayer == "Fajr"),
                PrayerTimeDisplay("Sunrise", prayerTimes.sunrise, false, false),
                PrayerTimeDisplay("Dhuhr", prayerTimes.dhuhr, currentPrayer == "Dhuhr", nextPrayer == "Dhuhr"),
                PrayerTimeDisplay("Asr", prayerTimes.asr, currentPrayer == "Asr", nextPrayer == "Asr"),
                PrayerTimeDisplay("Maghrib", prayerTimes.maghrib, currentPrayer == "Maghrib", nextPrayer == "Maghrib"),
                PrayerTimeDisplay("Isha", prayerTimes.isha, currentPrayer == "Isha", nextPrayer == "Isha")
            )

            _uiState.value = HomeUiState(
                currentPrayer = countdown.currentPrayer,
                nextPrayer = countdown.nextPrayer,
                countdown = countdown.countdown,
                totalSeconds = countdown.totalSeconds,
                prayerTimes = prayerTimesList,
                hijriDate = "${hijriDate.day} ${hijriDate.monthArabic}, ${hijriDate.year}",
                locationName = savedLocationName.ifEmpty { "Sylhet" },
                latitude = latitude,
                longitude = longitude,
                dailyHadith = hadith?.hadithText ?: "Verily, those who have believed and done righteous deeds.",
                isLoading = false,
                isUsingManualTimes = useManualTimes
            )

            // Start countdown timer
            startCountdownTimer()

        } catch (e: Exception) {
            // Fallback to default values
            _uiState.value = HomeUiState(
                currentPrayer = "Maghrib",
                nextPrayer = "Isha",
                countdown = "01:20",
                prayerTimes = listOf(
                    PrayerTimeDisplay("Fajr", "04:06", false, false),
                    PrayerTimeDisplay("Sunrise", "05:26", false, false),
                    PrayerTimeDisplay("Dhuhr", "11:58", false, false),
                    PrayerTimeDisplay("Asr", "15:21", false, false),
                    PrayerTimeDisplay("Maghrib", "18:30", true, false),
                    PrayerTimeDisplay("Isha", "19:50", false, true)
                ),
                hijriDate = "09 Muharram, 1444",
                locationName = savedLocationName.ifEmpty { "Sylhet" },
                dailyHadith = "Verily, those who have believed and done righteous deeds.",
                isLoading = false,
                isUsingManualTimes = useManualTimes
            )

            startCountdownTimer()
        }
    }

    private fun calculateCountdown(prayerTimes: PrayerTimesResult): String {
        val now = java.util.Calendar.getInstance()
        val currentHour = now.get(java.util.Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(java.util.Calendar.MINUTE)
        val currentTimeInMinutes = currentHour * 60 + currentMinute

        val times = listOf(
            prayerTimes.fajr to 1,
            prayerTimes.sunrise to 2,
            prayerTimes.dhuhr to 3,
            prayerTimes.asr to 4,
            prayerTimes.maghrib to 5,
            prayerTimes.isha to 6
        )

        for ((time, _) in times) {
            val parts = time.split(":")
            val prayerMinutes = parts[0].toInt() * 60 + parts[1].toInt()
            if (prayerMinutes > currentTimeInMinutes) {
                val diff = prayerMinutes - currentTimeInMinutes
                val hours = diff / 60
                val minutes = diff % 60
                return String.format("%02d:%02d", hours, minutes)
            }
        }

        // After Isha, return Fajr tomorrow time
        return "12:00"
    }

    private fun startCountdownTimer() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (isActive) {
                delay(60000) // Update every minute
                refreshCountdown()
            }
        }
    }

    private suspend fun refreshCountdown() {
        val currentState = _uiState.value
        val latitude = currentState.latitude
        val longitude = currentState.longitude

        if (latitude == 0.0 && longitude == 0.0) return

        try {
            val countdown = prayerTimesManager.getCountdownToNextPrayer(latitude, longitude)

            _uiState.value = currentState.copy(
                currentPrayer = countdown.currentPrayer,
                nextPrayer = countdown.nextPrayer,
                countdown = countdown.countdown,
                totalSeconds = countdown.totalSeconds
            )
        } catch (e: Exception) {
            // Keep current state on error
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}
