package com.example.qr_code_scanner

data class QrHistoryEntry(
    val text: String,
    val timestamp: Long,
    val customName: String? = null
)