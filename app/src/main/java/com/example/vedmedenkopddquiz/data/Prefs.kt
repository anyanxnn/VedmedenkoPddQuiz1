package com.example.vedmedenkopddquiz.data

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class Prefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("pdd_quiz_prefs", Context.MODE_PRIVATE)

    var themeMode: Int
        get() = prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) = prefs.edit().putInt(KEY_THEME, value).apply()

    private companion object {
        const val KEY_THEME = "theme"
    }
}
