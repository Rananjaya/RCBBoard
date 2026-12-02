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
 * The colours of each kind of key ([RetroCap]) are the ones measured on the reference design.
 */
class RetroKeyDrawable(
    res: Resources,
    private val cap: RetroCap,
) : Drawable(), Keycap {
    private val density = res.displayMetrics.density
    private val pressedFace = ColorUtils.blendARGB(cap.faceRight, Color.BLACK, 0.08f)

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
        bodyPaint.shader = LinearGradient(body.left, 0f, body.right, 0f, cap.leftWall, cap.rightWall, Shader.TileMode.CLAMP)
        facePaint.shader = LinearGradient(faceRect.left, 0f, faceRect.right, 0f, cap.faceLeft, cap.faceRight, Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: Canvas) {
        if (bounds.width() <= 0 || bounds.height() <= 0) return
        // walls: darker on the left, lighter on the right, with their own top and bottom wall colours
        canvas.drawRoundRect(body, radius, radius, bodyPaint)
        canvas.save()
        canvas.clipPath(bodyPath)
        drawWall(canvas, cap.topWall, body.left, body.top, body.right, body.top, faceRect.right, faceRect.top, faceRect.left, faceRect.top)
        drawWall(canvas, cap.bottomWall, faceRect.left, faceRect.bottom, faceRect.right, faceRect.bottom, body.right, body.bottom, body.left, body.bottom)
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
        private const val PRESS_TRAVEL_DP = 1.5f
    }
}

/** RCBBoard: colours of one kind of Retro keycap: its curved top surface (left and right) and its four walls */
class RetroCap(
    @ColorInt val faceLeft: Int, @ColorInt val faceRight: Int,
    @ColorInt val leftWall: Int, @ColorInt val rightWall: Int, @ColorInt val topWall: Int, @ColorInt val bottomWall: Int,
) {
    companion object {
        /** letters, space bar */
        @JvmField val WHITE = RetroCap(0xFFF0F0F0.toInt(), 0xFFCECECE.toInt(), 0xFFADAEAD.toInt(), 0xFFFEFEFE.toInt(), 0xFFCBCBCB.toInt(), 0xFFACAEAD.toInt())
        /** shift, delete, ?123 and the other modifiers */
        @JvmField val SLATE = RetroCap(0xFF67818E.toInt(), 0xFF597380.toInt(), 0xFF394A52.toInt(), 0xFF82969F.toInt(), 0xFF445861.toInt(), 0xFF394A52.toInt())
        /** globe key */
        @JvmField val ORANGE = RetroCap(0xFFF8A13C.toInt(), 0xFFE08B2C.toInt(), 0xFFB0661D.toInt(), 0xFFFDBD73.toInt(), 0xFFE18828.toInt(), 0xFFBC630B.toInt())
        /** comma and period */
        @JvmField val RED = RetroCap(0xFFF05F62.toInt(), 0xFFCF4A4B.toInt(), 0xFFCA3E3F.toInt(), 0xFFFD807C.toInt(), 0xFFE44E50.toInt(), 0xFFC93E3F.toInt())
        /** enter / action key */
        @JvmField val BLUE = RetroCap(0xFF2680EB.toInt(), 0xFF1C6FD8.toInt(), 0xFF1F5A99.toInt(), 0xFF60A7FB.toInt(), 0xFF386AAA.toInt(), 0xFF1B5CA0.toInt())
        /** arrow on the enter key */
        const val ACTION_ICON = 0xFFFFD23F.toInt()
    }
}
