// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard

import android.graphics.Color
import androidx.core.content.edit
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.keyboard.MechanicalKeycaps
import helium314.keyboard.keyboard.MechanicalLighting
import helium314.keyboard.keyboard.MechanicalLighting.Mode
import helium314.keyboard.keyboard.MechanicalRgb
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The Mechanical style's RGB lighting: presets, modes, key press effects and the toolbar keys' mode switching. */
@RunWith(RobolectricTestRunner::class)
class MechanicalLightingTest {
    private val width = 1000f
    private val height = 400f

    private fun lighting(mode: Mode, animate: Boolean = true, keypressLight: Boolean = true) =
        MechanicalLighting(mode, MechanicalRgb.RAINBOW, Color.CYAN, 1f, 1f, keypressLight, animate)

    @Test fun presetsHaveTheirOwnColoursAndKnownPrefValues() {
        assertEquals(6, MechanicalRgb.entries.size)
        MechanicalRgb.entries.forEach { assertEquals(it, MechanicalRgb.fromPref(it.prefValue)) }
        assertEquals(MechanicalRgb.RAINBOW, MechanicalRgb.fromPref("unknown"))
        assertEquals(0xFFFF2D3C.toInt(), MechanicalRgb.RAINBOW.colorAt(0f))
        assertEquals(0xFFA855F7.toInt(), MechanicalRgb.RAINBOW.colorAt(1f))
        // the wrapped gradient for moving light returns to its first colour
        assertEquals(MechanicalRgb.RAINBOW.colorAtWrapped(0f), MechanicalRgb.RAINBOW.colorAtWrapped(1f))
    }

    @Test fun defaultIsStaticRainbowAtModerateBrightness() {
        assertEquals(Mode.RAINBOW, Mode.fromPref(Defaults.PREF_MECHANICAL_LIGHTING))
        assertEquals(MechanicalRgb.RAINBOW, MechanicalRgb.fromPref(Defaults.PREF_MECHANICAL_RGB))
        assertTrue(Defaults.PREF_MECHANICAL_BRIGHTNESS in 0.5f..0.8f)
        assertFalse(lighting(Mode.RAINBOW).needsFrames(0))
    }

    @Test fun staticModeUsesTheChosenColourEverywhere() {
        val light = lighting(Mode.STATIC)
        assertEquals(Color.CYAN or 0xFF000000.toInt(), light.lightAt(0f, 0f, width, height, 0, false) or 0xFF000000.toInt())
        assertEquals(light.lightAt(0f, 0f, width, height, 0, false), light.lightAt(width, height, width, height, 0, false))
    }

    @Test fun rainbowChangesAcrossTheKeyboardButNotOverTime() {
        val light = lighting(Mode.RAINBOW)
        assertNotEquals(light.lightAt(0f, 0f, width, height, 0, false), light.lightAt(width, 0f, width, height, 0, false))
        assertEquals(light.lightAt(500f, 0f, width, height, 0, false), light.lightAt(500f, 0f, width, height, 1500, false))
    }

    @Test fun animatedModesChangeOverTimeAndRequestFrames() {
        for (mode in listOf(Mode.RAINBOW_WAVE, Mode.BREATHING, Mode.COLOR_CYCLE)) {
            val light = lighting(mode)
            assertTrue(light.needsFrames(0), "$mode")
            assertNotEquals(light.lightAt(500f, 200f, width, height, 0, false), light.lightAt(500f, 200f, width, height, 1000, false), "$mode")
        }
    }

    @Test fun starlightRainAndCometMoveOverTheKeyboard() {
        for (mode in listOf(Mode.STARLIGHT, Mode.RAIN, Mode.COMET)) {
            val light = lighting(mode)
            assertTrue(light.needsFrames(0), "$mode")
            assertTrue(mode in MechanicalLighting.ANIMATED_MODES, "$mode")
            // over a few seconds, a key is sometimes bright and sometimes dim, and never fully dark
            val strengths = (0 until 200).map { Color.alpha(light.lightAt(300f, 150f, width, height, it * 25L, false)) }
            assertTrue(strengths.max() > 200, "$mode bright")
            assertTrue(strengths.min() in 1..40, "$mode dim")
        }
    }

    @Test fun starlightKeysTwinkleOnTheirOwn() {
        val light = lighting(Mode.STARLIGHT)
        val keys = (0 until 10).map { it * 100f + 50f }
        // at one moment, some keys are lit and others are not
        val strengths = keys.map { Color.alpha(light.lightAt(it, 100f, width, height, 5000, false)) }.toSet()
        assertTrue(strengths.size > 2)
    }

    @Test fun dashRunsAlongTheRowOfThePressedKey() {
        val light = lighting(Mode.DASH)
        light.onKeyPressed(100f, 200f, 0)
        assertTrue(light.needsFrames(100))
        fun strength(x: Float, y: Float, time: Long) = Color.alpha(light.lightAt(x, y, width, height, time, false))
        // the light reaches a key further along the row later
        assertTrue(strength(150f, 200f, 50) > strength(400f, 200f, 50))
        assertTrue(strength(350f, 200f, 450) > strength(150f, 200f, 450))
        assertEquals(0, strength(350f, 100f, 450)) // other rows stay dark
    }

    @Test fun lightWaveMovesBrightnessButKeepsColours() {
        val light = lighting(Mode.LIGHT_WAVE)
        assertTrue(light.needsFrames(0))
        val before = light.lightAt(500f, 200f, width, height, 0, false)
        val later = light.lightAt(500f, 200f, width, height, 1000, false)
        assertEquals(before and 0xFFFFFF, later and 0xFFFFFF) // same colour
        assertNotEquals(Color.alpha(before), Color.alpha(later)) // different brightness
    }

