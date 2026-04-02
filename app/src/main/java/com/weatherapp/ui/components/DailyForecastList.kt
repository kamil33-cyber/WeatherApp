package com.weatherapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weatherapp.data.model.DailyForecast
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DailyForecastList(
    dailyForecast: DailyForecast?,
    selectedDateIndex: Int,
    onDateSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (dailyForecast?.time == null) return

    val times = dailyForecast.time!!
    val minTemps = dailyForecast.temperature_2m_min
    val maxTemps = dailyForecast.temperature_2m_max
    val codes = dailyForecast.weather_code
    val precipProbs = dailyForecast.precipitation_probability_max

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(minOf(10, times.size)) { i ->
            val isSelected = i == selectedDateIndex
            
            DailyItemCard(
                dateString = times[i],
                minTemp = minTemps?.getOrNull(i) ?: 0.0,
                maxTemp = maxTemps?.getOrNull(i) ?: 0.0,
                weatherCode = codes?.getOrNull(i) ?: 0,
                precipProb = precipProbs?.getOrNull(i) ?: 0,
                isSelected = isSelected,
                onClick = { onDateSelected(i) }
            )
        }
    }
}

@Composable
private fun DailyItemCard(
    dateString: String,
    minTemp: Double,
    maxTemp: Double,
    weatherCode: Int,
    precipProb: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dayName = try {
        val date = LocalDate.parse(dateString)
        val today = LocalDate.now()
        when (date) {
            today -> "Bugün"
            today.plusDays(1) -> "Yarın"
            else -> {
                 date.format(DateTimeFormatter.ofPattern("EEE", Locale("tr")))
            }
        }
    } catch (e: Exception) {
        dateString.takeLast(5)
    }

    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    }
    
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .width(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = backgroundColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
            
            val dateFormatted = try {
                 val date = java.time.LocalDate.parse(dateString)
                 date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"))
            } catch (e: Exception) { "" }
            
            if (dateFormatted.isNotEmpty()) {
                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = contentColor.copy(alpha = 0.8f)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = getWeatherIcon(weatherCode, true),
                style = MaterialTheme.typography.titleMedium
            )

            // Yağış yüzdesi (Google Hava Durumu stili - %10'dan az ise gösterme)
            if (precipProb >= 10) {
                Text(
                    text = "%$precipProb",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (isSelected) contentColor else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${maxTemp.roundToInt()}°",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${minTemp.roundToInt()}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}
