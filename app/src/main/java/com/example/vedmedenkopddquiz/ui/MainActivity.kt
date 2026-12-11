package com.example.vedmedenkopddquiz.ui

import android.content.Intent
import android.os.Bundle
import com.example.vedmedenkopddquiz.databinding.ActivityMainBinding
import com.example.vedmedenkopddquiz.model.QuizMode
import com.example.vedmedenkopddquiz.ui.catalog.CatalogActivity
import com.example.vedmedenkopddquiz.ui.history.HistoryActivity
import com.example.vedmedenkopddquiz.ui.quiz.QuizActivity
import com.example.vedmedenkopddquiz.ui.settings.SettingsActivity

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        binding.cardAbout.setOnClickListener { open(AuthorActivity::class.java) }
        binding.cardCatalog.setOnClickListener { open(CatalogActivity::class.java) }
        binding.cardHistory.setOnClickListener { open(HistoryActivity::class.java) }
        binding.cardSettings.setOnClickListener { open(SettingsActivity::class.java) }
        binding.cardTraining.setOnClickListener { startQuiz(QuizMode.TRAINING) }
        binding.cardExam.setOnClickListener { startQuiz(QuizMode.EXAM) }
    }

    private fun startQuiz(mode: QuizMode) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .putExtra(QuizActivity.EXTRA_MODE, mode.storageValue),
        )
    }

    private fun open(activity: Class<*>) {
        startActivity(Intent(this, activity))
    }
}
