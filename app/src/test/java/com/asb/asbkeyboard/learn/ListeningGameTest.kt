package com.asb.asbkeyboard.learn

import com.asb.asbkeyboard.braille.BrailleTables
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.Indicators
import com.asb.asbkeyboard.learn.ListeningGame.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ListeningGameTest {
    private val english = BrailleTables.ENGLISH
    private val turkish = BrailleTables.TURKISH

    private fun cell(code: String) = Cell.parse(code)

    /** Writes [codes] one cell at a time and returns the last step. */
    private fun ListeningGame.write(vararg codes: String): Step = codes.map { onCell(cell(it)) }.last()

    @Test
    fun questionsAreMostlyLettersWithDigitsAndSymbols() {
        for (seed in 0..50) {
            val questions = Listening.questions(turkish, Random(seed))
            assertEquals(Listening.LENGTH, questions.size)
            assertEquals(Listening.LENGTH, questions.toSet().size)
            assertEquals(Listening.LETTERS, questions.count { it in turkish.letters.values })
            assertEquals(Listening.DIGITS, questions.count { it.isDigit() })
            assertEquals(
                Listening.LENGTH - Listening.LETTERS - Listening.DIGITS,
                questions.count { it in Listening.symbols(turkish) },
            )
        }
    }

    @Test
    fun everyCharacterIsWrittenByItsCells() {
        for (table in listOf(english, turkish)) {
            val all = table.letters.values + table.digits.values + Listening.symbols(table)
            for (char in all) {
                val game = ListeningGame(table, listOf(char))
                val steps = Listening.cells(table, char).map { game.onCell(it) }
                assertEquals("$char", Step.Correct(char, firstTry = true), steps.last())
                assertTrue("$char", steps.dropLast(1).all { it is Step.Partial })
            }
        }
    }

    @Test
    fun digitsNeedTheNumberIndicator() {
        assertEquals(listOf(Indicators.NUMBER, cell("12")), Listening.cells(english, '2'))
        val game = ListeningGame(english, listOf('2'))
        // Without the indicator, dots 1 2 are the letter b.
        assertEquals(Step.Wrong('2', "b", listOf(cell("12"))), game.write("12"))
        assertEquals(Step.Correct('2', firstTry = false), game.write("3456", "12"))
    }

    @Test
    fun aWrongAnswerIsAskedAgainAndOnlyFirstTriesScore() {
        val game = ListeningGame(english, listOf('a', 'b'))
        assertTrue(game.write("12") is Step.Wrong)
        assertEquals('a', game.current)
        assertEquals(Step.Correct('a', firstTry = false), game.write("1"))
        assertEquals(Step.Correct('b', firstTry = true), game.write("12"))
        assertEquals(1, game.score)
        assertNull(game.current)
    }

    @Test
    fun aCapitalIsNotTheLetter() {
        val game = ListeningGame(english, listOf('a'))
        assertEquals(Step.Wrong('a', "A", listOf(cell("6"), cell("1"))), game.write("6", "1"))
    }

    @Test
    fun cellsThatAreNoCharacterAreWrong() {
        val game = ListeningGame(english, listOf('a'))
        assertEquals(Step.Wrong('a', null, listOf(cell("123456"))), game.write("123456"))
        // Dots 4 5 6 4 5 6: a prefix, then nothing it makes a symbol with.
        assertEquals(Step.Wrong('a', null, listOf(cell("456"), cell("456"))), game.write("456", "456"))
    }

    @Test
    fun theApostropheCountsAtOnceButTheQuoteWaitsForItsSecondCell() {
        assertEquals(Step.Correct('\'', firstTry = true), ListeningGame(english, listOf('\'')).write("3"))

        val quote = ListeningGame(english, listOf('"'))
        val first = quote.write("3")
        assertTrue(first is Step.Partial && first.waiting)
        assertEquals(Step.Correct('"', firstTry = true), quote.write("2356"))
    }

    @Test
    fun aWaitingFirstCellIsTheAnswerWhenNoSecondCellComes() {
        val game = ListeningGame(english, listOf('a', 'b'))
        val first = game.write("3")
        assertTrue(first is Step.Partial && first.waiting)
        assertEquals(Step.Wrong('a', "'", listOf(cell("3"))), game.finishWaiting())
        assertNull(game.finishWaiting())

        val prefix = game.write("5")
        assertTrue(prefix is Step.Partial && prefix.waiting)
        assertEquals(Step.Wrong('a', null, listOf(cell("5"))), game.finishWaiting())
    }

    @Test
    fun indicatorsDoNotWait() {
        val game = ListeningGame(english, listOf('5'))
        val step = game.write("3456")
        assertTrue(step is Step.Partial && !step.waiting)
        assertTrue(game.isWriting)
    }

    @Test
    fun eachAnswerStartsAfresh() {
        // Number mode from the first answer does not carry over: dots 1 is the letter a again.
        val game = ListeningGame(english, listOf('1', 'a'))
        assertEquals(Step.Correct('1', firstTry = true), game.write("3456", "1"))
        assertEquals(Step.Correct('a', firstTry = true), game.write("1"))
    }

    @Test
    fun cancelForgetsTheCellsWritten() {
        val game = ListeningGame(english, listOf('2'))
        game.write("3456")
        assertTrue(game.cancel())
        assertFalse(game.isWriting)
        assertFalse(game.cancel())
        // After cancelling the indicator, dots 1 2 are read as b.
        assertEquals("b", (game.write("12") as Step.Wrong).typed)
    }

    @Test
    fun revealForgetsTheCellsAndCostsTheFirstTry() {
        val game = ListeningGame(english, listOf('2', 'a'))
        game.write("3456")
        assertEquals('2', game.reveal())
        assertFalse(game.isWriting)
        assertEquals('2', game.current)
        assertEquals(Step.Correct('2', firstTry = false), game.write("3456", "12"))
        assertEquals(0, game.score)
    }

    @Test
    fun skipMovesOnWithoutScoring() {
        val game = ListeningGame(english, listOf('a', 'b'))
        game.write("3456")
        assertEquals('a', game.skip())
        assertEquals('b', game.current)
        assertFalse(game.isWriting)
        assertEquals(0, game.score)
        assertEquals('b', game.skip())
        assertNull(game.skip())
    }

    @Test
    fun restartBeginsANewGame() {
        val game = ListeningGame(english, listOf('a'))
        game.write("1")
        game.restart(listOf('b', 'c'))
        assertEquals(0, game.index)
        assertEquals(0, game.score)
        assertEquals('b', game.current)
    }
}
