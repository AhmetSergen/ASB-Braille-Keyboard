package com.asb.asbkeyboard.braille

import com.asb.asbkeyboard.braille.Output.Commit
import com.asb.asbkeyboard.braille.Output.Compose
import com.asb.asbkeyboard.braille.Output.Mode
import com.asb.asbkeyboard.braille.Output.Option
import com.asb.asbkeyboard.braille.Output.Prefix
import com.asb.asbkeyboard.braille.Output.Unknown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrailleInterpreterTest {
    private val turkish = BrailleInterpreter(BrailleTables.TURKISH)
    private val english = BrailleInterpreter(BrailleTables.ENGLISH)

    private fun BrailleInterpreter.type(vararg codes: String): List<Output> =
        codes.flatMap { onCell(Cell.parse(it)) }

    /** Text that would end up in the field, composing text included. */
    private fun BrailleInterpreter.text(vararg codes: String): String {
        val out = StringBuilder()
        var composing = ""
        for (output in type(*codes)) {
            when (output) {
                is Commit -> { out.append(output.text); composing = "" }
                is Compose -> composing = output.text
                else -> Unit
            }
        }
        return out.toString() + composing
    }

    @Test
    fun everyLetterAndPunctuationTypesItself() {
        for ((cell, char) in BrailleTables.TURKISH.letters + BrailleTables.TURKISH.punctuation) {
            turkish.reset()
            assertEquals("$cell", char.toString(), turkish.text(cell.toString()))
        }
    }

    @Test
    fun singleCapsAppliesToOneLetter() {
        assertEquals("Ab", turkish.text("6", "1", "12"))
    }

    @Test
    fun wordCapsLastsUntilSpace() {
        assertEquals(listOf(Mode(ModeChange.SINGLE_CAPS), Mode(ModeChange.WORD_CAPS)), english.type("6", "6"))
        assertEquals("AB", english.text("1", "12"))
        english.onSpace()
        assertEquals("a", english.text("1"))
    }

    @Test
    fun turkishCapitalsUseTurkishRules() {
        assertEquals("İ", turkish.text("6", "24"))
        assertEquals("I", turkish.text("6", "35"))
        assertEquals("Ş", turkish.text("6", "146"))
    }

    @Test
    fun englishCapitalI() {
        assertEquals("I", english.text("6", "24"))
    }

    @Test
    fun capsSkipsPunctuationButIsUsedUp() {
        assertEquals(",a", english.text("6", "2", "1"))
    }

    @Test
    fun numbers() {
        assertEquals("1234567890", english.text("3456", "1", "12", "14", "145", "15", "124", "1245", "125", "24", "245"))
        assertTrue(english.numberMode)
    }

    @Test
    fun decimalPointAndCommaKeepNumberMode() {
        assertEquals("3.5,2", english.text("3456", "14", "256", "15", "2", "12"))
        assertTrue(english.numberMode)
    }

    @Test
    fun letterIndicatorEndsNumberMode() {
        assertEquals("1a", english.text("3456", "1", "56", "1"))
        assertFalse(english.numberMode)
    }

    @Test
    fun nonDigitEndsNumberModeAndIsReadNormally() {
        // k (13) is not a digit: it used to be silently dropped.
        assertEquals("2ka", english.text("3456", "12", "13", "1"))
    }

    @Test
    fun spaceAndEnterEndNumberMode() {
        english.type("3456")
        english.onSpace()
        assertEquals("a", english.text("1"))
        english.type("3456")
        english.onEnter()
        assertFalse(english.numberMode)
    }

    @Test
    fun enterCapitalisesTheNextLetter() {
        english.onEnter()
        assertEquals("Aa", english.text("1", "1"))
    }

    @Test
    fun prefixedSymbols() {
        assertEquals("(", english.text("5", "126"))
        assertEquals(")", english.text("5", "345"))
        assertEquals("/", english.text("456", "34"))
        assertEquals("\\", english.text("456", "16"))
        assertEquals("\"", english.text("3", "2356"))
    }

    @Test
    fun prefixWaitsForItsSecondCell() {
        assertEquals(listOf(Prefix(Cell.parse("5"))), english.type("5"))
        assertEquals(listOf(Commit("(")), english.type("126"))
    }

    @Test
    fun apostropheIsComposedUntilTheNextCellDecides() {
        assertEquals(listOf(Compose("'")), english.type("3"))
        assertEquals(listOf(Commit("'"), Commit("s")), english.type("234"))
    }

    @Test
    fun apostropheIsKeptOnSpace() {
        english.type("3")
        assertEquals(listOf(Commit("'")), english.onSpace())
    }

    @Test
    fun unmatchedPrefixIsUnknownThenTheCellIsReadNormally() {
        assertEquals(listOf(Prefix(Cell.parse("5")), Unknown, Commit("a")), english.type("5", "1"))
        english.type("456")
        assertEquals(listOf(Unknown), english.onSpace())
    }

    @Test
    fun deleteCancelsAWaitingPrefix() {
        english.type("3")
        assertEquals(listOf(Compose("")), english.cancelPrefix())
        english.type("5")
        assertEquals(emptyList<Output>(), english.cancelPrefix())
        assertNull(english.cancelPrefix())
    }

    @Test
    fun unknownCell() {
        assertEquals(listOf(Unknown), english.type("16"))
        assertEquals(listOf(Unknown), turkish.type("12346"))
    }

    @Test
    fun optionsMenu() {
        assertEquals(listOf(Mode(ModeChange.OPTIONS_OPENED)), turkish.type("123456"))
        assertEquals(
            listOf(
                Option(OptionAction.TOGGLE_SPEECH), Option(OptionAction.TOGGLE_VIBRATION),
                Option(OptionAction.DELAY_UP), Option(OptionAction.DELAY_DOWN),
                Option(OptionAction.TOGGLE_TURKISH), Option(OptionAction.TOGGLE_MIC),
                // No other cell is used.
                Unknown,
            ),
            turkish.type("4", "1", "5", "2", "3", "6", "12"),
        )
        assertEquals(listOf(Mode(ModeChange.OPTIONS_CLOSED)), turkish.type("123456"))
        assertEquals("a", turkish.text("1"))
    }

    @Test
    fun optionsClearIndicators() {
        turkish.type("6", "3456")
        turkish.type("123456", "123456")
        assertEquals(Caps.NONE, turkish.caps)
        assertFalse(turkish.numberMode)
    }

    @Test
    fun resetForgetsEverything() {
        turkish.type("6", "6", "123456")
        turkish.reset()
        assertFalse(turkish.optionsOpen)
        assertEquals("a", turkish.text("1"))
    }
}
