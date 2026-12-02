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
import kotlin.math.sin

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
        COLOR_CYCLE("cycle"), REACTIVE("reactive"), RIPPLE("ripple"), STARLIGHT("starlight"), RAIN("rain"), COMET("comet"),
        DASH("dash"),
        /** must stay last, the toolbar's pattern key skips it */
        OFF("off");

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
    /** presses closer than this vertically are in the same row */
    private val sameRow = 18f * density
    private val dashRange = 500f * density
    private val dashWidth = 40f * density

    /** colour of the enter key icon: the light's colour, white when the light is off */
    @ColorInt
    fun accent(): Int = when (mode) {
        Mode.STATIC -> staticColor
        Mode.OFF -> Color.WHITE
        else -> palette.colorAt(1f)
    }

    /** remembers a key press at ([x], [y]) for the reactive and ripple modes */
    fun onKeyPressed(x: Float, y: Float, now: Long) {
        if (mode != Mode.REACTIVE && mode != Mode.RIPPLE && mode != Mode.DASH) return
        pressX[nextPress] = x
        pressY[nextPress] = y
        pressTime[nextPress] = now
        nextPress = (nextPress + 1) % MAX_PRESSES
    }

    /** whether the light changes over time, so the keyboard should be redrawn on the next frame */
    fun needsFrames(now: Long): Boolean = animate && when (mode) {
        Mode.RAINBOW_WAVE, Mode.LIGHT_WAVE, Mode.BREATHING, Mode.COLOR_CYCLE, Mode.STARLIGHT, Mode.RAIN, Mode.COMET -> true
        Mode.REACTIVE, Mode.RIPPLE, Mode.DASH -> pressTime.any { now - it < effectMillis }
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
            Mode.REACTIVE, Mode.RIPPLE, Mode.DASH -> if (animate) pressEffect(x, y, now) else 0f
            Mode.STARLIGHT -> {
                // every key twinkles in its own rhythm, some cycles in a random colour of the preset, others stay dim
                val cycle = time / STAR_SECONDS + random(x, y, 0)
                val n = cycle.toInt()
                if (random(x, y, n) < STAR_CHANCE) {
                    color = palette.colorAt(random(x, y, n + 1))
                    DIM + (1 - DIM) * sin(PI * (cycle - n)).toFloat().let { it * it }
                } else DIM
            }
            Mode.RAIN -> {
                // drops fall down columns at their own speed, each with a fading trail and a random colour
                val column = (x / max(1f, width) * RAIN_COLUMNS).toInt()
                val length = height * (1 + RAIN_TRAIL + RAIN_PAUSE)
                val fall = time * (0.6f + 0.6f * random(column, 0, 1)) * height / RAIN_SECONDS + random(column, 0, 2) * length
                val drop = (fall / length).toInt()
                val distance = fall - drop * length - height * RAIN_TRAIL - y // how far the drop is below this key
                color = palette.colorAt(random(column, drop, 3))
                if (distance in 0f..height * RAIN_TRAIL) DIM + (1 - DIM) * (1 - distance / (height * RAIN_TRAIL)) else DIM
            }
            Mode.COMET -> {
                // a bright head sweeps across the keyboard and back, with a fading tail behind it
                val sweep = (time / COMET_SECONDS) % 2f
                val forward = sweep < 1f
                val head = -COMET_TAIL + (1 + 2 * COMET_TAIL) * (if (forward) sweep else 2f - sweep)
                val behind = (if (forward) head - position else position - head)
                color = palette.colorAt(head.coerceIn(0f, 1f))
                if (behind in -0.02f..COMET_TAIL) DIM + (1 - DIM) * (1 - max(0f, behind) / COMET_TAIL).let { it * it } else DIM
            }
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

    private fun pressEffect(x: Float, y: Float, now: Long): Float {
        var strength = 0f
        for (i in 0 until MAX_PRESSES) {
            val age = now - pressTime[i]
            if (age < 0 || age >= effectMillis) continue
            val fade = 1f - age.toFloat() / effectMillis
            val distance = hypot(x - pressX[i], y - pressY[i])
            strength = max(strength, when {
                distance < sameKey -> fade // the pressed key itself
                mode == Mode.RIPPLE -> {
                    // a ring moving outwards from the pressed key
                    val radius = rippleRange * (1f - fade)
                    // stays clearly visible while spreading, fading out only towards the end
                    (0.4f + 0.6f * fade) * max(0f, 1f - abs(distance - radius) / rippleWidth)
                }
                // light running both ways along the row of the pressed key
                mode == Mode.DASH && abs(y - pressY[i]) < sameRow ->
                    (0.4f + 0.6f * fade) * max(0f, 1f - abs(abs(x - pressX[i]) - dashRange * (1f - fade)) / dashWidth)
                else -> 0f
            })
        }
        return strength
    }

    /** a stable pseudo random number in 0..1 for a key ([x], [y]) and [salt], the same on every frame */
    private fun random(x: Float, y: Float, salt: Int) = random(x.toInt(), y.toInt(), salt)

    private fun random(a: Int, b: Int, salt: Int): Float {
        var h = a * 73856093 xor b * 19349663 xor salt * 83492791
        h = (h xor (h ushr 13)) * 0x5bd1e995
        h = h xor (h ushr 15)
        return (h and 0xFFFF) / 65535f
    }

    companion object {
        /** modes where the speed setting matters */
        @JvmField
        val ANIMATED_MODES = setOf(Mode.RAINBOW_WAVE, Mode.LIGHT_WAVE, Mode.BREATHING, Mode.COLOR_CYCLE, Mode.REACTIVE,
            Mode.RIPPLE, Mode.STARLIGHT, Mode.RAIN, Mode.COMET, Mode.DASH)
        private const val MAX_PRESSES = 8
        private const val EFFECT_MILLIS = 900f
        /** strength of the light when the key is not pressed */
        private const val IDLE = 1f
        private const val DIAGONAL = 0.35f
        private const val WAVE_SECONDS = 4f
        private const val BREATH_SECONDS = 4f
        private const val CYCLE_SECONDS = 9f
        /** light left on unlit keys in starlight, rain and comet, so the keyboard never goes fully dark */
        private const val DIM = 0.08f
        private const val STAR_SECONDS = 2.4f
        /** share of twinkle cycles in which a key lights up */
        private const val STAR_CHANCE = 0.35f
        private const val RAIN_COLUMNS = 14
        /** time for a drop to fall the height of the keyboard */
        private const val RAIN_SECONDS = 1.6f
        /** trail length and pause between drops, in keyboard heights */
        private const val RAIN_TRAIL = 0.5f
        private const val RAIN_PAUSE = 0.6f
        private const val COMET_SECONDS = 2.5f
        /** tail length, in keyboard widths */
        private const val COMET_TAIL = 0.35f

        /** lighting for the current Mechanical style settings; always off in the Retro style, which has no light */
        @JvmStatic
        fun create(context: Context): MechanicalLighting {
            val prefs = context.prefs()
            if (prefs.getString(Settings.PREF_THEME_STYLE, Defaults.PREF_THEME_STYLE) == KeyboardTheme.STYLE_RETRO)
                return MechanicalLighting(Mode.OFF, MechanicalRgb.RAINBOW, 0, 0f, 1f, false, false)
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
