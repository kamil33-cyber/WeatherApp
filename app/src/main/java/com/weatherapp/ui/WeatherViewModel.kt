package com.weatherapp.ui

import androidx.lifecycle.AndroidViewModel
import android.app.Application
import androidx.lifecycle.viewModelScope
import com.weatherapp.data.repository.WeatherDataStore
import com.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository()
    private val dataStore = WeatherDataStore(application)

    private val _uiState = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val uiState: StateFlow<WeatherState> = _uiState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<com.weatherapp.data.model.GeocodingLocation>>(emptyList())
    val searchResults: StateFlow<List<com.weatherapp.data.model.GeocodingLocation>> = _searchResults.asStateFlow()

    private val _selectedDateIndex = MutableStateFlow(0)
    val selectedDateIndex: StateFlow<Int> = _selectedDateIndex.asStateFlow()

    private var searchJob: Job? = null
    private var weatherFetchJob: Job? = null // Hava durumu isteklerini sıraya koymak için

    private var currentLat: Double = 41.0082
    private var currentLon: Double = 28.9784
    private var currentCity: String = "Istanbul"

    val shouldRequestLocation: StateFlow<Boolean> = MutableStateFlow(false)
    private val _shouldRequestLocation = shouldRequestLocation as MutableStateFlow

    private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
        _uiState.update { currentState ->
            if (currentState is WeatherState.Success) {
                currentState.copy(isRefreshing = false)
            } else {
                WeatherState.Error(message = "Bağlantı kesildi. Lütfen tekrar deneyin.")
            }
        }
    }

    init {
        _shouldRequestLocation.value = true
    }

    fun onLocationRequestHandled() {
        _shouldRequestLocation.value = false
    }

    fun loadWeather(lat: Double, lon: Double, cityName: String, isRefresh: Boolean = false) {
        // 1. Önceki bekleyen hava durumu isteğini iptal et (Yarış durumunu engelle)
        weatherFetchJob?.cancel()
        
        currentLat = lat
        currentLon = lon
        currentCity = cityName
        
        if (!isRefresh) {
            _selectedDateIndex.value = 0
        }

        _uiState.update { currentState ->
            if (currentState is WeatherState.Success) {
                // Konum değişmişse veya yenileme yapılıyorsa sadece refreshing bayrağını aç
                currentState.copy(cityName = cityName, isRefreshing = true)
            } else {
                WeatherState.Loading
            }
        }

        weatherFetchJob = viewModelScope.launch(exceptionHandler) {
            repository.getWeather(lat, lon, forceRefresh = true)
                .onSuccess { weatherResponse ->
                    _uiState.value = WeatherState.Success(
                        weatherData = weatherResponse,
                        cityName = cityName,
                        isRefreshing = false
                    )
                    
                    launch(Dispatchers.IO) {
                        try {
                            dataStore.saveWeatherData(weatherResponse, cityName, lat, lon)
                        } catch (e: Exception) {}
                    }
                }
                .onFailure {
                    _uiState.update { currentState ->
                        if (currentState is WeatherState.Success) {
                            currentState.copy(isRefreshing = false)
                        } else {
                            WeatherState.Error("Veriler güncellenemedi.")
                        }
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        searchJob?.cancel()
        if (query.length < 2) { // Daha hızlı tepki için 2 karaktere düşürdüm
            _searchResults.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch(exceptionHandler) {
            kotlinx.coroutines.delay(300) // Debounce süresini kısalttım
            repository.searchLocations(query)
                .onSuccess { locations -> _searchResults.value = locations }
                .onFailure { _searchResults.value = emptyList() }
        }
    }

    fun searchCity(query: String) {
        _searchResults.value = emptyList()
        viewModelScope.launch(exceptionHandler) {
            repository.searchLocations(query)
                .onSuccess { locations ->
                    val location = locations.firstOrNull()
                    if (location != null) {
                        val latVal = location.lat.toDoubleOrNull() ?: currentLat
                        val lonVal = location.lon.toDoubleOrNull() ?: currentLon
                        loadWeather(latVal, lonVal, location.getFormattedLocationName())
                    }
                }
        }
    }

    fun loadWeatherFromGeocodingLocation(location: com.weatherapp.data.model.GeocodingLocation) {
        _searchResults.value = emptyList()
        val latVal = location.lat.toDoubleOrNull() ?: return
        val lonVal = location.lon.toDoubleOrNull() ?: return
        loadWeather(latVal, lonVal, location.getFormattedLocationName())
    }

    fun loadWeatherFromLocation(lat: Double, lon: Double) {
        viewModelScope.launch(exceptionHandler) {
            repository.getLocationName(lat, lon)
                .onSuccess { location ->
                    loadWeather(lat, lon, location.getFormattedLocationName())
                }
                .onFailure {
                    loadWeather(lat, lon, "Mevcut Konum")
                }
        }
    }

    fun refreshWeather() {
        loadWeather(currentLat, currentLon, currentCity, isRefresh = true)
    }

    fun updateSelectedDateIndex(index: Int) {
        _selectedDateIndex.value = index
    }
}
