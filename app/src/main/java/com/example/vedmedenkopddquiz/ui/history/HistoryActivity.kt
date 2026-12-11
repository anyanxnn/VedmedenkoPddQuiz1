package com.example.vedmedenkopddquiz.ui.history

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.data.QuizRepository
import com.example.vedmedenkopddquiz.databinding.ActivityHistoryBinding
import com.example.vedmedenkopddquiz.ui.BaseActivity
import com.example.vedmedenkopddquiz.ui.result.ResultActivity
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executors

class HistoryActivity : BaseActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val executor = Executors.newSingleThreadExecutor()
    private val adapter by lazy {
        HistoryAdapter(
            dateFormat = SimpleDateFormat(getString(R.string.history_date_pattern), Locale.forLanguageTag("ru")),
            onClick = { attemptId -> startActivity(ResultActivity.intent(this, attemptId)) },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.recyclerHistory.layoutManager = LinearLayoutManager(this)
        binding.recyclerHistory.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {
        binding.progress.isVisible = true
        executor.execute {
            val attempts = runCatching { QuizRepository(this).history() }.getOrDefault(emptyList())
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                binding.progress.isVisible = false
                binding.tvEmpty.isVisible = attempts.isEmpty()
                adapter.submit(attempts)
            }
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
