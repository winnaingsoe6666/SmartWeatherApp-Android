package com.wns.smartweatherapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.wns.smartweatherapp.ui.theme.SmartWeatherAppTheme
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import java.time.LocalTime
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin
import java.util.Locale
import android.location.Geocoder
import android.util.Log
import kotlinx.coroutines.withContext
import com.airbnb.lottie.compose.*
import androidx.compose.animation.core.*
import androidx.core.content.ContextCompat
import java.time.Duration
import com.wns.smartweatherapp.BuildConfig

@Composable
fun getWeatherBackgroundBrush(code: Int): Brush {
    return when (code) {
        // နေသာခြင်း၊ ကြည်လင်ခြင်း
        0, 1 -> Brush.verticalGradient(
            colors = listOf(Color(0xFF47BFDF), Color(0xFF4A91FF))
        )
        // တိမ်အသင့်အတင့်၊ မြူဆိုင်းခြင်း
        2, 3, 45, 48 -> Brush.verticalGradient(
            colors = listOf(Color(0xFF54717A), Color(0xFF6393A6))
        )
        // မိုးရွာခြင်း၊ မုန်တိုင်းထန်ခြင်း
        else -> Brush.verticalGradient(
            colors = listOf(Color(0xFF232D3F), Color(0xFF4A5D7E))
        )
    }
}

@Composable
fun getWeatherIcon(code: Int): Int {
    return when (code) {
        0 -> R.drawable.ic_sunny // နေသာသော icon
        1, 2, 3 -> R.drawable.ic_cloudy // တိမ်ထူသော icon
        45, 48 -> R.drawable.ic_foggy // မြူဆိုင်းသော icon
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> R.drawable.ic_rainy // မိုးရွာသော icon
        95, 96, 99 -> R.drawable.ic_thunderstorm // မုန်တိုင်း icon
        71, 73, 75 -> R.drawable.ic_snowy // နှင်းကျသော icon
        else -> R.drawable.ic_cloudy // မသိသော code များအတွက် default icon
    }
}

// A simple function to get a weather condition string from a weather code
fun getWeatherCondition(code: Int): String {
    return when (code) {
        0 -> "Clear sky"
        1, 2, 3 -> "Partly cloudy"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing Rain"
        71, 73, 75 -> "Snow fall"
        80, 81, 82 -> "Rain showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Unknown"
    }
}

@Composable
fun HourlyForecastItem(time: String, temp: Int, iconRes: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Text(text = time, color = Color.White, fontSize = 14.sp)
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(40.dp).padding(vertical = 4.dp)
        )
        Text(text = "${temp}°", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DailyForecastItem(
    day: String,
    @DrawableRes iconRes: Int,
    rainChance: Int?,
    highTemp: Int,
    lowTemp: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = day,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f) // Take up available space
        )
