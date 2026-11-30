// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.settings.Settings

/**
 * RCBBoard: the toolbar and suggestion strip of the Mechanical style, drawn like the header of a gaming keyboard.
 *
 * The strip is a dark panel with a glowing RGB line along its lower edge. Toolbar icons and suggestions stand on their
 * own (no keycaps), lit in the colour of the light at their place, with thin lit dividers between the icons. There is no animation of its own: the keyboard calls [onMechanicalFrame]
 * whenever it draws, so the strip shows the same light (mode, preset, brightness, speed, key presses) at the same
 * time, as if it were a row of keys above the keyboard.
 */
class MechanicalStrip(private val strip: View) : KeyboardView.MechanicalFrameListener {
    private val keycaps = MechanicalKeycaps.current(strip.context)
    private val density = strip.resources.displayMetrics.density
    private val header = HeaderDrawable()
    private val backgroundImage = Settings.getValues().mColors.hasBackgroundImage
    /** lit views with the light they show */
    private class Lit(val view: View, var light: Int = 0)
    private val lit = ArrayList<Lit>()
    private var lighting: MechanicalLighting? = null
    private var keyboard: KeyboardView? = null
    private var now = 0L
    private val location = IntArray(2)
    private val keyboardLocation = IntArray(2)
    private val visible = Rect()

