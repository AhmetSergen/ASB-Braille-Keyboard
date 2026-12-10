package com.asb.asbkeyboard.learn

import com.asb.asbkeyboard.braille.BrailleInterpreter
import com.asb.asbkeyboard.braille.BrailleTable
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.Indicators
import com.asb.asbkeyboard.braille.ModeChange
import com.asb.asbkeyboard.braille.Output
import kotlin.random.Random

/**
 * The questions of the listening game ([ListeningActivity]): characters to write when they are
 * heard. Mostly letters, with some digits and symbols.
 */
object Listening {
    /** Questions in one game. */
    const val LENGTH = 10

    /** Of the [LENGTH] questions, how many are letters and digits; the rest are symbols. */
    const val LETTERS = 6
    const val DIGITS = 2

    /** Punctuation, then the two-cell symbols. */
    fun symbols(table: BrailleTable): List<Char> =
        table.punctuation.values.toList() + table.prefixed.values.flatMap { it.values }

    /** [LENGTH] characters in random order: different letters, digits and symbols. */
    fun questions(table: BrailleTable, random: Random = Random): List<Char> {
        val letters = table.letters.values.shuffled(random).take(LETTERS)
        val digits = table.digits.values.shuffled(random).take(DIGITS)
        val symbols = symbols(table).shuffled(random).take(LENGTH - LETTERS - DIGITS)
        return (letters + digits + symbols).shuffled(random)
    }

    /** The cells that write [char]: a digit after the number indicator, a two-cell symbol with its prefix. */
    fun cells(table: BrailleTable, char: Char): List<Cell> {
        table.letters.entries.firstOrNull { it.value == char }?.let { return listOf(it.key) }
        table.punctuation.entries.firstOrNull { it.value == char }?.let { return listOf(it.key) }
        table.digits.entries.firstOrNull { it.value == char }?.let { return listOf(Indicators.NUMBER, it.key) }
        for ((prefix, symbols) in table.prefixed) {
            symbols.entries.firstOrNull { it.value == char }?.let { return listOf(prefix, it.key) }
        }
        throw IllegalArgumentException("No cells for '$char'")
    }
}

/**
 * The rules of one listening game, kept apart from the screen so they can be tested.
 *
 * Every answer is read by the keyboard's own [BrailleInterpreter] from a fresh start, as after a
 * space: a digit needs the number indicator, and a two-cell symbol both of its cells, exactly as
 * when typing. A wrong answer is asked again; [score] counts the questions right the first time.
 */
class ListeningGame(private val table: BrailleTable, questions: List<Char>) {
    var questions: List<Char> = questions
        private set

    /** The question being asked; [questions] size once the game is over. */
    var index = 0
        private set

    /** Questions written right the first time. */
    var score = 0
        private set

    /** The character to write now, or null once the game is over. */
    val current: Char? get() = questions.getOrNull(index)

    /** Some cells of an answer are written: an indicator, or the first cell of a two-cell symbol. */
    val isWriting: Boolean get() = written.isNotEmpty()

    private val interpreter = BrailleInterpreter(table)
    private val written = mutableListOf<Cell>()
    private var missed = false

    sealed interface Step {
        /**
         * The cells so far are not a character yet: an indicator changed how the next cell is
         * read, or a two-cell symbol was begun. [waiting] is true for the latter: if no second
         * cell follows, [ListeningGame.finishWaiting] decides.
         */
        data class Partial(val outputs: List<Output>, val waiting: Boolean) : Step

        data class Correct(val char: Char, val firstTry: Boolean) : Step

        /** [typed] is null when the [cells] are not a character at all. */
        data class Wrong(val expected: Char, val typed: String?, val cells: List<Cell>) : Step
    }

    /** One more cell of the answer. */
    fun onCell(cell: Cell): Step {
        checkNotNull(current) { "The game is over" }
        written += cell
        return evaluate(interpreter.onCell(cell))
    }

    /**
     * Ends a two-cell symbol that is still waiting for its second cell, as a space would:
     * the first cell alone is then the answer. Null when nothing is waiting.
     */
    fun finishWaiting(): Step? {
        if (current == null || written.isEmpty()) return null
        val outputs = interpreter.flush()
        return if (outputs.isEmpty()) null else evaluate(outputs)
    }

    /** Forgets the cells written so far. Returns whether there were any. */
    fun cancel(): Boolean {
        val had = written.isNotEmpty()
        written.clear()
        interpreter.reset()
        return had
    }

    /**
     * Gives up on the cells written so far to hear the answer: the question is then no longer
     * right the first time. Returns the character asked for, or null once the game is over.
     */
    fun reveal(): Char? {
        val char = current ?: return null
        cancel()
        missed = true
        return char
    }

    /** Moves on to the next question without an answer. Returns the character skipped. */
    fun skip(): Char? {
        val char = current ?: return null
        cancel()
        index++
        missed = false
        return char
    }

    fun restart(newQuestions: List<Char>) {
        cancel()
        questions = newQuestions
        index = 0
        score = 0
        missed = false
    }

    private fun evaluate(outputs: List<Output>): Step {
        val expected = current.toString()
        for (output in outputs) {
            when (output) {
                is Output.Commit -> return answer(output.text)
                // Dot 3 is the apostrophe, and also the first cell of the quotation mark: when
                // the apostrophe is asked for, it is the answer at once.
                is Output.Compose -> if (output.text == expected) return answer(output.text)
                Output.Unknown -> return answer(null)
                // All six dots open the keyboard's options menu: not a character.
                is Output.Mode -> if (output.change.isOptions()) return answer(null)
                else -> Unit
            }
        }
        val waiting = outputs.any { it is Output.Prefix || it is Output.Compose }
        return Step.Partial(outputs, waiting)
    }

    private fun answer(typed: String?): Step {
        val expected = checkNotNull(current)
        val cells = written.toList()
        cancel()
        if (typed == expected.toString()) {
            val firstTry = !missed
            if (firstTry) score++
            index++
            missed = false
            return Step.Correct(expected, firstTry)
        }
        missed = true
        return Step.Wrong(expected, typed, cells)
    }

    private fun ModeChange.isOptions() = this == ModeChange.OPTIONS_OPENED || this == ModeChange.OPTIONS_CLOSED

    companion object {
        fun new(table: BrailleTable, random: Random = Random) = ListeningGame(table, Listening.questions(table, random))
    }
}
