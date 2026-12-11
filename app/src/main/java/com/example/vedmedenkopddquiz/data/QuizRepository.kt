package com.example.vedmedenkopddquiz.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.vedmedenkopddquiz.logic.QuizEngine
import com.example.vedmedenkopddquiz.model.AttemptAnswer
import com.example.vedmedenkopddquiz.model.AttemptDetail
import com.example.vedmedenkopddquiz.model.Question
import com.example.vedmedenkopddquiz.model.QuizAttempt
import com.example.vedmedenkopddquiz.model.QuizMode
import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.model.SignCategory

data class QuizStats(
    val attemptCount: Int,
    val bestPercent: Int,
    val averagePercent: Int,
)

class QuizRepository(context: Context) {

    private val helper = QuizDbHelper(context.applicationContext)

    fun signs(): List<Sign> = helper.readableDatabase.query(
        "signs", null, null, null, null, null, "name COLLATE NOCASE",
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.toSign()) } }

    fun sign(code: String): Sign? = helper.readableDatabase.query(
        "signs", null, "code = ?", arrayOf(code), null, null, null,
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toSign() else null }

    fun questions(): List<Question> = helper.readableDatabase.query(
        "questions", null, null, null, null, null, "id",
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val signCode = cursor.getString(cursor.getColumnIndexOrThrow("sign_code"))
                val signNumber = SignCatalog.byCode[signCode]?.number.orEmpty()
                val sign = SignCatalog.byCode[signCode]
                add(
                    Question(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        signCode = signCode,
                        signNumber = signNumber,
                        drawableName = sign?.drawableName.orEmpty(),
                        prompt = cursor.getString(cursor.getColumnIndexOrThrow("prompt")),
                        options = listOf(
                            cursor.getString(cursor.getColumnIndexOrThrow("option_1")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_2")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_3")),
                            cursor.getString(cursor.getColumnIndexOrThrow("option_4")),
                        ),
                        correctIndex = cursor.getInt(cursor.getColumnIndexOrThrow("correct_index")),
                        explanation = cursor.getString(cursor.getColumnIndexOrThrow("explanation")),
                        source = cursor.getString(cursor.getColumnIndexOrThrow("source")),
                    ),
                )
            }
        }
    }

    fun saveAttempt(
        mode: QuizMode,
        questions: List<Question>,
        chosenAnswers: List<Int>,
        durationSeconds: Int,
    ): Long {
        val db = helper.writableDatabase
        val score = QuizEngine.countCorrect(questions, chosenAnswers)
        db.beginTransaction()
        try {
            val attemptId = db.insertOrThrow(
                "attempts",
                null,
                ContentValues().apply {
                    put("mode", mode.storageValue)
                    put("score", score)
                    put("total", questions.size)
                    put("created_at", System.currentTimeMillis())
                    put("duration_sec", durationSeconds)
                },
            )
            questions.forEachIndexed { index, question ->
                val chosen = chosenAnswers.getOrNull(index) ?: -1
                val chosenText = question.options.getOrNull(chosen)
                db.insertOrThrow(
                    "answers",
                    null,
                    ContentValues().apply {
                        put("attempt_id", attemptId)
                        put("prompt", question.prompt)
                        put("chosen_text", chosenText)
                        put("correct_text", question.correctOption)
                        put("is_correct", if (chosen == question.correctIndex) 1 else 0)
                        put("sign_code", question.signCode)
                        put("drawable", question.drawableName)
                    },
                )
            }
            db.setTransactionSuccessful()
            return attemptId
        } finally {
            db.endTransaction()
        }
    }

    fun history(limit: Int = 50): List<QuizAttempt> = helper.readableDatabase.query(
        "attempts", null, null, null, null, null, "created_at DESC", limit.toString(),
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    QuizAttempt(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        mode = QuizMode.fromStorage(cursor.getString(cursor.getColumnIndexOrThrow("mode"))),
                        score = cursor.getInt(cursor.getColumnIndexOrThrow("score")),
                        total = cursor.getInt(cursor.getColumnIndexOrThrow("total")),
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        durationSeconds = cursor.getInt(cursor.getColumnIndexOrThrow("duration_sec")),
                    ),
                )
            }
        }
    }

    fun attemptDetail(attemptId: Long): AttemptDetail? {
        val attempt = helper.readableDatabase.query(
            "attempts", null, "id = ?", arrayOf(attemptId.toString()), null, null, null,
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            QuizAttempt(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                mode = QuizMode.fromStorage(cursor.getString(cursor.getColumnIndexOrThrow("mode"))),
                score = cursor.getInt(cursor.getColumnIndexOrThrow("score")),
                total = cursor.getInt(cursor.getColumnIndexOrThrow("total")),
                createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                durationSeconds = cursor.getInt(cursor.getColumnIndexOrThrow("duration_sec")),
            )
        }

        val mistakes = helper.readableDatabase.query(
            "answers", null, "attempt_id = ? AND is_correct = 0", arrayOf(attemptId.toString()),
            null, null, "id",
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        AttemptAnswer(
                            prompt = cursor.getString(cursor.getColumnIndexOrThrow("prompt")),
                            chosenText = cursor.getStringOrNull("chosen_text"),
                            correctText = cursor.getString(cursor.getColumnIndexOrThrow("correct_text")),
                            isCorrect = false,
                            signCode = cursor.getString(cursor.getColumnIndexOrThrow("sign_code")),
                            drawableName = cursor.getString(cursor.getColumnIndexOrThrow("drawable")),
                        ),
                    )
                }
            }
        }
        return AttemptDetail(attempt, mistakes)
    }

    fun stats(): QuizStats {
        helper.readableDatabase.rawQuery(
            "SELECT COUNT(*), MAX(score * 100.0 / total), AVG(score * 100.0 / total) FROM attempts WHERE total > 0",
            null,
        ).use { cursor ->
            if (!cursor.moveToFirst()) return QuizStats(0, 0, 0)
            return QuizStats(
                attemptCount = cursor.getInt(0),
                bestPercent = if (cursor.isNull(1)) 0 else cursor.getInt(1),
                averagePercent = if (cursor.isNull(2)) 0 else cursor.getInt(2),
            )
        }
    }

    private fun Cursor.toSign(): Sign {
        val categoryName = getString(getColumnIndexOrThrow("category"))
        val category = SignCategory.entries.firstOrNull { it.name == categoryName } ?: SignCategory.WARNING
        return Sign(
            code = getString(getColumnIndexOrThrow("code")),
            number = getString(getColumnIndexOrThrow("number")),
            name = getString(getColumnIndexOrThrow("name")),
            category = category,
            description = getString(getColumnIndexOrThrow("description")),
            drawableName = getString(getColumnIndexOrThrow("drawable")),
        )
    }

    private fun Cursor.getStringOrNull(column: String): String? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getString(index)
    }
}
