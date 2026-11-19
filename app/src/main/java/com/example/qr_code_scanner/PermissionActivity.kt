// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class PermissionActivity : AppCompatActivity() {
    private val CAMERA_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        val prefs = getSharedPreferences(DisclaimerActivity.PREFS_NAME, MODE_PRIVATE)
        val accepted = prefs.getBoolean(DisclaimerActivity.KEY_DISCLAIMER_ACCEPTED, false)
        if (!accepted) {
            startActivity(Intent(this, DisclaimerActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_permissions)

        val btnAllow = findViewById<Button>(R.id.btn_allow)
        val btnExit = findViewById<Button>(R.id.btn_exit)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED) {
            openHistory()
        }

        btnAllow.setOnClickListener {
            requestCameraPermissions()
        }

        btnExit.setOnClickListener {
            finishAffinity()
        }
    }

    private fun requestCameraPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CAMERA_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openHistory()
                } else {
                    val rootView = window.decorView.findViewById<View>(android.R.id.content)
                    SnackBarHelper.showSnackBar(rootView, "Camera permission is needed for QR code scanning.")
                }
            }
        }
    }

    private fun openHistory() {
        val intent = Intent(this, HistoryActivity::class.java)
        startActivity(intent)
        finish()
    }
}