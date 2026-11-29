// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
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
    private val pressAnimation: Boolean,
    private val caps: MechanicalKeycaps = MechanicalKeycaps.DARK,
) : Drawable() {
    enum class Kind { LETTER, FUNCTIONAL }

    private val density = res.displayMetrics.density
    /**
     * size of one design unit (dp) for the current key: smaller for low keys (landscape), so short wide keys keep
     * the proportions of a keycap instead of looking like flat slabs; normal keys use exactly 1 dp
     */
    private var unit = density
    private val side get() = 1f * unit
    private val glowHeight get() = 5f * unit
    private val chamfer get() = 3.5f * unit
    private val bevel get() = 1.6f * unit
    private val skirtDepth get() = 3f * unit
    /** how far the top surface moves down when pressed, labels move by the same amount */
    val pressTravel get() = if (pressAnimation) 2.2f * unit else 0f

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
        unit = density * (b.height() / (FULL_SIZE_KEY_HEIGHT_DP * density)).coerceIn(MIN_SCALE, 1f)
        capBottom = b.bottom - glowHeight
        octagon(body, b.left + side, b.top + side, b.right - side, capBottom, chamfer)
        val faceTop = b.top + side + bevel * 0.6f
        val faceBottom = capBottom - skirtDepth
        octagon(face, b.left + side + bevel, faceTop, b.right - side - bevel, faceBottom, chamfer - bevel * 0.4f)
        val dishInset = bevel + 2.2f * unit
        octagon(dish, b.left + side + dishInset, faceTop + 2.2f * unit, b.right - side - dishInset,
            faceBottom - 1.6f * unit, (chamfer - bevel).coerceAtLeast(unit))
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
            val grow = (i + 1) * unit * spread
            canvas.drawRect(left - grow, capBottom - unit, right + grow, capBottom + glowHeight * (i + 1) / HALO_ALPHA.size, paint)
        }
        paint.color = withAlpha(light, strength)
        canvas.drawRect(left, capBottom - unit, right, capBottom + 2f * unit, paint)

        // cap body, its lower wall catches some of the light
        paint.color = if (kind == Kind.LETTER) caps.body else caps.bodyFunctional
        canvas.drawPath(body, paint)
        paint.color = withAlpha(light, 0.16f * strength)
        canvas.drawRect(left, capBottom - skirtDepth, right, capBottom, paint)

        // top surface, sinks into the body when pressed: it moves down, looks a little smaller (further away)
        // and loses the highlight on its upper edge, while a shadow shows in the gap above it
        val down = isDown && pressTravel > 0f
        val travel = if (isDown) pressTravel else 0f
        val faceTop = b.top + side + bevel * 0.6f
        if (down) {
            paint.color = caps.shadow
            canvas.drawRect(b.left + side + chamfer, b.top + side, b.right - side - chamfer, faceTop + travel, paint)
        }
        canvas.save()
        canvas.translate(0f, travel)
        if (down) canvas.scale(PRESSED_SCALE, PRESSED_SCALE, faceCenterX, faceCenterY)
        val top = if (kind == Kind.LETTER) caps.face else caps.faceFunctional
        val lit = isDown && strength > 0f
        paint.color = if (lit) ColorUtils.blendARGB(top, light or OPAQUE, 0.12f * strength) else top
        canvas.drawPath(face, paint)
        // sculpted dish: slightly darker middle, lit along its lower rim like a real concave keycap
        paint.color = ColorUtils.blendARGB(paint.color, OPAQUE, caps.dishShade)
        canvas.drawPath(dish, paint)
        if (!down) {
            // light on the upper bevel edge
            paint.color = caps.highlight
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
        private const val PRESSED_SCALE = 0.965f
        /** keys at least this high (dp) are drawn at full size, as in portrait */
        private const val FULL_SIZE_KEY_HEIGHT_DP = 50f
        private const val MIN_SCALE = 0.7f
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
