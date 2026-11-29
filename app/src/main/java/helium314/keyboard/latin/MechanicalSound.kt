// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
// Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
// see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
package helium314.keyboard.latin

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.common.Constants
import kotlin.random.Random

/**
 * RCBBoard: switch sounds of the Mechanical style (synthesised, see tools/mechanical-sound/make_click.py).
 * Letter keys alternate between three slightly different clicks with a small random pitch change, so fast
 * typing does not sound like one repeated sample; space, enter and delete have their own heavier sounds.
 */
class MechanicalSound(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build())
        .build()
    private val keys = intArrayOf(
        pool.load(context, R.raw.mechanical_key_1, 1),
        pool.load(context, R.raw.mechanical_key_2, 1),
        pool.load(context, R.raw.mechanical_key_3, 1),
    )
    private val space = pool.load(context, R.raw.mechanical_space, 1)
    private val enter = pool.load(context, R.raw.mechanical_enter, 1)
    private val delete = pool.load(context, R.raw.mechanical_delete, 1)
    private var nextKey = 0

    /** plays the sound for the key with [code] at [volume] (0..1) */
    fun play(code: Int, volume: Float) {
        val sound = when (code) {
            Constants.CODE_SPACE -> space
            Constants.CODE_ENTER -> enter
            KeyCode.DELETE -> delete
            else -> keys[nextKey].also { nextKey = (nextKey + 1) % keys.size }
        }
        val rate = 1f + (Random.nextFloat() - 0.5f) * PITCH_VARIATION
        pool.play(sound, volume, volume, 1, 0, rate)
    }

    fun release() = pool.release()

    private companion object {
        /** ±3 % pitch, like the small differences between real switches */
        const val PITCH_VARIATION = 0.06f
    }
}
