// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.keyboard

import androidx.annotation.ColorInt

/**
 * RCBBoard: a key background drawn as a keycap (Mechanical and Retro styles). The keyboard puts the key's letter,
 * icon and hint on the cap's top surface, and moves them down with a pressed cap. Values are for the current bounds.
 */
interface Keycap {
    /** vertical centre of the top surface, where the letter or icon belongs */
    val faceCenterY: Float
    /** distance from the right and the top of the bounds to the top surface, where the hint belongs */
    val faceRightInset: Float
    val faceTopInset: Float
    /** how far the top surface moves down when pressed */
    val pressTravel: Float
    val isDown: Boolean
    /** the light under the key (alpha = strength), set just before drawing; caps without light ignore it */
    @get:ColorInt @setparam:ColorInt
    var light: Int
}
