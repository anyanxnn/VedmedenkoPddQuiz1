package com.example.vedmedenkopddquiz.model

data class QuizAttempt(
    val id: Long,
    val mode: QuizMode,
    val score: Int,
    val total: Int,
    val createdAt: Long,
    val durationSeconds: Int,
) {
    val percent: Int
        get() = if (total == 0) 0 else Math.round(score * 100f / total)
}

data class AttemptAnswer(
    val prompt: String,
    val chosenText: String?,
    val correctText: String,
    val isCorrect: Boolean,
    val signCode: String,
    val drawableName: String,
)

data class AttemptDetail(
    val attempt: QuizAttempt,
    val mistakes: List<AttemptAnswer>,
)
