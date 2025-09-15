package com.wns.smartweatherapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// Create the DataStore instance
val Context.dataStore by preferencesDataStore("weather_widget_prefs")

// Define keys for the data we want to save
val WIDGET_LOCATION_KEY = stringPreferencesKey("widget_location")
val WIDGET_TEMP_KEY = stringPreferencesKey("widget_temp")
val WIDGET_CONDITION_KEY = stringPreferencesKey("widget_condition")

// Helper function to save the data
suspend fun updateWidgetData(context: Context, location: String, temp: String, condition: String) {
    context.dataStore.edit { prefs ->
        prefs[WIDGET_LOCATION_KEY] = location
        prefs[WIDGET_TEMP_KEY] = temp
        prefs[WIDGET_CONDITION_KEY] = condition
    }
}