package com.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    val elevation: Double? = null,
    @SerializedName("current") val current: CurrentWeather? = null,
    @SerializedName("hourly") val hourly: HourlyForecast? = null,
    @SerializedName("daily") val daily: DailyForecast? = null
)

data class CurrentWeather(
    val time: String? = null,
    val temperature_2m: Double? = null,
    val relative_humidity_2m: Int? = null,
    val apparent_temperature: Double? = null,
    val is_day: Int? = null,
    val precipitation: Double? = null,
    val weather_code: Int? = null,
    val cloud_cover: Int? = null,
    val pressure_msl: Double? = null,
    val surface_pressure: Double? = null,
    val wind_speed_10m: Double? = null,
    val wind_direction_10m: Int? = null
)

data class HourlyForecast(
    val time: List<String>? = null,
    val temperature_2m: List<Double>? = null,
    val relative_humidity_2m: List<Int>? = null,
    val apparent_temperature: List<Double>? = null,
    val precipitation_probability: List<Int>? = null,
    val precipitation: List<Double>? = null,
    val weather_code: List<Int>? = null,
    val wind_speed_10m: List<Double>? = null,
    val wind_direction_10m: List<Int>? = null,
    val visibility: List<Double>? = null,
    val uv_index: List<Double>? = null
)

data class DailyForecast(
    val time: List<String>? = null,
    val weather_code: List<Int>? = null,
    val temperature_2m_max: List<Double>? = null,
    val temperature_2m_min: List<Double>? = null,
    val sunrise: List<String>? = null,
    val sunset: List<String>? = null,
    val uv_index_max: List<Double>? = null,
    val precipitation_probability_max: List<Int>? = null
)
