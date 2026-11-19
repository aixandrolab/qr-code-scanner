// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class AboutActivity : AppCompatActivity() {

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_about)

        val backButton = findViewById<ImageView>(R.id.backButton)
        val versionText = findViewById<TextView>(R.id.tv_version)
        val githubCard = findViewById<TextView>(R.id.tv_github)
        val releasesCard = findViewById<TextView>(R.id.tv_releases)

        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        versionText.text = "Version ${packageInfo.versionName}"

        backButton.setOnClickListener { finish() }

        githubCard.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/aixandrolab/qr-code-scanner".toUri()))
        }

        releasesCard.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/aixandrolab/qr-code-scanner/releases/latest".toUri()))
        }
    }
}