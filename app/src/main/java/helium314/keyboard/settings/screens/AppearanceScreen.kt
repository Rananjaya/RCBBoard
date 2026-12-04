// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import helium314.keyboard.settings.AppIcon
import helium314.keyboard.keyboard.MechanicalBackground
import helium314.keyboard.settings.preferences.MechanicalPreview
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.keyboard.FretPredictions
import helium314.keyboard.latin.define.RcbFeatures
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.keyboard.SoftStyle
import helium314.keyboard.keyboard.MechanicalKeycaps
import helium314.keyboard.keyboard.MechanicalLighting
import helium314.keyboard.keyboard.MechanicalRgb
import helium314.keyboard.settings.dialogs.ColorPickerDialog
import helium314.keyboard.keyboard.internal.KeyboardIconsSet
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.utils.Log
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.latin.utils.getStringResourceOrName
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.preferences.ListPreference
import helium314.keyboard.settings.SettingsWithoutKey
import helium314.keyboard.settings.Setting
import helium314.keyboard.settings.preferences.Preference
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.preferences.SliderPreference
import helium314.keyboard.settings.preferences.SwitchPreference
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.settings.dialogs.ColorThemePickerDialog
import helium314.keyboard.settings.dialogs.CustomizeIconsDialog
import helium314.keyboard.settings.initPreview
import helium314.keyboard.settings.preferences.BackgroundImagePref
import helium314.keyboard.settings.preferences.CustomFontPreference
import helium314.keyboard.settings.preferences.KeyboardScalePreference
import helium314.keyboard.settings.preferences.TextInputPreference
import helium314.keyboard.latin.utils.previewDark
import androidx.core.content.edit
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.FoldableUtils
import helium314.keyboard.settings.dialogs.ThreeButtonAlertDialog

