package com.wns.smartweatherapp

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WeatherViewModel(private val favoriteCityDao: FavoriteCityDao) : ViewModel() {

    // --- NEW: State for "My Location" weather ---
    private val _myLocationWeather = MutableStateFlow<WeatherResponse?>(null)
    val myLocationWeather: StateFlow<WeatherResponse?> = _myLocationWeather.asStateFlow()

    // Database ကနေ favorite မြို့အားလုံးကို Flow အဖြစ် ရယူပြီး StateFlow အဖြစ်ပြောင်းလဲထားပါ
    // UI က ဒီ StateFlow ကို observe လုပ်ထားတဲ့အတွက် Database မှာ အပြောင်းအလဲဖြစ်တိုင်း UI က အလိုအလျောက် update ဖြစ်ပါမယ်
    val favoriteCities: StateFlow<List<FavoriteCity>> = favoriteCityDao.getAllFavoriteCities()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // 5 seconds delay before stopping
            initialValue = emptyList()
        )

    // --- NEW: Function to load weather for current GPS location ---
    fun loadMyLocationWeather(context: Context) {
        viewModelScope.launch {
            try {
                val location = getCurrentLocation(context)
                if (location != null) {
                    // We only need weather data, not AQI for the background for now
                    val weatherResponse =
                        WeatherApiService.getWeatherData(location.latitude, location.longitude)
                    _myLocationWeather.value = weatherResponse
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addFavoriteCity(name: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val newCity = FavoriteCity(
                name = name,
                latitude = latitude,
                longitude = longitude
            )
            favoriteCityDao.insertCity(newCity)
        }
    }

    // မြို့တစ်မြို့ကို ဖျက်မယ့် function အသစ်
    fun deleteFavoriteCity(city: FavoriteCity) {
        viewModelScope.launch {
            favoriteCityDao.deleteCityByName(city.name)
        }
    }
}