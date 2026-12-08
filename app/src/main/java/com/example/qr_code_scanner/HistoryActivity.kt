// Copyright (c) 2026, Alexander Suvorov. All rights reserved.
package com.example.qr_code_scanner

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Menu
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HistoryActivity : AppCompatActivity() {

    private val STORAGE_PERMISSION_CODE = 200
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper
    private lateinit var tvQrCount: TextView
    private lateinit var emptyState: View
    private lateinit var ivEmptyArrow: ImageView
    private var arrowAnimation: Animation? = null

    private val cornerRadius by lazy { 12 * resources.displayMetrics.density }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContentView(R.layout.activity_history)

        recyclerView = findViewById(R.id.rv_history)
        recyclerView.layoutManager = LinearLayoutManager(this)
        tvQrCount = findViewById(R.id.tv_qr_count)
        emptyState = findViewById(R.id.empty_state)
        ivEmptyArrow = findViewById(R.id.iv_empty_arrow)

        val fabAdd = findViewById<FloatingActionButton>(R.id.fab_add)
        fabAdd.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        applyNavigationBarInsets()

        val btnMenu = findViewById<ImageButton>(R.id.btn_menu)
        btnMenu.setOnClickListener { showMenu(btnMenu) }

        buildAdapter()
        setupItemTouchHelper()
        bindDragHandles()

        requestStoragePermissionIfNeeded()
    }

    private fun applyNavigationBarInsets() {
        val root = findViewById<View>(R.id.history_root)
        val fab = findViewById<FloatingActionButton>(R.id.fab_add)
        val fabParams = fab.layoutParams as ViewGroup.MarginLayoutParams
        val fabBottomMargin = fabParams.bottomMargin
        val arrowParams = ivEmptyArrow.layoutParams as ViewGroup.MarginLayoutParams
        val arrowBottomMargin = arrowParams.bottomMargin
        val listBottomPadding = recyclerView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            fabParams.bottomMargin = fabBottomMargin + bottomInset
            fab.layoutParams = fabParams
            arrowParams.bottomMargin = arrowBottomMargin + bottomInset
            ivEmptyArrow.layoutParams = arrowParams
            recyclerView.setPadding(
                recyclerView.paddingLeft,
                recyclerView.paddingTop,
                recyclerView.paddingRight,
                listBottomPadding + bottomInset
            )
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }

    private fun showMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(Menu.NONE, 1, Menu.NONE, getString(R.string.about))
        popup.menu.add(Menu.NONE, 2, Menu.NONE, getString(R.string.help))
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> startActivity(Intent(this, AboutActivity::class.java))
                2 -> startActivity(Intent(this, HelpActivity::class.java))
            }
            true
        }
        popup.show()
    }

    private fun buildAdapter() {
        val history = QrHistoryManager.readHistory(this).toMutableList()
        updateCount(history.size)
        updateEmptyState(history.isEmpty())
        adapter = HistoryAdapter(
            history,
            onMove = { from, to -> QrHistoryManager.moveEntry(from, to) },
            onDelete = {},
            onOpenLink = { url ->
                startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            },
            onOpenInfo = { entry ->
                val intent = Intent(this, QrDetailActivity::class.java)
                intent.putExtra("timestamp", entry.timestamp)
                startActivity(intent)
            }
        )
        recyclerView.adapter = adapter
    }

    private fun updateCount(count: Int) {
        tvQrCount.text = if (count == 1) "1 QR code" else "$count QR codes"
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            emptyState.visibility = View.VISIBLE
            ivEmptyArrow.visibility = View.VISIBLE
            recyclerView.visibility = View.INVISIBLE
            startArrowAnimation()
        } else {
            emptyState.visibility = View.GONE
            ivEmptyArrow.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            stopArrowAnimation()
        }
    }

    private fun startArrowAnimation() {
        if (arrowAnimation != null) return
        val animation = TranslateAnimation(
            TranslateAnimation.RELATIVE_TO_SELF, 0f,
            TranslateAnimation.RELATIVE_TO_SELF, 0f,
            TranslateAnimation.RELATIVE_TO_SELF, 0f,
            TranslateAnimation.RELATIVE_TO_SELF, 0.3f
        )
        animation.duration = 700
        animation.repeatMode = Animation.REVERSE
        animation.repeatCount = Animation.INFINITE
        ivEmptyArrow.startAnimation(animation)
        arrowAnimation = animation
    }

    private fun stopArrowAnimation() {
        ivEmptyArrow.clearAnimation()
        arrowAnimation = null
    }

    private fun setupItemTouchHelper() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false
                adapter.moveItem(from, to)
                return true
            }

            override fun getSwipeDirs(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return 0
                val entry = adapter.getItem(position)
                return if (adapter.isLink(entry.text)) {
                    ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                } else {
                    ItemTouchHelper.LEFT
                }
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val entry = adapter.getItem(position)

                if (direction == ItemTouchHelper.LEFT) {
                    showDeleteDialog(entry, position)
                } else if (direction == ItemTouchHelper.RIGHT && adapter.isLink(entry.text)) {
                    adapter.notifyItemChanged(position)
                    adapter.onOpenLink(entry.text)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    val color = if (dX > 0) Color.parseColor("#FF9800") else Color.parseColor("#F44336")
                    drawFullRoundedBackground(c, itemView, color)
                    if (dX > 0) {
                        drawSwipeIcon(c, itemView, dX, isLeft = false, iconRes = R.drawable.ic_open_link)
                    } else if (dX < 0) {
                        drawSwipeIcon(c, itemView, dX, isLeft = true, iconRes = R.drawable.ic_delete)
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun isLongPressDragEnabled(): Boolean = false
        }

        itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    private fun drawFullRoundedBackground(c: Canvas, itemView: View, color: Int) {
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = this@HistoryActivity.cornerRadius
            setColor(color)
        }
        val rect = RectF(
            itemView.left.toFloat(),
            itemView.top.toFloat(),
            itemView.right.toFloat(),
            itemView.bottom.toFloat()
        )
        drawable.setBounds(rect.left.toInt(), rect.top.toInt(), rect.right.toInt(), rect.bottom.toInt())
        drawable.draw(c)
    }

    private fun drawSwipeIcon(c: Canvas, itemView: View, dX: Float, isLeft: Boolean, iconRes: Int) {
        val icon = ContextCompat.getDrawable(this, iconRes) ?: return
        val iconSize = (24 * resources.displayMetrics.density).toInt()
        val margin = (16 * resources.displayMetrics.density).toInt()
        val top = itemView.top + (itemView.height - iconSize) / 2
        val left = if (isLeft) {
            itemView.right - iconSize - margin + (dX / 2).toInt().coerceAtMost(0)
        } else {
            itemView.left + margin + (dX / 2).toInt().coerceAtLeast(0)
        }
        icon.setBounds(left, top, left + iconSize, top + iconSize)
        icon.draw(c)
    }

    private fun showDeleteDialog(entry: QrHistoryEntry, position: Int) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_delete)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)

        val tvMessage = dialog.findViewById<TextView>(R.id.tv_delete_message)
        val btnCancel = dialog.findViewById<Button>(R.id.btn_cancel)
        val btnDelete = dialog.findViewById<Button>(R.id.btn_delete)

        tvMessage.text = getString(R.string.delete_message, entry.text.take(50))

        btnCancel.setOnClickListener {
            adapter.notifyItemChanged(position)
            dialog.dismiss()
        }

        btnDelete.setOnClickListener {
            QrHistoryManager.deleteEntry(this, entry.timestamp)
            adapter.removeItem(position)
            updateCount(adapter.itemCount)
            updateEmptyState(adapter.itemCount == 0)
            val rootView = window.decorView.findViewById<View>(android.R.id.content)
            SnackBarHelper.showSnackBar(rootView, "Deleted", true)
            dialog.dismiss()
        }

        dialog.show()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun bindDragHandles() {
        recyclerView.addOnChildAttachStateChangeListener(object : RecyclerView.OnChildAttachStateChangeListener {
            override fun onChildViewAttachedToWindow(view: View) {
                val handle = view.findViewById<View>(R.id.drag_handle)
                handle.setOnTouchListener { _, event ->
                    if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                        val holder = recyclerView.getChildViewHolder(view)
                        itemTouchHelper.startDrag(holder)
                    }
                    false
                }
            }

            override fun onChildViewDetachedFromWindow(view: View) {}
        })
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {
        val history = QrHistoryManager.readHistory(this).toMutableList()
        updateCount(history.size)
        updateEmptyState(history.isEmpty())
        adapter = HistoryAdapter(
            history,
            onMove = { from, to -> QrHistoryManager.moveEntry(from, to) },
            onDelete = {},
            onOpenLink = { url ->
                startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            },
            onOpenInfo = { entry ->
                val intent = Intent(this, QrDetailActivity::class.java)
                intent.putExtra("timestamp", entry.timestamp)
                startActivity(intent)
            }
        )
        recyclerView.adapter = adapter
    }

    private fun requestStoragePermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.data = Uri.parse("package:$packageName")
                    startActivity(intent)
                } catch (e: Exception) {
                    startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                }
            }
            return
        }

        val permission = Manifest.permission.WRITE_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            loadHistory()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(permission), STORAGE_PERMISSION_CODE)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadHistory()
            } else {
                val rootView = window.decorView.findViewById<View>(android.R.id.content)
                SnackBarHelper.showSnackBar(rootView, "Storage permission is needed for history.")
            }
        }
    }
}