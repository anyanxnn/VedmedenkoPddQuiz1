package com.example.vedmedenkopddquiz.model

data class Question(
    val id: Long,
    val signCode: String,
    val signNumber: String,
    val drawableName: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val source: String = SOURCE_LOCAL,
) {
    val correctOption: String
        get() = options[correctIndex]

    companion object {
        const val SOURCE_LOCAL = "local"
    }
}
