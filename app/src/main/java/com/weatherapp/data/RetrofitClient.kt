package com.weatherapp.data

import com.weatherapp.data.api.OpenMeteoApi
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://api.open-meteo.com/"
    private const val NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/"

    // Yazılım mühendisliği prensibi: Agresif timeout ve bağlantı yönetimi
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "WeatherApp/1.0 (Android Weather App)")
                .build()
            chain.proceed(request)
        }
        .connectTimeout(3, TimeUnit.SECONDS) // Bağlantı için maks 3 saniye
        .readTimeout(5, TimeUnit.SECONDS)    // Veri okuma için maks 5 saniye
        .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES)) // Bağlantıları açık tut
        .retryOnConnectionFailure(true)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: OpenMeteoApi by lazy {
        retrofit.create(OpenMeteoApi::class.java)
    }

    private val nominatimRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(NOMINATIM_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val nominatimApi: com.weatherapp.data.api.NominatimApi by lazy {
        nominatimRetrofit.create(com.weatherapp.data.api.NominatimApi::class.java)
    }
}
