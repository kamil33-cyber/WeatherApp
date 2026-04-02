package com.weatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatherapp.ui.WeatherState
import com.weatherapp.ui.WeatherViewModel
import com.weatherapp.ui.components.LocationButton
import com.weatherapp.ui.components.CurrentWeatherCard
import com.weatherapp.ui.components.DailyForecastList
import com.weatherapp.ui.components.HourlyForecastRow
import com.weatherapp.ui.components.SearchBar
import com.weatherapp.ui.components.WeatherDetailGrid
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.weatherapp.utils.LocationUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    viewModel: WeatherViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val selectedDateIndex by viewModel.selectedDateIndex.collectAsState()
    val shouldRequestLocation by viewModel.shouldRequestLocation.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val locationPermissionState = rememberPermissionState(
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )

    // Trigger location fetch using real GPS
    val fetchRealLocation = {
        if (locationPermissionState.status.isGranted) {
            coroutineScope.launch {
                val location = LocationUtils.getCurrentLocation(context)
                if (location != null) {
                    viewModel.loadWeatherFromLocation(location.first, location.second)
                } else {
                    // Location was null (e.g. GPS off or caching issue), fallback to default mechanism if needed
                    viewModel.loadWeatherFromLocation(41.0082, 28.9784) // Or show a UI error stating GPS is unavailable
                }
            }
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    // Sadece ViewModel'dan (önbellek boşsa) istek gelirse GPS çek, her açılışta değil.
    LaunchedEffect(shouldRequestLocation) {
        if (shouldRequestLocation) {
            viewModel.onLocationRequestHandled()
            if (locationPermissionState.status.isGranted) {
                fetchRealLocation()
            } else {
                locationPermissionState.launchPermissionRequest()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = Modifier.padding(end = 8.dp),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (uiState is WeatherState.Success) {
                                (uiState as WeatherState.Success).cityName
                            } else {
                                "Konum Aranıyor..."
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is WeatherState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is WeatherState.Error -> {
                    ErrorScreen(
                        message = state.message,
                        onRetry = { viewModel.refreshWeather() }
                    )
                }

                is WeatherState.Success -> {
                    WeatherContent(
                        state = state,
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        selectedDateIndex = selectedDateIndex,
                        onQueryChange = { 
                            searchQuery = it
                            viewModel.updateSearchQuery(it)
                        },
                        onSearch = { query ->
                            searchQuery = "" // Reset query after exact search
                            viewModel.searchCity(query)
                        },
                        onLocationSelected = { location ->
                            searchQuery = "" // Reset query after selection
                            viewModel.loadWeatherFromGeocodingLocation(location)
                        },
                        onLocationFetched = { lat, lon ->
                            searchQuery = ""
                            viewModel.loadWeatherFromLocation(lat, lon)
                        },
                        onRealLocationRequested = {
                            searchQuery = ""
                            fetchRealLocation()
                        },
                        onDateSelected = { index ->
                            viewModel.updateSelectedDateIndex(index)
                        },
                        onRefresh = { viewModel.refreshWeather() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherContent(
    state: WeatherState.Success,
    searchQuery: String,
    searchResults: List<com.weatherapp.data.model.GeocodingLocation>,
    selectedDateIndex: Int,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onLocationSelected: (com.weatherapp.data.model.GeocodingLocation) -> Unit,
    onRefresh: () -> Unit,
    onLocationFetched: (Double, Double) -> Unit,
    onRealLocationRequested: () -> Unit,
    onDateSelected: (Int) -> Unit
) {
    val pullToRefreshState = rememberPullToRefreshState()
    
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            onRefresh()
        }
    }

    LaunchedEffect(state.isRefreshing) {
        if (state.isRefreshing) {
            pullToRefreshState.startRefresh()
        } else {
            pullToRefreshState.endRefresh()
        }
    }

    Box(modifier = Modifier.fillMaxSize().nestedScroll(pullToRefreshState.nestedScrollConnection)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                        searchResults = searchResults,
                        onLocationSelected = onLocationSelected,
                        onMyLocationClicked = onRealLocationRequested, // Connected directly to live GPS fetcher
                        modifier = Modifier.weight(1f)
                    )
                    LocationButton(
                        onRealLocationRequested = onRealLocationRequested
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                HourlyForecastRow(
                    hourlyForecast = state.weatherData.hourly,
                    currentWeather = state.weatherData.current,
                    dailyForecast = state.weatherData.daily,
                    selectedDateIndex = selectedDateIndex
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            item {
                DailyForecastList(
                    dailyForecast = state.weatherData.daily,
                    selectedDateIndex = selectedDateIndex,
                    onDateSelected = onDateSelected
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            item {
                WeatherDetailGrid(
                    currentWeather = state.weatherData.current ?: com.weatherapp.data.model.CurrentWeather(),
                    hourlyForecast = state.weatherData.hourly,
                    selectedDateIndex = selectedDateIndex
                )
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
        
        PullToRefreshContainer(
            state = pullToRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ErrorScreen(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Error",
            modifier = Modifier.padding(bottom = 16.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Tekrar Dene")
        }
    }
}

