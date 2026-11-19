// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView

object NameLimitHelper {

    private const val COLOR_GRAY = "#808080"
    private const val COLOR_GREEN = "#4CAF50"
    private const val COLOR_YELLOW = "#FFC107"
    private const val COLOR_RED = "#F44336"

    fun attach(editText: EditText, counterView: TextView, maxLength: Int) {
        editText.filters = arrayOf(android.text.InputFilter.LengthFilter(maxLength))
        updateCounter(counterView, editText.text.length, maxLength)

        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateCounter(counterView, s?.length ?: 0, maxLength)
            }
        })
    }

    private fun updateCounter(counterView: TextView, length: Int, maxLength: Int) {
        counterView.text = "$length/$maxLength"
        val color = when {
            length == 0 -> Color.parseColor(COLOR_GRAY)
            length < 200 -> Color.parseColor(COLOR_GREEN)
            length < 255 -> Color.parseColor(COLOR_YELLOW)
            else -> Color.parseColor(COLOR_RED)
        }
        counterView.setTextColor(color)
    }
}