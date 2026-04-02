package com.weatherapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import com.weatherapp.data.model.HourlyForecast
import com.weatherapp.data.model.CurrentWeather
import com.weatherapp.data.model.DailyForecast
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.font.FontWeight
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun HourlyForecastRow(
    hourlyForecast: HourlyForecast?,
    currentWeather: CurrentWeather? = null,
    dailyForecast: DailyForecast? = null,
    selectedDateIndex: Int,
    modifier: Modifier = Modifier
) {
    if (hourlyForecast?.time == null) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(vertical = 12.dp)
    ) {
        // Display top box for the selected day
        val topBoxTemp: Int?
        val topBoxCode: Int?
        var topBoxDesc = ""
        var extraInfo = ""

        if (selectedDateIndex == 0 && currentWeather != null) {
            topBoxTemp = currentWeather.temperature_2m?.roundToInt()
            topBoxCode = currentWeather.weather_code
            topBoxDesc = getWeatherDescription(topBoxCode ?: 0)
            val feelsLike = currentWeather.apparent_temperature?.roundToInt() ?: 0
            extraInfo = "Hissedilen: $feelsLike°"
        } else if (selectedDateIndex > 0 && dailyForecast?.time != null) {
            val maxTemps = dailyForecast.temperature_2m_max
            val codes = dailyForecast.weather_code
            val minTemps = dailyForecast.temperature_2m_min

            topBoxTemp = maxTemps?.getOrNull(selectedDateIndex)?.roundToInt()
            topBoxCode = codes?.getOrNull(selectedDateIndex)
            topBoxDesc = getWeatherDescription(topBoxCode ?: 0)
            
            val minT = minTemps?.getOrNull(selectedDateIndex)?.roundToInt() ?: "--"
            extraInfo = "En Düşük: $minT°"
        } else {
            topBoxTemp = null
            topBoxCode = null
        }

        val dateString = if (selectedDateIndex == 0 && currentWeather != null) {
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("d MMMM", java.util.Locale("tr")))
        } else if (selectedDateIndex > 0 && dailyForecast?.time != null) {
            val dateStr = dailyForecast.time.getOrNull(selectedDateIndex)
            if (dateStr != null) {
                try {
                    java.time.LocalDate.parse(dateStr).format(DateTimeFormatter.ofPattern("d MMMM", java.util.Locale("tr")))
                } catch(e: Exception) { "" }
            } else ""
        } else ""

        if (topBoxTemp != null && topBoxCode != null) {
            val isDay = true // Assume daytime for daily summaries for icon simplicity unless we want more complex logic
            
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            ) {
                // Sol üst: sıcaklık ve hava durumu simgesi
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Text(
                        text = "$topBoxTemp°",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = getWeatherIcon(topBoxCode, isDay),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                if (dateString.isNotEmpty()) {
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Sağ taraf: havanın durumu ve ek bilgi (hissedilen veya min sıcaklık)
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Text(
                        text = topBoxDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = extraInfo,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val times = hourlyForecast.time ?: emptyList()
            val temps = hourlyForecast.temperature_2m ?: emptyList()
            val codes = hourlyForecast.weather_code ?: emptyList()
            val precipProbs = hourlyForecast.precipitation_probability ?: emptyList()
            
            if (times.isEmpty()) return@LazyRow

            // Step 1: Find the first hour of the currently selected day
            val todayStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val firstIndexOfToday = times.indexOfFirst { it.startsWith(todayStr) }
            val baseIndex = if (firstIndexOfToday != -1) firstIndexOfToday else 0

            // The absolute starting index for the selected Day (each day has 24 hours)
            val selectedDayStartIndex = baseIndex + (selectedDateIndex * 24)

            // Step 2: Determine where to start cutting the 24 hours
            val startIndex = if (selectedDateIndex == 0) {
                // If it's today, find the CURRENT hour
                val currentHour = LocalDateTime.now().hour
                val currentHourStr = String.format("%02d:00", currentHour) // Ex: "15:00"
                
                // Find index matching today and current hour roughly
                val indexStartingNow = times.indexOfFirst { 
                     it.startsWith(todayStr) && it.contains("T$currentHourStr")
                }
                if (indexStartingNow != -1) indexStartingNow else selectedDayStartIndex
            } else {
                // If it's another day, start exactly at 00:00 of that day
                selectedDayStartIndex
            }

            // Step 3: Draw the next 24 items
            val maxItems = 24
            val validStartIndex = maxOf(0, minOf(startIndex, times.size - 1))
            val itemsToDraw = minOf(maxItems, times.size - validStartIndex)

            items(itemsToDraw) { offset ->
                val actualIndex = validStartIndex + offset
                
                // Determine Day / Night roughly based on hour
                val hour = try {
                    LocalDateTime.parse(times[actualIndex], DateTimeFormatter.ISO_LOCAL_DATE_TIME).hour
                } catch (e: Exception) { 12 }
                val isDaytime = hour in 6..18
                
                HourlyItem(
                    timeString = times[actualIndex],
                    temperature = temps.getOrNull(actualIndex) ?: 0.0,
                    weatherCode = codes.getOrNull(actualIndex) ?: 0,
                    isDay = isDaytime,
                    precipitationProb = precipProbs.getOrNull(actualIndex) ?: 0
                )
            }
        }
    }
}

@Composable
private fun HourlyItem(
    timeString: String,
    temperature: Double,
    weatherCode: Int,
    isDay: Boolean,
    precipitationProb: Int,
    modifier: Modifier = Modifier
) {
    val time = try {
        val parsed = LocalDateTime.parse(timeString, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        parsed.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        timeString.takeLast(5)
    }

    Column(
        modifier = modifier.width(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = time,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = getWeatherIcon(weatherCode, isDay),
            style = MaterialTheme.typography.titleMedium
        )

        // Google Hava Durumu tarzı yağış yüzdesi (Eğer %10'dan az ise gösterme)
        if (precipitationProb >= 10) {
            Text(
                text = "%$precipitationProb",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        } else {
            Spacer(modifier = Modifier.height(14.dp)) // Alanı koru
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${temperature.roundToInt()}°",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