    @Test fun waveDirectionsMoveTheRightWay() {
        fun wave(direction: MechanicalLighting.WaveDirection) =
            MechanicalLighting(Mode.RAINBOW_WAVE, MechanicalRgb.RAINBOW, Color.CYAN, 1f, 1f, true, true, true, direction)
        // after a quarter of the wave period, a key shows the colour its left / upper neighbour had before
        val ltr = wave(MechanicalLighting.WaveDirection.LEFT_TO_RIGHT)
        val rtl = wave(MechanicalLighting.WaveDirection.RIGHT_TO_LEFT)
        val down = wave(MechanicalLighting.WaveDirection.TOP_TO_BOTTOM)
        assertEquals(ltr.lightAt(500f, 0f, width, 0f, 0, false), ltr.lightAt(750f, 0f, width, 0f, 1000, false))
        assertEquals(rtl.lightAt(500f, 0f, width, height, 0, false), rtl.lightAt(250f, 0f, width, height, 1000, false))
        assertEquals(down.lightAt(0f, 100f, width, height, 0, false), down.lightAt(0f, 200f, width, height, 1000, false))
        assertEquals(MechanicalLighting.WaveDirection.LEFT_TO_RIGHT, MechanicalLighting.WaveDirection.fromPref(Defaults.PREF_MECHANICAL_WAVE_DIRECTION))
    }

    @Test fun reducedMotionStopsAnimation() {
        for (mode in Mode.entries) {
            val light = lighting(mode, animate = false)
            light.onKeyPressed(500f, 200f, 0)
            assertFalse(light.needsFrames(0), "$mode")
            assertEquals(light.lightAt(500f, 200f, width, height, 0, false), light.lightAt(500f, 200f, width, height, 1000, false), "$mode")
        }
    }

    @Test fun reactiveLightsThePressedKeyAndFades() {
        val light = lighting(Mode.REACTIVE)
        assertEquals(0, Color.alpha(light.lightAt(500f, 200f, width, height, 0, false)))
        assertFalse(light.needsFrames(0))
        light.onKeyPressed(500f, 200f, 1000)
        assertTrue(light.needsFrames(1000))
        val justPressed = Color.alpha(light.lightAt(500f, 200f, width, height, 1050, false))
        val later = Color.alpha(light.lightAt(500f, 200f, width, height, 1500, false))
        assertTrue(justPressed > later && later > 0)
        assertEquals(0, Color.alpha(light.lightAt(100f, 200f, width, height, 1050, false))) // other keys stay dark
        assertFalse(light.needsFrames(5000))
        assertEquals(0, Color.alpha(light.lightAt(500f, 200f, width, height, 5000, false)))
    }

    @Test fun rippleSpreadsOutwards() {
        val light = lighting(Mode.RIPPLE)
        light.onKeyPressed(0f, 0f, 0)
        fun strength(x: Float, time: Long) = Color.alpha(light.lightAt(x, 0f, width, height, time, false))
        // a key further away lights up later than a near one
        assertTrue(strength(30f, 50) > strength(300f, 50))
        assertTrue(strength(200f, 400) > strength(30f, 400))
    }

    @Test fun offIsDarkButKeypressLightWorksInOtherModes() {
        assertEquals(0, lighting(Mode.OFF).lightAt(500f, 200f, width, height, 0, true))
        assertEquals(255, Color.alpha(lighting(Mode.REACTIVE).lightAt(500f, 200f, width, height, 0, true)))
        assertEquals(0, Color.alpha(lighting(Mode.REACTIVE, keypressLight = false).lightAt(500f, 200f, width, height, 0, true)))
    }

    @Test fun keycapsDefaultToDarkAndLightIsSelectable() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(MechanicalKeycaps.DARK, MechanicalKeycaps.current(context))
        context.prefs().edit { putString(Settings.PREF_MECHANICAL_KEYCAPS, MechanicalKeycaps.PREF_LIGHT) }
        assertEquals(MechanicalKeycaps.LIGHT, MechanicalKeycaps.current(context))
        // lettering: RGB tinted by default, plain legend colour without light
        assertTrue(Defaults.PREF_MECHANICAL_RGB_LETTERING)
        assertTrue(Defaults.PREF_MECHANICAL_HEADER_LIGHT) // header light on by default
        assertEquals(MechanicalKeycaps.DARK.legend, MechanicalKeycaps.DARK.legendColor(0))
        assertNotEquals(MechanicalKeycaps.DARK.legend, MechanicalKeycaps.DARK.legendColor(Color.RED))
    }

    @Test fun toolbarKeysToggleLightAndCycleModes() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.prefs()
        prefs.edit { putString(Settings.PREF_THEME_STYLE, KeyboardTheme.STYLE_MECHANICAL); putString(Settings.PREF_MECHANICAL_LIGHTING, Mode.RIPPLE.prefValue) }
        Settings.init(context)
        val settings = Settings.getInstance()
        settings.toggleMechanicalLight()
        assertEquals(Mode.OFF.prefValue, prefs.getString(Settings.PREF_MECHANICAL_LIGHTING, null))
        settings.toggleMechanicalLight()
        assertEquals(Mode.RIPPLE.prefValue, prefs.getString(Settings.PREF_MECHANICAL_LIGHTING, null))
        // the pattern key goes through every mode except Off, and from Off turns the light on
        val seen = mutableSetOf<String?>()
        repeat(Mode.entries.size) {
            settings.nextMechanicalLighting()
            seen += prefs.getString(Settings.PREF_MECHANICAL_LIGHTING, null)
        }
        assertEquals<Set<String?>>((Mode.entries - Mode.OFF).map { it.prefValue }.toSet(), seen)
        assertEquals(Mode.RAINBOW, Mode.OFF.next()) // back on with the default mode
    }
}
