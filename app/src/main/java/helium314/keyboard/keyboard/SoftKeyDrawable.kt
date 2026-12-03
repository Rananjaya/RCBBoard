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
 * RCBBoard: a key of the Soft Keys style, a flat rounded key with a soft shadow below it.
 * The shadow is in the bottom padding (see [getPadding]), so it is drawn in the gap below the key.
 */
class SoftKeyDrawable(res: Resources, @ColorInt private val color: Int) : Drawable() {
    private val radius = res.displayMetrics.widthPixels.coerceAtMost(res.displayMetrics.heightPixels) * RADIUS
    private val shadow = Math.round(radius * SHADOW_TO_RADIUS)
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
        for (i in SHADOW_LAYERS downTo 1) {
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
        /** corner radius as a share of the screen width, 8 / 596 px on the reference */
        private const val RADIUS = 8f / 596f
        private const val SHADOW_TO_RADIUS = 1.1f
        private const val SHADOW_LAYERS = 6
        private const val SHADOW_LAYER = 0x06000000
    }
}

/** RCBBoard: colours of the Soft Keys style for day and night */
enum class SoftColors(
    @ColorInt val keys: Int, @ColorInt val functionalKeys: Int, @ColorInt val board: Int, @ColorInt val toolbar: Int,
    @ColorInt val toolbarButton: Int, @ColorInt val text: Int, @ColorInt val toolbarIcons: Int, @ColorInt val accent: Int,
) {
    LIGHT(0xFFFCFCFC.toInt(), 0xFFC6C6C6.toInt(), 0xFFE2E2E2.toInt(), 0xFFF0F0F0.toInt(),
        0xFFDEDEDE.toInt(), 0xFF000000.toInt(), 0xFF4A4A4A.toInt(), 0xFF5C5C5C.toInt()),
    DARK(0xFF2E2E30.toInt(), 0xFF18181A.toInt(), 0xFF000000.toInt(), 0xFF18181A.toInt(),
        0xFF2E2E30.toInt(), 0xFFFAFAFA.toInt(), 0xFFE6E6E6.toInt(), 0xFF8A8A8E.toInt()),
}

/** RCBBoard: measures of the Soft Keys style, in px of a 596 px wide reference */
object SoftKeys {
    const val HINT_SCALE = 0.85f
    const val SPACE_BAR_LABEL_SCALE = 0.82f
    /** hint distance from the right and top of the key, as a share of its width and height */
    const val HINT_INSET_X = 0.04f
    const val HINT_INSET_Y = 0.035f

    /** size of the lettering compared to the Material style */
    @JvmStatic fun labelScale(label: String) = when {
        label.length > 1 -> 1.2f // ?123, ABC
        label[0].isDigit() -> 0.8f
        else -> 0.9f
    }

    /** the number row keeps its digits with shift, the symbols are on the letters */
    fun digitLabel(label: String, index: Int) =
        if (index > 9 || label.isNotEmpty() && Character.isDigit(label.codePointAt(0))) label else ((index + 1) % 10).toString()

    private const val WIDTH = 596f
    private const val NUMBER_ROW = 72f
    private const val ROW = 83f
    /** space above the first row and below the last one */
    private const val VERTICAL_PADDING = 13f
    private const val VERTICAL_GAP = 19f
    private const val HORIZONTAL_GAP = 9f

    const val HORIZONTAL_GAP_RATIO = HORIZONTAL_GAP / WIDTH
    /** the outer keys are 12 px from the edge, half a gap of that belongs to the key */
    const val SIDE_PADDING_RATIO = (12f - HORIZONTAL_GAP / 2) / WIDTH
    /** shift and delete are narrower than the keys below them (70 px and a gap), as a share of the row */
    const val SHIFT_WIDTH = 0.136f

    private fun height(numberRow: Boolean) = (if (numberRow) NUMBER_ROW else 0f) + 4 * ROW - VERTICAL_GAP + 2 * VERTICAL_PADDING
    @JvmStatic fun heightToWidth(numberRow: Boolean) = height(numberRow) / WIDTH
    @JvmStatic fun verticalGapRatio(numberRow: Boolean) = VERTICAL_GAP / height(numberRow)
    @JvmStatic fun verticalPaddingRatio(numberRow: Boolean) = VERTICAL_PADDING / height(numberRow)

    /** factors for the number row and the other rows that keep the height of all [rows] together */
    fun rowScales(rows: Int): Pair<Float, Float> {
        val total = NUMBER_ROW + (rows - 1) * ROW
        return rows * NUMBER_ROW / total to rows * ROW / total
    }

    /** symbols on the letters, for layouts with rows of 10, 9 and 7 keys ($$$ is the currency of the language) */
    val SYMBOLS = listOf(
        listOf("+", "×", "÷", "=", "/", "_", "<", ">", "[", "]"),
        listOf("!", "@", "#", "$$$", "%", "&", "*", "(", ")"),
        listOf("-", "'", "\"", ":", ";", ",", "?"),
    )
}
