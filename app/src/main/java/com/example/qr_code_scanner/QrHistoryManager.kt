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

    private val gson = Gson()

    fun getAppDir(): File {
        val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val appDir = File(documentsDir, FOLDER_NAME)
        if (!appDir.exists()) {
            appDir.mkdirs()
        }
        return appDir
    }

    fun getHistoryFile(): File {
        return File(getAppDir(), FILE_NAME)
    }

    fun saveEntry(context: Context, text: String) {
        val history = readHistory(context).toMutableList()
        history.add(QrHistoryEntry(text, System.currentTimeMillis()))
        writeHistory(history)
    }

    fun readHistory(context: Context): List<QrHistoryEntry> {
        val file = getHistoryFile()
        return try {
            if (!file.exists()) {
                return emptyList()
            }
            val json = FileReader(file).use { it.readText() }
            if (json.isBlank()) {
                return emptyList()
            }
            val type = object : TypeToken<List<QrHistoryEntry>>() {}.type
            gson.fromJson<List<QrHistoryEntry>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeHistory(history: List<QrHistoryEntry>) {
        try {
            val json = gson.toJson(history)
            FileWriter(getHistoryFile()).use { it.write(json) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}