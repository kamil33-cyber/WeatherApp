package com.weatherapp.utils

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

object LocationUtils {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Pair<Double, Double>? {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        return try {
            // Yazılım Mühendisi Optimizasyonu: Milisaniyelik açılış hızı için cihazın en son bilinen donanım konumunu çek
            val lastLocation = fusedLocationClient.lastLocation.await()
            if (lastLocation != null) {
                return Pair(lastLocation.latitude, lastLocation.longitude)
            }

            // Eğer lastLocation yoksa (cihaz yeni açılmışsa vb.), dengeli doğrulukla olabildiğince hızlı konum iste
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                CancellationTokenSource().token
            ).await()
            
            if (location != null) {
                Pair(location.latitude, location.longitude)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
