package com.example.vedmedenkopddquiz.ui.catalog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.data.QuizRepository
import com.example.vedmedenkopddquiz.databinding.ActivitySignDetailBinding
import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.ui.BaseActivity
import com.example.vedmedenkopddquiz.util.Drawables
import java.util.concurrent.Executors

class SignDetailActivity : BaseActivity() {

    private lateinit var binding: ActivitySignDetailBinding
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val code = intent.getStringExtra(EXTRA_SIGN_CODE)
        if (code.isNullOrBlank()) {
            finish()
            return
        }
        loadSign(code)
    }

    private fun loadSign(code: String) {
        executor.execute {
            val sign = runCatching { QuizRepository(this).sign(code) }.getOrNull()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                if (sign == null) {
                    finish()
                    return@runOnUiThread
                }
                bind(sign)
            }
        }
    }

    private fun bind(sign: Sign) {
        binding.ivSign.setImageResource(Drawables.byName(this, sign.drawableName))
        binding.tvName.text = sign.name
        binding.tvMeta.text = getString(R.string.catalog_meta, sign.number, sign.category.label)
        binding.tvShortDescription.text = sign.description
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_SIGN_CODE = "extra_sign_code"

        fun intent(context: Context, signCode: String): Intent =
            Intent(context, SignDetailActivity::class.java)
                .putExtra(EXTRA_SIGN_CODE, signCode)
    }
}
