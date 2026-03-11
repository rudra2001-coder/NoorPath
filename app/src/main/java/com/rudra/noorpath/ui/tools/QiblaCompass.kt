package com.rudra.noorpath.ui.tools

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.rudra.noorpath.data.preferences.PreferencesRepository
import com.rudra.noorpath.di.ServiceLocator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.math.*

data class QiblaUiState(
    val qiblaDirection: Float = 0f,
    val compassBearing: Float = 0f,
    val currentLocation: String = "Getting location...",
    val isLoading: Boolean = true,
    val hasLocationPermission: Boolean = false,
    val isCalibrating: Boolean = false
)

@HiltViewModel
class QiblaViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: PreferencesRepository
) : ViewModel(), SensorEventListener {

    private val _uiState = mutableStateOf(QiblaUiState())
    val uiState: State<QiblaUiState> = _uiState

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private var gravity: FloatArray? = null
    private var geomagnetic: FloatArray? = null
    
    private var previousBearing = 0f
    private var smoothedBearing = 0f
    private val smoothingFactor = 0.1f

    private var userLatitude = 0.0
    private var userLongitude = 0.0

    companion object {
        private val KAABA_LATITUDE = 21.4225
        private val KAABA_LONGITUDE = 39.8262
    }

    init {
        startSensors()
        loadLocation()
    }

    private fun startSensors() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun loadLocation() {
        viewModelScope.launch {
            try {
                val location = getCurrentLocation()
                if (location != null) {
                    userLatitude = location.latitude
                    userLongitude = location.longitude
                    _uiState.value = _uiState.value.copy(
                        currentLocation = "Lat: ${String.format("%.4f", userLatitude)}, Lon: ${String.format("%.4f", userLongitude)}",
                        hasLocationPermission = true
                    )
                    calculateQiblaDirection()
                } else {
                    useDefaultLocation()
                }
            } catch (e: Exception) {
                useDefaultLocation()
            }
        }
    }

    private fun useDefaultLocation() {
        viewModelScope.launch {
            preferencesRepository.latitude.collect { lat ->
                preferencesRepository.longitude.collect { lng ->
                    if (lat != 0.0 && lng != 0.0) {
                        userLatitude = lat
                        userLongitude = lng
                        calculateQiblaDirection()
                    } else {
                        userLatitude = 40.7128
                        userLongitude = -74.0060
                        _uiState.value = _uiState.value.copy(
                            currentLocation = "Default: New York, USA",
                            isLoading = false
                        )
                        calculateQiblaDirection()
                    }
                }
            }
        }
    }

    private suspend fun getCurrentLocation(): android.location.Location? {
        return try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationToken = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).await()
        } catch (e: SecurityException) {
            null
        }
    }

    private fun calculateQiblaDirection() {
        val latDistance = Math.toRadians(KAABA_LATITUDE - userLatitude)
        val lngDistance = Math.toRadians(KAABA_LONGITUDE - userLongitude)
        
        val userLatRad = Math.toRadians(userLatitude)
        val kaabaLatRad = Math.toRadians(KAABA_LATITUDE)
        
        val x = sin(lngDistance) * cos(kaabaLatRad)
        val y = cos(userLatRad) * sin(kaabaLatRad) - sin(userLatRad) * cos(kaabaLatRad) * cos(lngDistance)
        
        val qiblaAngle = Math.toDegrees(atan2(x, y))
        val normalizedQibla = ((qiblaAngle + 360) % 360).toFloat()
        
        _uiState.value = _uiState.value.copy(
            qiblaDirection = normalizedQibla,
            isLoading = false
        )
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> gravity = event.values.clone()
            Sensor.TYPE_MAGNETIC_FIELD -> geomagnetic = event.values.clone()
        }

        val gravityVals = gravity ?: return
        val geomagneticVals = geomagnetic ?: return

        val rotationMatrix = FloatArray(9)
        val inclinationMatrix = FloatArray(9)

        if (SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravityVals, geomagneticVals)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)

            var bearing = Math.toDegrees(orientation[0].toDouble()).toFloat()
            bearing = (bearing + 360) % 360

            if (previousBearing != 0f) {
                var delta = bearing - previousBearing
                if (delta > 180) delta -= 360
                if (delta < -180) delta += 360
                
                smoothedBearing = smoothedBearing + delta * smoothingFactor
                smoothedBearing = (smoothedBearing + 360) % 360
            } else {
                smoothedBearing = bearing
            }
            
            previousBearing = bearing

            _uiState.value = _uiState.value.copy(
                compassBearing = smoothedBearing
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        _uiState.value = _uiState.value.copy(
            isCalibrating = accuracy < SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        )
    }

    fun refreshLocation() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadLocation()
    }

    override fun onCleared() {
        super.onCleared()
        sensorManager.unregisterListener(this)
    }
}

@Composable
fun QiblaCompass(
    viewModel: QiblaViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val uiState by viewModel.uiState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Qibla Compass",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        if (uiState.isCalibrating) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = "Calibrating compass... Move device in figure-8 pattern",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Card(
            modifier = Modifier.size(280.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    CompassView(
                        qiblaDirection = uiState.qiblaDirection,
                        compassBearing = uiState.compassBearing
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.currentLocation,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Qibla: ${String.format("%.1f°", uiState.qiblaDirection)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Find the ${getDirectionName(uiState.qiblaDirection)} direction",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.refreshLocation() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refresh Location")
        }
    }
}

@Composable
private fun CompassView(
    qiblaDirection: Float,
    compassBearing: Float
) {
    val pointerColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(centerX, centerY) - 20.dp.toPx()

        drawCircle(
            color = backgroundColor,
            radius = radius,
            center = Offset(centerX, centerY)
        )

        val arrowLength = radius * 0.7f
        val angleRad = Math.toRadians((qiblaDirection - compassBearing - 90).toDouble())
        
        drawLine(
            color = pointerColor,
            start = Offset(centerX, centerY),
            end = Offset(
                centerX + cos(angleRad).toFloat() * arrowLength,
                centerY + sin(angleRad).toFloat() * arrowLength
            ),
            strokeWidth = 8.dp.toPx()
        )

        drawCircle(
            color = pointerColor,
            radius = 12.dp.toPx(),
            center = Offset(centerX, centerY)
        )
        
        for (i in 0 until 360 step 30) {
            val tickAngle = Math.toRadians((i - compassBearing).toDouble())
            val innerRadius = radius - 15.dp.toPx()
            val outerRadius = radius - 5.dp.toPx()
            
            drawLine(
                color = Color.Gray,
                start = Offset(
                    centerX + cos(tickAngle).toFloat() * innerRadius,
                    centerY + sin(tickAngle).toFloat() * innerRadius
                ),
                end = Offset(
                    centerX + cos(tickAngle).toFloat() * outerRadius,
                    centerY + sin(tickAngle).toFloat() * outerRadius
                ),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

private fun getDirectionName(angle: Float): String {
    val normalizedAngle = (angle + 360) % 360
    return when {
        normalizedAngle >= 337.5 || normalizedAngle < 22.5 -> "North"
        normalizedAngle in 22.5..67.5 -> "Northeast"
        normalizedAngle in 67.5..112.5 -> "East"
        normalizedAngle in 112.5..157.5 -> "Southeast"
        normalizedAngle in 157.5..202.5 -> "South"
        normalizedAngle in 202.5..247.5 -> "Southwest"
        normalizedAngle in 247.5..292.5 -> "West"
        normalizedAngle in 292.5..337.5 -> "Northwest"
        else -> "Unknown"
    }
}
