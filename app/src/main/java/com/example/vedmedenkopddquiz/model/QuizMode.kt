package com.example.vedmedenkopddquiz.model

enum class QuizMode(val storageValue: String, val questionCount: Int, val timeLimitSeconds: Int) {
    TRAINING("training", 10, 0),
    EXAM("exam", 20, 20 * 60);

    companion object {
        fun fromStorage(value: String?): QuizMode =
            entries.firstOrNull { it.storageValue == value } ?: TRAINING
    }
}
