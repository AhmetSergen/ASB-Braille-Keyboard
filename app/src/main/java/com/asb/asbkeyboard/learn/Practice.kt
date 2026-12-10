package com.asb.asbkeyboard.learn

import com.asb.asbkeyboard.braille.BrailleInterpreter
import com.asb.asbkeyboard.braille.BrailleTable
import com.asb.asbkeyboard.braille.BrailleTables
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.Indicators
import com.asb.asbkeyboard.braille.Output
import java.util.Locale
import kotlin.math.min
import kotlin.random.Random

/**
 * The rules of the practice game ([PracticeActivity]), kept apart from the screen so they can be tested.
 *
 * "Guess the letter" shows a series of short braille words to read. Most are single letters; the
 * rest are capitals, numbers and punctuation, with the indicators they need. Each word is read by
 * the keyboard's own [BrailleInterpreter], so its answer is what the keyboard types for those cells.
 *
 * "Guess the braille" asks about single cells: letters and single-cell punctuation. Indicators are
 * left out there (they are not characters), and so are digits (they share the cells of a to j, so a
 * cell alone does not tell them apart) and two-cell symbols.
 */
object Practice {
    /** Words in one series of the letter game, and questions in one braille game. */
    const val LENGTH = 10

    /** Words of a series that are a single lowercase letter. Each of the others is a different [Kind]. */
    const val LETTER_WORDS = 6

    /** Whether the Turkish letters are in the game at first: only when the phone's language is Turkish. */
    fun turkishByDefault(deviceLocale: Locale): Boolean = deviceLocale.language == "tr"

    fun table(includeTurkish: Boolean): BrailleTable =
        if (includeTurkish) BrailleTables.TURKISH else BrailleTables.ENGLISH

    // Guess the braille

    /** Each character the braille game can ask about, with its cell. Letters and punctuation never share a cell. */
    fun pool(table: BrailleTable): Map<Char, Cell> =
        (table.letters + table.punctuation).entries.associate { (cell, char) -> char to cell }

    /** [LENGTH] different characters from [pool], in random order. */
    fun questions(pool: Map<Char, Cell>, random: Random = Random): List<Char> =
        pool.keys.shuffled(random).take(LENGTH)

    // Guess the letter

    /** One word of the letter game: its cells, and the text they read as. */
    data class Word(val cells: List<Cell>, val text: String)

    /** The words of a series that are not a plain letter. */
    private enum class Kind { CAPITAL, CAPITAL_WORD, NUMBER, NUMBER_THEN_LETTER, PUNCTUATION, TWO_CELL_SYMBOL }

    /**
     * [LENGTH] words in random order: [LETTER_WORDS] different lowercase letters, and one word each
     * of other kinds, picked at random: a capital, a word in capitals, a number, a number followed
     * by a letter, a punctuation mark or a two-cell symbol.
     */
    fun series(table: BrailleTable, random: Random = Random): List<Word> {
        val letters = table.letters.keys.shuffled(random).take(LETTER_WORDS).map { listOf(it) }
        val others = Kind.entries.shuffled(random).take(LENGTH - LETTER_WORDS).map { cells(it, table, random) }
        return (letters + others).shuffled(random).map { word(table, it) }
    }

    private fun cells(kind: Kind, table: BrailleTable, random: Random): List<Cell> {
        val letters = table.letters.keys.toList()
        return when (kind) {
            Kind.CAPITAL -> listOf(Indicators.CAPITAL, letters.random(random))
            Kind.CAPITAL_WORD ->
                listOf(Indicators.CAPITAL, Indicators.CAPITAL) + List(random.nextInt(2, 4)) { letters.random(random) }
            Kind.NUMBER -> listOf(Indicators.NUMBER) + number(table, random)
            // The letter is one of a to j: without the letter indicator it would be read as a digit.
            Kind.NUMBER_THEN_LETTER ->
                listOf(Indicators.NUMBER) + digits(table, random.nextInt(1, 3), random) +
                    Indicators.LETTER + table.digits.keys.random(random)
            Kind.PUNCTUATION -> listOf(table.punctuation.keys.random(random))
            Kind.TWO_CELL_SYMBOL ->
                table.prefixed.flatMap { (prefix, symbols) -> symbols.keys.map { listOf(prefix, it) } }.random(random)
        }
    }

    /** The digits of a whole number, or one time in three a decimal: comma in Turkish, point otherwise. */
    private fun number(table: BrailleTable, random: Random): List<Cell> {
        if (random.nextInt(3) != 0) return digits(table, random.nextInt(1, 4), random)
        val separator = if (table.locale.language == "tr") ',' else '.'
        val separatorCell = table.punctuation.entries.first { it.value == separator }.key
        return digits(table, random.nextInt(1, 3), random) + separatorCell + digits(table, 1, random)
    }

    /** [count] digit cells, the first of them not zero. */
    private fun digits(table: BrailleTable, count: Int, random: Random): List<Cell> {
        val all = table.digits.keys.toList()
        val nonZero = table.digits.filterValues { it != '0' }.keys.toList()
        return List(count) { (if (it == 0) nonZero else all).random(random) }
    }

    /** [cells] with the text the keyboard types for them, read from a fresh start as after a space. */
    fun word(table: BrailleTable, cells: List<Cell>): Word {
        val interpreter = BrailleInterpreter(table)
        val committed = StringBuilder()
        var composing = ""
        fun apply(outputs: List<Output>) = outputs.forEach { output ->
            when (output) {
                // As in an editor, committed text replaces the composing text.
                is Output.Commit -> {
                    committed.append(output.text)
                    composing = ""
                }
                is Output.Compose -> composing = output.text
                else -> Unit
            }
        }
        cells.forEach { apply(interpreter.onCell(it)) }
        apply(interpreter.flush())
        return Word(cells, committed.toString() + composing)
    }

    /** The series as text, so it survives rotation: cells in dot numbers, "." between cells and " " between words. */
    fun encode(series: List<Word>): String = series.joinToString(" ") { word -> word.cells.joinToString(".") }

    fun decode(table: BrailleTable, text: String): List<Word> =
        text.split(' ').map { word(table, it.split('.').map(Cell::parse)) }

    /** The typed answer as it is compared: curly apostrophes and quotes, which many keyboards put in, made straight. */
    fun normalize(typed: String): String =
        typed.map {
            when (it) {
                '’', '‘' -> '\''
                '“', '”' -> '"'
                else -> it
            }
        }.joinToString("")

    /**
     * What was typed for each word of [series]. With as many words typed as the series has, each
     * is the answer for its own word. Otherwise spaces are ignored, and each word takes as many of
     * the typed characters, in order, as its text has.
     */
    fun typedWords(series: List<Word>, typed: String): List<String> {
        val words = normalize(typed).split(WHITESPACE).filter { it.isNotEmpty() }
        if (words.size == series.size) return words
        val answer = words.joinToString("")
        var start = 0
        return series.map { word ->
            val end = min(start + word.text.length, answer.length)
            answer.substring(start, end).also { start = end }
        }
    }

    /** For each word of [series], whether it was typed exactly, capitals included. */
    fun checkTyped(series: List<Word>, typed: String): List<Boolean> =
        typedWords(series, typed).zip(series) { answer, word -> answer == word.text }

    private val WHITESPACE = Regex("\\s+")
}
