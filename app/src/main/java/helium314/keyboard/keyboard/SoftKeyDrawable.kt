// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils

/**
 * RCBBoard: a key of the [SoftStyle]s, a flat rounded key, with a soft shadow below it in Soft Keys.
 * The shadow is in the bottom padding (see [getPadding]), so it is drawn in the gap below the key.
 */
class SoftKeyDrawable(res: Resources, style: SoftStyle, @ColorInt private val color: Int) : Drawable() {
    private val radius = res.displayMetrics.widthPixels.coerceAtMost(res.displayMetrics.heightPixels) * style.radiusRatio
    private val shadow = if (style.hasShadow) Math.round(radius * SHADOW_TO_RADIUS) else 0
    private val pressedColor = ColorUtils.blendARGB(color, Color.BLACK, 0.12f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private var pressed = false

    override fun getPadding(padding: Rect): Boolean {
        padding.set(0, 0, 0, shadow)
        return true
    }

    override fun isStateful() = true

    override fun onStateChange(state: IntArray): Boolean {
        val down = state.contains(android.R.attr.state_pressed)
        if (down == pressed) return false
        pressed = down
        return true
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val bottom = b.bottom - shadow.toFloat()
        // layers of the same faint black add up to a shadow that is strongest right below the key
        paint.color = SHADOW_LAYER
        if (shadow > 0) for (i in SHADOW_LAYERS downTo 1) {
            val offset = shadow * i / SHADOW_LAYERS.toFloat()
            rect.set(b.left.toFloat(), b.top + offset, b.right.toFloat(), bottom + offset)
            canvas.drawRoundRect(rect, radius, radius, paint)
        }
        paint.color = if (pressed) pressedColor else color
        rect.set(b.left.toFloat(), b.top.toFloat(), b.right.toFloat(), bottom)
        canvas.drawRoundRect(rect, radius, radius, paint)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {
        private const val SHADOW_TO_RADIUS = 1.1f
        private const val SHADOW_LAYERS = 6
        private const val SHADOW_LAYER = 0x06000000
    }
}
