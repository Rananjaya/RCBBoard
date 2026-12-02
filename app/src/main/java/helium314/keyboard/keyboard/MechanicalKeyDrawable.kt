// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils

/**
 * RCBBoard: a key of the Mechanical style, drawn as a raised matte keycap lit from underneath.
 *
 * Like a real keycap, the cap has a body (side walls) that gets darker towards the bottom, and a top surface with
 * soft shading (lighter at the top, darker at the bottom), a light rim on its upper edge and a dark edge around it.
 * Below the cap an RGB light shines out: a bright line along the lower edge, light reflected on the lower wall of
 * the cap and a soft bloom spreading below. When pressed (and [pressAnimation] is on), the top surface sinks by
 * [pressTravel] and more light escapes.
 *
 * Everything is drawn inside the bounds, so redrawing a single key never leaves light outside it.
 * The light is set per key with [light] just before drawing, its alpha is the strength of the light
 * (see [MechanicalLighting.lightAt]). The shading gradients are created once and only moved and scaled per key;
 * nothing is allocated in [draw].
 */
class MechanicalKeyDrawable(
    res: Resources,
    private val kind: Kind,
    private val pressAnimation: Boolean,
    private val caps: MechanicalKeycaps = MechanicalKeycaps.DARK,
) : Drawable(), Keycap {
    enum class Kind { LETTER, FUNCTIONAL }

    private val density = res.displayMetrics.density
    /**
     * size of one design unit (dp) for the current key: smaller for low keys (landscape), so short wide keys keep
     * the proportions of a keycap instead of looking like flat slabs; normal keys use exactly 1 dp
     */
    private var unit = density
    private val side get() = 0.4f * unit
    private val glowHeight get() = 4.5f * unit
    private val radius get() = 5f * unit
    /** visible width of the side walls */
    private val bevel get() = 2f * unit
    /** visible height of the lower wall */
    private val skirtDepth get() = 4.5f * unit
    /** how far the top surface moves down when pressed, labels move by the same amount */
    override val pressTravel get() = if (pressAnimation) 2.2f * unit else 0f

    private val faceColor = if (kind == Kind.LETTER) caps.face else caps.faceFunctional
    private val bodyColor = if (kind == Kind.LETTER) caps.body else caps.bodyFunctional
    /** vertical gradients from y = 0 to y = 1, moved and scaled to each key with [gradientMatrix] */
    private val faceShader = LinearGradient(0f, 0f, 0f, 1f,
        intArrayOf(ColorUtils.blendARGB(faceColor, Color.WHITE, caps.faceSheen), faceColor,
            ColorUtils.blendARGB(faceColor, Color.BLACK, 0.18f)),
        floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
    private val bodyShader = LinearGradient(0f, 0f, 0f, 1f,
        intArrayOf(ColorUtils.blendARGB(bodyColor, Color.WHITE, caps.faceSheen), bodyColor,
            ColorUtils.blendARGB(bodyColor, Color.BLACK, 0.45f)),
        floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP)
    private val gradientMatrix = Matrix()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shaded = Paint(Paint.ANTI_ALIAS_FLAG)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val bodyRect = RectF()
    private val faceRect = RectF()
    private val rect = RectF()
    private var capBottom = 0f
    /** vertical centre of the top surface (unpressed), where the key's letter or icon belongs */
    override val faceCenterY get() = faceRect.centerY()
    override val faceRightInset get() = bounds.right - faceRect.right
    override val faceTopInset get() = faceRect.top - bounds.top
    /** the light under this key, alpha is its strength; set per key just before drawing */
    @ColorInt override var light = 0
    override var isDown = false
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
        bodyRect.set(b.left + side, b.top + side, b.right - side, capBottom)
        faceRect.set(bodyRect.left + bevel, bodyRect.top + bevel * 0.4f, bodyRect.right - bevel, capBottom - skirtDepth)
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val strength = Color.alpha(light) / 255f
        val opaqueLight = light or OPAQUE
        // the light runs under nearly the whole width of the cap
        val left = bodyRect.left + 1.5f * unit
        val right = bodyRect.right - 1.5f * unit
        // a pressed cap sits closer to the light, so more of it escapes
        val spread = if (isDown) 1.4f else 1f

        // bloom: light spreading out below the cap, getting softer and wider further down
        for (i in BLOOM_ALPHA.indices) {
            val grow = (i + 1) * 0.8f * unit * spread
            val bottom = capBottom + glowHeight * (i + 1) / BLOOM_ALPHA.size
            paint.color = withAlpha(light, BLOOM_ALPHA[i] * strength * spread)
            rect.set(left - grow, capBottom - 2f * unit, right + grow, bottom)
            canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, paint)
        }

        // cap body: side walls, lighter at the top and dark at the bottom
        shade(bodyShader, bodyRect)
        canvas.drawRoundRect(bodyRect, radius, radius, shaded)
        // the walls are lit from below: strongest at the bottom, fading up the sides
        for (i in WALL_LIGHT.indices) {
            val top = capBottom - bodyRect.height() * WALL_LIGHT_HEIGHT[i]
            paint.color = withAlpha(light, WALL_LIGHT[i] * strength)
            rect.set(bodyRect.left, top, bodyRect.right, capBottom)
            canvas.drawRoundRect(rect, radius, radius, paint)
        }
        // the light catches the outer edge of the cap
        edge.strokeWidth = unit
        edge.color = withAlpha(light, 0.22f * strength)
        canvas.drawRoundRect(bodyRect, radius, radius, edge)
        // bright line where the light comes out under the cap, with a hot white core
        paint.color = withAlpha(light, strength)
        rect.set(left, capBottom - 0.6f * unit, right, capBottom + 1.2f * unit)
        canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, paint)
        paint.color = withAlpha(ColorUtils.blendARGB(opaqueLight, Color.WHITE, 0.55f), strength * 0.9f)
        rect.set(left + 2f * radius, capBottom - 0.4f * unit, right - 2f * radius, capBottom + 0.5f * unit)
        canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, paint)

        // top surface, sinks into the body when pressed: it moves down and looks a little smaller (further away),
        // its rim highlight goes and a shadow shows in the gap above it
        val down = isDown && pressTravel > 0f
        val travel = if (isDown) pressTravel else 0f
        if (down) {
            paint.color = caps.shadow
            rect.set(faceRect.left, bodyRect.top, faceRect.right, faceRect.top + travel + radius)
            canvas.drawRoundRect(rect, radius, radius, paint)
        }
        canvas.save()
        canvas.translate(0f, travel)
        if (down) canvas.scale(PRESSED_SCALE, PRESSED_SCALE, faceRect.centerX(), faceRect.centerY())
        shade(faceShader, faceRect)
        canvas.drawRoundRect(faceRect, radius * 0.8f, radius * 0.8f, shaded)
        if (down && strength > 0f) { // the pressed key is lit a little from below
            paint.color = withAlpha(light, 0.1f * strength)
            canvas.drawRoundRect(faceRect, radius * 0.8f, radius * 0.8f, paint)
        }
        // dark edge around the surface, and a light rim along its upper edge
        edge.strokeWidth = unit * 0.8f
        edge.color = caps.edge
        canvas.drawRoundRect(faceRect, radius * 0.8f, radius * 0.8f, edge)
        if (!down) {
            paint.color = caps.highlight
            rect.set(faceRect.left + radius * 0.6f, faceRect.top + unit * 0.3f, faceRect.right - radius * 0.6f, faceRect.top + unit)
            canvas.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, paint)
        }
        canvas.restore()
    }

    /** moves and scales [shader] (a gradient from y = 0 to 1) to cover [area] and sets it on [shaded] */
    private fun shade(shader: Shader, area: RectF) {
        gradientMatrix.setScale(1f, area.height())
        gradientMatrix.postTranslate(0f, area.top)
        shader.setLocalMatrix(gradientMatrix)
        shaded.shader = shader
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
        private val BLOOM_ALPHA = floatArrayOf(0.5f, 0.3f, 0.17f, 0.09f, 0.04f)
        /** light on the walls: layers from the bottom up to [WALL_LIGHT_HEIGHT] of the cap, adding up to a gradient */
        private val WALL_LIGHT = floatArrayOf(0.02f, 0.03f, 0.04f, 0.05f, 0.06f, 0.08f)
        private val WALL_LIGHT_HEIGHT = floatArrayOf(0.6f, 0.45f, 0.33f, 0.23f, 0.15f, 0.08f)
    }
}
