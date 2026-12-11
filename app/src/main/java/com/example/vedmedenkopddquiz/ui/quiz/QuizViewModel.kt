package com.example.vedmedenkopddquiz.ui.quiz

import android.app.Application
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.vedmedenkopddquiz.data.QuizRepository
import com.example.vedmedenkopddquiz.logic.QuizEngine
import com.example.vedmedenkopddquiz.model.Question
import com.example.vedmedenkopddquiz.model.QuizMode
import java.util.concurrent.Executors

data class QuizUiState(
    val mode: QuizMode = QuizMode.TRAINING,
    val loading: Boolean = true,
    val questions: List<Question> = emptyList(),
    val index: Int = 0,
    val selectedIndex: Int? = null,
    val revealed: Boolean = false,
    val score: Int = 0,
    val finished: Boolean = false,
    val attemptId: Long? = null,
    val timeLeftSeconds: Int = 0,
    val error: String? = null,
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(index)

    val total: Int
        get() = questions.size

    val isLastQuestion: Boolean
        get() = questions.isNotEmpty() && index == questions.lastIndex
}

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuizRepository(application)
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableLiveData(QuizUiState())
    val state: LiveData<QuizUiState> = _state

    private var answers: MutableList<Int> = mutableListOf()
    private var startedMode: QuizMode? = null
    private var startedAt = 0L
    private var timer: CountDownTimer? = null
    private var saving = false

    fun start(mode: QuizMode) {
        if (startedMode == mode) return
        startedMode = mode
        _state.value = QuizUiState(mode = mode, loading = true)

        executor.execute {            runCatching { repository.questions() }
                .onSuccess { all ->
                    val picked = QuizEngine.pickQuestions(all, mode)
                    if (picked.isEmpty()) {
                        _state.postValue(
                            QuizUiState(mode = mode, loading = false, error = "Вопросы не найдены"),
                        )
                        return@onSuccess
                    }
                    answers = MutableList(picked.size) { -1 }
                    startedAt = System.currentTimeMillis()
                    mainHandler.post {
                        _state.value = QuizUiState(
                            mode = mode,
                            loading = false,
                            questions = picked,
                            timeLeftSeconds = mode.timeLimitSeconds,
                        )
                        if (mode.timeLimitSeconds > 0) startTimer(mode.timeLimitSeconds)
                    }
                }
                .onFailure { error ->
                    _state.postValue(
                        QuizUiState(
                            mode = mode,
                            loading = false,
                            error = error.message ?: "Не удалось загрузить вопросы",
                        ),
                    )
                }
        }
    }

    fun retry() {
        val current = _state.value ?: return
        startedMode = null
        start(current.mode)
    }

    fun selectAnswer(index: Int) {
        val current = _state.value ?: return
        val question = current.currentQuestion ?: return
        if (current.finished || current.loading) return
        if (current.selectedIndex != null) return
        if (index !in question.options.indices) return

        answers[current.index] = index
        val isCorrect = index == question.correctIndex
        _state.value = current.copy(
            selectedIndex = index,
            revealed = current.mode == QuizMode.TRAINING,
            score = if (current.mode == QuizMode.TRAINING && isCorrect) current.score + 1 else current.score,
        )
    }

    fun skipQuestion() {
        val current = _state.value ?: return
        if (current.mode != QuizMode.TRAINING || current.finished || current.selectedIndex != null) return
        answers[current.index] = -1
        next()
    }

    fun next() {
        val current = _state.value ?: return
        if (current.finished || current.loading) return
        if (current.selectedIndex == null && current.mode != QuizMode.TRAINING) return
        if (current.index < current.questions.lastIndex) {
            _state.value = current.copy(
                index = current.index + 1,
                selectedIndex = null,
                revealed = false,
            )
        } else {
            finish()
        }
    }

    fun finish() {
        val current = _state.value ?: return
        if (current.finished || saving || current.questions.isEmpty()) return
        saving = true
        timer?.cancel()
        timer = null

        val elapsed = if (current.mode.timeLimitSeconds > 0) {
            current.mode.timeLimitSeconds - current.timeLeftSeconds
        } else {
            ((System.currentTimeMillis() - startedAt) / 1000).toInt()
        }.coerceAtLeast(0)

        _state.value = current.copy(finished = true)

        executor.execute {
            val attemptId = runCatching {
                repository.saveAttempt(current.mode, current.questions, answers, elapsed)
            }.getOrNull()
            if (attemptId == null) {
                saving = false
                _state.postValue(_state.value?.copy(error = "Не удалось сохранить результат"))
            } else {
                _state.postValue(_state.value?.copy(attemptId = attemptId))
            }
        }
    }

    private fun startTimer(seconds: Int) {
        timer?.cancel()
        timer = object : CountDownTimer(seconds * 1000L, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                val left = ((millisUntilFinished + 999) / 1000).toInt()
                val current = _state.value ?: return
                if (!current.finished) {
                    _state.value = current.copy(timeLeftSeconds = left)
                }
            }

            override fun onFinish() {
                finish()
            }
        }.start()
    }

    override fun onCleared() {
        timer?.cancel()
        executor.shutdownNow()
        super.onCleared()
    }
}
