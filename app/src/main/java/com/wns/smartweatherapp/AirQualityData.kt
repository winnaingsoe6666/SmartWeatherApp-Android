package com.wns.smartweatherapp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirQualityResponse(
    @SerialName("current")
    val current: CurrentAirQuality? = null
)

@Serializable
data class CurrentAirQuality(
    @SerialName("european_aqi")
    val europeanAqi: Int
)