package com.weatherapp.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.weatherapp.data.model.WeatherResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Creates a DataStore instance at the top level so it's a singleton
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "weather_prefs")

class WeatherDataStore(private val context: Context) {
    private val gson = Gson()
    
    companion object {
        val WEATHER_DATA_KEY = stringPreferencesKey("cached_weather_data")
        val CITY_NAME_KEY = stringPreferencesKey("cached_city_name")
        val LATITUDE_KEY = stringPreferencesKey("cached_latitude")
        val LONGITUDE_KEY = stringPreferencesKey("cached_longitude")
    }

    suspend fun saveWeatherData(weatherResponse: WeatherResponse, cityName: String, lat: Double, lon: Double) {
        try {
            context.dataStore.edit { preferences ->
                val jsonString = gson.toJson(weatherResponse)
                preferences[WEATHER_DATA_KEY] = jsonString
                preferences[CITY_NAME_KEY] = cityName
                preferences[LATITUDE_KEY] = lat.toString()
                preferences[LONGITUDE_KEY] = lon.toString()
            }
        } catch (e: Exception) {
            // Silently ignore DataStore and JSON serialization exceptions to prevent crash
        }
    }

    val cachedWeatherFlow: Flow<CachedWeather?> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[WEATHER_DATA_KEY]
            val cityName = preferences[CITY_NAME_KEY] ?: "Istanbul"
            val latStr = preferences[LATITUDE_KEY]
            val lonStr = preferences[LONGITUDE_KEY]
            
            if (jsonString != null && latStr != null && lonStr != null) {
                try {
                    val weatherResponse = gson.fromJson(jsonString, WeatherResponse::class.java)
                    CachedWeather(weatherResponse, cityName, latStr.toDouble(), lonStr.toDouble())
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
        }
}

data class CachedWeather(
    val weatherData: WeatherResponse,
    val cityName: String,
    val lat: Double,
    val lon: Double
)
