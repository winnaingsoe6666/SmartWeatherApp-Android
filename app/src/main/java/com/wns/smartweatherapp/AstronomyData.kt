package com.wns.smartweatherapp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AstronomyResponse(
    @SerialName("astronomy")
    val astronomy: AstronomyObject? = null
)

@Serializable
data class AstronomyObject(
    @SerialName("astro")
    val astro: AstroData? = null
)

@Serializable
data class AstroData(
    val sunrise: String,
    val sunset: String,
    val moonrise: String,
    val moonset: String,

    @SerialName("moon_phase")
    val moonPhase: String,
    @SerialName("moon_illumination")
    val moonIllumination: String
)