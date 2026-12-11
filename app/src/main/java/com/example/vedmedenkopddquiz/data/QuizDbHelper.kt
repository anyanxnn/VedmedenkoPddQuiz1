package com.example.vedmedenkopddquiz.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.vedmedenkopddquiz.logic.QuestionFactory

class QuizDbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE signs (
                code TEXT PRIMARY KEY,
                number TEXT NOT NULL,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                description TEXT NOT NULL,
                drawable TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sign_code TEXT NOT NULL,
                prompt TEXT NOT NULL,
                option_1 TEXT NOT NULL,
                option_2 TEXT NOT NULL,
                option_3 TEXT NOT NULL,
                option_4 TEXT NOT NULL,
                correct_index INTEGER NOT NULL,
                explanation TEXT NOT NULL,
                source TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mode TEXT NOT NULL,
                score INTEGER NOT NULL,
                total INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                duration_sec INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE answers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                attempt_id INTEGER NOT NULL,
                prompt TEXT NOT NULL,
                chosen_text TEXT,
                correct_text TEXT NOT NULL,
                is_correct INTEGER NOT NULL,
                sign_code TEXT NOT NULL,
                drawable TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_answers_attempt ON answers(attempt_id)")
        seedSignsAndQuestions(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS answers")
        db.execSQL("DROP TABLE IF EXISTS attempts")
        db.execSQL("DROP TABLE IF EXISTS questions")
        db.execSQL("DROP TABLE IF EXISTS signs")
        onCreate(db)
    }

    private fun seedSignsAndQuestions(db: SQLiteDatabase) {
        val signs = SignCatalog.signs
        val insertSign = db.compileStatement(
            "INSERT INTO signs (code, number, name, category, description, drawable) VALUES (?, ?, ?, ?, ?, ?)",
        )
        signs.forEach { sign ->
            insertSign.clearBindings()
            insertSign.bindString(1, sign.code)
            insertSign.bindString(2, sign.number)
            insertSign.bindString(3, sign.name)
            insertSign.bindString(4, sign.category.name)
            insertSign.bindString(5, sign.description)
            insertSign.bindString(6, sign.drawableName)
            insertSign.executeInsert()
        }

        val insertQuestion = db.compileStatement(
            """
            INSERT INTO questions
                (sign_code, prompt, option_1, option_2, option_3, option_4, correct_index, explanation, source)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
        )
        QuestionFactory.buildAll(signs).forEach { question ->
            val options = question.options
            insertQuestion.clearBindings()
            insertQuestion.bindString(1, question.sign.code)
            insertQuestion.bindString(2, question.prompt)
            insertQuestion.bindString(3, options[0])
            insertQuestion.bindString(4, options[1])
            insertQuestion.bindString(5, options[2])
            insertQuestion.bindString(6, options[3])
            insertQuestion.bindLong(7, question.correctIndex.toLong())
            insertQuestion.bindString(8, question.explanation)
            insertQuestion.bindString(9, "local")
            insertQuestion.executeInsert()
        }
    }

    companion object {
        private const val DB_NAME = "pdd_quiz.db"
        private const val DB_VERSION = 2
    }
}
