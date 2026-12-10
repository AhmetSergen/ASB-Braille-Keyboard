package com.asb.asbkeyboard.braille

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class BrailleTableTest {
    private val indicators = listOf(Indicators.CAPITAL, Indicators.NUMBER, Indicators.LETTER, Indicators.OPTIONS)

    @Test
    fun turkishTableHasAllLettersOfTheOriginal() {
        val letters = BrailleTables.TURKISH.letters.values.toSet()
        assertEquals(32, letters.size)
        assertEquals("abcçdefgğhıijklmnoöpqrsştuüvwxyz".toSet(), letters)
    }

    @Test
    fun englishTableHasNoTurkishLetters() {
        assertEquals(('a'..'z').toSet(), BrailleTables.ENGLISH.letters.values.toSet())
        assertNull(BrailleTables.ENGLISH.letterOrPunctuation(Cell.parse("16")))
    }

    @Test
    fun lettersAndPunctuationNeverShareACell() {
        for (table in listOf(BrailleTables.TURKISH, BrailleTables.ENGLISH)) {
            val shared = table.letters.keys intersect table.punctuation.keys
            assertEquals(emptySet<Cell>(), shared)
        }
    }

    @Test
    fun indicatorsAreNotCharacters() {
        for (table in listOf(BrailleTables.TURKISH, BrailleTables.ENGLISH)) {
            for (indicator in indicators) {
                assertNull("$indicator", table.letterOrPunctuation(indicator))
                assertFalse("$indicator", table.isPrefix(indicator))
            }
        }
    }

    @Test
    fun hyphenIsInTheTable() {
        // The original loop stopped one row early, so this could never be typed.
        assertEquals('-', BrailleTables.TURKISH.letterOrPunctuation(Cell.parse("36")))
    }

    @Test
    fun tableFollowsLanguage() {
        assertSame(BrailleTables.TURKISH, BrailleTables.forLanguage("tr-TR", turkishLetters = true))
        assertSame(BrailleTables.TURKISH, BrailleTables.forLanguage("tr", turkishLetters = true))
        assertSame(BrailleTables.ENGLISH, BrailleTables.forLanguage("en-US", turkishLetters = false))
        assertSame(BrailleTables.ENGLISH, BrailleTables.forLanguage("", turkishLetters = false))
    }

    @Test
    fun turkishLettersAreASettingOfTheirOwn() {
        // English with the Turkish letters: the letters are added, capitals stay English.
        val english = BrailleTables.forLanguage("en-US", turkishLetters = true)
        assertEquals(BrailleTables.TURKISH.letters, english.letters)
        assertEquals(BrailleTables.ENGLISH.locale, english.locale)
        assertEquals('ç', english.letterOrPunctuation(Cell.parse("16")))

        // Turkish without them: no ç, but i still becomes İ.
        val turkish = BrailleTables.forLanguage("tr-TR", turkishLetters = false)
        assertEquals(BrailleTables.ENGLISH.letters, turkish.letters)
        assertEquals(BrailleTables.TURKISH.locale, turkish.locale)
        assertNull(turkish.letterOrPunctuation(Cell.parse("16")))
    }
}
