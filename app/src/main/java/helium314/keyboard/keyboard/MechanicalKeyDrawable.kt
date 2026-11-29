// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils

/**
 * RCBBoard: a key of the Mechanical style, drawn as a raised matte black keycap lit from underneath.
 *
 * The cap has cut (chamfered) corners: a darker body (the side walls) and a lighter top surface with a faint
 * highlight on its upper edge. Below the cap, in the key gap, an RGB light strip shines out from under its lower
 * edge. When pressed (and [pressAnimation] is on), the top surface moves down by [pressTravel].
 *
 * Everything is drawn inside the bounds, so redrawing a single key never leaves light outside it.
 * The light is set per key with [light] just before drawing, its alpha is the strength of the light
 * (see [MechanicalLighting.lightAt]); nothing is allocated in [draw].
 */
class MechanicalKeyDrawable(
    res: Resources,
    private val kind: Kind,
    pressAnimation: Boolean,
) : Drawable() {
    enum class Kind { LETTER, FUNCTIONAL }

    private val density = res.displayMetrics.density
    private val side = 1f * density
    private val glowHeight = 5f * density
    private val chamfer = 3.5f * density
    private val bevel = 1.6f * density
    private val skirtDepth = 3f * density
    /** how far the top surface moves down when pressed, labels move by the same amount */
    val pressTravel = if (pressAnimation) 2.2f * density else 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val body = Path()
    private val face = Path()
    /** the slightly concave (sculpted) middle of the top surface */
    private val dish = Path()
    private var faceCenterX = 0f
    private var faceCenterY = 0f
    private var capBottom = 0f
    /** the light under this key, alpha is its strength; set per key just before drawing */
    @ColorInt var light = 0
    var isDown = false
        private set

    override fun onStateChange(state: IntArray): Boolean {
        val down = state.contains(android.R.attr.state_pressed)
        if (down == isDown) return false
        isDown = down
        return true
    }

    override fun isStateful() = true

    override fun onBoundsChange(b: Rect) {
        capBottom = b.bottom - glowHeight
        octagon(body, b.left + side, b.top + side, b.right - side, capBottom, chamfer)
        val faceTop = b.top + side + bevel * 0.6f
        val faceBottom = capBottom - skirtDepth
        octagon(face, b.left + side + bevel, faceTop, b.right - side - bevel, faceBottom, chamfer - bevel * 0.4f)
        val dishInset = bevel + 2.2f * density
        octagon(dish, b.left + side + dishInset, faceTop + 2.2f * density, b.right - side - dishInset,
            faceBottom - 1.6f * density, (chamfer - bevel).coerceAtLeast(density))
        faceCenterX = b.exactCenterX()
        faceCenterY = (faceTop + faceBottom) / 2
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val strength = Color.alpha(light) / 255f
        val left = b.left + side + chamfer
        val right = b.right - side - chamfer

        // light shining out from under the cap: a soft halo fading downwards, and a bright strip at the edge;
        // a pressed cap sits closer to the light, so more of it escapes
        val spread = if (isDown) 1.5f else 1f
        for (i in HALO_ALPHA.indices) {
            paint.color = withAlpha(light, HALO_ALPHA[i] * strength * spread)
            val grow = (i + 1) * density * spread
            canvas.drawRect(left - grow, capBottom - density, right + grow, capBottom + glowHeight * (i + 1) / HALO_ALPHA.size, paint)
        }
        paint.color = withAlpha(light, strength)
        canvas.drawRect(left, capBottom - density, right, capBottom + 2f * density, paint)

        // cap body, its lower wall catches some of the light
        paint.color = if (kind == Kind.LETTER) BODY else BODY_FUNCTIONAL
        canvas.drawPath(body, paint)
        paint.color = withAlpha(light, 0.16f * strength)
        canvas.drawRect(left, capBottom - skirtDepth, right, capBottom, paint)

        // top surface, sinks into the body when pressed: it moves down, looks a little smaller (further away)
        // and loses the highlight on its upper edge, while a shadow shows in the gap above it
        val down = isDown && pressTravel > 0f
        val travel = if (isDown) pressTravel else 0f
        val faceTop = b.top + side + bevel * 0.6f
        if (down) {
            paint.color = SHADOW
            canvas.drawRect(b.left + side + chamfer, b.top + side, b.right - side - chamfer, faceTop + travel, paint)
        }
        canvas.save()
        canvas.translate(0f, travel)
        if (down) canvas.scale(PRESSED_SCALE, PRESSED_SCALE, faceCenterX, faceCenterY)
        val top = if (kind == Kind.LETTER) FACE else FACE_FUNCTIONAL
        val lit = isDown && strength > 0f
        paint.color = if (lit) ColorUtils.blendARGB(top, light or OPAQUE, 0.12f * strength) else top
        canvas.drawPath(face, paint)
        // sculpted dish: slightly darker middle, lit along its lower rim like a real concave keycap
        paint.color = ColorUtils.blendARGB(paint.color, OPAQUE, DISH_SHADE)
        canvas.drawPath(dish, paint)
        if (!down) {
            // light on the upper bevel edge
            paint.color = HIGHLIGHT
            canvas.drawRect(b.left + side + bevel + chamfer, faceTop, b.right - side - bevel - chamfer, faceTop + density, paint)
        }
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    private fun withAlpha(@ColorInt color: Int, alpha: Float) =
        ColorUtils.setAlphaComponent(color, (alpha.coerceIn(0f, 1f) * 255).toInt())

    companion object {
        /** colour of the lettering on a cap lit with [light]: white, tinted by the light shining through it */
        @JvmStatic
        @ColorInt
        fun legendColor(@ColorInt light: Int): Int =
            ColorUtils.blendARGB(LEGEND, light or OPAQUE, LEGEND_TINT * Color.alpha(light) / 255f)

        private const val LEGEND = 0xFFF2F3F5.toInt()
        private const val LEGEND_TINT = 0.6f
        /** matte black caps, letters slightly lighter than shift, delete, enter and the other modifiers */
        private const val FACE = 0xFF26272B.toInt()
        private const val BODY = 0xFF16171A.toInt()
        private const val FACE_FUNCTIONAL = 0xFF1C1D21.toInt()
        private const val BODY_FUNCTIONAL = 0xFF111215.toInt()
        private const val HIGHLIGHT = 0x2EFFFFFF
        private const val SHADOW = 0x66000000
        private const val DISH_SHADE = 0.14f
        private const val PRESSED_SCALE = 0.965f
        private const val OPAQUE = 0xFF000000.toInt()
        private val HALO_ALPHA = floatArrayOf(0.6f, 0.32f, 0.14f)

        /** rectangle with cut corners */
        private fun octagon(path: Path, l: Float, t: Float, r: Float, b: Float, c: Float) {
            path.reset()
            path.moveTo(l + c, t)
            path.lineTo(r - c, t)
            path.lineTo(r, t + c)
            path.lineTo(r, b - c)
            path.lineTo(r - c, b)
            path.lineTo(l + c, b)
            path.lineTo(l, b - c)
            path.lineTo(l, t + c)
            path.close()
        }
    }
}
