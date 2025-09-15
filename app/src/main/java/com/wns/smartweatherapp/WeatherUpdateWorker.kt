package com.wns.smartweatherapp

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlin.math.roundToInt

class WeatherUpdateWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // 1. Get user's current location
            val location = getCurrentLocation(context)
            val lat = location?.latitude ?: 16.87 // Default to Yangon if no location
            val lon = location?.longitude ?: 96.19

            // 2. Fetch data from APIs
            val weatherResponse = WeatherApiService.getWeatherData(lat, lon)
            // In a real app, you might want a simpler location name for the widget
            val locationName = "My Location"
            val temp = weatherResponse.current.temperature.roundToInt().toString() + "°"
            val condition = getWeatherCondition(weatherResponse.current.weatherCode)

            // 3. Save the data to DataStore
            updateWidgetData(context, locationName, temp, condition)

            // 4. Tell the widget to update its UI
            val manager = GlanceAppWidgetManager(context)
            val glanceIds = manager.getGlanceIds(WeatherWidget::class.java)
            glanceIds.forEach { glanceId ->
                WeatherWidget().update(context, glanceId)
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}