@Composable
fun AppearanceScreen(
    onClickBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val prefs = ctx.prefs()
    val b = (LocalContext.current.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()
    if ((b?.value ?: 0) < 0)
        Log.v("irrelevant", "stupid way to trigger recomposition on preference change")
    val dayNightMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && prefs.getBoolean(Settings.PREF_THEME_DAY_NIGHT, Defaults.PREF_THEME_DAY_NIGHT)
    // RCB Classic has fixed colors, borders and background, so the related settings would have no effect
    val style = prefs.getString(Settings.PREF_THEME_STYLE, Defaults.PREF_THEME_STYLE)
    // Mechanical also has fixed colours and draws its own keycaps (with gaps, so the key gap setting stays)
    val mechanical = style == KeyboardTheme.STYLE_MECHANICAL
    val lighting = MechanicalLighting.Mode.fromPref(prefs.getString(Settings.PREF_MECHANICAL_LIGHTING, Defaults.PREF_MECHANICAL_LIGHTING))
    val ownBackground = MechanicalBackground.fromPref(prefs.getString(Settings.PREF_MECHANICAL_BACKGROUND, Defaults.PREF_MECHANICAL_BACKGROUND)) == MechanicalBackground.CUSTOM
    // styles with fixed colours
    val rcbClassic = style == KeyboardTheme.STYLE_RCB_CLASSIC || mechanical || style == KeyboardTheme.STYLE_RETRO || SoftStyle.of(style) != null
    val items = listOf(
        R.string.settings_screen_theme,
        Settings.PREF_THEME_STYLE,
        if (rcbClassic && !mechanical && RcbFeatures.FRET_PREDICTIONS_ENABLED) Settings.PREF_FRET_PREDICTIONS else null,
        if (mechanical) SettingsWithoutKey.MECHANICAL_PREVIEW else null,
        if (mechanical) Settings.PREF_MECHANICAL_KEYCAPS else null,
        if (SoftStyle.of(style) != null) Settings.PREF_SOFT_STYLE_DARK_MODE else null,
        if (mechanical) Settings.PREF_MECHANICAL_BACKGROUND else null,
        if (mechanical && ownBackground) SettingsWithoutKey.BACKGROUND_IMAGE else null,
        if (mechanical && ownBackground) SettingsWithoutKey.BACKGROUND_IMAGE_LANDSCAPE else null,
        if (mechanical) Settings.PREF_MECHANICAL_LIGHTING else null,
        if (mechanical && lighting != MechanicalLighting.Mode.STATIC && lighting != MechanicalLighting.Mode.OFF)
            Settings.PREF_MECHANICAL_RGB else null,
        if (mechanical && lighting == MechanicalLighting.Mode.STATIC) Settings.PREF_MECHANICAL_COLOR else null,
        if (mechanical && lighting != MechanicalLighting.Mode.OFF) Settings.PREF_MECHANICAL_BRIGHTNESS else null,
        if (mechanical && lighting in MechanicalLighting.ANIMATED_MODES) Settings.PREF_MECHANICAL_SPEED else null,
        if (mechanical && (lighting == MechanicalLighting.Mode.RAINBOW_WAVE || lighting == MechanicalLighting.Mode.LIGHT_WAVE))
            Settings.PREF_MECHANICAL_WAVE_DIRECTION else null,
        if (mechanical && lighting != MechanicalLighting.Mode.OFF) Settings.PREF_MECHANICAL_KEYPRESS_LIGHT else null,
        if (mechanical && lighting != MechanicalLighting.Mode.OFF) Settings.PREF_MECHANICAL_RGB_LETTERING else null,
        if (mechanical && lighting != MechanicalLighting.Mode.OFF) Settings.PREF_MECHANICAL_HEADER_LIGHT else null,
        if (mechanical) Settings.PREF_MECHANICAL_KEYPRESS_ANIMATION else null,
        if (mechanical) Settings.PREF_MECHANICAL_SOUND else null,
        Settings.PREF_ICON_STYLE,
        Settings.PREF_ACCENT_SHIFTED_ICON,
        Settings.PREF_CUSTOM_ICON_NAMES,
        if (!rcbClassic) Settings.PREF_THEME_KEY_BORDERS else null,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !rcbClassic)
            Settings.PREF_THEME_DAY_NIGHT else null,
        if (!rcbClassic) Settings.PREF_THEME_COLORS else null,
        if (dayNightMode && !rcbClassic) Settings.PREF_THEME_COLORS_NIGHT else null,
        Settings.PREF_NAVBAR_COLOR,
        Settings.PREF_APP_ICON,
        if (!rcbClassic) SettingsWithoutKey.BACKGROUND_IMAGE else null,
        if (!rcbClassic) SettingsWithoutKey.BACKGROUND_IMAGE_LANDSCAPE else null,
        R.string.settings_category_miscellaneous,
        Settings.PREF_ENABLE_SPLIT_KEYBOARD,
        if (prefs.getBoolean(Settings.PREF_ENABLE_SPLIT_KEYBOARD_LANDSCAPE, Defaults.PREF_ENABLE_SPLIT_KEYBOARD)
            || prefs.getBoolean(Settings.PREF_ENABLE_SPLIT_KEYBOARD, Defaults.PREF_ENABLE_SPLIT_KEYBOARD)
            || prefs.getBoolean(Settings.PREF_ENABLE_SPLIT_KEYBOARD_FOLDED, Defaults.PREF_ENABLE_SPLIT_KEYBOARD)
            || prefs.getBoolean(Settings.PREF_ENABLE_SPLIT_KEYBOARD_FOLDED_LANDSCAPE, Defaults.PREF_ENABLE_SPLIT_KEYBOARD)
            )
            Settings.PREF_SPLIT_SPACER_SCALE_PREFIX else null,
        if (mechanical || style == KeyboardTheme.STYLE_RETRO || SoftStyle.of(style) != null || prefs.getBoolean(Settings.PREF_THEME_KEY_BORDERS, Defaults.PREF_THEME_KEY_BORDERS) && !rcbClassic)
            Settings.PREF_KEY_GAP_SCALE_PREFIX else null,
        Settings.PREF_KEYBOARD_HEIGHT_SCALE_PREFIX,
        Settings.PREF_BOTTOM_ROW_SCALE_PREFIX,
        Settings.PREF_BOTTOM_PADDING_SCALE_PREFIX,
        Settings.PREF_SIDE_PADDING_SCALE_PREFIX,
        Settings.PREF_SPACE_BAR_TEXT,
        SettingsWithoutKey.CUSTOM_FONT,
        Settings.PREF_FONT_SCALE,
        if (prefs.getBoolean(Settings.PREF_SHOW_HINTS, Settings.defaultShowHints(prefs))) Settings.PREF_HINT_FONT_SCALE else null,
        SettingsWithoutKey.CUSTOM_EMOJI_FONT,
        Settings.PREF_EMOJI_FONT_SCALE,
        if (prefs.getFloat(Settings.PREF_EMOJI_FONT_SCALE, Defaults.PREF_EMOJI_FONT_SCALE) != 1f)
            Settings.PREF_EMOJI_KEY_FIT else null,
        if (prefs.getInt(Settings.PREF_EMOJI_MAX_SDK, 0) >= 24)
            Settings.PREF_EMOJI_SKIN_TONE else null,
    )
    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = stringResource(R.string.settings_screen_appearance),
        settings = items
    )
}

