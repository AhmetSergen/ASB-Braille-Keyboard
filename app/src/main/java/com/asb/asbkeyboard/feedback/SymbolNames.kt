package com.asb.asbkeyboard.feedback

import androidx.annotation.StringRes
import com.asb.asbkeyboard.R

/** Spoken names of the symbols the keyboard types, so speech says "Comma" instead of reading ",". */
object SymbolNames {
    private val NAMES = mapOf(
        " " to R.string.speak_space,
        "\n" to R.string.speak_enter,
        "," to R.string.symbol_comma,
        ";" to R.string.symbol_semicolon,
        ":" to R.string.symbol_colon,
        "." to R.string.symbol_period,
        "?" to R.string.symbol_question,
        "!" to R.string.symbol_exclamation,
        "'" to R.string.symbol_apostrophe,
        "-" to R.string.symbol_hyphen,
        "\"" to R.string.symbol_quote,
        "(" to R.string.symbol_left_parenthesis,
        ")" to R.string.symbol_right_parenthesis,
        "/" to R.string.symbol_slash,
        "\\" to R.string.symbol_backslash,
    )

    /** The name of [text], or null when it is spoken as it is (letters and digits). */
    @StringRes
    fun of(text: String): Int? = NAMES[text]
}
