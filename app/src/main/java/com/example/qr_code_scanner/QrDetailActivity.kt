// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.app.Dialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.io.IOException

class QrDetailActivity : AppCompatActivity() {

    private lateinit var entry: QrHistoryEntry
    private var qrBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_qr_detail)

        val timestamp = intent.getLongExtra("timestamp", -1L)
        val all = QrHistoryManager.readHistory(this)
        entry = all.firstOrNull { it.timestamp == timestamp } ?: run {
            finish()
            return
        }

        val backButton = findViewById<ImageView>(R.id.backButton)
        val tvName = findViewById<TextView>(R.id.tv_detail_name)
        val tvContent = findViewById<TextView>(R.id.tv_detail_content)
        val ivQr = findViewById<ImageView>(R.id.iv_qr_preview)
        val btnDelete = findViewById<Button>(R.id.btn_delete_from_history)
        val btnRename = findViewById<Button>(R.id.btn_rename)
        val btnOpenLink = findViewById<Button>(R.id.btn_open_link_detail)
        val btnDownload = findViewById<Button>(R.id.btn_download_qr)

        tvName.text = if (entry.customName.isNullOrBlank()) entry.text else entry.customName
        tvContent.text = entry.text

        try {
            val encoder = BarcodeEncoder()
            val bitmap: Bitmap = encoder.encodeBitmap(entry.text, BarcodeFormat.QR_CODE, 600, 600)
            qrBitmap = bitmap
            ivQr.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val isLink = entry.text.trim().let {
            (it.startsWith("http://", true) || it.startsWith("https://", true))
        }
        btnOpenLink.visibility = if (isLink) View.VISIBLE else View.GONE
        btnOpenLink.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, entry.text.trim().toUri()))
        }

        backButton.setOnClickListener { finish() }

        btnDownload.setOnClickListener {
            saveQrToGallery()
        }

        btnRename.setOnClickListener {
            showRenameDialog(tvName)
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun saveQrToGallery() {
        val bitmap = qrBitmap ?: run {
            showSnack("QR code not available")
            return
        }

        val displayName = "QR_${entry.timestamp}.png"
        val mimeType = "image/png"

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/QR Code Scanner")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val resolver = contentResolver
        var uri: Uri? = null

        try {
            uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Failed to create MediaStore record")

            resolver.openOutputStream(uri)?.use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw IOException("Failed to compress bitmap")
                }
            } ?: throw IOException("Failed to open output stream")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }

            showSnack(getString(R.string.qr_saved), true)
        } catch (e: Exception) {
            e.printStackTrace()
            uri?.let { resolver.delete(it, null, null) }
            showSnack(getString(R.string.qr_save_failed))
        }
    }

    private fun showDeleteConfirmation() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_delete)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)

        val tvMessage = dialog.findViewById<TextView>(R.id.tv_delete_message)
        val btnCancel = dialog.findViewById<Button>(R.id.btn_cancel)
        val btnDelete = dialog.findViewById<Button>(R.id.btn_delete)

        tvMessage.text = getString(R.string.delete_message, entry.text.take(50))

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnDelete.setOnClickListener {
            QrHistoryManager.deleteEntry(this, entry.timestamp)
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }

    private fun showSnack(message: String, isSuccess: Boolean = false) {
        val rootView = window.decorView.findViewById<View>(android.R.id.content)
        SnackBarHelper.showSnackBar(rootView, message, isSuccess)
    }

    private fun showRenameDialog(tvName: TextView) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_rename)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val etName = dialog.findViewById<EditText>(R.id.et_new_name)
        val tvLimit = dialog.findViewById<TextView>(R.id.tv_name_limit)
        val btnCancel = dialog.findViewById<Button>(R.id.btn_rename_cancel)
        val btnSave = dialog.findViewById<Button>(R.id.btn_rename_save)

        etName.setText(entry.customName ?: "")
        etName.hint = entry.text.take(15)
        NameLimitHelper.attach(etName, tvLimit, 255)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            entry = entry.copy(customName = newName)
            QrHistoryManager.updateEntry(this, entry)
            tvName.text = if (newName.isBlank()) entry.text else newName
            dialog.dismiss()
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
}