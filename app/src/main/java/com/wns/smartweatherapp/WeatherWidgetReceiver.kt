package com.wns.smartweatherapp

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import androidx.work.*
import java.util.concurrent.TimeUnit

class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()

    // This is called when the first widget is placed on the screen
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Schedule the background worker to run periodically
        val weatherUpdateWorkRequest =
            PeriodicWorkRequestBuilder<WeatherUpdateWorker>(4, TimeUnit.HOURS) // Run every 4 hours
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "WeatherWidgetUpdater",
            ExistingPeriodicWorkPolicy.KEEP,
            weatherUpdateWorkRequest
        )
        // ***** NEW: One-time request for immediate update *****
        // This will run once as soon as the widget is placed
        val immediateWorkRequest =
            OneTimeWorkRequestBuilder<WeatherUpdateWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

        WorkManager.getInstance(context).enqueue(immediateWorkRequest)
        // ******************************************************
    }

    // You can add onDisabled to cancel the work when the last widget is removed
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WorkManager.getInstance(context).cancelUniqueWork("WeatherWidgetUpdater")
    }
}