// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.settings.preferences

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import helium314.keyboard.keyboard.MechanicalPreviewView
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.settings.SettingsActivity

/** RCBBoard: live preview of the Mechanical style's lighting, updated whenever a setting changes */
@Composable
fun MechanicalPreview() {
    val ctx = LocalContext.current
    val changed = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()
    AndroidView(
        factory = { MechanicalPreviewView(it) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        update = { view ->
            changed?.value // read so that a settings change updates the preview
            view.reload()
        },
    )
}