//        Image(
//            painter = painterResource(id = iconRes),
//            contentDescription = null,
//            modifier = Modifier.size(40.dp)
//        )
        // Weather Icon and Rain Chance
        Row(
            modifier = Modifier.weight(1.0f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            // Show rain chance only if it's significant
            if ((rainChance ?: 0) > 20) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${rainChance}%",
                    color = Color.White, // A light blue color
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else{
                Spacer(modifier = Modifier.width(8.dp))
                Text( text = "   ")
            }
        }
        Text(
            text = "${highTemp}°",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.5f),
            textAlign = TextAlign.End
        )
        Text(
            text = "${lowTemp}°",
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.5f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun DetailCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.aspectRatio(1.5f), // Make the card a bit taller than wide
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
fun WeatherDetailItem(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    description: String? = null, // Optional description parameter
    descriptionColor: Color = Color.White, // Default color
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier.fillMaxWidth().padding(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(modifier = Modifier.width(8.dp))
            // Show description only if it's not null
            if (description != null) {
                Text(
                    text = description,
                    color = descriptionColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }
        }

    }
}

// Helper function to check if location permissions are granted
fun hasLocationPermissions(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
}

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartWeatherAppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Get Application context to create the ViewModel once
    val context = LocalContext.current.applicationContext as WeatherApplication
    val database = context.database
    val favoriteCityDao = database.favoriteCityDao()

    // ViewModel ကို မျှဝေသုံးစွဲရန် ဤနေရာတွင် တစ်ခါသာ တည်ဆောက်ပါ
    val viewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModelFactory(context.database.favoriteCityDao())
    )

    // Track loading state
    var isAppInitialized by remember { mutableStateOf(false) }
    val hasPermissions = hasLocationPermissions(context)
    val startDestination = if (hasPermissions) "weather" else "permission_handler"

    NavHost(navController = navController, startDestination = startDestination) {

        composable("permission_handler") {
            PermissionHandler(
                onPermissionGranted = {
                    navController.navigate("weather") {
                        popUpTo("loading") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "weather?lat={lat}&lon={lon}&name={name}",
            arguments = listOf(
                navArgument("lat") { type = NavType.StringType; nullable = true },
                navArgument("lon") { type = NavType.StringType; nullable = true },
                navArgument("name") { type = NavType.StringType; nullable = true },
            )
        ) { backStackEntry ->
            val lat = backStackEntry.arguments?.getString("lat")?.toDouble()
            val lon = backStackEntry.arguments?.getString("lon")?.toDouble()
            val name = backStackEntry.arguments?.getString("name")
            WeatherScreen(
                latitude = lat,
                longitude = lon,
                cityName = name,
                viewModel = viewModel,
                onSearchClick = { navController.navigate("search") },
                onGoToMyLocation = {
                    // Navigate to the weather route without any arguments
                    // This will trigger the GPS location logic again
                    navController.navigate("weather") {
                        popUpTo("weather") { inclusive = true }
                    }
                }
            )
        }
        composable("search") {
            SearchScreen( viewModel = viewModel,onCitySelected = { lat, lon, name ->
                navController.navigate("weather?lat=$lat&lon=$lon&name=$name") {
                    popUpTo("weather") { inclusive = true }
                }
            })
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionHandler(onPermissionGranted: () -> Unit) {
    val locationPermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )
    )

    LaunchedEffect(locationPermissionsState.allPermissionsGranted) {
        if (locationPermissionsState.allPermissionsGranted) {
            onPermissionGranted()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Button(onClick = { locationPermissionsState.launchMultiplePermissionRequest() }) {
            Text("Grant Location Permission")
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherScreen(latitude: Double?, longitude: Double?, cityName: String?, viewModel: WeatherViewModel, onSearchClick: () -> Unit,  onGoToMyLocation: () -> Unit) {
    var weatherData by remember { mutableStateOf<WeatherResponse?>(null) }
    var airQualityData by remember { mutableStateOf<AirQualityResponse?>(null) } // New state for AQI
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var astronomyData by remember { mutableStateOf<AstronomyResponse?>(null) } // New state
    val yourWeatherApiKey = BuildConfig.WEATHER_API_KEY
    var resolvedCityName by remember { mutableStateOf(cityName ?: "Loading...") }


    LaunchedEffect(latitude, longitude) {
        isLoading = true

        try {
            val lat: Double
            val lon: Double
            if (latitude == null || longitude == null) {
                val location = getCurrentLocation(context)
                if (location != null) {
                    lat = location.latitude
                    lon = location.longitude
                } else { throw Exception("Could not retrieve location.") }
                resolvedCityName = getCityNameFromCoordinates(context, location.latitude, location.longitude)
                location.latitude to location.longitude
            } else {
                lat = latitude
                lon = longitude
                resolvedCityName = cityName!!
                latitude to longitude
            }

            val locationQuery = "$lat,$lon" // Create location query string

            // --- NEW LOGIC FOR PROGRESSIVE LOADING ---
            val coroutineScope = CoroutineScope(Dispatchers.IO) // Use IO dispatcher for network calls

            // Launch all API calls concurrently
            val weatherJob = coroutineScope.async { WeatherApiService.getWeatherData(lat, lon) }
            val airQualityJob = coroutineScope.async { WeatherApiService.getAirQualityData(lat, lon) }
            val astronomyJob = coroutineScope.async { WeatherApiService.getAstronomyData(yourWeatherApiKey, locationQuery) }

            // 1. Wait for the PRIMARY data (Weather and AQI) first
            weatherData = weatherJob.await()
            airQualityData = airQualityJob.await()

            // 2. As soon as primary data arrives, hide the main loading spinner
            // The main UI will now appear
            // 3. Continue to wait for the SECONDARY data (Astronomy) in the background
            // When it arrives, the owmData state will be updated, and the Sun/Moon arc UI
            // will automatically recompose and appear.
            astronomyData = astronomyJob.await()
            isLoading = false


        } catch (e: Exception) {
            errorMessage = "Error: ${e.message}"
            isLoading = false
            e.printStackTrace()}
        finally { isLoading = false }
    }

    val backgroundBrush = if (weatherData != null) getWeatherBackgroundBrush(code = weatherData!!.current.weatherCode) else Brush.verticalGradient(colors = listOf(Color(0xFF232D3F), Color(0xFF4A5D7E)))
    Box(modifier = Modifier.fillMaxSize().background(brush = backgroundBrush)) {
        // --- NEW: Lottie Animation Layer ---
        // Show rain animation only if the weather code indicates rain
        val weatherCode = weatherData?.current?.weatherCode
        if (weatherCode in 51..82) { // Rain, Drizzle, Showers codes
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.rain))
            val progress by animateLottieCompositionAsState(
                composition,
                iterations = LottieConstants.IterateForever // Loop forever
            )
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.fillMaxSize()
            )
        }
        var isAppInitialized by remember { mutableStateOf(false) }
        val navController = rememberNavController()
        if (isLoading) {
            LoadingScreen(
                onLoadingComplete = {
                    // Initialize app data here
                    viewModel.loadMyLocationWeather(context)
                    isAppInitialized = true
                    navController.navigate("permission_handler") {
                        popUpTo("loading") { inclusive = true }
                    }
                }
            )
        }
        else if (errorMessage != null) { Text(text = errorMessage!!, color = Color.Yellow, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp)) }
        else if (weatherData != null) {
            val currentData = weatherData!!.current
            val dailyData = weatherData!!.daily
            val hourlyData = weatherData!!.hourly
            val currentCityName = cityName ?: "My Location"
            val astro = astronomyData?.astronomy?.astro

            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    if (cityName != null) {

                        // Show "My Location" button
                        IconButton(onClick = onGoToMyLocation) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_my_location),
                                contentDescription = "Go to My Location",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(28.dp) // Adjusted size
                            )
                        }
                        IconButton(onClick = { viewModel.addFavoriteCity(name = cityName, latitude = latitude!!, longitude = longitude!!) }) {
                            Icon(painter = painterResource(id = android.R.drawable.star_off), contentDescription = "Save City", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    } else { Spacer(modifier = Modifier.size(48.dp)) }
                    Column(modifier = Modifier.padding(top = 32.dp, bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = resolvedCityName, fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        // Show Current Location subtitle only for GPS location
                        if (cityName == null) {
                            Text(text = "Current Location", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        //Text(text = getWeatherCondition(currentData.weatherCode), fontSize = 18.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                    IconButton(onClick = onSearchClick) { Icon(painter = painterResource(id = android.R.drawable.ic_menu_search), contentDescription = "Search", tint = Color.Unspecified, modifier = Modifier.size(32.dp)) }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 16.dp)) {
                    Image(painter = painterResource(id = getWeatherIcon(currentData.weatherCode)), contentDescription = null, modifier = Modifier.size(100.dp))
                    // ***** NEW: Row for Low, Current, and High Temperatures *****
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        // Low Temperature Column
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_temp_low), // Your new down arrow icon
                                contentDescription = "Low Temperature",
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "${dailyData.minTemperatures[0].roundToInt()}°",
                                fontSize = 22.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        // Current Temperature (The main highlight)
                        Text(
                            text = "${currentData.temperature.roundToInt()}°",
                            fontSize = 110.sp, // Made slightly larger to be the main focus
                            fontWeight = FontWeight.Light, // Use a light font for elegance
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.width(24.dp))

                        // High Temperature Column
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_temp_high), // Your new up arrow icon
                                contentDescription = "High Temperature",
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "${dailyData.maxTemperatures[0].roundToInt()}°",
                                fontSize = 22.sp,
                                color = Color.White
                            )
                        }
                    }
//                    Text(text = "${currentData.temperature.roundToInt()}°", fontSize = 96.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = getWeatherCondition(currentData.weatherCode), fontSize = 20.sp, color = Color.White, modifier = Modifier.offset(y = (-16).dp))
                    Spacer(modifier = Modifier.height(16.dp))
                }
//                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceAround) {
//                    WeatherDetailItem(iconRes = R.drawable.ic_thermometer, value = "${currentData.apparentTemperature.roundToInt()}°", label = "Feels like")
//                    WeatherDetailItem(iconRes = R.drawable.ic_humidity, value = "${currentData.humidity}%", label = "Humidity")
//                    WeatherDetailItem(iconRes = R.drawable.ic_wind, value = "${currentData.windSpeed.roundToInt()} km/h", label = "Wind")
//
//                }
                Spacer(modifier = Modifier.height(26.dp))
                // Lifestyle Advice Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // What to wear advice
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(id = R.drawable.ic_what_to_wear), contentDescription = "What to wear", tint = Color.Unspecified, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = getWhatToWearAdvice(currentData.apparentTemperature, currentData.windSpeed), color = Color.White)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.2f))

                        // Umbrella advice
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(id = R.drawable.ic_umbrella), contentDescription = "Umbrella advice", tint = Color.Unspecified, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = getUmbrellaAdvice(dailyData.precipitationSum[0], hourlyData.precipitationProbability), color = Color.White)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.2f))

                        // Going out advice
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(id = R.drawable.ic_go_outside), contentDescription = "Going out advice", tint = Color.Unspecified, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = getGoingOutAdvice(currentData.weatherCode, airQualityData?.current?.europeanAqi ?: 0, dailyData.uvIndexMax[0]), color = Color.White)
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                        // Health Index (NEW)
                        val healthInfo = getHealthIndexAdvice(currentData.apparentTemperature, currentData.humidity, airQualityData?.current?.europeanAqi ?: 0, dailyData.uvIndexMax[0])
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(id = R.drawable.ic_health_index), contentDescription = "Health Index", tint = Color.Unspecified, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = "Outdoor Health Index: ", color = Color.White)
                            Text(text = healthInfo.first, color = healthInfo.second, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                        // Driving Conditions (NEW)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(id = R.drawable.ic_driving), contentDescription = "Driving Conditions", tint = Color.Unspecified, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = getDrivingAdvice(hourlyData.visibility[0], currentData.weatherCode), color = Color.White)
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                        // Laundry Planner (NEW)
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Icon(painter = painterResource(id = R.drawable.ic_laundry), contentDescription = "Laundry Planner", tint = Color.White, modifier = Modifier.size(32.dp))
//                            Spacer(modifier = Modifier.width(16.dp))
//                            Text(text = getLaundryAdvice(dailyData.sunshineDuration[0], dailyData.precipitationSum[0]), color = Color.White)
//                        }
                    }
                }
                Spacer(modifier = Modifier.height(26.dp))
                // Generate health alerts based on the data
                val healthAlerts = generateHealthAlerts(currentData, hourlyData)
                // Display the alert card (it will only show up if there are alerts)
                HealthAlertCard(alerts = healthAlerts)
                Spacer(modifier = Modifier.height(26.dp))
                Column {
                    Text(
                        text = "HOURLY FORECAST",
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val itemsToShow = 24 // Show next 24 hours
                        items(itemsToShow) { index ->
                            val timeString = hourlyData.time[index]
                            val formattedTime = try {
                                val localTime = LocalDateTime.parse(timeString)
                                localTime.format(DateTimeFormatter.ofPattern("h a")) // Format to "8 PM"
                            } catch (e: Exception) { "N/A" }

                            HourlyForecastItem(
                                time = formattedTime,
                                temp = hourlyData.temperatures[index].roundToInt(),
                                iconRes = getWeatherIcon(hourlyData.weatherCodes[index])
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(36.dp))
                }

                // ***** NEW: Details Grid using LazyVerticalGrid *****
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WEATHER DETAILS",
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    // We use LazyVerticalGrid for a 2-column grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.padding(horizontal = 8.dp).height(1100.dp),
                        userScrollEnabled = false, // The parent column handles scrolling
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_thermometer,
                                    value = "${currentData.apparentTemperature.roundToInt()}°",
                                    label = "Feels Like"
                                )
                            }
                        }
                        item {
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_humidity,
                                    value = "${currentData.humidity}%",
                                    label = "Humidity"
                                )
                            }
                        }
                        item {
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_wind,
                                    value = "${currentData.windSpeed.roundToInt()} km/h",
                                    label = "Wind Speed"
                                )
                            }
                        }
                        // Card for Precipitation (New)
                        item {
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_precipitation, // Use your new icon
                                    value = "${dailyData.precipitationSum[0]} mm",
                                    label = "Precipitation"
                                )
                            }
                        }
                        // Card for UV Index (Updated)
                        item {
                            val uvValue = dailyData.uvIndexMax[0]
                            val uvInfo = getUvIndexInfo(uvValue)
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_uv_index,
                                    label = "UV Index",
                                    value = uvValue.roundToInt().toString(), // The number
                                    description = uvInfo.first, // The text "High", "Low" etc.
                                    descriptionColor = uvInfo.second // The color
                                )
                            }
                        }
                        // Card for AQI (Updated)
                        item {
                            val aqiValue = airQualityData?.current?.europeanAqi ?: 0
                            val aqiInfo = getAqiInfo(aqiValue)
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_aqi,
                                    label = "Air Quality",
                                    value = aqiValue.toString(), // The number
                                    description = aqiInfo.first, // The text "Good", "Moderate" etc.
                                    descriptionColor = aqiInfo.second // The color
                                )
                            }
                        }
