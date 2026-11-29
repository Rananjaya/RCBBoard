// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import android.content.Context
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.ResourceUtils
import helium314.keyboard.latin.utils.prefs

/**
 * RCBBoard: keycap colours of the Mechanical style. Dark is the original matte black set; Light is a white set
 * on a light grey board for light mode. The RGB light and the rest of the design are the same for both.
 */
enum class MechanicalKeycaps(
    @ColorInt val background: Int,
    /** letters, space bar and comma: top surface and body (side walls) */
    @ColorInt val face: Int,
    @ColorInt val body: Int,
    /** shift, delete, enter and the other modifiers */
    @ColorInt val faceFunctional: Int,
    @ColorInt val bodyFunctional: Int,
    @ColorInt val highlight: Int,
    @ColorInt val shadow: Int,
    /** how much lighter the top of the surfaces is than their middle (soft light from above) */
    val faceSheen: Float,
    /** thin edge around the top surface */
    @ColorInt val edge: Int,
    @ColorInt val legend: Int,
    @ColorInt val hint: Int,
) {
    DARK(Color.BLACK, 0xFF26272B.toInt(), 0xFF16171A.toInt(), 0xFF1C1D21.toInt(), 0xFF111215.toInt(),
        0x1CFFFFFF, 0x66000000, 0.07f, 0x8C000000.toInt(), 0xFFF2F3F5.toInt(), 0xFF8A8F98.toInt()),
    LIGHT(0xFFE3E5EA.toInt(), 0xFFFBFBFC.toInt(), 0xFFC9CDD4.toInt(), 0xFFEDEFF2.toInt(), 0xFFBCC1C9.toInt(),
        0xCCFFFFFF.toInt(), 0x33000000, 0.6f, 0x26000000, 0xFF25272C.toInt(), 0xFF6B7280.toInt());

    /** colour of the lettering on a cap lit with [light] (alpha = strength), tinted by the light shining through */
    @ColorInt
    fun legendColor(@ColorInt light: Int): Int {
        val strength = Color.alpha(light) / 255f
        val opaque = light or OPAQUE
        // on white caps the light is darkened a little so the letters stay readable
        val tint = if (this == LIGHT) ColorUtils.blendARGB(opaque, Color.BLACK, 0.3f) else opaque
        return ColorUtils.blendARGB(legend, tint, (if (this == LIGHT) 0.85f else 0.6f) * strength)
    }

    companion object {
        private const val OPAQUE = 0xFF000000.toInt()
        const val PREF_DARK = "dark"
        const val PREF_LIGHT = "light"
        const val PREF_SYSTEM = "system"

        /** the keycaps for the current setting; "system" follows Android's dark theme */
        @JvmStatic
        fun current(context: Context): MechanicalKeycaps =
            when (context.prefs().getString(Settings.PREF_MECHANICAL_KEYCAPS, Defaults.PREF_MECHANICAL_KEYCAPS)) {
                PREF_LIGHT -> LIGHT
                PREF_SYSTEM -> if (ResourceUtils.isNight(context.resources)) DARK else LIGHT
                else -> DARK
            }
    }
}
