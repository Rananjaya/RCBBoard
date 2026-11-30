// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs

/**
 * RCBBoard: the app icons the user can choose. Each one is a launcher entry (activity-alias in the manifest) that
 * opens [SettingsActivity]; only the chosen one is enabled, so the launcher shows that icon.
 */
enum class AppIcon(val prefValue: String, private val alias: String) {
    CLASSIC("classic", "helium314.keyboard.settings.AppIconClassic"),
    GAMING("gaming", "helium314.keyboard.settings.AppIconGaming"),
    NEON("neon", "helium314.keyboard.settings.AppIconNeon"),
    // without letters
    DRAGON("dragon", "helium314.keyboard.settings.AppIconDragon"),
    RGB_KEYS("rgb_keys", "helium314.keyboard.settings.AppIconRgbKeys"),
    BOLT("bolt", "helium314.keyboard.settings.AppIconBolt");

    companion object {
        @JvmStatic
        fun fromPref(value: String?) = entries.firstOrNull { it.prefValue == value } ?: CLASSIC

        /**
         * Shows the chosen icon in the launcher, or no icon if the user hid it (only possible before Android 10).
         * The chosen entry is enabled before the others are disabled, so the app is never without a launcher entry.
         */
        @JvmStatic
        fun apply(context: Context) {
            val prefs = context.prefs()
            val chosen = fromPref(prefs.getString(Settings.PREF_APP_ICON, Defaults.PREF_APP_ICON))
            val show = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || Settings.readShowSetupWizardIcon(prefs, context)
            val pm = context.packageManager
            // versions before 5.6 hid the icon by disabling the settings activity, which the entries now open
            setState(pm, ComponentName(context, SettingsActivity::class.java), PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            val enabled = if (show) listOf(chosen) else emptyList()
            for (icon in enabled + (entries - enabled.toSet()))
                setState(pm, ComponentName(context, icon.alias), if (icon in enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    else PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
        }

        private fun setState(pm: PackageManager, component: ComponentName, state: Int) {
            if (pm.getComponentEnabledSetting(component) != state)
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
        }
    }
}