//                        item {
//                            DetailCard {
//                                WeatherDetailItem(
//                                    iconRes = R.drawable.ic_sunrise,
//                                    value = formatTime(dailyData.sunrise[0]),
//                                    label = "Sunrise"
//                                )
//                            }
//                        }
//                        item {
//                            DetailCard {
//                                WeatherDetailItem(
//                                    iconRes = R.drawable.ic_sunset,
//                                    value = formatTime(dailyData.sunset[0]),
//                                    label = "Sunset"
//                                )
//                            }
//                        }

                        // Card for Visibility (New)
                        item {
                            // API returns visibility in meters, so we convert to km
                            val visibilityInKm = (hourlyData.visibility[0] / 1000).roundToInt()
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_visibility, // Use your new icon
                                    value = "$visibilityInKm km",
                                    label = "Visibility"
                                )
                            }
                        }
                        item {
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_cloud_cover,
                                    label = "Cloud Cover",
                                    value = "${currentData.cloudCover}%",
                                    description = if (currentData.cloudCover > 75) "Overcast" else if (currentData.cloudCover > 25) "Cloudy" else "Clear"
                                )
                            }
                        }
                        item {
                            val astro = astronomyData?.astronomy?.astro
                            DetailCard {
                                WeatherDetailItem(
                                    iconRes = R.drawable.ic_moon_phase,
                                    label = "Moon Phase",
                                    value = "${astro?.moonIllumination ?: 0}%",
                                    description = astro?.moonPhase ?: "N/A"
                                )
                            }
                        }
                        // *** Span the full width for the Sun Arc (Updated) ***
                        item(span = { GridItemSpan(2) }) {
                            DetailCard {
                                Text("Sunrise & Sunset", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                                SunMoonArc(
                                    startTime = parseOpenMeteoTime(dailyData.sunrise[0]),
                                    endTime = parseOpenMeteoTime(dailyData.sunset[0]),
                                    iconRes = R.drawable.ic_sunrise
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(formatTime(dailyData.sunrise[0]), color = Color.White, fontSize = 16.sp)
                                    Text(formatTime(dailyData.sunset[0]), color = Color.White, fontSize = 16.sp)
                                }
                            }
                        }

                        // *** Span the full width for the Moon Arc (Updated) ***
                        item(span = { GridItemSpan(2) }) {
                            if (astro != null) {
                                DetailCard {
                                    Text("Moonrise & Moonset", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                                    // Try to parse the times
                                    val moonriseTime = parseWeatherApiTime(astro.moonrise)
                                    val moonsetTime = parseWeatherApiTime(astro.moonset)

                                    // NEW LOGIC: Only show the arc if both times are valid
                                    if (moonriseTime != null && moonsetTime != null) {
                                        SunMoonArc(
                                            startTime = moonriseTime,
                                            endTime = moonsetTime,
                                            iconRes = R.drawable.ic_moonrise
                                        )
                                    } else {
                                        // Otherwise, show a placeholder for the graphic
                                        Spacer(modifier = Modifier.height(100.dp)) // Adjust height as needed
                                    }

                                    // Always show the raw text data below
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(astro.moonrise, color = Color.White, fontSize = 16.sp)
                                        Text(astro.moonset, color = Color.White, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // ***** NEW: Daily Forecast Section *****
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Text(
                        text = "7-DAY FORECAST",
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Loop through the daily data from the API
                    dailyData.time.forEachIndexed { index, dateString ->
                        // The first day (index 0) is today, we can skip it or show it
                        val dayOfWeek = try {
                            val date = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
                            if(index == 0) "Today" else date.format(DateTimeFormatter.ofPattern("EEEE"))
                        } catch (e: Exception) { "N/A" }

                        DailyForecastItem(
                            day = dayOfWeek,
                            iconRes = getWeatherIcon(dailyData.weatherCodes[index]),
                            rainChance = dailyData.precipitationProbabilityMax?.getOrNull(index),
                            highTemp = dailyData.maxTemperatures[index].roundToInt(),
                            lowTemp = dailyData.minTemperatures[index].roundToInt()
                        )
                        if (index < dailyData.time.size - 1) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        }
                    }
                }

            }
        }
    }
}


@Composable
fun SearchScreen(viewModel: WeatherViewModel, onCitySelected: (Double, Double, String) -> Unit) {
    var text by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<CityResult>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    // ViewModel ကနေ favorite cities list ကို ရယူပါ
    val favoriteCities by viewModel.favoriteCities.collectAsState()

    // --- NEW: Collect the "My Location" weather state ---
    val myLocationWeather by viewModel.myLocationWeather.collectAsState()
    val backgroundBrush = if (myLocationWeather != null) {
        getWeatherBackgroundBrush(code = myLocationWeather!!.current.weatherCode)
    } else {
        // Default dark background
        Brush.verticalGradient(colors = listOf(Color(0xFF232D3F), Color(0xFF4A5D7E)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; searchResults = emptyList() },
                label = { Text("Search city") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    // Text and Cursor color
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                    cursorColor = Color.White,

                    // Background color of the text field
                    focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),

                    // Bottom indicator line color
                    focusedIndicatorColor = Color.White,
                    unfocusedIndicatorColor = Color.White.copy(alpha = 0.5f),

                    // This makes sure the label color is also correct
                    focusedLabelColor = Color.White.copy(alpha = 0.8f),
                    unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    coroutineScope.launch {
                        if (text.isNotBlank()) {
                            searchResults = WeatherApiService.searchCities(text).results ?: emptyList()
                        }
                    }
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Search")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search text မရှိရင် Favorites list ကိုပြ၊ ရှိရင် Search results ကိုပြ
            if (text.isBlank() && searchResults.isEmpty()) {
                Text("Favorite Cities", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                LazyColumn {
                    items(favoriteCities) { city ->
                        FavoriteCityItem(
                            city = city,
                            onClick = { onCitySelected(city.latitude, city.longitude, city.name) },
                            onDelete = { viewModel.deleteFavoriteCity(city) } // Delete function ကိုခေါ်ပါ
                        )
                        HorizontalDivider()
                    }
                }
            } else {
                LazyColumn {
                    items(searchResults) { city ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCitySelected(city.latitude, city.longitude, city.name) }
                                .padding(vertical = 12.dp)
                        ) {
                            Text(text = city.name, style = MaterialTheme.typography.bodyLarge)
                            Text(text = "${city.admin1 ?: ""}, ${city.countryCode}", style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

// Add the LoadingScreen composable here
@Composable
fun LoadingScreen(
    onLoadingComplete: () -> Unit
) {
    // Animated gradient background
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientOffset"
    )

    // Create animated gradient colors
    val animatedBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF47BFDF).copy(alpha = 0.8f + gradientOffset * 0.2f),
            Color(0xFF4A91FF).copy(alpha = 0.8f + gradientOffset * 0.2f),
            Color(0xFF232D3F).copy(alpha = 0.6f + gradientOffset * 0.4f)
        )
    )

    // Loading animation for the weather icon
    val iconScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconScale"
    )

    // Text fade animation
    val textAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "textAlpha"
    )

    // Simulate loading time and then navigate
//    LaunchedEffect(Unit) {
//        delay(3000) // Show loading screen for 3 seconds
//        onLoadingComplete()
//    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = animatedBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo/Weather Icon
            Image(
                painter = painterResource(id = R.drawable.final_logo), // Use your main weather icon
                contentDescription = "App Logo",
                modifier = Modifier
                    .size((120 * iconScale).dp)
                    .padding(bottom = 32.dp)
            )

            // App Title
            Text(
                text = "Clima",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = textAlpha),
                textAlign = TextAlign.Center
            )

            Text(
                text = "Your Personal Weather Assistant",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = textAlpha * 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
            )

//            // Loading Indicator
//            CircularProgressIndicator(
//                color = Color.White,
//                strokeWidth = 3.dp,
//                modifier = Modifier.size(40.dp)
//            )

//            Text(
//                text = "Loading weather data...",
//                fontSize = 14.sp,
//                color = Color.White.copy(alpha = 0.7f),
//                modifier = Modifier.padding(top = 16.dp)
//            )
        }

        // Optional: Add floating weather elements
        WeatherLoadingElements()
    }
}

