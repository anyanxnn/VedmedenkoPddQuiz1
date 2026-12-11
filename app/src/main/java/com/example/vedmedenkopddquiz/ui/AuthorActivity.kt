package com.example.vedmedenkopddquiz.ui

import android.os.Bundle
import com.example.vedmedenkopddquiz.databinding.ActivityAuthorBinding

class AuthorActivity : BaseActivity() {

    private lateinit var binding: ActivityAuthorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root)

        binding.btnBack.setOnClickListener { finish() }
    }
}
