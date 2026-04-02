package com.weatherapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
hava import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherapp.data.model.CurrentWeather
import com.weatherapp.data.model.HourlyForecast
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

enum class SelectedMetric {
    NONE, HUMIDITY, WIND, PRECIPITATION
}

@Composable
fun WeatherDetailGrid(
    currentWeather: CurrentWeather,
    hourlyForecast: HourlyForecast?,
    selectedDateIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    var selectedMetric by remember { mutableStateOf(SelectedMetric.NONE) }
    
    // Variables for the displayed metrics
    val displayHumidity: String
    val displayWind: String
    val displayWindDir: String
    val displayPrecipitation: String
    val displayPrecipProb: String?

    if (hourlyForecast?.time != null && selectedDateIndex > 0) {
        val times = hourlyForecast.time
        val todayStr = LocalDate.now().toString()
        val firstIndexOfToday = times.indexOfFirst { it.startsWith(todayStr) }
        val baseIndex = if (firstIndexOfToday != -1) firstIndexOfToday else 0

        val startIndex = baseIndex + (selectedDateIndex * 24)
        val endIndex = minOf(startIndex + 24, times.size)

        if (startIndex < times.size) {
            val dailyHumidities = hourlyForecast.relative_humidity_2m?.subList(startIndex, endIndex) ?: emptyList()
            val dailyWinds = hourlyForecast.wind_speed_10m?.subList(startIndex, endIndex) ?: emptyList()
            val dailyWindDirs = hourlyForecast.wind_direction_10m?.subList(startIndex, endIndex) ?: emptyList()
            val dailyPrecipitations = hourlyForecast.precipitation?.subList(startIndex, endIndex) ?: emptyList()
            val dailyPrecipProbs = hourlyForecast.precipitation_probability?.subList(startIndex, endIndex) ?: emptyList()

            // Calculate daily averages / max / sum
            val avgHumidity = if (dailyHumidities.isNotEmpty()) dailyHumidities.average().roundToInt() else 0
            
            // For wind we take max
            var maxWind = 0.0
            var dominateWindDir = 0
            if (dailyWinds.isNotEmpty()) {
                val maxWindIndex = dailyWinds.indices.maxByOrNull { dailyWinds[it] } ?: 0
                maxWind = dailyWinds[maxWindIndex]
                dominateWindDir = dailyWindDirs.getOrNull(maxWindIndex) ?: 0
            }
            
            val sumPrecipitation = if (dailyPrecipitations.isNotEmpty()) dailyPrecipitations.sum() else 0.0
            val maxPrecipProb = if (dailyPrecipProbs.isNotEmpty()) dailyPrecipProbs.maxOrNull() else 0

            displayHumidity = "$avgHumidity%"
            displayWind = "${maxWind.roundToInt()}\nkm/s"
            displayWindDir = getWindDirection(dominateWindDir)
            displayPrecipitation = String.format("%.1f\nmm", sumPrecipitation)
            displayPrecipProb = if ((maxPrecipProb ?: 0) >= 10) "%$maxPrecipProb ihtimal" else null
        } else {
            // Fallback if data is missing for that day
            displayHumidity = "--%"
            displayWind = "--\nkm/s"
            displayWindDir = "--"
            displayPrecipitation = "--\nmm"
            displayPrecipProb = null
        }
    } else {
        // Current day
        displayHumidity = "${currentWeather.relative_humidity_2m ?: 0}%"
        displayWind = "${currentWeather.wind_speed_10m ?: 0.0}\nkm/s"
        displayWindDir = getWindDirection(currentWeather.wind_direction_10m ?: 0)
        val precipitationInfo = currentWeather.precipitation ?: 0.0
        displayPrecipitation = String.format("%.1f\nmm", precipitationInfo)
        
        // Find current hour's precipitation probability if possible
        val currentHour = LocalDateTime.now().hour
        val todayStr = LocalDate.now().toString()
        val currentIndex = hourlyForecast?.time?.indexOfFirst { 
            it.startsWith(todayStr) && it.contains(String.format("T%02d:00", currentHour))
        } ?: -1
        
        val currentProb = if (currentIndex != -1) {
            hourlyForecast?.precipitation_probability?.getOrNull(currentIndex) ?: 0
        } else 0
        
        displayPrecipProb = if (currentProb >= 10) "%$currentProb ihtimal" else null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailItem(
                icon = Icons.Default.Waves,
                title = "Nem",
                value = displayHumidity,
                isSelected = selectedMetric == SelectedMetric.HUMIDITY,
                onClick = {
                    selectedMetric = if (selectedMetric == SelectedMetric.HUMIDITY) SelectedMetric.NONE else SelectedMetric.HUMIDITY
                },
                modifier = Modifier.weight(1f).height(90.dp)
            )
            DetailItem(
                icon = Icons.Default.Air,
                title = "Rüzgar",
                value = displayWind,
                subValue = displayWindDir,
                isSelected = selectedMetric == SelectedMetric.WIND,
                onClick = {
                    selectedMetric = if (selectedMetric == SelectedMetric.WIND) SelectedMetric.NONE else SelectedMetric.WIND
                },
                modifier = Modifier.weight(1f).height(90.dp)
            )
            DetailItem(
                icon = Icons.Default.WaterDrop,
                title = "Yağış",
                value = displayPrecipitation,
                subValue = displayPrecipProb,
                isSelected = selectedMetric == SelectedMetric.PRECIPITATION,
                onClick = {
                    selectedMetric = if (selectedMetric == SelectedMetric.PRECIPITATION) SelectedMetric.NONE else SelectedMetric.PRECIPITATION
                },
                modifier = Modifier.weight(1f).height(90.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(visible = selectedMetric != SelectedMetric.NONE) {
            InteractiveMetricRow(
                hourlyForecast = hourlyForecast,
                selectedMetric = selectedMetric,
                selectedDateIndex = selectedDateIndex
            )
        }
    }
}

@Composable
private fun InteractiveMetricRow(
    hourlyForecast: HourlyForecast?,
    selectedMetric: SelectedMetric,
    selectedDateIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    if (hourlyForecast?.time == null) return

    val times = hourlyForecast.time
    if (times.isEmpty()) return

    val todayStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    val firstIndexOfToday = times.indexOfFirst { it.startsWith(todayStr) }
    val baseIndex = if (firstIndexOfToday != -1) firstIndexOfToday else 0

    val selectedDayStartIndex = baseIndex + (selectedDateIndex * 24)

    val startIndex = if (selectedDateIndex == 0) {
        val currentHourStr = String.format("%02d:00", LocalDateTime.now().hour)
        val startIndexRaw = times.indexOfFirst {
            it.startsWith(todayStr) && it.contains("T$currentHourStr")
        }
        if (startIndexRaw != -1) startIndexRaw else selectedDayStartIndex
    } else {
        selectedDayStartIndex
    }

    val maxItems = 24
    val validStartIndex = maxOf(0, minOf(startIndex, times.size - 1))
    val itemsToDraw = minOf(maxItems, times.size - validStartIndex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(vertical = 12.dp)
    ) {
        val title = when (selectedMetric) {
            SelectedMetric.HUMIDITY -> "Saatlik Nem (%)"
            SelectedMetric.WIND -> "Saatlik Rüzgar (km/s)"
            SelectedMetric.PRECIPITATION -> "Saatlik Yağış İhtimali (%) ve Miktarı (mm)"
            SelectedMetric.NONE -> ""
        }
        
        val dateFormatted = try {
            val dateStr = times.getOrNull(validStartIndex) ?: ""
            if (dateStr.isNotEmpty()) {
                LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME).format(DateTimeFormatter.ofPattern("dd/MM"))
            } else ""
        } catch (e: Exception) { "" }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (dateFormatted.isNotEmpty()) {
                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val humidityList = hourlyForecast.relative_humidity_2m ?: emptyList()
            val windList = hourlyForecast.wind_speed_10m ?: emptyList()
            val precList = hourlyForecast.precipitation ?: emptyList()
            val probList = hourlyForecast.precipitation_probability ?: emptyList()
            
            items(itemsToDraw) { offset ->
                val actualIndex = validStartIndex + offset
                
                val timeString = times[actualIndex]
                val time = try {
                    val parsed = LocalDateTime.parse(timeString, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    parsed.format(DateTimeFormatter.ofPattern("HH:mm"))
                } catch (e: Exception) {
                    timeString.takeLast(5)
                }

                Column(
                    modifier = Modifier.width(54.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = time,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    when (selectedMetric) {
                        SelectedMetric.HUMIDITY -> {
                            Text(
                                text = "${humidityList.getOrNull(actualIndex) ?: 0}%",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        SelectedMetric.WIND -> {
                            Text(
                                text = "${windList.getOrNull(actualIndex)?.roundToInt() ?: 0}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        SelectedMetric.PRECIPITATION -> {
                            val prob = probList.getOrNull(actualIndex) ?: 0
                            val amount = precList.getOrNull(actualIndex) ?: 0.0
                            
                            if (prob >= 10) {
                                Text(
                                    text = "%$prob",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = String.format("%.1fmm", amount),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        SelectedMetric.NONE -> {}
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(
    icon: ImageVector,
    title: String,
    value: String,
    subValue: String? = null,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(12.dp)
    ) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subValue != null) {
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = if (title == "Yağış") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    fontWeight = if (title == "Yağış") FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

private fun getWindDirection(degree: Int): String {
    val directions = arrayOf("K", "KD", "D", "GD", "G", "GB", "B", "KB", "K")
    val index = Math.round((degree % 360) / 45.0).toInt()
    return directions[index]
}
