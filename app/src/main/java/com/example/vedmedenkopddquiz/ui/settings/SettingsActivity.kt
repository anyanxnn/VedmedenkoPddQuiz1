package com.example.vedmedenkopddquiz.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.data.Prefs
import com.example.vedmedenkopddquiz.databinding.ActivitySettingsBinding
import com.example.vedmedenkopddquiz.ui.AuthorActivity
import com.example.vedmedenkopddquiz.ui.BaseActivity

class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: Prefs
    private var ignoreThemeCallback = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)
        prefs = Prefs(this)

        binding.btnBack.setOnClickListener { finish() }
        binding.cardAuthor.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        setupTheme()
        showVersion()
    }

    private fun setupTheme() {
        ignoreThemeCallback = true
        val radioId = when (prefs.themeMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> R.id.rbThemeLight
            AppCompatDelegate.MODE_NIGHT_YES -> R.id.rbThemeDark
            else -> R.id.rbThemeSystem
        }
        binding.radioGroupTheme.check(radioId)
        ignoreThemeCallback = false

        binding.radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            if (ignoreThemeCallback) return@setOnCheckedChangeListener
            val mode = when (checkedId) {
                R.id.rbThemeLight -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.rbThemeDark -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            if (mode != prefs.themeMode) {
                prefs.themeMode = mode
                AppCompatDelegate.setDefaultNightMode(mode)
            }
        }
    }

    private fun showVersion() {
        val version = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull() ?: "1.0"
        binding.tvVersion.text = getString(R.string.settings_version, version)
    }
}
