package com.example.vedmedenkopddquiz.ui.quiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.databinding.ActivityQuizBinding
import com.example.vedmedenkopddquiz.logic.TimeFormat
import com.example.vedmedenkopddquiz.model.Question
import com.example.vedmedenkopddquiz.model.QuizMode
import com.example.vedmedenkopddquiz.ui.BaseActivity
import com.example.vedmedenkopddquiz.ui.result.ResultActivity
import com.example.vedmedenkopddquiz.util.Drawables
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class QuizActivity : BaseActivity() {

    private lateinit var binding: ActivityQuizBinding
    private val viewModel: QuizViewModel by viewModels()
    private var mode: QuizMode = QuizMode.TRAINING
    private var resultLaunched = false

    private val optionLayouts: List<LinearLayout>
        get() = with(binding) { listOf(layoutAnswer1, layoutAnswer2, layoutAnswer3, layoutAnswer4) }
    private val optionNumbers: List<TextView>
        get() = with(binding) {
            listOf(tvVariantNumber1, tvVariantNumber2, tvVariantNumber3, tvVariantNumber4)
        }
    private val optionValues: List<TextView>
        get() = with(binding) {
            listOf(tvVariantValue1, tvVariantValue2, tvVariantValue3, tvVariantValue4)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        mode = QuizMode.fromStorage(intent.getStringExtra(EXTRA_MODE))
        viewModel.start(mode)

        optionLayouts.forEachIndexed { index, layout ->
            layout.setOnClickListener { viewModel.selectAnswer(index) }
        }

        binding.btnAction.setOnClickListener {
            val state = viewModel.state.value ?: return@setOnClickListener
            when {
                state.error != null -> viewModel.retry()
                state.selectedIndex == null -> viewModel.skipQuestion()
                else -> viewModel.next()
            }
        }
        binding.btnClose.setOnClickListener { confirmExit() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = confirmExit()
        })

        viewModel.state.observe(this) { state ->
            render(state)
            if (state.attemptId != null && !resultLaunched) {
                resultLaunched = true
                startActivity(ResultActivity.intent(this, state.attemptId))
                finish()
            }
        }
    }

    private fun render(state: QuizUiState) {
        binding.progressBar.progress = if (state.total > 0) {
            (state.index + 1) * 100 / state.total
        } else {
            0
        }
        binding.tvProgress.text = getString(R.string.quiz_progress, state.index + 1, state.total)

        binding.tvTimer.isVisible = state.mode == QuizMode.EXAM && !state.loading && !state.finished
        binding.tvTimer.text = TimeFormat.clock(state.timeLeftSeconds)
        binding.tvTimer.setTextColor(
            ContextCompat.getColor(
                this,
                if (state.timeLeftSeconds <= 60) R.color.wrongAnswerColor else R.color.appOnSurface,
            ),
        )

        if (state.loading) {
            showPlaceholder(getString(R.string.quiz_loading), actionVisible = false)
            return
        }
        if (state.error != null) {
            showPlaceholder(getString(R.string.quiz_error), state.error)
            return
        }
        val question = state.currentQuestion ?: return
        if (state.finished) {
            binding.btnAction.isVisible = false
            return
        }

        binding.layoutVariants.isVisible = true
        binding.ivSign.isVisible = true
        binding.ivSign.setImageResource(Drawables.byName(this, question.drawableName))
        binding.tvPrompt.text = question.prompt

        optionLayouts.forEachIndexed { index, layout ->
            optionValues[index].text = question.options[index]
            markNeutral(layout, optionNumbers[index], optionValues[index])
        }

        val selected = state.selectedIndex
        if (selected != null) {
            if (state.mode == QuizMode.TRAINING) {
                val correctIndex = question.correctIndex
                markCorrect(
                    optionLayouts[correctIndex],
                    optionNumbers[correctIndex],
                    optionValues[correctIndex],
                )
                if (selected != correctIndex) {
                    markWrong(optionLayouts[selected], optionNumbers[selected], optionValues[selected])
                }
                showFeedback(question, selected == question.correctIndex)
            } else {
                markSelected(optionLayouts[selected], optionNumbers[selected], optionValues[selected])
            }
        } else {
            binding.layoutFeedback.isVisible = false
        }

        binding.btnAction.isVisible = state.selectedIndex != null || state.mode == QuizMode.TRAINING
        binding.btnAction.text = when {
            state.selectedIndex == null -> getString(R.string.quiz_skip)
            state.isLastQuestion -> getString(R.string.quiz_finish)
            else -> getString(R.string.quiz_next)
        }
    }

    private fun showPlaceholder(title: String, detail: String? = null, actionVisible: Boolean = true) {
        binding.ivSign.isVisible = false
        binding.layoutVariants.isVisible = false
        binding.layoutFeedback.isVisible = false
        binding.tvPrompt.text = if (detail.isNullOrBlank()) title else "$title\n\n$detail"
        binding.btnAction.isVisible = actionVisible
        binding.btnAction.text = getString(R.string.quiz_retry)
    }

    private fun showFeedback(question: Question, isCorrect: Boolean) {
        val color = ContextCompat.getColor(
            this,
            if (isCorrect) R.color.correctAnswerColor else R.color.wrongAnswerColor,
        )
        with(binding) {
            layoutFeedback.isVisible = true
            ivFeedbackIcon.setImageResource(if (isCorrect) R.drawable.ic_correct else R.drawable.ic_wrong)
            tvFeedbackTitle.text = getString(if (isCorrect) R.string.quiz_correct else R.string.quiz_wrong)
            tvFeedbackTitle.setTextColor(color)
            tvFeedbackCorrect.text = getString(R.string.quiz_correct_answer, question.correctOption)
            tvFeedbackExplanation.text = question.explanation
        }
    }

    private fun markNeutral(layout: LinearLayout, number: TextView, value: TextView) {
        layout.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_containers)
        number.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_variants)
        number.setTextColor(ContextCompat.getColor(this, R.color.textVariantsColor))
        value.setTextColor(ContextCompat.getColor(this, R.color.textVariantsColor))
    }

    private fun markCorrect(layout: LinearLayout, number: TextView, value: TextView) {
        layout.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_containers_correct)
        number.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_variants_correct)
        number.setTextColor(ContextCompat.getColor(this, R.color.white))
        value.setTextColor(ContextCompat.getColor(this, R.color.correctAnswerColor))
    }

    private fun markWrong(layout: LinearLayout, number: TextView, value: TextView) {
        layout.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_containers_wrong)
        number.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_variants_wrong)
        number.setTextColor(ContextCompat.getColor(this, R.color.white))
        value.setTextColor(ContextCompat.getColor(this, R.color.wrongAnswerColor))
    }

    private fun markSelected(layout: LinearLayout, number: TextView, value: TextView) {
        layout.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_containers_selected)
        number.background = ContextCompat.getDrawable(this, R.drawable.shape_rounded_variants_selected)
        number.setTextColor(ContextCompat.getColor(this, R.color.onPrimary))
        value.setTextColor(ContextCompat.getColor(this, R.color.appOnSurface))
    }

    private fun confirmExit() {
        val state = viewModel.state.value
        val hasProgress = state != null && (state.index > 0 || state.selectedIndex != null)
        if (!hasProgress) {
            finish()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.quiz_exit_title)
            .setMessage(R.string.quiz_exit_message)
            .setNegativeButton(R.string.quiz_exit_no, null)
            .setPositiveButton(R.string.quiz_exit_yes) { _, _ -> finish() }
            .show()
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
    }
}
