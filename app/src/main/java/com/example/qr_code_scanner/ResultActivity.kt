// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_result)

        val tvResult = findViewById<TextView>(R.id.tv_result)
        val btnScanAgain = findViewById<Button>(R.id.btn_scan_again)
        val btnOpenLink = findViewById<Button>(R.id.btn_open_link)
        val btnHistory = findViewById<Button>(R.id.btn_history)
        val btnSave = findViewById<Button>(R.id.btn_save)

        val scannedText = intent.getStringExtra("scanned_text") ?: "Scan Error"
        tvResult.text = scannedText

        val linkUri = scannedText.toValidHttpUri()
        if (linkUri != null) {
            btnOpenLink.visibility = View.VISIBLE
            btnOpenLink.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, linkUri))
            }
        } else {
            btnOpenLink.visibility = View.GONE
        }

        btnSave.setOnClickListener {
            showSaveNameDialog(scannedText) {
                btnSave.isEnabled = false
                btnSave.alpha = 0.5f
                btnSave.text = getString(R.string.saved_to_history)
            }
        }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            finish()
        }

        tvResult.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("QR Code", scannedText)
            clipboard.setPrimaryClip(clip)
            val rootView = window.decorView.findViewById<View>(android.R.id.content)
            SnackBarHelper.showSnackBar(rootView, "Text copied...", true)
        }

        btnScanAgain.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun showSaveNameDialog(scannedText: String, onSaved: () -> Unit) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_save_name)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)

        val etName = dialog.findViewById<EditText>(R.id.et_save_name)
        val tvLimit = dialog.findViewById<TextView>(R.id.tv_name_limit)
        val btnCancel = dialog.findViewById<Button>(R.id.btn_save_name_cancel)
        val btnConfirm = dialog.findViewById<Button>(R.id.btn_save_name_confirm)

        etName.hint = scannedText.take(15)
        NameLimitHelper.attach(etName, tvLimit, 255)

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnConfirm.setOnClickListener {
            val customName = etName.text.toString().trim()
            QrHistoryManager.saveEntry(this, scannedText, customName)
            val rootView = window.decorView.findViewById<View>(android.R.id.content)
            SnackBarHelper.showSnackBar(rootView, "Saved to history", true)
            dialog.dismiss()
            onSaved()
        }

        dialog.show()
        applyDialogWidth(dialog)
    }

    private fun applyDialogWidth(dialog: Dialog) {
        val width = (resources.displayMetrics.widthPixels * 0.9f).toInt()
        val maxWidth = (400 * resources.displayMetrics.density).toInt()
        dialog.window?.setLayout(
            width.coerceAtMost(maxWidth),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun String.toValidHttpUri(): Uri? {
        val trimmed = trim()
        if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)) {
            return null
        }
        return try {
            val uri = trimmed.toUri()
            if (uri.scheme.isNullOrEmpty() || uri.host.isNullOrEmpty()) null else uri
        } catch (e: Exception) {
            null
        }
    }
}