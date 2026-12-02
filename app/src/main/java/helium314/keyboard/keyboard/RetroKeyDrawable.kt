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
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils

/**
 * RCBBoard: a key of the Retro style, a sculpted keycap seen from above.
 *
 * The top surface is dished (curved from left to right), so it goes from light on the left to soft grey on the right.
 * The walls around it are lit the other way: the left wall is grey and the right wall almost white; the top wall is
 * lighter and the bottom wall darker. All sizes come from the key height, so wide keys (space bar) match the letters.
 * When pressed, the top surface darkens a little and moves down.
 *
 * The shades are the ones measured on the reference design, relative to the colour of the top surface.
 */
class RetroKeyDrawable(
    res: Resources,
    /** colour of the top surface; the walls and the curve are shades of it */
    @ColorInt private val face: Int,
) : Drawable(), Keycap {
    private val density = res.displayMetrics.density

    private val wallLeft = ColorUtils.blendARGB(face, Color.BLACK, 0.27f)
    private val wallRight = ColorUtils.blendARGB(face, Color.WHITE, 0.7f)
    private val faceLeft = ColorUtils.blendARGB(face, Color.WHITE, 0.3f)
    private val faceRight = ColorUtils.blendARGB(face, Color.BLACK, 0.13f)
    private val pressedFace = ColorUtils.blendARGB(face, Color.BLACK, 0.1f)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val body = RectF()
    private val faceRect = RectF()
    private val bodyPath = Path()
    private val wall = Path()
    private var radius = 0f
    private var faceRadius = 0f

    override val faceCenterY get() = faceRect.centerY()
    override val faceRightInset get() = bounds.right - faceRect.right
    override val faceTopInset get() = faceRect.top - bounds.top
    override val pressTravel get() = PRESS_TRAVEL_DP * density
    override var isDown = false
        private set
    /** Retro keys are not lit */
    override var light = 0

    override fun onStateChange(state: IntArray): Boolean {
        val down = state.contains(android.R.attr.state_pressed)
        if (down == isDown) return false
        isDown = down
        return true
    }

    override fun isStateful() = true

    override fun onBoundsChange(b: Rect) {
        body.set(b.left + GAP_X_DP * density, b.top + GAP_Y_DP * density, b.right - GAP_X_DP * density, b.bottom - GAP_Y_DP * density)
        val h = body.height()
        radius = h * RADIUS
        faceRadius = h * FACE_RADIUS
        faceRect.set(body.left + h * SIDE_WALL, body.top + h * TOP_WALL, body.right - h * SIDE_WALL, body.bottom - h * BOTTOM_WALL)
        bodyPath.reset()
        bodyPath.addRoundRect(body, radius, radius, Path.Direction.CW)
        bodyPaint.shader = LinearGradient(body.left, 0f, body.right, 0f, wallLeft, wallRight, Shader.TileMode.CLAMP)
        facePaint.shader = LinearGradient(faceRect.left, 0f, faceRect.right, 0f, faceLeft, faceRight, Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: Canvas) {
        if (bounds.width() <= 0 || bounds.height() <= 0) return
        // walls: grey on the left to almost white on the right, the top wall lighter and the bottom wall darker
        canvas.drawRoundRect(body, radius, radius, bodyPaint)
        canvas.save()
        canvas.clipPath(bodyPath)
        drawWall(canvas, TOP_LIGHT, body.left, body.top, body.right, body.top, faceRect.right, faceRect.top, faceRect.left, faceRect.top)
        drawWall(canvas, BOTTOM_SHADE, faceRect.left, faceRect.bottom, faceRect.right, faceRect.bottom, body.right, body.bottom, body.left, body.bottom)
        canvas.restore()

        // the curved top surface
        if (isDown) {
            canvas.save()
            canvas.translate(0f, pressTravel)
            paint.color = pressedFace
            canvas.drawRoundRect(faceRect, faceRadius, faceRadius, paint)
            canvas.restore()
        } else {
            canvas.drawRoundRect(faceRect, faceRadius, faceRadius, facePaint)
        }
    }

    private fun drawWall(canvas: Canvas, @ColorInt color: Int, x1: Float, y1: Float, x2: Float, y2: Float,
                         x3: Float, y3: Float, x4: Float, y4: Float) {
        wall.rewind()
        wall.moveTo(x1, y1)
        wall.lineTo(x2, y2)
        wall.lineTo(x3, y3)
        wall.lineTo(x4, y4)
        wall.close()
        paint.color = color
        canvas.drawPath(wall, paint)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {
        /** wall sizes as a share of the cap's height, measured on the reference */
        private const val SIDE_WALL = 0.075f
        private const val TOP_WALL = 0.045f
        private const val BOTTOM_WALL = 0.08f
        private const val RADIUS = 0.085f
        private const val FACE_RADIUS = 0.07f
        /** extra space between the caps, on top of the layout's key gap */
        private const val GAP_X_DP = 1.6f
        private const val GAP_Y_DP = 0.5f
        /** the top wall is a little lighter, the bottom wall a little darker than the sides */
        private const val TOP_LIGHT = 0x33FFFFFF
        private const val BOTTOM_SHADE = 0x29000000
        private const val PRESS_TRAVEL_DP = 1.5f
    }
}
