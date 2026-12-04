// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import androidx.annotation.ColorInt
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyLabel

/** colours of a [SoftStyle], for day or night */
class SoftColors(
    @ColorInt val keys: Int, @ColorInt val functionalKeys: Int, @ColorInt val actionKey: Int, @ColorInt val actionIcon: Int,
    @ColorInt val board: Int, @ColorInt val toolbar: Int, @ColorInt val toolbarButton: Int,
    @ColorInt val text: Int, @ColorInt val toolbarIcons: Int, @ColorInt val accent: Int,
)

/**
 * RCBBoard: styles with flat rounded keys, fixed colours and their own key sizes (Soft Keys and Clear Keys).
 * The measures are px of a reference with a [width] px wide keyboard and scale with the screen width.
 */
enum class SoftStyle(
    val styleName: String,
    private val width: Float,
    /** from one row to the next, including the gap */
    private val numberRow: Float,
    private val row: Float,
    private val verticalGap: Float,
    private val horizontalGap: Float,
    /** from the edge to the outer keys */
    private val sideMargin: Float,
    /** above the first row and below the last one */
    private val verticalPadding: Float,
    radius: Float,
    val hasShadow: Boolean,
    /** number row and symbols on the keys are part of the style: on by default, with the symbols in [SYMBOLS] */
    val showsNumbersAndSymbols: Boolean,
    /** grey circles behind the toolbar icons */
    val hasToolbarButtons: Boolean,
    /** size of the lettering compared to the Material style: letters, digits, longer labels */
    private val letterScale: Float,
    private val digitScale: Float,
    private val textScale: Float,
    /** widths of functional keys as a share of the row, for keys that still have their default width */
    private val keyWidths: Map<String, Float>,
    private val light: SoftColors,
    private val dark: SoftColors,
) {
    SOFT(
        KeyboardTheme.STYLE_SOFT, 596f, 72f, 83f, 19f, 9f, 12f, 13f, 8f,
        hasShadow = true, showsNumbersAndSymbols = true, hasToolbarButtons = true,
        letterScale = 0.9f, digitScale = 0.8f, textScale = 1.2f,
        keyWidths = mapOf(KeyLabel.SHIFT to 0.136f, KeyLabel.DELETE to 0.136f),
        light = SoftColors(0xFFFCFCFC.toInt(), 0xFFC6C6C6.toInt(), 0xFFC6C6C6.toInt(), 0xFF000000.toInt(), 0xFFE2E2E2.toInt(),
            0xFFF0F0F0.toInt(), 0xFFDEDEDE.toInt(), 0xFF000000.toInt(), 0xFF4A4A4A.toInt(), 0xFF5C5C5C.toInt()),
        dark = SoftColors(0xFF2E2E30.toInt(), 0xFF18181A.toInt(), 0xFF18181A.toInt(), 0xFFFAFAFA.toInt(), 0xFF000000.toInt(),
            0xFF18181A.toInt(), 0xFF2E2E30.toInt(), 0xFFFAFAFA.toInt(), 0xFFE6E6E6.toInt(), 0xFF8A8A8E.toInt()),
    ),
    CLEAR(
        KeyboardTheme.STYLE_CLEAR, 674f, 88f, 88f, 18f, 9.5f, 7f, 10f, 10f,
        hasShadow = false, showsNumbersAndSymbols = false, hasToolbarButtons = false,
        letterScale = 0.95f, digitScale = 0.95f, textScale = 1.1f,
        // ?123 and comma share the place of the reference's wide 123 key
        keyWidths = mapOf(KeyLabel.SHIFT to 0.1306f, KeyLabel.DELETE to 0.1306f, KeyLabel.SYMBOL_ALPHA to 0.1306f,
            KeyLabel.COMMA to 0.1194f, KeyLabel.PERIOD to 0.1245f, KeyLabel.ACTION to 0.1745f),
        light = SoftColors(0xFFF9F9F9.toInt(), 0xFFF9F9F9.toInt(), 0xFF54A0FA.toInt(), 0xFFFFFFFF.toInt(), 0xFFE5E6EA.toInt(),
            0xFFE5E6EA.toInt(), 0xFFD6D8DE.toInt(), 0xFF3A3A3A.toInt(), 0xFF4A4A4E.toInt(), 0xFF54A0FA.toInt()),
        dark = SoftColors(0xFF47474B.toInt(), 0xFF47474B.toInt(), 0xFF3D8DF0.toInt(), 0xFFFFFFFF.toInt(), 0xFF1E1E21.toInt(),
            0xFF1E1E21.toInt(), 0xFF38383C.toInt(), 0xFFF5F5F5.toInt(), 0xFFDCDCE0.toInt(), 0xFF3D8DF0.toInt()),
    );

    /** the wide 123 key of the reference, if the comma key is turned off */
    val symbolKeyReplacesComma get() = this == CLEAR

    val radiusRatio = radius / width
    val horizontalGapRatio = horizontalGap / width
    /** half a gap of the side margin belongs to the outer key */
    val sidePaddingRatio = (sideMargin - horizontalGap / 2) / width

    fun colors(isNight: Boolean) = if (isNight) dark else light

    private fun height(numberRow: Boolean) = (if (numberRow) this.numberRow else 0f) + 4 * row - verticalGap + 2 * verticalPadding
    fun heightToWidth(numberRow: Boolean) = height(numberRow) / width
    fun verticalGapRatio(numberRow: Boolean) = verticalGap / height(numberRow)
    fun verticalPaddingRatio(numberRow: Boolean) = verticalPadding / height(numberRow)

    /** factors for the number row and the other rows that keep the height of all [rows] together */
    fun rowScales(rows: Int): Pair<Float, Float> {
        val total = numberRow + (rows - 1) * row
        return rows * numberRow / total to rows * row / total
    }

    fun labelScale(label: String) = when {
        label.length > 1 -> textScale // ?123, ABC
        label[0].isDigit() -> digitScale
        else -> letterScale
    }

    /** width for the functional key [label], null to keep [width] (the default, or customized by the user) */
    fun keyWidth(label: String, width: Float): Float? {
        val isDefault = if (label == KeyLabel.COMMA || label == KeyLabel.PERIOD) width <= 0f else width == DEFAULT_WIDE_KEY
        return if (isDefault) keyWidths[label] else null
    }

    /** the number row keeps its digits with shift if the symbols are on the letters */
    fun numberRowLabel(label: String, index: Int) =
        if (!showsNumbersAndSymbols || index > 9 || label.isNotEmpty() && Character.isDigit(label.codePointAt(0))) label
        else ((index + 1) % 10).toString()

    companion object {
        const val HINT_SCALE = 0.85f
        const val SPACE_BAR_LABEL_SCALE = 0.82f
        /** hint distance from the right and top of the key, as a share of its width and height */
        const val HINT_INSET_X = 0.04f
        const val HINT_INSET_Y = 0.035f
        private const val DEFAULT_WIDE_KEY = 0.15f

        /** symbols on the letters, for layouts with rows of 10, 9 and 7 keys ($$$ is the currency of the language) */
        val SYMBOLS = listOf(
            listOf("+", "×", "÷", "=", "/", "_", "<", ">", "[", "]"),
            listOf("!", "@", "#", "$$$", "%", "&", "*", "(", ")"),
            listOf("-", "'", "\"", ":", ";", ",", "?"),
        )

        const val DARK_MODE_LIGHT = "light"
        const val DARK_MODE_DARK = "dark"
        const val DARK_MODE_SYSTEM = "system"

        /** whether the keys are dark: chosen in the style's Dark mode setting, or Android's dark theme */
        @JvmStatic
        fun isDark(darkMode: String?, systemIsDark: Boolean) = when (darkMode) {
            DARK_MODE_DARK -> true
            DARK_MODE_LIGHT -> false
            else -> systemIsDark
        }

        /** null if the theme style [name] is not one of these */
        @JvmStatic fun of(name: String?) = entries.firstOrNull { it.styleName == name }
    }
}
