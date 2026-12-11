package com.example.vedmedenkopddquiz

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.vedmedenkopddquiz.data.Prefs

class PddQuizApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(Prefs(this).themeMode)
    }
}
