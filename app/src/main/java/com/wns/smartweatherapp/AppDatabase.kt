package com.wns.smartweatherapp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// @Database က ဒါက Room database ဖြစ်ကြောင်း၊ entities တွေက ဘာတွေလဲ၊ version က ဘယ်လောက်လဲဆိုတာ ကြေညာပါတယ်
@Database(entities = [FavoriteCity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Database က DAO ကို ဘယ်လိုရယူရမလဲဆိုတာ ဒီ function ကနေတဆင့် သိပါတယ်
    abstract fun favoriteCityDao(): FavoriteCityDao

    // Companion object က App တစ်ခုလုံးမှာ Database instance တစ်ခုတည်းသာ ရှိနေစေဖို့ Singleton pattern ကို သုံးထားတာပါ
    companion object {
        // @Volatile က instance variable ကို main memory မှာ အမြဲ update ဖြစ်နေစေပါတယ်
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // synchronized block က တစ်ချိန်မှာ thread တစ်ခုတည်းကသာ ဒီ code ကို run နိုင်အောင် ကာကွယ်ပေးပါတယ်
            synchronized(this) {
                var instance = INSTANCE

                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "smart_weather_database" // database file ရဲ့ နာမည်
                    ).build()
                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}