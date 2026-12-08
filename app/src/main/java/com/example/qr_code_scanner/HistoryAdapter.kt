// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val items: MutableList<QrHistoryEntry>,
    private val onMove: (Int, Int) -> Unit,
    private val onDelete: (QrHistoryEntry) -> Unit,
    val onOpenLink: (String) -> Unit,
    private val onOpenInfo: (QrHistoryEntry) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    private val maxNameLength = 30

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvText: TextView = view.findViewById(R.id.tv_history_text)
        val tvDate: TextView = view.findViewById(R.id.tv_history_date)
        val dragHandle: View = view.findViewById(R.id.drag_handle)
        val btnInfo: ImageView = view.findViewById(R.id.btn_info)
        val root: View = view
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_entry, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = items[position]
        holder.tvText.text = displayName(entry)
        holder.tvDate.text = dateFormat.format(Date(entry.timestamp))
        holder.btnInfo.setOnClickListener { onOpenInfo(entry) }
        holder.root.setOnClickListener { onOpenInfo(entry) }
    }

    private fun displayName(entry: QrHistoryEntry): String {
        val source = if (entry.customName.isNullOrBlank()) entry.text else entry.customName.trim()
        val trimmed = source.trim()
        if (trimmed.length <= maxNameLength) return trimmed
        return trimmed.take(maxNameLength).trimEnd() + "…"
    }

    override fun getItemCount() = items.size

    fun getItem(position: Int): QrHistoryEntry = items[position]

    fun removeItem(position: Int) {
        if (position < 0 || position >= items.size) return
        val removed = items.removeAt(position)
        notifyItemRemoved(position)
        onDelete(removed)
    }

    fun moveItem(fromPosition: Int, toPosition: Int) {
        val moved = items.removeAt(fromPosition)
        items.add(toPosition, moved)
        notifyItemMoved(fromPosition, toPosition)
        onMove(fromPosition, toPosition)
    }

    fun isLink(text: String): Boolean {
        val trimmed = text.trim()
        if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)) {
            return false
        }
        return try {
            val uri = android.net.Uri.parse(trimmed)
            !uri.scheme.isNullOrEmpty() && !uri.host.isNullOrEmpty()
        } catch (e: Exception) {
            false
        }
    }
}