// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.content.Context
import android.os.Environment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileReader
import java.io.FileWriter

object QrHistoryManager {

    private const val FOLDER_NAME = "qr-code-scanner"
    private const val FILE_NAME = "history.json"
    private const val ORDER_FILE_NAME = "order.json"

    private val gson = Gson()

    fun getAppDir(): File {
        val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val appDir = File(documentsDir, FOLDER_NAME)
        if (!appDir.exists()) appDir.mkdirs()
        return appDir
    }

    fun getHistoryFile(): File = File(getAppDir(), FILE_NAME)
    fun getOrderFile(): File = File(getAppDir(), ORDER_FILE_NAME)

    fun saveEntry(context: Context, text: String) {
        saveEntry(context, text, "")
    }

    fun saveEntry(context: Context, text: String, customName: String) {
        val history = readHistory(context).toMutableList()
        val entry = QrHistoryEntry(text, System.currentTimeMillis(), customName)
        history.add(0, entry)
        writeHistory(history)
        updateOrderAfterAdd(entry.timestamp)
    }

    fun deleteEntry(context: Context, timestamp: Long) {
        val history = readHistory(context).toMutableList()
        history.removeAll { it.timestamp == timestamp }
        writeHistory(history)
        val order = loadOrder().toMutableList()
        order.removeAll { it == timestamp }
        saveOrder(order)
    }

    fun updateEntry(context: Context, updated: QrHistoryEntry) {
        val history = readHistory(context).toMutableList()
        val index = history.indexOfFirst { it.timestamp == updated.timestamp }
        if (index != -1) {
            history[index] = updated
            writeHistory(history)
        }
    }

    fun readHistory(context: Context): List<QrHistoryEntry> {
        val file = getHistoryFile()
        val raw = try {
            if (!file.exists()) return emptyList()
            val json = FileReader(file).use { it.readText() }
            if (json.isBlank()) return emptyList()
            val type = object : TypeToken<List<QrHistoryEntry>>() {}.type
            gson.fromJson<List<QrHistoryEntry>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        return applyOrder(context, raw)
    }

    private fun applyOrder(context: Context, history: List<QrHistoryEntry>): List<QrHistoryEntry> {
        if (history.isEmpty()) return history
        val order = loadOrder()
        if (order.isEmpty()) {
            saveOrder(history.map { it.timestamp })
            return history
        }
        val byTimestamp = history.associateBy { it.timestamp }
        val ordered = order.mapNotNull { byTimestamp[it] }.toMutableList()
        history.forEach { entry ->
            if (ordered.none { it.timestamp == entry.timestamp }) ordered.add(entry)
        }
        return ordered
    }

    private fun updateOrderAfterAdd(timestamp: Long) {
        val order = loadOrder().toMutableList()
        order.add(0, timestamp)
        saveOrder(order)
    }

    fun loadOrder(): List<Long> {
        val file = getOrderFile()
        return try {
            if (!file.exists()) return emptyList()
            val json = FileReader(file).use { it.readText() }
            if (json.isBlank()) return emptyList()
            val type = object : TypeToken<List<Long>>() {}.type
            gson.fromJson<List<Long>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveOrder(order: List<Long>) {
        try {
            FileWriter(getOrderFile()).use { it.write(gson.toJson(order)) }
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun moveEntry(fromPosition: Int, toPosition: Int) {
        val order = loadOrder().toMutableList()
        if (fromPosition < 0 || fromPosition >= order.size || toPosition < 0 || toPosition >= order.size) return
        val item = order.removeAt(fromPosition)
        order.add(toPosition, item)
        saveOrder(order)
    }

    private fun writeHistory(history: List<QrHistoryEntry>) {
        try {
            FileWriter(getHistoryFile()).use { it.write(gson.toJson(history)) }
        } catch (e: Exception) { e.printStackTrace() }
    }
}