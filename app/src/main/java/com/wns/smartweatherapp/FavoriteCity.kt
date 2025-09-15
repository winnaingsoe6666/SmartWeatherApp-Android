package com.wns.smartweatherapp

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity က Room ကို ဒါက database table တစ်ခုဖြစ်ကြောင်း ပြောပြတာပါ
@Entity(tableName = "favorite_cities")
data class FavoriteCity(
    // @PrimaryKey က ဒီ id က တစ်ခုနဲ့တစ်ခုမတူတဲ့ အဓိက key ဖြစ်ကြောင်း သတ်မှတ်ပါတယ်
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // @ColumnInfo က table ထဲက column ရဲ့ နာမည်ကို သတ်မှတ်ပါတယ်
    @ColumnInfo(name = "city_name")
    val name: String,

    @ColumnInfo(name = "latitude")
    val latitude: Double,

    @ColumnInfo(name = "longitude")
    val longitude: Double
)