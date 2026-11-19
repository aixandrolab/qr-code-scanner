// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class DisclaimerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_disclaimer)

        val tvDisclaimer = findViewById<TextView>(R.id.tv_disclaimer)
        val btnAccept = findViewById<Button>(R.id.btn_disclaimer_accept)
        val btnDecline = findViewById<Button>(R.id.btn_disclaimer_decline)

        tvDisclaimer.text = resources.openRawResource(R.raw.disclaimer)
            .bufferedReader()
            .use { it.readText() }

        btnAccept.setOnClickListener {
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DISCLAIMER_ACCEPTED, true)
                .apply()
            startActivity(Intent(this, PermissionActivity::class.java))
            finish()
        }

        btnDecline.setOnClickListener {
            finishAffinity()
        }
    }

    companion object {
        const val PREFS_NAME = "qr_code_scanner_prefs"
        const val KEY_DISCLAIMER_ACCEPTED = "disclaimer_accepted"
    }
}