/** keyboard thumbnails for the theme style picker, captured from the real keyboard */
private fun styleThumbnail(style: String) = when (style) {
    KeyboardTheme.STYLE_MATERIAL -> R.drawable.style_preview_material
    KeyboardTheme.STYLE_HOLO -> R.drawable.style_preview_holo
    KeyboardTheme.STYLE_ROUNDED -> R.drawable.style_preview_rounded
    KeyboardTheme.STYLE_RCB_CLASSIC -> R.drawable.style_preview_rcb_classic
    KeyboardTheme.STYLE_MECHANICAL -> R.drawable.style_preview_mechanical
    KeyboardTheme.STYLE_RETRO -> R.drawable.style_preview_retro
    KeyboardTheme.STYLE_SOFT -> R.drawable.style_preview_soft
    KeyboardTheme.STYLE_CLEAR -> R.drawable.style_preview_clear
    else -> null
}

fun createAppearanceSettings(context: Context) = listOf(
    Setting(context, Settings.PREF_THEME_STYLE, R.string.theme_style) { setting ->
        val ctx = LocalContext.current
        val prefs = ctx.prefs()
        val items = KeyboardTheme.STYLES.map {
            it.getStringResourceOrName("style_name_", ctx) to it
        }
        ListPreference(
            setting,
            items,
            Defaults.PREF_THEME_STYLE,
            getItemImage = { styleThumbnail(it) },
        ) {
            if (it != KeyboardTheme.STYLE_HOLO) {
                if (prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) == KeyboardTheme.THEME_HOLO_WHITE)
                    prefs.edit { remove(Settings.PREF_THEME_COLORS) }
                if (prefs.getString(Settings.PREF_THEME_COLORS_NIGHT, Defaults.PREF_THEME_COLORS_NIGHT) == KeyboardTheme.THEME_HOLO_WHITE)
                    prefs.edit { remove(Settings.PREF_THEME_COLORS_NIGHT) }
            }
            KeyboardIconsSet.needsReload = true // only relevant for Settings.PREF_CUSTOM_ICON_NAMES
            KeyboardSwitcher.getInstance().setThemeNeedsReload()
        }
    },
    Setting(context, Settings.PREF_FRET_PREDICTIONS, R.string.fret_predictions, R.string.fret_predictions_summary) { setting ->
        val ctx = LocalContext.current
        val items = listOf(
            ctx.getString(R.string.fret_predictions_in_letter) to FretPredictions.Mode.IN_LETTER.prefValue,
            ctx.getString(R.string.fret_predictions_in_column) to FretPredictions.Mode.IN_COLUMN.prefValue,
            ctx.getString(R.string.fret_predictions_off) to FretPredictions.Mode.OFF.prefValue,
        )
        ListPreference(setting, items, Defaults.PREF_FRET_PREDICTIONS) {
            KeyboardSwitcher.getInstance().setThemeNeedsReload()
        }
    },
    Setting(context, SettingsWithoutKey.MECHANICAL_PREVIEW, R.string.mechanical_preview) {
        MechanicalPreview()
    },
    Setting(context, Settings.PREF_SOFT_STYLE_DARK_MODE, R.string.soft_style_dark_mode) { setting ->
        val ctx = LocalContext.current
        val items = listOf(
            ctx.getString(R.string.mechanical_keycaps_system) to SoftStyle.DARK_MODE_SYSTEM,
            ctx.getString(R.string.mechanical_keycaps_light) to SoftStyle.DARK_MODE_LIGHT,
            ctx.getString(R.string.mechanical_keycaps_dark) to SoftStyle.DARK_MODE_DARK,
        )
        ListPreference(setting, items, Defaults.PREF_SOFT_STYLE_DARK_MODE) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_KEYCAPS, R.string.mechanical_keycaps) { setting ->
        val ctx = LocalContext.current
        val items = listOf(
            ctx.getString(R.string.mechanical_keycaps_dark) to MechanicalKeycaps.PREF_DARK,
            ctx.getString(R.string.mechanical_keycaps_light) to MechanicalKeycaps.PREF_LIGHT,
            ctx.getString(R.string.mechanical_keycaps_system) to MechanicalKeycaps.PREF_SYSTEM,
        )
        ListPreference(setting, items, Defaults.PREF_MECHANICAL_KEYCAPS) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_LIGHTING, R.string.mechanical_lighting) { setting ->
        val ctx = LocalContext.current
        val items = MechanicalLighting.Mode.entries.map {
            it.prefValue.getStringResourceOrName("mechanical_lighting_", ctx) to it.prefValue
        }
        ListPreference(setting, items, Defaults.PREF_MECHANICAL_LIGHTING) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_RGB, R.string.mechanical_rgb) { setting ->
        val ctx = LocalContext.current
        val items = MechanicalRgb.entries.map { it.prefValue.getStringResourceOrName("mechanical_rgb_", ctx) to it.prefValue }
        ListPreference(setting, items, Defaults.PREF_MECHANICAL_RGB) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_COLOR, R.string.mechanical_color) { setting ->
        val prefs = LocalContext.current.prefs()
        var showDialog by rememberSaveable { mutableStateOf(false) }
        val color = prefs.getInt(setting.key, Defaults.PREF_MECHANICAL_COLOR)
        Preference(name = setting.title, onClick = { showDialog = true }) {
            Spacer(Modifier.size(32.dp).background(Color(color), CircleShape))
        }
        if (showDialog)
            ColorPickerDialog(
                onDismissRequest = { showDialog = false },
                initialColor = color,
                title = setting.title,
                showDefault = true,
                onDefault = { prefs.edit { remove(setting.key) }; KeyboardSwitcher.getInstance().setThemeNeedsReload() },
            ) {
                prefs.edit { putInt(setting.key, it) }
                KeyboardSwitcher.getInstance().setThemeNeedsReload()
            }
    },
    Setting(context, Settings.PREF_MECHANICAL_BRIGHTNESS, R.string.mechanical_brightness) { setting ->
        SliderPreference(
            name = setting.title,
            key = setting.key,
            default = Defaults.PREF_MECHANICAL_BRIGHTNESS,
            range = 0.2f..1f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_SPEED, R.string.mechanical_speed) { setting ->
        SliderPreference(
            name = setting.title,
            key = setting.key,
            default = Defaults.PREF_MECHANICAL_SPEED,
            range = 0.25f..2.5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_RGB_LETTERING, R.string.mechanical_rgb_lettering) {
        SwitchPreference(it, Defaults.PREF_MECHANICAL_RGB_LETTERING) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_WAVE_DIRECTION, R.string.mechanical_wave_direction) { setting ->
        val ctx = LocalContext.current
        val items = MechanicalLighting.WaveDirection.entries.map {
            it.prefValue.getStringResourceOrName("mechanical_wave_", ctx) to it.prefValue
        }
        ListPreference(setting, items, Defaults.PREF_MECHANICAL_WAVE_DIRECTION) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_KEYPRESS_ANIMATION, R.string.mechanical_keypress_animation) {
        SwitchPreference(it, Defaults.PREF_MECHANICAL_KEYPRESS_ANIMATION) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_BACKGROUND, R.string.mechanical_background) { setting ->
        val ctx = LocalContext.current
        val items = MechanicalBackground.entries.map { it.prefValue.getStringResourceOrName("mechanical_background_", ctx) to it.prefValue }
        ListPreference(setting, items, Defaults.PREF_MECHANICAL_BACKGROUND) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_APP_ICON, R.string.app_icon, R.string.app_icon_summary) { setting ->
        val ctx = LocalContext.current
        val items = AppIcon.entries.map { it.prefValue.getStringResourceOrName("app_icon_", ctx) to it.prefValue }
        ListPreference(setting, items, Defaults.PREF_APP_ICON) { AppIcon.apply(ctx) }
    },
    Setting(context, Settings.PREF_MECHANICAL_HEADER_LIGHT, R.string.mechanical_header_light, R.string.mechanical_header_light_summary) {
        SwitchPreference(it, Defaults.PREF_MECHANICAL_HEADER_LIGHT) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_KEYPRESS_LIGHT, R.string.mechanical_keypress_light) {
        SwitchPreference(it, Defaults.PREF_MECHANICAL_KEYPRESS_LIGHT) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_MECHANICAL_SOUND, R.string.mechanical_sound, R.string.mechanical_sound_summary) {
        SwitchPreference(it, Defaults.PREF_MECHANICAL_SOUND)
    },
    Setting(context, Settings.PREF_ICON_STYLE, R.string.icon_style) { setting ->
        val ctx = LocalContext.current
        val b = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()
        if ((b?.value ?: 0) < 0)
            Log.v("irrelevant", "stupid way to trigger recomposition on preference change")
        val items = KeyboardTheme.STYLES.map { it.getStringResourceOrName("style_name_", ctx) to it }
        ListPreference(
            setting,
            items,
            Defaults.PREF_ICON_STYLE(ctx.prefs()),
            { ctx.prefs().edit { remove(Settings.PREF_ICON_STYLE) } }
        ) {
            KeyboardIconsSet.needsReload = true // only relevant for Settings.PREF_CUSTOM_ICON_NAMES
            KeyboardSwitcher.getInstance().setThemeNeedsReload()
        }
    },
    Setting(context, Settings.PREF_ACCENT_SHIFTED_ICON, R.string.accent_shifted_icon) {
        SwitchPreference(it, Defaults.PREF_ACCENT_SHIFTED_ICON) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_CUSTOM_ICON_NAMES, R.string.customize_icons) { setting ->
        var showDialog by rememberSaveable { mutableStateOf(false) }
        Preference(
            name = setting.title,
            onClick = { showDialog = true }
        )
        if (showDialog) {
            KeyboardIconsSet.instance.loadIcons(LocalContext.current)
            CustomizeIconsDialog(setting.key) { showDialog = false }
        }
    },
    Setting(context, Settings.PREF_THEME_COLORS, R.string.theme_colors) { setting ->
        val ctx = LocalContext.current
        val prefs = ctx.prefs()
        val b = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()
        if ((b?.value ?: 0) < 0)
            Log.v("irrelevant", "stupid way to trigger recomposition on preference change")
        var showDialog by rememberSaveable { mutableStateOf(false) }
        Preference(
            name = setting.title,
            description = prefs.getString(setting.key, Defaults.PREF_THEME_COLORS)!!.getStringResourceOrName("theme_name_", ctx),
            onClick = { showDialog = true }
        )
        if (showDialog)
            ColorThemePickerDialog(
                onDismissRequest = { showDialog = false },
                setting = setting,
                isNight = false,
                default = Defaults.PREF_THEME_COLORS
            )
    },
    Setting(context, Settings.PREF_THEME_COLORS_NIGHT, R.string.theme_colors_night) { setting ->
        val ctx = LocalContext.current
        val b = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()
        val prefs = ctx.prefs()
        if ((b?.value ?: 0) < 0)
            Log.v("irrelevant", "stupid way to trigger recomposition on preference change")
        var showDialog by rememberSaveable { mutableStateOf(false) }
        Preference(
            name = setting.title,
            description = prefs.getString(setting.key, Defaults.PREF_THEME_COLORS_NIGHT)!!.getStringResourceOrName("theme_name_", ctx),
            onClick = { showDialog = true }
        )
        if (showDialog)
            ColorThemePickerDialog(
                onDismissRequest = { showDialog = false },
                setting = setting,
                isNight = true,
                default = Defaults.PREF_THEME_COLORS_NIGHT
            )
    },
    Setting(context, Settings.PREF_THEME_KEY_BORDERS, R.string.key_borders) {
        SwitchPreference(it, Defaults.PREF_THEME_KEY_BORDERS) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_THEME_DAY_NIGHT, R.string.day_night_mode, R.string.day_night_mode_summary) {
        SwitchPreference(it, Defaults.PREF_THEME_DAY_NIGHT) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_NAVBAR_COLOR, R.string.theme_navbar, R.string.day_night_mode_summary) {
        SwitchPreference(it, Defaults.PREF_NAVBAR_COLOR)
    },
    Setting(context, SettingsWithoutKey.BACKGROUND_IMAGE, R.string.customize_background_image) {
        BackgroundImagePref(it, false)
    },
    Setting(context, SettingsWithoutKey.BACKGROUND_IMAGE_LANDSCAPE,
        R.string.customize_background_image_landscape, R.string.summary_customize_background_image_landscape)
    {
        BackgroundImagePref(it, true)
    },
    Setting(context, Settings.PREF_ENABLE_SPLIT_KEYBOARD, R.string.enable_split_keyboard) {
        var show by remember { mutableStateOf(false) }
        val prefAndName = listOfNotNull(
            Settings.PREF_ENABLE_SPLIT_KEYBOARD to stringResource(R.string.button_default),
            Settings.PREF_ENABLE_SPLIT_KEYBOARD_LANDSCAPE to stringResource(R.string.landscape),
            if (!FoldableUtils.isFoldable) null else
                Settings.PREF_ENABLE_SPLIT_KEYBOARD_FOLDED to stringResource(R.string.folded),
            if (!FoldableUtils.isFoldable) null else
                Settings.PREF_ENABLE_SPLIT_KEYBOARD_FOLDED_LANDSCAPE to stringResource(R.string.folded) + " / " + stringResource(R.string.landscape)
        )
        Preference(
            name = stringResource(R.string.enable_split_keyboard),
            onClick = { show = true },
            description = prefAndName.filter { LocalContext.current.prefs().getBoolean(it.first, Defaults.PREF_ENABLE_SPLIT_KEYBOARD) }
                .joinToString(", ") { it.second }.takeIf { it.isNotEmpty() }
        )
        if (show) {
            ThreeButtonAlertDialog(
                onDismissRequest = { show = false },
                onConfirmed = {},
                confirmButtonText = null,
                cancelButtonText = stringResource(R.string.dialog_close),
                content = {
                    Column {
                        prefAndName.forEach {
                            SwitchPreference(name = it.second, key = it.first, default = Defaults.PREF_ENABLE_SPLIT_KEYBOARD)
                        }
                    }
                }
            )
        }
    },
    Setting(context, Settings.PREF_SPLIT_SPACER_SCALE_PREFIX, R.string.split_spacer_scale) { setting ->
        KeyboardScalePreference(
            name = setting.title,
            baseKey = setting.key,
            dimensions = listOf(stringResource(R.string.landscape), stringResource(R.string.folded)),
            defaults = Defaults.PREF_SPLIT_SPACER_SCALE,
            range = 0.5f..2f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_KEY_GAP_SCALE_PREFIX, R.string.prefs_key_gap_scale) { setting ->
        KeyboardScalePreference(
            name = setting.title,
            baseKey = setting.key,
            dimensions = listOf(stringResource(R.string.landscape), stringResource(R.string.folded)),
            defaults = Defaults.PREF_KEY_GAP_SCALE,
            range = 0.5f..2.5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_KEYBOARD_HEIGHT_SCALE_PREFIX, R.string.prefs_keyboard_height_scale) { setting ->
        KeyboardScalePreference(
            name = setting.title,
            baseKey = setting.key,
            dimensions = listOf(stringResource(R.string.landscape), stringResource(R.string.folded)),
            defaults = Defaults.PREF_KEYBOARD_HEIGHT_SCALE,
            range = 0.3f..1.5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_BOTTOM_ROW_SCALE_PREFIX, R.string.prefs_bottom_row_scale) { setting ->
        KeyboardScalePreference(
            name = setting.title,
            baseKey = setting.key,
            dimensions = listOf(stringResource(R.string.landscape), stringResource(R.string.folded)),
            defaults = Defaults.PREF_BOTTOM_ROW_SCALE,
            range = 0.5f..2f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_BOTTOM_PADDING_SCALE_PREFIX, R.string.prefs_bottom_padding_scale) { setting ->
        KeyboardScalePreference(
            name = setting.title,
            baseKey = setting.key,
            dimensions = listOf(stringResource(R.string.landscape), stringResource(R.string.folded)),
            defaults = Defaults.PREF_BOTTOM_PADDING_SCALE,
            range = 0f..5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_SIDE_PADDING_SCALE_PREFIX, R.string.prefs_side_padding_scale) { setting ->
        KeyboardScalePreference(
            name = setting.title,
            baseKey = setting.key,
            dimensions = listOf(stringResource(R.string.landscape), stringResource(R.string.split), stringResource(R.string.folded)),
            defaults = Defaults.PREF_SIDE_PADDING_SCALE,
            range = 0f..3f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_SPACE_BAR_TEXT, R.string.prefs_space_bar_text) {
        TextInputPreference(it, Defaults.PREF_SPACE_BAR_TEXT)
    },
    Setting(context, SettingsWithoutKey.CUSTOM_FONT, R.string.custom_font) {
        CustomFontPreference(it, Settings.getCustomFontFile(LocalContext.current), R.string.custom_font)
    },
    Setting(context, Settings.PREF_FONT_SCALE, R.string.prefs_font_scale) { setting ->
        SliderPreference(
            name = setting.title,
            key = setting.key,
            default = Defaults.PREF_FONT_SCALE,
            range = 0.5f..1.5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_HINT_FONT_SCALE, R.string.prefs_hint_font_scale) { setting ->
        SliderPreference(
            name = setting.title,
            key = setting.key,
            default = Defaults.PREF_HINT_FONT_SCALE,
            range = 0.5f..1.5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, SettingsWithoutKey.CUSTOM_EMOJI_FONT, R.string.custom_emoji_font) {
        CustomFontPreference(it, Settings.getCustomEmojiFontFile(LocalContext.current), R.string.custom_emoji_font)
    },
    Setting(context, Settings.PREF_EMOJI_FONT_SCALE, R.string.prefs_emoji_font_scale) { setting ->
        SliderPreference(
            name = setting.title,
            key = setting.key,
            default = Defaults.PREF_EMOJI_FONT_SCALE,
            range = 0.5f..1.5f,
            description = { "${(100 * it).toInt()}%" }
        ) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_EMOJI_KEY_FIT, R.string.prefs_emoji_key_fit) {
        SwitchPreference(it, Defaults.PREF_EMOJI_KEY_FIT) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
    Setting(context, Settings.PREF_EMOJI_SKIN_TONE, R.string.prefs_emoji_skin_tone) { setting ->
        val items = listOf(
            stringResource(R.string.prefs_emoji_skin_tone_neutral) to "",
            "\uD83C\uDFFB" to "\uD83C\uDFFB",
            "\uD83C\uDFFC" to "\uD83C\uDFFC",
            "\uD83C\uDFFD" to "\uD83C\uDFFD",
            "\uD83C\uDFFE" to "\uD83C\uDFFE",
            "\uD83C\uDFFF" to "\uD83C\uDFFF"
        )
        ListPreference(setting, items, Defaults.PREF_EMOJI_SKIN_TONE) { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    },
)

@Preview
@Composable
private fun Preview() {
    initPreview(LocalContext.current)
    Theme(previewDark) {
        Surface {
            AppearanceScreen { }
        }
    }
}
