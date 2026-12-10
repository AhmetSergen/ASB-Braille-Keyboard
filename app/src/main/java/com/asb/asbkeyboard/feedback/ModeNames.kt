package com.asb.asbkeyboard.feedback

import androidx.annotation.StringRes
import com.asb.asbkeyboard.R
import com.asb.asbkeyboard.braille.ModeChange

/** What is said when an indicator changes how the next cells are read. Shared by the keyboard and the listening game. */
object ModeNames {
    @StringRes
    fun of(change: ModeChange): Int = when (change) {
        ModeChange.SINGLE_CAPS -> R.string.speak_single_caps
        ModeChange.WORD_CAPS -> R.string.speak_word_caps
        ModeChange.NUMBERS -> R.string.speak_numbers
        ModeChange.LETTERS -> R.string.speak_letters
        ModeChange.OPTIONS_OPENED -> R.string.speak_options_on
        ModeChange.OPTIONS_CLOSED -> R.string.speak_options_off
    }
}
