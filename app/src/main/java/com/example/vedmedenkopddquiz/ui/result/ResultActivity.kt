package com.example.vedmedenkopddquiz.ui.result

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.data.QuizRepository
import com.example.vedmedenkopddquiz.databinding.ActivityResultBinding
import com.example.vedmedenkopddquiz.databinding.ItemMistakeBinding
import com.example.vedmedenkopddquiz.logic.QuizEngine
import com.example.vedmedenkopddquiz.logic.QuizVerdict
import com.example.vedmedenkopddquiz.logic.TimeFormat
import com.example.vedmedenkopddquiz.model.AttemptDetail
import com.example.vedmedenkopddquiz.model.QuizMode
import com.example.vedmedenkopddquiz.ui.BaseActivity
import com.example.vedmedenkopddquiz.ui.MainActivity
import com.example.vedmedenkopddquiz.ui.history.HistoryActivity
import com.example.vedmedenkopddquiz.ui.quiz.QuizActivity
import com.example.vedmedenkopddquiz.util.Drawables
import java.util.concurrent.Executors

class ResultActivity : BaseActivity() {

    private lateinit var binding: ActivityResultBinding
    private val executor = Executors.newSingleThreadExecutor()
    private var mode = QuizMode.TRAINING

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        val attemptId = intent.getLongExtra(EXTRA_ATTEMPT_ID, -1L)
        if (attemptId <= 0) {
            finish()
            return
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnHome.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            )
            finish()
        }
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        binding.btnRepeat.setOnClickListener {
            startActivity(
                Intent(this, QuizActivity::class.java)
                    .putExtra(QuizActivity.EXTRA_MODE, mode.storageValue),
            )
            finish()
        }

        loadAttempt(attemptId)
    }

    private fun loadAttempt(attemptId: Long) {
        executor.execute {
            val detail = runCatching { QuizRepository(this).attemptDetail(attemptId) }.getOrNull()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                binding.progressLoading.isVisible = false
                if (detail == null) {
                    binding.tvVerdict.text = getString(R.string.result_load_error)
                    binding.tvVerdict.setTextColor(
                        ContextCompat.getColor(this, R.color.wrongAnswerColor),
                    )
                    binding.layoutMistakes.isVisible = false
                    return@runOnUiThread
                }
                showDetail(detail)
            }
        }
    }

    private fun showDetail(detail: AttemptDetail) {
        val attempt = detail.attempt
        mode = attempt.mode
        val verdict = QuizEngine.verdict(attempt.mode, attempt.score, attempt.total)
        val isGood = verdict in setOf(
            QuizVerdict.EXCELLENT,
            QuizVerdict.GOOD,
            QuizVerdict.PASSED,
        )
        val color = ContextCompat.getColor(
            this,
            if (isGood) R.color.correctAnswerColor else R.color.wrongAnswerColor,
        )
        val titleRes = when (verdict) {
            QuizVerdict.EXCELLENT -> R.string.verdict_excellent
            QuizVerdict.GOOD -> R.string.verdict_good
            QuizVerdict.RETRY -> R.string.verdict_retry
            QuizVerdict.PASSED -> R.string.verdict_passed
            QuizVerdict.FAILED -> R.string.verdict_failed
        }
        val hintRes = when (verdict) {
            QuizVerdict.PASSED, QuizVerdict.EXCELLENT -> R.string.verdict_passed_hint
            QuizVerdict.GOOD -> R.string.verdict_good_hint
            QuizVerdict.FAILED, QuizVerdict.RETRY -> R.string.verdict_failed_hint
        }

        with(binding) {
            tvVerdict.setText(titleRes)
            tvVerdict.setTextColor(color)
            tvScore.text = getString(R.string.result_score, attempt.score, attempt.total)
            tvPercent.text = getString(R.string.result_percent, attempt.percent)
            tvTime.text = getString(R.string.result_time, TimeFormat.human(attempt.durationSeconds))
            tvVerdictHint.setText(hintRes)
            tvNoMistakes.isVisible = detail.mistakes.isEmpty()
            layoutMistakes.isVisible = detail.mistakes.isNotEmpty()
        }

        detail.mistakes.forEach { mistake ->
            val item = ItemMistakeBinding.inflate(layoutInflater, binding.layoutMistakes, false)
            item.tvMistakePrompt.text = mistake.prompt
            item.tvMistakeChosen.text = mistake.chosenText?.let {
                getString(R.string.result_your_answer, it)
            } ?: getString(R.string.result_no_answer)
            item.tvMistakeCorrect.text = getString(R.string.result_correct_answer, mistake.correctText)
            item.ivMistakeSign.setImageResource(Drawables.byName(this, mistake.drawableName))
            binding.layoutMistakes.addView(item.root)
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_ATTEMPT_ID = "extra_attempt_id"

        fun intent(context: Context, attemptId: Long): Intent =
            Intent(context, ResultActivity::class.java)
                .putExtra(EXTRA_ATTEMPT_ID, attemptId)
    }
}
