package com.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class GeocodingLocation(
    @SerializedName("lat") val lat: String,
    @SerializedName("lon") val lon: String,
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("address") val address: Address?
) {
    fun getFormattedLocationName(): String {
        if (address == null) return name ?: displayName?.split(",")?.firstOrNull() ?: "Bilinmeyen Konum"

        val smallest = address.neighbourhood ?: address.quarter ?: address.village ?: address.hamlet ?: address.suburb
        val middle = address.town ?: address.city_district ?: address.county
        val largest = address.city ?: address.province ?: address.state

        return when {
            smallest != null && middle != null && smallest != middle -> "$smallest, $middle"
            smallest != null && largest != null && smallest != largest -> "$smallest, $largest"
            middle != null && largest != null && middle != largest -> "$middle, $largest"
            smallest != null -> smallest
            middle != null -> middle
            largest != null -> largest
            else -> name ?: displayName?.split(",")?.firstOrNull() ?: "Bilinmeyen Konum"
        }
    }
}

data class Address(
    @SerializedName("neighbourhood") val neighbourhood: String?,
    @SerializedName("suburb") val suburb: String?,
    @SerializedName("quarter") val quarter: String?,
    @SerializedName("village") val village: String?,
    @SerializedName("hamlet") val hamlet: String?,
    @SerializedName("town") val town: String?,
    @SerializedName("city_district") val city_district: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("county") val county: String?,
    @SerializedName("province") val province: String?,
    @SerializedName("state") val state: String?,
    @SerializedName("country") val country: String?
)
