package com.example.vedmedenkopddquiz.logic

import com.example.vedmedenkopddquiz.data.SignCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuestionFactoryTest {

    private val signs = SignCatalog.signs
    private val questions = QuestionFactory.buildAll(signs)

    @Test
    fun buildAll_createsTwoQuestionsPerSign() {
        assertEquals(signs.size * 2, questions.size)
        assertEquals(signs.map { it.code }.toSet(), questions.map { it.sign.code }.toSet())
    }

    @Test
    fun everyQuestion_hasFourUniqueOptions() {
        questions.forEach { question ->
            assertEquals("Вопрос о ${question.sign.code}", 4, question.options.size)
            assertEquals(
                "Повтор варианта в вопросе о ${question.sign.code}",
                question.options.size,
                question.options.distinct().size,
            )
        }
    }

    @Test
    fun correctIndex_pointsToCorrectOption() {
        questions.forEach { question ->
            assertTrue(question.correctIndex in 0..3)
            val correct = question.options[question.correctIndex]
            assertTrue(
                "Вопрос о ${question.sign.code}: $correct",
                correct == question.sign.name || correct == question.sign.category.label,
            )
        }
    }

    @Test
    fun meaningQuestion_hasSignNameInOptions() {
        val question = QuestionFactory.meaningQuestion(signs.first(), signs, Random(1))
        assertTrue(question.options.contains(signs.first().name))
        assertEquals(signs.first().name, question.options[question.correctIndex])
    }

    @Test
    fun categoryQuestion_hasFourDifferentCategories() {
        val question = QuestionFactory.categoryQuestion(signs.first(), Random(2))
        assertEquals(4, question.options.distinct().size)
        assertEquals(signs.first().category.label, question.options[question.correctIndex])
    }

    @Test
    fun optionsPositions_areNotFixed() {
        val positions = signs.mapIndexed { index, sign ->
            QuestionFactory.meaningQuestion(sign, signs, Random(index * 31 + 7)).correctIndex
        }
        assertTrue("Правильный ответ всегда на одной позиции", positions.distinct().size > 1)
    }
}
