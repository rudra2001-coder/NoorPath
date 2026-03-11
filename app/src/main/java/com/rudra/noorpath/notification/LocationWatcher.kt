package com.rudra.noorpath.notification

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.rudra.noorpath.data.preferences.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class LocationState(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Float = 0f,
    val lastUpdated: Long = 0,
    val isFromSavedLocation: Boolean = false
)

@Singleton
class LocationWatcher @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: PreferencesRepository
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _locationState = MutableStateFlow(LocationState())
    val locationState: StateFlow<LocationState> = _locationState.asStateFlow()

    private var locationCallback: LocationCallback? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var lastKnownLocation: Location? = null
    private var savedLatitude: Double = 0.0
    private var savedLongitude: Double = 0.0

    companion object {
        private const val LOCATION_UPDATE_INTERVAL = 30 * 60 * 1000L
        private const val FASTEST_LOCATION_INTERVAL = 15 * 60 * 1000L
        private const val MIN_DISTANCE_CHANGE = 20000f
    }

    init {
        loadSavedLocation()
    }

    private fun loadSavedLocation() {
        scope.launch {
            preferencesRepository.latitude.collect { lat ->
                preferencesRepository.longitude.collect { lng ->
                    savedLatitude = lat
                    savedLongitude = lng
                    if (lat != 0.0 && lng != 0.0) {
                        _locationState.value = LocationState(
                            latitude = lat,
                            longitude = lng,
                            isFromSavedLocation = true
                        )
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startWatching() {
        if (!hasLocationPermission()) return

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            LOCATION_UPDATE_INTERVAL
        ).apply {
            setMinUpdateIntervalMillis(FASTEST_LOCATION_INTERVAL)
            setWaitForAccurateLocation(false)
        }.build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    handleNewLocation(location)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    fun stopWatching() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
    }

    private fun handleNewLocation(location: Location) {
        val previousLocation = lastKnownLocation
        lastKnownLocation = location

        if (previousLocation != null) {
            val distance = FloatArray(1)
            Location.distanceBetween(
                previousLocation.latitude,
                previousLocation.longitude,
                location.latitude,
                location.longitude,
                distance
            )

            if (distance[0] > MIN_DISTANCE_CHANGE) {
                onLocationSignificantChange(location)
            }
        }

        _locationState.value = LocationState(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracy = location.accuracy,
            lastUpdated = System.currentTimeMillis(),
            isFromSavedLocation = false
        )

        saveCurrentLocation(location.latitude, location.longitude)
    }

    private fun onLocationSignificantChange(location: Location) {
        scope.launch {
            preferencesRepository.setLocation(
                location.latitude,
                location.longitude,
                "Current Location"
            )
            PrayerScheduleWorker.schedulePeriodicWork(context)
        }
    }

    private fun saveCurrentLocation(lat: Double, lng: Double) {
        scope.launch {
            preferencesRepository.setLocation(lat, lng, "Current Location")
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun getLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        
        return try {
            fusedLocationClient.lastLocation.await()
        } catch (e: SecurityException) {
            null
        }
    }

    fun getCurrentCoordinates(): Pair<Double, Double> {
        val state = _locationState.value
        return if (state.latitude != 0.0 && state.longitude != 0.0) {
            Pair(state.latitude, state.longitude)
        } else if (savedLatitude != 0.0 && savedLongitude != 0.0) {
            Pair(savedLatitude, savedLongitude)
        } else {
            Pair(40.7128, -74.0060)
        }
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}
