package com.wns.smartweatherapp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    @SerialName("current")
    val current: CurrentData,

    @SerialName("daily")
    val daily: DailyData,

    @SerialName("hourly")
    val hourly: HourlyData
)

@Serializable
data class CurrentData(
    @SerialName("temperature_2m")
    val temperature: Double,

    @SerialName("relative_humidity_2m")
    val humidity: Int,

    @SerialName("apparent_temperature")
    val apparentTemperature: Double,

    @SerialName("weather_code")
    val weatherCode: Int,

    @SerialName("wind_speed_10m")
    val windSpeed: Double,

    @SerialName("cloud_cover")
    val cloudCover: Int,

    @SerialName("surface_pressure")
    val surfacePressure: Double
)

@Serializable
data class DailyData(
    @SerialName("time")
    val time: List<String>,

    @SerialName("temperature_2m_max")
    val maxTemperatures: List<Double>,

    @SerialName("temperature_2m_min")
    val minTemperatures: List<Double>,

    @SerialName("weather_code")
    val weatherCodes: List<Int>,

    @SerialName("sunrise")
    val sunrise: List<String>,

    @SerialName("sunset")
    val sunset: List<String>,

    @SerialName("uv_index_max")
    val uvIndexMax: List<Double>,

    @SerialName("precipitation_sum")
    val precipitationSum: List<Double>,

    @SerialName("sunshine_duration")
    val sunshineDuration: List<Double>,

    @SerialName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int?>

)

// Hourly data structure အတွက် class အသစ်
@Serializable
data class HourlyData(
    @SerialName("time")
    val time: List<String>,

    @SerialName("temperature_2m")
    val temperatures: List<Double>,

    @SerialName("weather_code")
    val weatherCodes: List<Int>,

    @SerialName("visibility")
    val visibility: List<Double>,

    @SerialName("precipitation_probability")
    val precipitationProbability: List<Int?>, // Can be null

    @SerialName("surface_pressure")
    val surfacePressures: List<Double>
)