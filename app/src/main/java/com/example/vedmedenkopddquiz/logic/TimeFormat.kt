package com.example.vedmedenkopddquiz.logic

import java.util.Locale

object TimeFormat {

    fun clock(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        return String.format(Locale.US, "%02d:%02d", safe / 60, safe % 60)
    }

    fun human(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return when {
            minutes == 0 -> "$seconds с"
            seconds == 0 -> "$minutes мин"
            else -> "$minutes мин $seconds с"
        }
    }
}
