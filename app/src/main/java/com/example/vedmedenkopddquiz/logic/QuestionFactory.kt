package com.example.vedmedenkopddquiz.logic

import com.example.vedmedenkopddquiz.model.Question
import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.model.SignCategory
import kotlin.random.Random

data class GeneratedQuestion(
    val sign: Sign,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Собирает вопросы из справочника знаков. Варианты ответа перемешиваются,
 * поэтому правильный ответ не стоит всё время на одном месте.
 */
object QuestionFactory {

    fun buildAll(signs: List<Sign>): List<GeneratedQuestion> {
        require(signs.size >= 4) { "Для вариантов ответа нужно минимум четыре знака" }
        return signs.flatMapIndexed { index, sign ->
            listOf(
                meaningQuestion(sign, signs, Random(index * 31 + 7)),
                categoryQuestion(sign, Random(index * 17 + 3)),
            )
        }
    }

    fun meaningQuestion(sign: Sign, allSigns: List<Sign>, random: Random): GeneratedQuestion {
        val sameCategory = allSigns
            .filter { it.code != sign.code && it.category == sign.category }
            .shuffled(random)
        val otherSigns = allSigns
            .filter { it.code != sign.code && it.category != sign.category }
            .shuffled(random)
        val distractors = (sameCategory + otherSigns)
            .distinctBy { it.name }
            .take(3)
        check(distractors.size == 3) { "Недостаточно знаков для вопроса о ${sign.code}" }

        val correct = sign.name
        val options = (distractors.map { it.name } + correct).shuffled(random)
        return GeneratedQuestion(
            sign = sign,
            prompt = "Что означает этот знак?",
            options = options,
            correctIndex = options.indexOf(correct),
            explanation = "Знак ${sign.number} «${sign.name}». ${sign.description}",
        )
    }

    fun categoryQuestion(sign: Sign, random: Random): GeneratedQuestion {
        val otherCategories = SignCategory.entries
            .filter { it != sign.category }
            .shuffled(random)
            .take(3)
        val correct = sign.category.label
        val options = (otherCategories.map { it.label } + correct).shuffled(random)
        return GeneratedQuestion(
            sign = sign,
            prompt = "К какой группе относится знак ${sign.number}?",
            options = options,
            correctIndex = options.indexOf(correct),
            explanation = "Знак ${sign.number} «${sign.name}» относится к группе «${sign.category.label}».",
        )
    }

    fun toQuestion(generated: GeneratedQuestion, id: Long = 0): Question = Question(
        id = id,
        signCode = generated.sign.code,
        signNumber = generated.sign.number,
        drawableName = generated.sign.drawableName,
        prompt = generated.prompt,
        options = generated.options,
        correctIndex = generated.correctIndex,
        explanation = generated.explanation,
    )
}
