// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings

import android.view.inputmethod.EditorInfo
import androidx.core.content.edit
import helium314.keyboard.ShadowInputMethodService
import helium314.keyboard.keyboard.FretPredictions
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.BuildConfig
import helium314.keyboard.latin.InputAttributes
import helium314.keyboard.latin.define.RcbFeatures
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.settings.SettingsValues
import helium314.keyboard.latin.utils.prefs
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The RCB_FRET_PREDICTIONS_ENABLED build flag (RcbFeatures.FRET_PREDICTIONS_ENABLED). Runs in both configurations:
 * the default build (on) and `-PrcbboardFretPredictions=false` (public releases).
 */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [ShadowInputMethodService::class])
class FretPredictionsBuildFlagTest {
    private val context = RuntimeEnvironment.getApplication()

    private fun modeFor(saved: String): FretPredictions.Mode {
        context.prefs().edit {
            putString(Settings.PREF_THEME_STYLE, KeyboardTheme.STYLE_RCB_CLASSIC)
            putString(Settings.PREF_FRET_PREDICTIONS, saved)
        }
        val attributes = InputAttributes(EditorInfo(), false, context.packageName)
        return SettingsValues(context, context.prefs(), context.resources, attributes).mFretPredictionMode
    }

    @Test fun `the flag comes from the build config`() {
        assertEquals(BuildConfig.RCB_FRET_PREDICTIONS_ENABLED, RcbFeatures.FRET_PREDICTIONS_ENABLED)
    }

    @Test fun `saved choices only work when the build has the Fret predictions`() {
        for ((saved, mode) in listOf("in_letter" to FretPredictions.Mode.IN_LETTER,
                "in_column" to FretPredictions.Mode.IN_COLUMN, "off" to FretPredictions.Mode.OFF)) {
            val expected = if (RcbFeatures.FRET_PREDICTIONS_ENABLED) mode else FretPredictions.Mode.OFF
            assertEquals(expected, modeFor(saved), saved)
        }
    }

    @Test fun `without the Fret predictions the suggestion strip is shown`() {
        assertEquals(RcbFeatures.FRET_PREDICTIONS_ENABLED, FretPredictions.hidesSuggestionStrip(modeFor("in_letter")))
    }

    @Test fun `the setting is only registered with the Fret predictions`() {
        val container = SettingsContainer(context)
        assertEquals(RcbFeatures.FRET_PREDICTIONS_ENABLED, container[Settings.PREF_FRET_PREDICTIONS] != null)
        val searchFinds = container.filter("flick").any { it.key == Settings.PREF_FRET_PREDICTIONS }
        assertEquals(RcbFeatures.FRET_PREDICTIONS_ENABLED, searchFinds)
    }
}
