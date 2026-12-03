
package com.example.meowdokuautoplayer

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class MeowdokuAccessibilityService : AccessibilityService() {

    companion object {
        const val ACTION_PLAY = "com.example.meowdokuautoplayer.PLAY"
        const val ACTION_CANCEL = "com.example.meowdokuautoplayer.CANCEL"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var cancelled = false
    private var receiverRegistered = false

    override fun onServiceConnected() {
        super.onServiceConnected()

        val filter = IntentFilter().apply {
            addAction(ACTION_PLAY)
            addAction(ACTION_CANCEL)
        }

        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(receiver, filter)
        }

        receiverRegistered = true
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_PLAY -> {
                    cancelled = false

                    val x = intent.getFloatExtra("boardX", 100f)
                    val y = intent.getFloatExtra("boardY", 400f)
                    val size = intent.getFloatExtra("cellSize", 60f)

                    val columns = intent.getStringExtra("columns")
                        ?.split(",")
                        ?.mapNotNull { it.trim().toIntOrNull() }
                        ?: emptyList()

                    val boardSize = columns.size

                    if (boardSize < 2 ||
                        columns.any { it !in 1..boardSize } ||
                        columns.distinct().size != boardSize ||
                        size <= 0f
                    ) {
                        Toast.makeText(
                            this@MeowdokuAccessibilityService,
                            "Enter one valid column number per row.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        playBoard(x, y, size, columns)
                    }
                }

                ACTION_CANCEL -> {
                    cancelled = true
                    handler.removeCallbacksAndMessages(null)
                }
            }
        }
    }

    private fun playBoard(
        boardX: Float,
        boardY: Float,
        cellSize: Float,
        columns: List<Int>
    ) {
        columns.forEachIndexed { row, column ->
            handler.postDelayed({
                if (!cancelled) {
                    val centerX = boardX + (column - 0.5f) * cellSize
                    val centerY = boardY + (row + 0.5f) * cellSize
                    tap(centerX, centerY)
                }
            }, row * 350L)
        }
    }

    private fun tap(x: Float, y: Float) {
        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(path, 0, 80)
            )
            .build()

        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        cancelled = true
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            try {
                unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
            receiverRegistered = false
        }

        super.onDestroy()
    }
}
