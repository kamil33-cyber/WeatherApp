package com.weatherapp.data.repository

import com.weatherapp.data.RetrofitClient
import com.weatherapp.data.model.WeatherResponse
import kotlinx.coroutines.delay
import java.io.IOException

class WeatherRepository {
    private val api = RetrofitClient.api
    
    // Simple in-memory cache for demonstration purposes.
    // In a real production app, Room Database would be better for persistent caching.
    private var cachedWeather: WeatherResponse? = null
    private var lastFetchTime: Long = 0

    companion object {
        private const val CACHE_DURATION = 15 * 60 * 1000 // 15 minutes
    }

    suspend fun getWeather(
        latitude: Double,
        longitude: Double,
        forceRefresh: Boolean = false
    ): Result<WeatherResponse> {
        val currentTime = System.currentTimeMillis()
        
        // Return cache if valid and not forced to refresh
        if (!forceRefresh && cachedWeather != null && (currentTime - lastFetchTime) < CACHE_DURATION) {
            return Result.success(cachedWeather!!)
        }

        return fetchWeatherWithRetry(latitude, longitude)
    }

    private suspend fun fetchWeatherWithRetry(
        latitude: Double,
        longitude: Double,
        maxRetries: Int = 2,
        initialDelay: Long = 500
    ): Result<WeatherResponse> {
        var currentDelay = initialDelay

        repeat(maxRetries - 1) { attempt ->
            try {
                val response = api.getWeatherData(latitude, longitude)
                cachedWeather = response
                lastFetchTime = System.currentTimeMillis()
                return Result.success(response)
            } catch (e: Exception) {
                // If it's the last attempt or not a network error, don't retry in the loop.
                if (e !is IOException) {
                   return Result.failure(e)
                }
                delay(currentDelay)
                currentDelay *= 2 // Exponential backoff
            }
        }

        return try {
            val response = api.getWeatherData(latitude, longitude)
            cachedWeather = response
            lastFetchTime = System.currentTimeMillis()
            Result.success(response)
        } catch (e: Exception) {
            // If we have a cache, fallback to it even if expired when network completely fails
             if (cachedWeather != null) {
                 Result.success(cachedWeather!!)
             } else {
                 Result.failure(Exception("Hava durumu verileri alınamadı: ${e.message}", e))
             }
        }
    }

    suspend fun searchLocations(query: String): Result<List<com.weatherapp.data.model.GeocodingLocation>> {
        return try {
            val results = RetrofitClient.nominatimApi.searchLocation(query)
            if (results.isNotEmpty()) {
                // Ensure distinct names for UI autocomplete (to prevent exact same strings stacking)
                val distinctResults = results.distinctBy { it.getFormattedLocationName() }
                Result.success(distinctResults)
            } else {
                Result.failure(Exception("Konum bulunamadı: $query"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Bağlantı hatası: ${e.message}", e))
        }
    }

    suspend fun getLocationName(lat: Double, lon: Double): Result<com.weatherapp.data.model.GeocodingLocation> {
        return try {
            val response = RetrofitClient.nominatimApi.reverseGeocode(lat, lon)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(Exception("Konum bilgisi alınamadı: ${e.message}", e))
        }
    }
}