@Composable
fun WeatherLoadingElements() {
    // Floating cloud animation
    val infiniteTransition = rememberInfiniteTransition(label = "floating")

    val cloud1Offset by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud1"
    )

    val cloud2Offset by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud2"
    )

    // Top floating cloud
    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(x = cloud1Offset.dp, y = (-200).dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cloudy),
            contentDescription = null,
            modifier = Modifier
                .size(60.dp)
                .offset(x = 100.dp),
            alpha = 0.3f
        )
    }

    // Bottom floating cloud
    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(x = cloud2Offset.dp, y = 200.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cloudy),
            contentDescription = null,
            modifier = Modifier
                .size(80.dp)
                .offset(x = (-120).dp),
            alpha = 0.2f
        )
    }
}

@SuppressLint("MissingPermission")
suspend fun getCurrentLocation(context: Context): android.location.Location? {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    return suspendCancellableCoroutine { continuation ->
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            continuation.resume(location)
        }.addOnFailureListener {
            continuation.resume(null)
        }
    }
}

// Add this new helper function inside MainActivity.kt
private suspend fun getCityNameFromCoordinates(context: Context, latitude: Double, longitude: Double): String {
    // Geocoder needs to run on a background thread
    return withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            // getFromLocation is deprecated on API 33+, but this way works for both
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)

            if (addresses?.isNotEmpty() == true) {
                val address = addresses[0]
                // We can get city (locality), state (adminArea), or country.
                // Let's use locality or subAdminArea as the city name.
                address.locality ?: address.subAdminArea ?: "Unknown Location"
            } else {
                "Unknown Location"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Cannot get location name"
        }
    }
}

