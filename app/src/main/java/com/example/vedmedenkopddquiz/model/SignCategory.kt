package com.example.vedmedenkopddquiz.model

/**
 * Группа дорожных знаков. Значение [remoteName] совпадает с ключом
 * в открытом наборе данных, который загружается по сети.
 */
enum class SignCategory(val label: String) {
    WARNING("Предупреждающие"),
    PRIORITY("Знаки приоритета"),
    PROHIBITING("Запрещающие"),
    MANDATORY("Предписывающие"),
    SPECIAL("Особые предписания"),
    INFO("Информационные"),
}