    init {
        strip.background = header
        strip.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> refresh() }
    }

    /** lights [view] (a toolbar icon or suggestion) on the panel; [pinned] marks a toolbar key that is also pinned */
    fun style(view: View, pinned: Boolean = false) {
        view.background = if (pinned) pinnedGlow() else null
        val entry = lit.firstOrNull { it.view === view } ?: Lit(view).also { lit += it }
        setLegend(view, keycaps.legend)
        update(entry, force = true)
    }

    override fun onMechanicalFrame(lighting: MechanicalLighting, now: Long, keyboardView: KeyboardView) {
        val changed = lighting !== this.lighting
        this.lighting = lighting
        this.now = now
        keyboard = keyboardView
        updateAll(force = changed)
    }

    /** shows the current light again, after views moved or got new text colours */
    fun refresh() = updateAll(force = true)

    private fun updateAll(force: Boolean) {
        val keyboard = keyboard ?: return
        keyboard.getLocationInWindow(keyboardLocation)
        strip.getLocationInWindow(location)
        val stripX = location[0]
        header.offsetX = (stripX - keyboardLocation[0]).toFloat()
        header.dividerCount = 0
        for (entry in lit) {
            if (!entry.view.isShown) continue
            update(entry, force)
            // divider after each fully visible icon (not one partly scrolled out), unless it ends near the strip's edge
            val right = viewLeft(entry.view) - stripX + entry.view.width.toFloat()
            val fullyVisible = entry.view.getLocalVisibleRect(visible) && visible.width() == entry.view.width
            if (entry.view is ImageView && fullyVisible && right < strip.width - EDGE_DP * density && header.dividerCount < header.dividers.size)
                header.dividers[header.dividerCount++] = right
        }
        header.invalidateSelf()
    }

    private fun update(entry: Lit, force: Boolean) {
        val lighting = lighting ?: return
        val keyboard = keyboard ?: return
        val view = entry.view
        view.getLocationInWindow(location)
        // the strip is a row just above the keyboard, so y is negative
        val x = viewLeft(view) - keyboardLocation[0] + view.width / 2f
        val y = location[1] - keyboardLocation[1] + view.height / 2f
        val light = lighting.lightAt(x, y, keyboard.width.toFloat(), keyboard.height.toFloat(), now, view.isPressed)
        if (light == entry.light && !force) return
        entry.light = light
        setLegend(view, if (lighting.rgbLettering) neon(light) else keycaps.legend)
    }

    /** colour of icons and text: like the keys' lettering, but more saturated, as neon signs in the header */
    @ColorInt
    private fun neon(@ColorInt light: Int): Int {
        val strength = Color.alpha(light) / 255f
        if (strength <= 0f) return keycaps.legend
        return ColorUtils.blendARGB(keycaps.legend, light or OPAQUE, (NEON * strength).coerceAtMost(0.9f))
    }

    /** left edge in the window of [view], whose location was just read into [location] (mirrored keys included) */
    private fun viewLeft(view: View) = location[0] - if (view.scaleX < 0) view.width else 0

    private fun setLegend(view: View, @ColorInt color: Int) {
        when (view) {
            is TextView -> view.setTextColor(color)
            is ImageView -> view.setColorFilter(color, PorterDuff.Mode.SRC_IN)
        }
    }

    /** soft light behind pinned toolbar keys, like the indicator of the other styles */
    private fun pinnedGlow() = GradientDrawable().apply {
        colors = intArrayOf(ColorUtils.setAlphaComponent(keycaps.legend, 0x40), Color.TRANSPARENT)
        gradientType = GradientDrawable.RADIAL_GRADIENT
        gradientRadius = 14f * density
        setGradientCenter(0.5f, 0.5f)
    }

    /** the panel behind toolbar and suggestions, with a glowing line along its lower edge lit by the keyboard's light */
    private inner class HeaderDrawable : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        /** x of the strip in keyboard coordinates */
        var offsetX = 0f
        /** x of the dividers between icons, in strip coordinates */
        val dividers = FloatArray(MAX_DIVIDERS)
        var dividerCount = 0

        override fun draw(canvas: Canvas) {
            val b = bounds
            if (!backgroundImage) canvas.drawColor(keycaps.background) // otherwise the keyboard's image shows through
            val lighting = lighting ?: return
            if (!lighting.headerLight) return
            val keyboard = keyboard ?: return
            val width = keyboard.width.toFloat()
            val height = keyboard.height.toFloat()
            // the line in short pieces, each in the colour of the light at its place: glow, then the bright core
            val segment = b.width() / SEGMENTS.toFloat()
            for (i in 0 until SEGMENTS) {
                val left = b.left + i * segment
                val light = lighting.lightAt(offsetX + left + segment / 2, 0f, width, height, now, false)
                val strength = Color.alpha(light) / 255f
                if (strength <= 0f) continue
                for (j in LINE_HEIGHT_DP.indices) {
                    paint.color = ColorUtils.setAlphaComponent(light, (LINE_ALPHA[j] * strength * 255).toInt())
                    canvas.drawRect(left, b.bottom - LINE_HEIGHT_DP[j] * density, left + segment, b.bottom.toFloat(), paint)
                }
            }
            // thin lit lines between the icons
            val top = b.top + b.height() * 0.3f
            val bottom = b.bottom - b.height() * 0.3f
            for (i in 0 until dividerCount) {
                val x = b.left + dividers[i]
                val light = lighting.lightAt(offsetX + x, 0f, width, height, now, false)
                paint.color = ColorUtils.setAlphaComponent(light, (0.55f * Color.alpha(light)).toInt())
                canvas.drawRect(x - density / 2, top, x + density / 2, bottom, paint)
            }
        }

        override fun setAlpha(alpha: Int) {}
        override fun setColorFilter(colorFilter: ColorFilter?) {}
        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.OPAQUE
    }

    companion object {
        private const val OPAQUE = 0xFF000000.toInt()
        private const val NEON = 1.3f
        private const val SEGMENTS = 36
        private const val MAX_DIVIDERS = 32
        /** no divider after an icon ending this close to the strip's right edge */
        private const val EDGE_DP = 12f
        /** glow rising from the lower edge, then the bright core of the line */
        private val LINE_HEIGHT_DP = floatArrayOf(6f, 3.5f, 1.6f)
        private val LINE_ALPHA = floatArrayOf(0.12f, 0.25f, 1f)
    }
}
