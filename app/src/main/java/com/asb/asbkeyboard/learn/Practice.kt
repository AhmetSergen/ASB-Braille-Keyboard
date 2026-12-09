package com.asb.asbkeyboard.learn

import com.asb.asbkeyboard.braille.BrailleTable
import com.asb.asbkeyboard.braille.BrailleTables
import com.asb.asbkeyboard.braille.Cell
import java.util.Locale
import kotlin.random.Random

/**
 * The rules of the practice game ([PracticeActivity]), kept apart from the screen so they can be tested.
 *
 * The game asks about letters and single-cell punctuation. Indicators are left out (they are not
 * characters), and so are digits (they share the cells of a to j, so a cell alone does not tell
 * them apart) and two-cell symbols.
 */
object Practice {
    /** Cells in one series of the letter game, and questions in one braille game. */
    const val LENGTH = 10

    /** Whether the Turkish letters are in the game at first: only when the phone's language is Turkish. */
    fun turkishByDefault(deviceLocale: Locale): Boolean = deviceLocale.language == "tr"

    fun table(includeTurkish: Boolean): BrailleTable =
        if (includeTurkish) BrailleTables.TURKISH else BrailleTables.ENGLISH

    /** Each character the game can ask about, with its cell. Letters and punctuation never share a cell. */
    fun pool(table: BrailleTable): Map<Char, Cell> =
        (table.letters + table.punctuation).entries.associate { (cell, char) -> char to cell }

    /** [LENGTH] different characters from [pool], in random order. */
    fun questions(pool: Map<Char, Cell>, random: Random = Random): List<Char> =
        pool.keys.shuffled(random).take(LENGTH)

    /**
     * The typed answer as it is compared: without spaces, in lowercase for the table's [locale]
     * (so Turkish "I" is "ı"), and with curly apostrophes, which many keyboards put in, made straight.
     */
    fun normalize(typed: String, locale: Locale): String =
        typed.filterNot { it.isWhitespace() }
            .lowercase(locale)
            .map { if (it == '’' || it == '‘') '\'' else it }
            .joinToString("")

    /** For each expected character, whether it was typed in its place. Missing characters are wrong. */
    fun checkTyped(expected: List<Char>, typed: String, locale: Locale): List<Boolean> {
        val answer = normalize(typed, locale)
        return expected.mapIndexed { index, char -> answer.getOrNull(index) == char }
    }
}
