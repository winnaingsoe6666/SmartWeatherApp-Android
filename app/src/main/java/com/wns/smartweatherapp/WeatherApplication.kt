package com.wns.smartweatherapp

import android.app.Application

class WeatherApplication : Application() {
    // 'by lazy' ကိုသုံးခြင်းဖြင့် database ကို ပထမဆုံးအကြိမ် ခေါ်သုံးမှသာ တည်ဆောက်မှာဖြစ်လို့ performance ပိုကောင်းစေပါတယ်
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}