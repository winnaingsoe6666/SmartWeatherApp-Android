package com.wns.smartweatherapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// @Dao က Room ကို ဒါက command center ဖြစ်ကြောင်း ပြောပြတာပါ
@Dao
interface FavoriteCityDao {

    // @Insert က မြို့အသစ်ထည့်သွင်းမယ့် command ပါ
    // onConflict = REPLACE ဆိုတာက အကယ်၍ ထည့်မယ့်မြို့က ရှိပြီးသားဆို အဟောင်းကို အသစ်နဲ့ အစားထိုးပါလို့ ဆိုလိုပါတယ်
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: FavoriteCity)

    // @Query က database ထဲက data တွေကို ကိုယ်လိုချင်တဲ့ပုံစံနဲ့ ပြန်ထုတ်ယူတဲ့ command ပါ
    // "SELECT * FROM favorite_cities" ဆိုတာက favorite_cities table ထဲက အကုန်လုံးကို ရွေးပါလို့ ဆိုလိုပါတယ်
    @Query("SELECT * FROM favorite_cities ORDER BY city_name ASC")
    fun getAllFavoriteCities(): Flow<List<FavoriteCity>>

    // မြို့နာမည်နဲ့ ရှာပြီး ဖျက်မယ့် command
    @Query("DELETE FROM favorite_cities WHERE city_name = :cityName")
    suspend fun deleteCityByName(cityName: String)
}