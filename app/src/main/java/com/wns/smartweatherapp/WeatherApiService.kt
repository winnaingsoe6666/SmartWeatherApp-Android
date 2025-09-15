package com.wns.smartweatherapp

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object WeatherApiService {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        // ***** ENSURE THIS LOGGING BLOCK IS PRESENT *****
        install(Logging) {
            level = LogLevel.ALL // This will log everything
            logger = Logger.DEFAULT
        }
        // ************************************************
    }

    // Function 1: For Weather Forecast Data (Corrected URL)
    private fun getForecastApiUrl(latitude: Double, longitude: Double): String {
        return "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,cloud_cover,surface_pressure&hourly=temperature_2m,weather_code,visibility,precipitation_probability,surface_pressure&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_sum,sunshine_duration,precipitation_probability_max&timezone=auto"
    }

    suspend fun getWeatherData(latitude: Double, longitude: Double): WeatherResponse {
        val url = getForecastApiUrl(latitude, longitude)
        Log.d("WeatherAPI", "Request URL: $url")

        try {
            val response: HttpResponse = client.get(url)
            val responseBody = response.bodyAsText()

            Log.d("WeatherAPI", "Response Status: ${response.status}")
            Log.d("WeatherAPI", "Response Body: $responseBody")

            // Try to parse the response
            return response.body<WeatherResponse>()
        } catch (e: Exception) {
            Log.e("WeatherAPI", "Error parsing weather data", e)
            throw e
        }

//        return client.get(getForecastApiUrl(latitude, longitude)).body()
    }

    // Function 2: For Air Quality Data (Separate Endpoint)
    private fun getAirQualityApiUrl(latitude: Double, longitude: Double): String {
        return "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$latitude&longitude=$longitude&current=european_aqi"
    }

    suspend fun getAirQualityData(latitude: Double, longitude: Double): AirQualityResponse {
        return client.get(getAirQualityApiUrl(latitude, longitude)).body()
    }

    // Geocoding API endpoint
    private const val GEOCODING_API_URL = "https://geocoding-api.open-meteo.com/v1/search"

    // New function to search for cities
    suspend fun searchCities(name: String): GeocodingResponse {
        return client.get(GEOCODING_API_URL) {
            parameter("name", name)
            parameter("count", 10) // Number of results to return
        }.body()
    }

    private fun getAstronomyApiUrl(apiKey: String, location: String): String {
        return "https://api.weatherapi.com/v1/astronomy.json?key=$apiKey&q=$location"
    }

    suspend fun getAstronomyData(apiKey: String, location: String): AstronomyResponse {
        return client.get(getAstronomyApiUrl(apiKey, location)).body()
    }
}