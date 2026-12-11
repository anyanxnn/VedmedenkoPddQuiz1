package com.example.vedmedenkopddquiz.util

import android.content.Context
import com.example.vedmedenkopddquiz.R

object Drawables {

    fun byName(context: Context, name: String): Int {
        if (name.isBlank()) return R.drawable.ic_question
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return if (id != 0) id else R.drawable.ic_question
    }
}
