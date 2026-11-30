// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import android.content.Context
import android.graphics.Color
import android.os.PowerManager
import android.provider.Settings as AndroidSettings
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max

/**
 * RCBBoard: the RGB lighting of the Mechanical style, computed in software for every key and frame.
 *
 * [lightAt] returns the colour of the light under a key, with the strength of the light as alpha.
 * Animated modes need a new frame while [needsFrames] is true; the keyboard view then redraws on the next
 * display frame. With [animate] false (reduced motion or battery saver) every mode shows a still frame and
 * pressed keys only light up while they are held.
 *
 * Nothing is allocated per frame: key presses are kept in fixed size arrays.
 */
class MechanicalLighting(
    val mode: Mode,
    private val palette: MechanicalRgb,
    @ColorInt private val staticColor: Int,
    /** 0..1 */
    private val brightness: Float,
    /** 1 = normal; higher is faster */
    private val speed: Float,
    private val keypressLight: Boolean,
    private val animate: Boolean,
    /** letters lit in the colour of the light under them (on by default), white otherwise */
    val rgbLettering: Boolean = true,
    /** where the rainbow wave and light wave move to */
    private val waveDirection: WaveDirection = WaveDirection.LEFT_TO_RIGHT,
    /** display density, for the distances of the reactive and ripple effects */
    density: Float = 1f,
    /** RGB line and lit dividers in the header (toolbar and suggestion strip) */
    val headerLight: Boolean = true,
) {
    enum class Mode(val prefValue: String) {
        STATIC("static"), RAINBOW("rainbow"), RAINBOW_WAVE("wave"), LIGHT_WAVE("light_wave"), BREATHING("breathing"),
        COLOR_CYCLE("cycle"), REACTIVE("reactive"), RIPPLE("ripple"), OFF("off");

        /** the next mode for the toolbar's pattern key, Off is skipped (from Off it goes to Rainbow, the default) */
        fun next(): Mode = entries[(ordinal + 1) % (entries.size - 1)]

        companion object {
            @JvmStatic
            fun fromPref(value: String?) = entries.firstOrNull { it.prefValue == value } ?: RAINBOW
        }
    }

    private val pressX = FloatArray(MAX_PRESSES)
    private val pressY = FloatArray(MAX_PRESSES)
    private val pressTime = LongArray(MAX_PRESSES) { Long.MIN_VALUE / 2 }
    private var nextPress = 0
    private val effectMillis = (EFFECT_MILLIS / speed).toLong()
    /** presses closer than this to a key centre belong to that key */
    private val sameKey = 4f * density
    private val rippleRange = 420f * density
    private val rippleWidth = 72f * density

    /** colour of the enter key icon: the light's colour, white when the light is off */
    @ColorInt
    fun accent(): Int = when (mode) {
        Mode.STATIC -> staticColor
        Mode.OFF -> Color.WHITE
        else -> palette.colorAt(1f)
    }

    /** remembers a key press at ([x], [y]) for the reactive and ripple modes */
    fun onKeyPressed(x: Float, y: Float, now: Long) {
        if (mode != Mode.REACTIVE && mode != Mode.RIPPLE) return
        pressX[nextPress] = x
        pressY[nextPress] = y
        pressTime[nextPress] = now
        nextPress = (nextPress + 1) % MAX_PRESSES
    }

    /** whether the light changes over time, so the keyboard should be redrawn on the next frame */
    fun needsFrames(now: Long): Boolean = animate && when (mode) {
        Mode.RAINBOW_WAVE, Mode.LIGHT_WAVE, Mode.BREATHING, Mode.COLOR_CYCLE -> true
        Mode.REACTIVE, Mode.RIPPLE -> pressTime.any { now - it < effectMillis }
        else -> false
    }

    /**
     * Light under the key whose centre is at ([x], [y]) in a keyboard of [width] × [height] px.
     * The alpha of the returned colour is the strength of the light (0 = off).
     */
    @ColorInt
    fun lightAt(x: Float, y: Float, width: Float, height: Float, now: Long, pressed: Boolean): Int {
        // slightly diagonal gradient, like the light on a physical RGB keyboard
        val position = ((x + DIAGONAL * y) / max(1f, width + DIAGONAL * height)).coerceIn(0f, 1f)
        val time = if (animate) now * speed / 1000f else 0f
        var color = palette.colorAt(position)
        var strength = when (mode) {
            Mode.STATIC -> { color = staticColor; IDLE }
            Mode.RAINBOW -> IDLE
            Mode.RAINBOW_WAVE -> { color = palette.colorAtWrapped(wavePosition(x, y, width, height) - time / WAVE_SECONDS); IDLE }
            // colours stay where they are, a band of brightness rolls over them
            Mode.LIGHT_WAVE -> IDLE * (0.15f + 0.85f * (0.5f + 0.5f * cos(2 * PI * (wavePosition(x, y, width, height) - time / WAVE_SECONDS)).toFloat()))
            Mode.BREATHING -> if (animate) IDLE * (0.15f + 0.85f * (0.5f - 0.5f * cos(2 * PI * time / BREATH_SECONDS).toFloat())) else IDLE
            Mode.COLOR_CYCLE -> { color = palette.colorAtWrapped(time / CYCLE_SECONDS); IDLE }
            Mode.REACTIVE -> if (animate) pressEffect(x, y, now, ripple = false) else 0f
            Mode.RIPPLE -> if (animate) pressEffect(x, y, now, ripple = true) else 0f
            Mode.OFF -> return 0
        }
        if (pressed && keypressLight) strength = 1f
        return ColorUtils.setAlphaComponent(color, (strength.coerceIn(0f, 1f) * brightness * 255).toInt())
    }

    /** position along the wave direction (one keyboard = 1); the wave moves towards higher values */
    private fun wavePosition(x: Float, y: Float, width: Float, height: Float): Float = when (waveDirection) {
        // slightly diagonal, like the static rainbow
        WaveDirection.LEFT_TO_RIGHT -> (x + DIAGONAL * y) / max(1f, width + DIAGONAL * height)
        WaveDirection.RIGHT_TO_LEFT -> -x / max(1f, width)
        WaveDirection.TOP_TO_BOTTOM -> y / max(1f, height)
        WaveDirection.BOTTOM_TO_TOP -> -y / max(1f, height)
    }

    enum class WaveDirection(val prefValue: String) {
        LEFT_TO_RIGHT("ltr"), RIGHT_TO_LEFT("rtl"), TOP_TO_BOTTOM("down"), BOTTOM_TO_TOP("up");

        companion object {
            @JvmStatic
            fun fromPref(value: String?) = entries.firstOrNull { it.prefValue == value } ?: LEFT_TO_RIGHT
        }
    }

    private fun pressEffect(x: Float, y: Float, now: Long, ripple: Boolean): Float {
        var strength = 0f
        for (i in 0 until MAX_PRESSES) {
            val age = now - pressTime[i]
            if (age < 0 || age >= effectMillis) continue
            val fade = 1f - age.toFloat() / effectMillis
            val distance = hypot(x - pressX[i], y - pressY[i])
            strength = max(strength, if (ripple) {
                // a ring moving outwards from the pressed key
                val radius = rippleRange * (1f - fade)
                // stays clearly visible while spreading, fading out only towards the end
                (0.4f + 0.6f * fade) * max(0f, 1f - abs(distance - radius) / rippleWidth)
            } else if (distance < sameKey) fade else 0f)
        }
        return strength
    }

    companion object {
        /** modes where the speed setting matters */
        @JvmField
        val ANIMATED_MODES = setOf(Mode.RAINBOW_WAVE, Mode.LIGHT_WAVE, Mode.BREATHING, Mode.COLOR_CYCLE, Mode.REACTIVE, Mode.RIPPLE)
        private const val MAX_PRESSES = 8
        private const val EFFECT_MILLIS = 900f
        /** strength of the light when the key is not pressed */
        private const val IDLE = 1f
        private const val DIAGONAL = 0.35f
        private const val WAVE_SECONDS = 4f
        private const val BREATH_SECONDS = 4f
        private const val CYCLE_SECONDS = 9f

        /** lighting for the current Mechanical style settings */
        @JvmStatic
        fun create(context: Context): MechanicalLighting {
            val prefs = context.prefs()
            return MechanicalLighting(
                Mode.fromPref(prefs.getString(Settings.PREF_MECHANICAL_LIGHTING, Defaults.PREF_MECHANICAL_LIGHTING)),
                MechanicalRgb.fromPref(prefs.getString(Settings.PREF_MECHANICAL_RGB, Defaults.PREF_MECHANICAL_RGB)),
                prefs.getInt(Settings.PREF_MECHANICAL_COLOR, Defaults.PREF_MECHANICAL_COLOR),
                prefs.getFloat(Settings.PREF_MECHANICAL_BRIGHTNESS, Defaults.PREF_MECHANICAL_BRIGHTNESS),
                prefs.getFloat(Settings.PREF_MECHANICAL_SPEED, Defaults.PREF_MECHANICAL_SPEED),
                prefs.getBoolean(Settings.PREF_MECHANICAL_KEYPRESS_LIGHT, Defaults.PREF_MECHANICAL_KEYPRESS_LIGHT),
                animationsAllowed(context),
                prefs.getBoolean(Settings.PREF_MECHANICAL_RGB_LETTERING, Defaults.PREF_MECHANICAL_RGB_LETTERING),
                WaveDirection.fromPref(prefs.getString(Settings.PREF_MECHANICAL_WAVE_DIRECTION, Defaults.PREF_MECHANICAL_WAVE_DIRECTION)),
                context.resources.displayMetrics.density,
                prefs.getBoolean(Settings.PREF_MECHANICAL_HEADER_LIGHT, Defaults.PREF_MECHANICAL_HEADER_LIGHT),
            )
        }

        /** no moving light with Android's "remove animations" or battery saver */
        @JvmStatic
        fun animationsAllowed(context: Context): Boolean {
            val scale = AndroidSettings.Global.getFloat(context.contentResolver, AndroidSettings.Global.ANIMATOR_DURATION_SCALE, 1f)
            val powerSave = (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
            return scale > 0f && !powerSave
        }
    }
}
