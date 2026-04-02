package com.weatherapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherapp.data.model.CurrentWeather
import kotlin.math.roundToInt

@Composable
fun CurrentWeatherCard(
    cityName: String,
    currentWeather: CurrentWeather?,
    modifier: Modifier = Modifier
) {
    if (currentWeather == null) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // City Name moved to TopAppBar

        val weatherCode = currentWeather.weather_code ?: 0
        val isDay = currentWeather.is_day == 1
        val weatherDesc = getWeatherDescription(weatherCode)
        
        Text(
            text = "${currentWeather.temperature_2m?.roundToInt() ?: "--"}°",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 56.sp,
                fontWeight = FontWeight.Light
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = weatherDesc,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Hissedilen: ${currentWeather.apparent_temperature?.roundToInt() ?: "--"}°",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
    }
}

fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "Açık"
        1, 2, 3 -> "Parçalı Bulutlu"
        45, 48 -> "Sisli"
        51, 53, 55 -> "Çisenti"
        56, 57 -> "Dondurucu Çisenti"
        61, 63, 65 -> "Yağmurlu"
        66, 67 -> "Dondurucu Yağmur"
        71, 73, 75 -> "Kar Yağışlı"
        77 -> "Kar Taneleri"
        80, 81, 82 -> "Sağanak Yağış"
        85, 86 -> "Kar Sağanağı"
        95 -> "Gök Gürültülü Fırtına"
        96, 99 -> "Dolu Fırtınası"
        else -> "Bilinmiyor"
    }
}

fun getWeatherIcon(code: Int, isDay: Boolean): String {
    return when (code) {
        0 -> if (isDay) "☀️" else "🌙"
        1, 2, 3 -> if (isDay) "⛅" else "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 56, 57 -> "🌧️"
        61, 63, 65, 66, 67 -> "🌧️"
        71, 73, 75, 77 -> "❄️"
        80, 81, 82 -> "🌦️"
        85, 86 -> "❄️"
        95, 96, 99 -> "⛈️"
        else -> if (isDay) "☀️" else "🌙"
    }
}
