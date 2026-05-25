// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.view.View
import androidx.core.graphics.toColorInt
import com.google.android.material.snackbar.Snackbar

class SnackBarHelper {
    companion object {
        fun showSnackBar(rootView: View, message: String, isSuccess: Boolean = false) {

            val snackBar = Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)

            if (isSuccess) {
                snackBar.setBackgroundTint("#4CAF50".toColorInt())
            } else {
                snackBar.setBackgroundTint("#F44336".toColorInt())
            }

            snackBar.setTextColor(android.graphics.Color.WHITE)
            snackBar.show()
        }
    }
}