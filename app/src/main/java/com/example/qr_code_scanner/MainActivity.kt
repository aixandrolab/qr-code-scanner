// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory

class MainActivity : AppCompatActivity() {

    private lateinit var barcodeScanner: DecoratedBarcodeView
    private lateinit var tvStatus: TextView

    private val callback = BarcodeCallback { result: BarcodeResult ->
        barcodeScanner.pause()
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("scanned_text", result.text)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_main)

        barcodeScanner = findViewById(R.id.barcode_scanner)
        barcodeScanner.setStatusText("")
        tvStatus = findViewById(R.id.tv_status)

        val formats = listOf(com.google.zxing.BarcodeFormat.QR_CODE)
        barcodeScanner.barcodeView.decoderFactory = DefaultDecoderFactory(formats)
        barcodeScanner.decodeContinuous(callback)
    }

    override fun onResume() {
        super.onResume()
        barcodeScanner.resume()
    }

    override fun onPause() {
        super.onPause()
        barcodeScanner.pause()
    }
}