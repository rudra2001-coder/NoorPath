package com.rudra.noorpath.mosque

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.rudra.noorpath.data.dao.MosqueCacheDao
import com.rudra.noorpath.data.database.NoorPathDatabase
import com.rudra.noorpath.data.database.entity.MosqueCacheEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

data class Mosque(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distance: Float? = null,
    val prayerTimes: PrayerSchedule? = null,
    val facilities: List<String> = emptyList(),
    val rating: Float? = null
)

data class PrayerSchedule(
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
)

@Singleton
class MosqueFinder @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val database = NoorPathDatabase.getDatabase(context)
    private val mosqueCacheDao = database.mosqueCacheDao()

    companion object {
        private const val OVERPASS_URL = "https://overpass-api.de/api/interpreter"
        private const val CACHE_VALIDITY_HOURS = 24
        private const val CACHE_VALIDITY_MS = CACHE_VALIDITY_HOURS * 60 * 60 * 1000L
        
        val KAABA_COORDINATES = Pair(21.4225, 39.8262)
    }

    suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermission()) return null
        return try {
            val cancellationToken = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).await()
        } catch (e: SecurityException) {
            null
        }
    }

    suspend fun getNearbyMosques(
        radiusKm: Double = 10.0,
        forceRefresh: Boolean = false
    ): Result<List<Mosque>> = withContext(Dispatchers.IO) {
        try {
            if (!forceRefresh) {
                val cachedMosques = getCachedMosques()
                if (cachedMosques.isNotEmpty()) {
                    val currentLocation = getCurrentLocation()
                    return@withContext Result.success(
                        cachedMosques.map { mosque ->
                            val updatedMosque = currentLocation?.let {
                                mosque.copy(distance = calculateDistance(it, mosque.latitude, mosque.longitude))
                            } ?: mosque
                            updatedMosque
                        }.sortedBy { it.distance }
                    )
                }
            }

            val currentLocation = getCurrentLocation()
            val query = buildOverpassQuery(
                currentLocation?.latitude ?: 0.0,
                currentLocation?.longitude ?: 0.0,
                radiusKm
            )

            val response = fetchFromOverpass(query)
            val mosques = parseMosqueResponse(response, currentLocation)
            
            cacheMosques(mosques)

            Result.success(mosques.sortedBy { it.distance })
        } catch (e: Exception) {
            val cachedMosques = getCachedMosques()
            if (cachedMosques.isNotEmpty()) {
                Result.success(cachedMosques)
            } else {
                Result.success(getDefaultMosques())
            }
        }
    }

    private suspend fun getCachedMosques(): List<Mosque> {
        val cutoffTime = System.currentTimeMillis() - CACHE_VALIDITY_MS
        val cachedEntities = mosqueCacheDao.getRecentMosques(cutoffTime)
        
        return cachedEntities.map { entity ->
            Mosque(
                id = entity.id,
                name = entity.name,
                address = entity.address,
                latitude = entity.latitude,
                longitude = entity.longitude,
                facilities = entity.facilities.split(",").filter { it.isNotBlank() },
                rating = entity.rating
            )
        }
    }

    private suspend fun cacheMosques(mosques: List<Mosque>) {
        val entities = mosques.map { mosque ->
            MosqueCacheEntity(
                id = mosque.id,
                name = mosque.name,
                address = mosque.address,
                latitude = mosque.latitude,
                longitude = mosque.longitude,
                facilities = mosque.facilities.joinToString(","),
                rating = mosque.rating,
                lastUpdated = System.currentTimeMillis()
            )
        }
        mosqueCacheDao.insertAll(entities)
    }

    private fun buildOverpassQuery(lat: Double, lon: Double, radiusKm: Double): String {
        val radiusMeters = (radiusKm * 1000).toInt()
        return """
            [out:json][timeout:25];
            (
              node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
              way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
            );
            out center tags;
        """.trimIndent()
    }

    private fun fetchFromOverpass(query: String): String {
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val url = URL("$OVERPASS_URL?data=$encodedQuery")
        
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 30000
        connection.readTimeout = 30000
        
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    private fun parseMosqueResponse(response: String, currentLocation: Location?): List<Mosque> {
        val mosques = mutableListOf<Mosque>()
        
        try {
            val jsonObject = JSONObject(response)
            val elements = jsonObject.getJSONArray("elements")
            
            for (i in 0 until elements.length()) {
                val element = elements.getJSONObject(i)
                val tags = element.optJSONObject("tags") ?: continue
                
                val name = tags.optString("name") ?: 
                          tags.optString("name:en") ?: 
                          "Masjid"
                if (name.isBlank()) continue
                
                val lat: Double
                val lon: Double
                
                when (element.getString("type")) {
                    "node" -> {
                        lat = element.getDouble("lat")
                        lon = element.getDouble("lon")
                    }
                    "center" -> {
                        lat = element.getDouble("lat")
                        lon = element.getDouble("lon")
                    }
                    else -> continue
                }
                
                val address = buildAddress(tags)
                val facilities = extractFacilities(tags)
                
                val distance = currentLocation?.let {
                    calculateDistance(it, lat, lon)
                }
                
                mosques.add(
                    Mosque(
                        id = element.optString("id", "mosque_$i"),
                        name = name,
                        address = address,
                        latitude = lat,
                        longitude = lon,
                        distance = distance,
                        facilities = facilities
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        if (mosques.isEmpty()) {
            mosques.addAll(getDefaultMosques())
        }
        
        return mosques
    }

    private fun buildAddress(tags: JSONObject): String {
        val parts = mutableListOf<String>()
        
        tags.optString("addr:street").takeIf { it.isNotBlank() }?.let { parts.add(it) }
        tags.optString("addr:city").takeIf { it.isNotBlank() }?.let { parts.add(it) }
        tags.optString("addr:country").takeIf { it.isNotBlank() }?.let { parts.add(it) }
        
        return parts.joinToString(", ").ifBlank { "Address not available" }
    }

    private fun extractFacilities(tags: JSONObject): List<String> {
        val facilities = mutableListOf<String>()
        
        if (tags.has("amenity")) facilities.add("Prayer Hall")
        if (tags.has("wheelchair") && tags.getString("wheelchair") == "yes") {
            facilities.add("Wheelchair Access")
        }
        if (tags.has("internet_access")) facilities.add("WiFi")
        if (tags.has("parking") && tags.getString("parking") == "yes") {
            facilities.add("Parking")
        }
        
        return facilities
    }

    fun getDefaultMosques(): List<Mosque> {
        return listOf(
            Mosque(
                id = "haram",
                name = "Masjid al-Haram",
                address = "Mecca, Saudi Arabia",
                latitude = 21.3891,
                longitude = 39.8579,
                facilities = listOf("World's largest mosque", "Kaaba location", "Prayer halls", "WiFi", "Parking"),
                prayerTimes = PrayerSchedule("4:30 AM", "12:15 PM", "3:30 PM", "6:45 PM", "8:15 PM")
            ),
            Mosque(
                id = "nabawi",
                name = "Masjid an-Nabawi",
                address = "Medina, Saudi Arabia",
                latitude = 24.5241,
                longitude = 39.5696,
                facilities = listOf("Prayer Hall", "WiFi", "Parking", "Library"),
                prayerTimes = PrayerSchedule("4:45 AM", "12:30 PM", "3:45 PM", "7:00 PM", "8:30 PM")
            ),
            Mosque(
                id = "aqsa",
                name = "Al-Masjid al-Aqsa",
                address = "Jerusalem",
                latitude = 31.7761,
                longitude = 35.2358,
                facilities = listOf("Prayer Hall", "Domes"),
                prayerTimes = PrayerSchedule("5:00 AM", "12:00 PM", "3:00 PM", "6:30 PM", "7:45 PM")
            )
        )
    }

    suspend fun searchMosques(query: String): Result<List<Mosque>> {
        return if (query.isBlank()) {
            getNearbyMosques()
        } else {
            val mosques = getNearbyMosques().getOrNull() ?: emptyList()
            Result.success(
                mosques.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.address.contains(query, ignoreCase = true)
                }
            )
        }
    }

    fun calculateDistance(from: Location, toLat: Double, toLng: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(from.latitude, from.longitude, toLat, toLng, results)
        return results[0]
    }

    fun formatDistance(distanceMeters: Float): String {
        return when {
            distanceMeters < 1000 -> "${distanceMeters.toInt()}m away"
            else -> String.format("%.1f km away", distanceMeters / 1000)
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
}
