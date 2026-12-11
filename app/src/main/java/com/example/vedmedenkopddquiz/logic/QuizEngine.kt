package com.example.vedmedenkopddquiz.logic

import com.example.vedmedenkopddquiz.model.Question
import com.example.vedmedenkopddquiz.model.QuizMode
import kotlin.math.roundToInt
import kotlin.random.Random

enum class QuizVerdict { EXCELLENT, GOOD, RETRY, PASSED, FAILED }

object QuizEngine {

    fun pickQuestions(all: List<Question>, mode: QuizMode, random: Random = Random.Default): List<Question> =
        all.shuffled(random).take(mode.questionCount)

    fun countCorrect(questions: List<Question>, chosenAnswers: List<Int>): Int =
        questions.indices.count { index ->
            index < chosenAnswers.size && chosenAnswers[index] == questions[index].correctIndex
        }

    fun percent(score: Int, total: Int): Int =
        if (total <= 0) 0 else (score * 100f / total).roundToInt()

    fun isExamPassed(score: Int, total: Int): Boolean =
        total > 0 && score * 100 >= total * 90

    fun verdict(mode: QuizMode, score: Int, total: Int): QuizVerdict = when (mode) {
        QuizMode.EXAM -> if (isExamPassed(score, total)) QuizVerdict.PASSED else QuizVerdict.FAILED
        QuizMode.TRAINING -> when {
            percent(score, total) >= 90 -> QuizVerdict.EXCELLENT
            percent(score, total) >= 60 -> QuizVerdict.GOOD
            else -> QuizVerdict.RETRY
        }
    }
}
