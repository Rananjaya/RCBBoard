// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View

/**
 * RCBBoard: live preview of the Mechanical style in the settings: three rows of keycaps lit by the same
 * [MechanicalLighting] as the keyboard. Animated modes run while the view is shown; tap a key to try the
 * reactive and ripple effects.
 */
class MechanicalPreviewView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private var caps = MechanicalKeycaps.current(context)
    private var letter = MechanicalKeyDrawable(resources, MechanicalKeyDrawable.Kind.LETTER, true, caps)
    private var functional = MechanicalKeyDrawable(resources, MechanicalKeyDrawable.Kind.FUNCTIONAL, true, caps)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD) // same lettering as the keyboard
        letterSpacing = 0.04f
    }
    private var lighting: MechanicalLighting? = null
    private var pressedRow = -1
    private var pressedColumn = -1
    private val frame = Runnable { invalidate() }


    /** reads the current settings again, call after a Mechanical setting changed */
    fun reload() {
        lighting = MechanicalLighting.create(context)
        caps = MechanicalKeycaps.current(context)
        letter = MechanicalKeyDrawable(resources, MechanicalKeyDrawable.Kind.LETTER, true, caps)
        functional = MechanicalKeyDrawable(resources, MechanicalKeyDrawable.Kind.FUNCTIONAL, true, caps)
        setBackgroundColor(caps.background)
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, (width * ROWS.size * ROW_HEIGHT / COLUMNS).toInt())
    }

    private fun keyWidth() = width / COLUMNS.toFloat()
    private fun rowHeight() = height / ROWS.size.toFloat()

    override fun onDraw(canvas: Canvas) {
        val lighting = lighting ?: return
        val now = SystemClock.uptimeMillis()
        val keyWidth = keyWidth()
        val rowHeight = rowHeight()
        text.textSize = rowHeight * 0.36f
        ROWS.forEachIndexed { row, labels ->
            val indent = (COLUMNS - labels.length) * keyWidth / 2
            for (column in labels.indices) {
                val label = labels[column]
                val cap = if (label == '⇧' || label == '⌫') functional else letter
                val left = indent + column * keyWidth
                val top = row * rowHeight
                val pressed = row == pressedRow && column == pressedColumn
                cap.state = if (pressed) PRESSED else RELEASED
                cap.setBounds(left.toInt(), top.toInt(), (left + keyWidth).toInt(), (top + rowHeight).toInt())
                cap.light = lighting.lightAt(left + keyWidth / 2, top + rowHeight / 2, width.toFloat(), height.toFloat(), now, pressed)
                cap.draw(canvas)
                text.color = if (lighting.rgbLettering) caps.legendColor(cap.light) else caps.legend
                val travel = if (pressed) cap.pressTravel else 0f
                canvas.drawText(label.toString(), left + keyWidth / 2, top + rowHeight * 0.52f + travel, text)
            }
        }
        if (lighting.needsFrames(now)) postOnAnimation(frame)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val row = (event.y / rowHeight()).toInt().coerceIn(0, ROWS.size - 1)
                val indent = (COLUMNS - ROWS[row].length) * keyWidth() / 2
                val column = ((event.x - indent) / keyWidth()).toInt()
                if (column !in ROWS[row].indices || (row == pressedRow && column == pressedColumn)) return true
                pressedRow = row
                pressedColumn = column
                lighting?.onKeyPressed(indent + (column + 0.5f) * keyWidth(), (row + 0.5f) * rowHeight(), SystemClock.uptimeMillis())
            }
            else -> { pressedRow = -1; pressedColumn = -1 }
        }
        invalidate()
        return true
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(frame)
    }

    companion object {
        private val ROWS = listOf("QWERTYUIOP", "ASDFGHJKL", "⇧ZXCVBNM⌫")
        private const val COLUMNS = 10
        /** row height relative to the key width */
        private const val ROW_HEIGHT = 1.35f
        private val PRESSED = intArrayOf(android.R.attr.state_pressed)
        private val RELEASED = intArrayOf()
    }
}
