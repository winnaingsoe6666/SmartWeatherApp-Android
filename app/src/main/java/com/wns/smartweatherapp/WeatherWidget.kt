package com.wns.smartweatherapp

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.flow.first

class WeatherWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        // 1. Get the latest data from our DataStore
        val prefs = context.dataStore.data.first()
        val location = prefs[WIDGET_LOCATION_KEY] ?: "Loading..."
        val temp = prefs[WIDGET_TEMP_KEY] ?: "--°"
        val condition = prefs[WIDGET_CONDITION_KEY] ?: "Weather"

        provideContent {
                MyWidgetContent(
                location = location,
                temp = temp,
                condition = condition
            )
        }
    }
}

@Composable
private fun MyWidgetContent(location: String, temp: String, condition: String) {
    // This is the main UI of our widget
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_background))
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()), // Open app on click
        verticalAlignment = Alignment.Vertical.Top,
        horizontalAlignment = Alignment.Horizontal.Start
    ) {
        // Location Text
        Text(
            text = location,
            style = TextStyle(color = ColorProvider(Color.White), fontSize = 16.sp)
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.Vertical.CenterVertically,
            modifier = GlanceModifier.fillMaxWidth()
        ) {
            // Temperature Text
            Text(
                text = temp,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.width(16.dp))

            // Icon and Condition Text
            Column {
                Image(
                    provider = ImageProvider(getWidgetWeatherIcon(condition)),
                    contentDescription = condition,
                    modifier = GlanceModifier.size(32.dp)
                )
                Text(
                    text = condition,
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp)
                )
            }
        }
    }
}

// Helper function to choose an icon based on the condition text
private fun getWidgetWeatherIcon(condition: String): Int {
    return when {
        condition.contains("cloudy", ignoreCase = true) -> R.drawable.ic_cloudy
        condition.contains("rain", ignoreCase = true) -> R.drawable.ic_rainy
        condition.contains("thunderstorm", ignoreCase = true) -> R.drawable.ic_thunderstorm
        condition.contains("clear", ignoreCase = true) -> R.drawable.ic_sunny
        condition.contains("snow", ignoreCase = true) -> R.drawable.ic_snowy
        condition.contains("fog", ignoreCase = true) -> R.drawable.ic_foggy
        else -> R.drawable.ic_cloudy // Default icon
    }
}