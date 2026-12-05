// Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * RCBBoard: two counters for the card at the top of the settings: new words the keyboard learned, and words it
 * autocorrected. Only the numbers are kept, never a word, and nothing leaves the phone.
 *
 * They are in their own file, because a change in the settings file reloads the keyboard's settings.
 */
object TypingStats {
    private const val FILE = "typing_stats"
    private const val WORDS_LEARNED = "words_learned"
    private const val AUTOCORRECTIONS = "autocorrections"
    private const val SINCE = "since"

    @Volatile private var prefs: SharedPreferences? = null

    @JvmStatic
    fun init(context: Context) {
        if (prefs != null) return
        val p = DeviceProtectedUtils.getSharedPreferences(context.applicationContext ?: context, FILE)
        if (!p.contains(SINCE)) p.edit { putLong(SINCE, System.currentTimeMillis()) }
        prefs = p
    }

    /** a word that is not in the main dictionary was learned for the first time */
    @JvmStatic
    fun onWordLearned() = increment(WORDS_LEARNED)

    /** a typed word was replaced by an autocorrection */
    @JvmStatic
    fun onAutocorrection() = increment(AUTOCORRECTIONS)

    @Synchronized
    private fun increment(key: String) {
        val p = prefs ?: return
        p.edit { putLong(key, p.getLong(key, 0) + 1) }
    }

    /** for backup and restore of the counts */
    fun prefs(context: Context): SharedPreferences {
        init(context)
        return prefs!!
    }

    class Counts(val wordsLearned: Long, val autocorrections: Long, val since: Long)

    fun read(context: Context): Counts {
        init(context)
        val p = prefs!!
        return Counts(p.getLong(WORDS_LEARNED, 0), p.getLong(AUTOCORRECTIONS, 0), p.getLong(SINCE, System.currentTimeMillis()))
    }

    @Synchronized
    fun reset(context: Context) {
        init(context)
        prefs!!.edit { clear(); putLong(SINCE, System.currentTimeMillis()) }
    }
}
