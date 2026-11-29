// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import android.graphics.Color
import androidx.annotation.ColorInt

/**
 * RCBBoard: colour presets of the Mechanical style's RGB lighting.
 * Each preset is a colour gradient across the keyboard, see [MechanicalLighting] for how it is used.
 */
enum class MechanicalRgb(val prefValue: String, private val stops: IntArray) {
    RAINBOW("rainbow", longArrayOf(0xFFFF2D3C, 0xFFFF8A1F, 0xFF3DDC5A, 0xFF22D3EE, 0xFF3B6BFF, 0xFFA855F7)),
    CYBERPUNK("cyberpunk", longArrayOf(0xFF00E5FF, 0xFF7C4DFF, 0xFFD500F9, 0xFFFF2E9A)),
    RED_DRAGON("red_dragon", longArrayOf(0xFFB0001A, 0xFFFF1F2E, 0xFFB0001A)),
    ICE_BLUE("ice_blue", longArrayOf(0xFF1E5BFF, 0xFF2FA8FF, 0xFF4FE3FF)),
    EMERALD_GREEN("emerald_green", longArrayOf(0xFF00A86B, 0xFF2EE59D, 0xFF00C46A)),
    PURE_WHITE("pure_white", longArrayOf(0xFFDDE6F0, 0xFFFFFFFF, 0xFFDDE6F0));

    constructor(prefValue: String, stops: LongArray) : this(prefValue, IntArray(stops.size) { stops[it].toInt() })

    /** colour at [fraction] of the gradient (0 = left edge, 1 = right edge) */
    @ColorInt
    fun colorAt(fraction: Float): Int {
        val f = fraction.coerceIn(0f, 1f) * (stops.size - 1)
        val i = f.toInt().coerceAtMost(stops.size - 2)
        return blend(stops[i], stops[i + 1], f - i)
    }

    /** like [colorAt], but the gradient repeats and wraps from its last colour back to the first, for moving light */
    @ColorInt
    fun colorAtWrapped(position: Float): Int {
        val f = (position - kotlin.math.floor(position)) * stops.size
        val i = f.toInt().coerceAtMost(stops.size - 1)
        return blend(stops[i], stops[(i + 1) % stops.size], f - i)
    }

    companion object {
        @JvmStatic
        fun fromPref(value: String?): MechanicalRgb = entries.firstOrNull { it.prefValue == value } ?: RAINBOW

        private fun blend(from: Int, to: Int, t: Float): Int = Color.rgb(
            (Color.red(from) + (Color.red(to) - Color.red(from)) * t).toInt(),
            (Color.green(from) + (Color.green(to) - Color.green(from)) * t).toInt(),
            (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t).toInt(),
        )
    }
}
