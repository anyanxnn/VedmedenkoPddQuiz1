package com.example.vedmedenkopddquiz.ui.catalog

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.data.QuizRepository
import com.example.vedmedenkopddquiz.databinding.ActivityCatalogBinding
import com.example.vedmedenkopddquiz.logic.SignFilter
import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.model.SignCategory
import com.example.vedmedenkopddquiz.ui.BaseActivity
import java.util.concurrent.Executors

class CatalogActivity : BaseActivity() {

    private lateinit var binding: ActivityCatalogBinding
    private val executor = Executors.newSingleThreadExecutor()
    private val adapter = SignAdapter { code -> openSign(code) }
    private var allSigns: List<Sign> = emptyList()
    private var category: SignCategory? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.recyclerSigns.layoutManager = LinearLayoutManager(this)
        binding.recyclerSigns.adapter = adapter

        binding.etSearch.doAfterTextChanged { applyFilter() }
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            category = when (checkedIds.firstOrNull()) {
                R.id.chipWarning -> SignCategory.WARNING
                R.id.chipPriority -> SignCategory.PRIORITY
                R.id.chipProhibiting -> SignCategory.PROHIBITING
                R.id.chipMandatory -> SignCategory.MANDATORY
                R.id.chipSpecial -> SignCategory.SPECIAL
                R.id.chipInfo -> SignCategory.INFO
                else -> null
            }
            applyFilter()
        }

        loadSigns()
    }

    private fun loadSigns() {
        binding.progress.isVisible = true
        executor.execute {
            val signs = runCatching { QuizRepository(this).signs() }.getOrDefault(emptyList())
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                binding.progress.isVisible = false
                allSigns = signs
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        if (allSigns.isEmpty()) return
        val query = binding.etSearch.text?.toString().orEmpty()
        val filtered = SignFilter.apply(allSigns, query, category)
        adapter.submit(filtered)
        binding.tvEmpty.isVisible = filtered.isEmpty()
        binding.recyclerSigns.isVisible = filtered.isNotEmpty()
    }

    private fun openSign(code: String) {
        startActivity(SignDetailActivity.intent(this, code))
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
