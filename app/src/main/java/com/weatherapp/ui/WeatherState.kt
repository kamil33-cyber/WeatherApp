package com.weatherapp.ui

import com.weatherapp.data.model.WeatherResponse

sealed interface WeatherState {
    data object Loading : WeatherState
    data class Success(
        val weatherData: WeatherResponse,
        val cityName: String, // Since Open-Meteo doesn't give city name easily, we store it separately based on search
        val isRefreshing: Boolean = false
    ) : WeatherState
    data class Error(val message: String) : WeatherState
}
