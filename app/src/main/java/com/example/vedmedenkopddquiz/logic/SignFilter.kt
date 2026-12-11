package com.example.vedmedenkopddquiz.logic

import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.model.SignCategory

object SignFilter {

    fun apply(signs: List<Sign>, query: String, category: SignCategory?): List<Sign> {
        val needle = normalize(query)
        return signs
            .asSequence()
            .filter { category == null || it.category == category }
            .filter { sign ->
                needle.isEmpty() ||
                    normalize(sign.name).contains(needle) ||
                    normalize(sign.number).contains(needle) ||
                    normalize(sign.description).contains(needle) ||
                    normalize(sign.category.label).contains(needle)
            }
            .sortedBy { normalize(it.name) }
            .toList()
    }

    fun normalize(value: String): String =
        value.trim().lowercase().replace('ё', 'е')
}