@Composable
fun FavoriteCityItem(
    city: FavoriteCity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 16.dp), // Add horizontal padding
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = city.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete ${city.name}"
            )
        }
    }
}
//
//// 4. Location ရယူရန် Helper Function အသစ်
//private suspend fun getCurrentLocation(context: Context): android.location.Location? {
//    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
//    // A simplified way to get location for this example
//    // In a real app, you'd handle callbacks and updates more robustly.
//    return try {
//        // Try to get last known location first
//        val lastLocation = fusedLocationClient.lastLocation.await()
//        lastLocation
//    } catch (e: SecurityException) {
//        // This happens if permission is revoked
//        null
//    }
//}

// Add this new composable function to MainActivity.kt
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SunMoonArc(
    modifier: Modifier = Modifier,
    startTime: LocalTime?,
    endTime: LocalTime?,
    @DrawableRes iconRes: Int
) {
    val iconPainter = painterResource(id = iconRes)

    if (startTime == null || endTime == null) {
        Box(modifier.fillMaxWidth().height(150.dp)) {
            Text(
                "Time data not available",
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    // --- NEW, MORE ROBUST TIME CALCULATION LOGIC ---
    val now = LocalDateTime.now()
    val today = LocalDate.now()

    val startDateTime: LocalDateTime
    val endDateTime: LocalDateTime

    // This block correctly determines the start and end times, even across midnight.
    if (endTime.isBefore(startTime)) {
        // This is a cycle that crosses midnight (e.g., rises at 5 PM, sets at 3 AM).
        // If the current time is after midnight but before the set time,
        // it means the cycle started YESTERDAY.
        if (now.toLocalTime().isBefore(endTime)) {
            startDateTime = LocalDateTime.of(today.minusDays(1), startTime)
            endDateTime = LocalDateTime.of(today, endTime)
        } else {
            // Otherwise, the cycle starts today and ends tomorrow.
            startDateTime = LocalDateTime.of(today, startTime)
            endDateTime = LocalDateTime.of(today.plusDays(1), endTime)
        }
    } else {
        // This is a cycle that happens on the same day (e.g., rises at 6 AM, sets at 7 PM).
        startDateTime = LocalDateTime.of(today, startTime)
        endDateTime = LocalDateTime.of(today, endTime)
    }

    // Calculate progress only if the current time is within the rise/set window
    val progress = if (now.isAfter(startDateTime) && now.isBefore(endDateTime)) {
        val totalDurationInSeconds = Duration.between(startDateTime, endDateTime).seconds
        val elapsedDurationInSeconds = Duration.between(startDateTime, now).seconds

        if (totalDurationInSeconds > 0) {
            (elapsedDurationInSeconds.toFloat() / totalDurationInSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            0f // Default to start if duration is zero or negative
        }
    } else if (now.isBefore(startDateTime)) {
        0f // It hasn't risen yet
    } else {
        1f // It has already set
    }
    // ----------------------------------------------------

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "SunMoonProgress"
    )

    Canvas(modifier = modifier.fillMaxWidth().height(150.dp)) {
        val arcRectSize = size.width * 0.7f
        val arcRect = Rect(
            center = Offset(size.width / 2, size.height * 0.8f),
            radius = arcRectSize / 2
        )

        // Draw the dashed arc path
        val path = Path().apply {
            addArc(arcRect, 180f, 180f)
        }
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.5f),
            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
        )

        // Calculate the position on the arc
        val angleRad = (1f - animatedProgress) * Math.PI
        val iconX = arcRect.center.x + arcRect.width / 2 * cos(angleRad).toFloat()
        val iconY = arcRect.center.y - arcRect.width / 2 * sin(angleRad).toFloat()
        val iconSize = 48f

        // Draw the icon
        translate(left = iconX - iconSize / 2, top = iconY - iconSize / 2) {
            with(iconPainter) {
                draw(Size(iconSize, iconSize))
            }
        }
    }
}



// Helper function to format time (this was missing)
@RequiresApi(Build.VERSION_CODES.O)
private fun formatTime(dateTimeString: String): String {
    return try {
        val accessor = DateTimeFormatter.ISO_DATE_TIME.parse(dateTimeString)
        val time = LocalTime.from(accessor)
        time.format(DateTimeFormatter.ofPattern("h:mm a"))
    } catch (e: Exception) {
        "N/A"
    }
}

fun getUvIndexInfo(uvIndex: Double): Pair<String, Color> {
    return when (uvIndex.roundToInt()) {
        in 0..2 -> "Low" to Color(0xFF4CAF50) // Green
        in 3..5 -> "Moderate" to Color(0xFFFFC107) // Yellow
        in 6..7 -> "High" to Color(0xFFFFA000) // Orange
        in 8..10 -> "Very High" to Color(0xFFF44336) // Red
        else -> "Extreme" to Color(0xFF9C27B0) // Purple
    }
}

fun getAqiInfo(aqi: Int): Pair<String, Color> {
    return when (aqi) {
        in 0..50 -> "Good" to Color(0xFF4CAF50) // Green
        in 51..100 -> "Moderate" to Color(0xFFFFC107) // Yellow
        in 101..150 -> "Unhealthy for Sensitive" to Color(0xFFFFA000) // Orange
        in 151..200 -> "Unhealthy" to Color(0xFFF44336) // Red
        in 201..300 -> "Very Unhealthy" to Color.Magenta
        else -> "Hazardous" to Color(0xFF800000) // Maroon
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun parseOpenMeteoTime(timeString: String): LocalTime? {
    return try {
        LocalTime.parse(timeString, DateTimeFormatter.ISO_DATE_TIME)
    } catch (e: Exception) {
        null
    }
}

// For WeatherAPI.com's AM/PM format ("07:04 PM")
@RequiresApi(Build.VERSION_CODES.O)
private fun parseWeatherApiTime(timeString: String): LocalTime? {
    return try {
        LocalTime.parse(timeString.trim(), DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
    } catch (e: Exception) {
        null
    }
}

// 1. What to Wear Advice
fun getWhatToWearAdvice(apparentTemp: Double, windSpeed: Double): String {
    return when {
        apparentTemp > 30 -> "It's hot today. Light clothing is best."
        apparentTemp > 20 -> "Pleasantly warm. A t-shirt should be fine."
        apparentTemp > 15 -> "It's cool. Consider a light jacket or sweater."
        else -> "It's cold. A warm jacket is recommended."
    } + if (windSpeed > 20) " It's also quite windy." else ""
}

// 2. Umbrella Advice
fun getUmbrellaAdvice(dailyPrecipitationSum: Double, hourlyPrecipitationChance: List<Int?>): String {
    val willRainInNext12Hours = hourlyPrecipitationChance.take(12).any { (it ?: 0) > 40 }
    return if (dailyPrecipitationSum > 0.5 || willRainInNext12Hours) {
        "There's a good chance of rain. Don't forget your umbrella!"
    } else {
        "Looks clear today. You can leave the umbrella at home."
    }
}

// 3. Going Outside Advice
fun getGoingOutAdvice(weatherCode: Int, aqi: Int, uvIndex: Double): String {
    return when {
        weatherCode in 95..99 -> "Thunderstorms expected. It's safer to stay indoors."
        aqi > 150 -> "Air quality is unhealthy. It's better to limit time outside."
        uvIndex > 8 -> "UV index is very high. Remember to use sunscreen if you go out."
        else -> "Looks like a great day to be outside!"
    }
}

// 4. Driving Conditions Advice
fun getDrivingAdvice(visibility: Double, weatherCode: Int): String {
    val visibilityInKm = (visibility / 1000).roundToInt()
    return when {
        visibilityInKm < 1 -> "Visibility is very poor. Driving is not recommended."
        weatherCode in 63..67 || weatherCode in 95..99 -> "Heavy rain or thunderstorms expected. Roads may be slippery, drive with caution."
        else -> "Driving conditions appear to be clear."
    }
}

// 5. Laundry Planner Advice
fun getLaundryAdvice(sunshineDuration: Double, precipitationSum: Double): String {
    // sunshineDuration is in seconds. Let's say more than 4 hours (14400s) is good.
    return when {
        precipitationSum > 1.0 -> "Not a good day for laundry, rain is expected."
        sunshineDuration > 14400 -> "It's a perfect day to do laundry! Plenty of sunshine."
        else -> "It's an okay day for laundry, but it might take longer to dry."
    }
}

// 6. Health Index Advice
fun getHealthIndexAdvice(temp: Double, humidity: Int, aqi: Int, uv: Double): Pair<String, Color> {
    var score = 100
    // Penalize for extreme temperatures
    if (temp > 38 || temp < 5) score -= 25
    // Penalize for high humidity
    if (humidity > 90) score -= 15
    // Penalize for bad air quality
    if (aqi > 100) score -= 30
    if (aqi > 150) score -= 20 // Additional penalty
    // Penalize for high UV index
    if (uv > 8) score -= 20

    return when (score) {
        in 80..100 -> "Excellent" to Color(0xFF4CAF50) // Green
        in 60..79 -> "Good" to Color(0xFF8BC34A) // Light Green
        in 40..59 -> "Fair" to Color(0xFFFFC107) // Yellow
        else -> "Poor" to Color(0xFFF44336) // Red
    }
}

fun generateHealthAlerts(currentData: CurrentData, hourlyData: HourlyData): List<String> {
    val alerts = mutableListOf<String>()

    // Rule 1: High Heat & Humidity
    if (currentData.apparentTemperature > 35 && currentData.humidity > 80) {
        alerts.add("High heat & humidity today. Stay hydrated and avoid strenuous activity.")
    }

    // Rule 2: Significant Pressure Drop (for migraines, etc.)
    // We check the pressure drop over the last 6 hours
    val recentPressures = hourlyData.surfacePressures.take(6)
    if (recentPressures.size > 1) {
        val pressureDrop = recentPressures.first() - recentPressures.last()
        // A drop of > 4 hPa is considered significant
        if (pressureDrop > 4.0) {
            alerts.add("Significant pressure drop detected. May affect those sensitive to weather changes.")
        }
    }

    return alerts
}

@Composable
fun HealthAlertCard(alerts: List<String>) {
    // Only show the card if there are alerts
    if (alerts.isNotEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFB71C1C).copy(alpha = 0.8f)) // Dark red background
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_health_alert),
                        contentDescription = "Health Alert",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Health Alerts",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                alerts.forEach { alertText ->
                    Text(text = "• $alertText", color = Color.White, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherScreenPreview() {
    SmartWeatherAppTheme {
        // You can test different states in your preview
        // WeatherScreen()
    }
}