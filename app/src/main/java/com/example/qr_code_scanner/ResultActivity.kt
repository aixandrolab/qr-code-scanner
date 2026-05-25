// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val tvResult = findViewById<TextView>(R.id.tv_result)
        val btnScanAgain = findViewById<Button>(R.id.btn_scan_again)
        val btnGitHub = findViewById<Button>(R.id.btn_github)

        val scannedText = intent.getStringExtra("scanned_text") ?: "Scan Error"
        tvResult.text = scannedText

        tvResult.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("QR Code", scannedText)
            clipboard.setPrimaryClip(clip)
            val rootView = window.decorView.findViewById<View>(android.R.id.content)
            SnackBarHelper.showSnackBar(rootView,"Text copied...", true)
        }

        btnScanAgain.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        btnGitHub.setOnClickListener {
            val url = "https://github.com/aixandrolab/qr-code-scanner"

            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            startActivity(intent)
        }
    }
}