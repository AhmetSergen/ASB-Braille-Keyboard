package com.asb.asbkeyboard.learn

import com.asb.asbkeyboard.braille.BrailleTable
import com.asb.asbkeyboard.braille.BrailleTables
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.Indicators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.random.Random

class PracticeTest {
    // Guess the braille

    private val english = Practice.pool(Practice.table(includeTurkish = false))
    private val turkish = Practice.pool(Practice.table(includeTurkish = true))
    private val tr = Locale.forLanguageTag("tr-TR")

    @Test
    fun turkishLettersAreOnOnlyForTurkishPhones() {
        assertTrue(Practice.turkishByDefault(tr))
        assertTrue(Practice.turkishByDefault(Locale.forLanguageTag("tr")))
        assertFalse(Practice.turkishByDefault(Locale.US))
        assertFalse(Practice.turkishByDefault(Locale.forLanguageTag("de-DE")))
        assertFalse(Practice.turkishByDefault(Locale.forLanguageTag("az-AZ")))
    }

    @Test
    fun tableFollowsTheSwitch() {
        assertSame(BrailleTables.ENGLISH, Practice.table(includeTurkish = false))
        assertSame(BrailleTables.TURKISH, Practice.table(includeTurkish = true))
    }

    @Test
    fun poolIsLettersAndPunctuation() {
        assertEquals(26 + 8, english.size)
        assertEquals(('a'..'z').toSet() + ",;:.?!'-".toSet(), english.keys)
        assertEquals(Cell.parse("145"), english['d'])
        assertEquals(Cell.parse("256"), english['.'])
    }

    @Test
    fun turkishAddsOnlyTheTurkishLetters() {
        assertEquals(32 + 8, turkish.size)
        assertEquals("çğıöşü".toSet(), turkish.keys - english.keys)
    }

    @Test
    fun poolHasNoIndicatorsDigitsOrTwoCellSymbols() {
        val indicators = setOf(Indicators.CAPITAL, Indicators.NUMBER, Indicators.LETTER, Indicators.OPTIONS)
        for (pool in listOf(english, turkish)) {
            assertEquals(emptySet<Cell>(), pool.values.toSet() intersect indicators)
            assertFalse(pool.keys.any { it.isDigit() })
            assertFalse(pool.keys.any { it in "\"()/\\" })
        }
    }

    @Test
    fun questionsAreTenDifferentCharactersFromThePool() {
        for (seed in 0..20) {
            val questions = Practice.questions(turkish, Random(seed))
            assertEquals(Practice.LENGTH, questions.size)
            assertEquals(Practice.LENGTH, questions.toSet().size)
            assertTrue(turkish.keys.containsAll(questions))
        }
    }

    // Guess the letter

    private val englishTable = Practice.table(includeTurkish = false)
    private val turkishTable = Practice.table(includeTurkish = true)

    private fun word(table: BrailleTable, vararg codes: String) = Practice.word(table, codes.map(Cell::parse))

    private fun words(vararg texts: String) = texts.map { Practice.Word(emptyList(), it) }

    private fun manySeries(table: BrailleTable) = (0..200).map { Practice.series(table, Random(it)) }

    @Test
    fun wordsReadAsTheKeyboardTypesThem() {
        assertEquals("e", word(englishTable, "15").text)
        assertEquals("E", word(englishTable, "6", "15").text)
        assertEquals("ABC", word(englishTable, "6", "6", "1", "12", "14").text)
        assertEquals("250", word(englishTable, "3456", "12", "15", "245").text)
        assertEquals("3.5", word(englishTable, "3456", "14", "256", "15").text)
        assertEquals("2b", word(englishTable, "3456", "12", "56", "12").text)
        assertEquals("?", word(englishTable, "236").text)
        assertEquals("'", word(englishTable, "3").text)
        assertEquals("\"", word(englishTable, "3", "2356").text)
        assertEquals("(", word(englishTable, "5", "126").text)
        assertEquals("/", word(englishTable, "456", "34").text)
    }

    @Test
    fun turkishCapitalsAreTheTurkishOnes() {
        assertEquals("İ", word(turkishTable, "6", "24").text)
        assertEquals("IŞ", word(turkishTable, "6", "6", "35", "146").text)
    }

    @Test
    fun seriesIsTenWordsWithSixDifferentLetters() {
        for (table in listOf(englishTable, turkishTable)) {
            for (series in manySeries(table)) {
                assertEquals(Practice.LENGTH, series.size)
                val letters = series.filter { it.cells.size == 1 && it.cells[0] in table.letters }
                assertEquals(Practice.LETTER_WORDS, letters.size)
                assertEquals(Practice.LETTER_WORDS, letters.map { it.text }.toSet().size)
                assertTrue(letters.all { it.text.single().isLowerCase() })
            }
        }
    }

    @Test
    fun everyWordReadsAsText() {
        for (table in listOf(englishTable, turkishTable)) {
            for (word in manySeries(table).flatten()) {
                assertTrue(word.toString(), word.text.isNotEmpty())
                assertFalse(word.toString(), word.text.any { it.isWhitespace() })
                // Each indicator and prefix cell adds no character of its own.
                assertTrue(word.toString(), word.text.length <= word.cells.size)
            }
        }
    }

    @Test
    fun seriesUseEveryIndicatorNumbersAndPunctuation() {
        for (table in listOf(englishTable, turkishTable)) {
            val words = manySeries(table).flatten()
            val cells = words.flatMap { it.cells }.toSet()
            assertTrue(Indicators.CAPITAL in cells)
            assertTrue(Indicators.NUMBER in cells)
            assertTrue(Indicators.LETTER in cells)
            assertFalse(Indicators.OPTIONS in cells)
            assertTrue(words.any { it.cells.take(2) == listOf(Indicators.CAPITAL, Indicators.CAPITAL) })
            assertTrue(words.any { it.text.all(Char::isDigit) })
            assertTrue(words.any { it.text.any(Char::isDigit) && it.text.any { c -> c == ',' || c == '.' } })
            assertTrue(words.any { it.text.any(Char::isDigit) && it.text.last().isLetter() })
            assertTrue(words.any { it.cells.size == 1 && it.cells[0] in table.punctuation })
            assertTrue(words.any { it.text in setOf("\"", "(", ")", "/", "\\") })
        }
    }

    @Test
    fun aLetterAfterANumberIsOneThatNeedsTheLetterIndicator() {
        for (word in manySeries(englishTable).flatten().filter { Indicators.LETTER in it.cells }) {
            assertTrue(word.toString(), word.text.last() in 'a'..'j')
        }
    }

    @Test
    fun seriesSurvivesEncoding() {
        for (series in manySeries(turkishTable).take(20)) {
            assertEquals(series, Practice.decode(turkishTable, Practice.encode(series)))
        }
    }

    @Test
    fun exactAnswerIsAllCorrect() {
        val series = words("e", "AB", "25", "?")
        assertEquals(List(4) { true }, Practice.checkTyped(series, "e AB 25 ?"))
    }

    @Test
    fun capitalsMatter() {
        assertEquals(listOf(false, false), Practice.checkTyped(words("e", "AB"), "E ab"))
    }

    @Test
    fun eachWordIsMarkedOnItsOwn() {
        val series = words("a", "12", "c", "d")
        assertEquals(listOf("a", "1", "c", "x"), Practice.typedWords(series, "a  1 c\tx "))
        assertEquals(listOf(true, false, true, false), Practice.checkTyped(series, "a 1 c x"))
    }

    @Test
    fun withoutSpacesEachWordTakesItsLength() {
        val series = words("a", "12", "B", "?")
        assertEquals(listOf("a", "12", "B", "?"), Practice.typedWords(series, "a12B?"))
        // Too few words typed: spaces are ignored and the characters read in order.
        assertEquals(listOf("a", "12", "B", "?"), Practice.typedWords(series, "a12 B?"))
    }

    @Test
    fun missingWordsAreWrongAndExtraTextIsIgnored() {
        assertEquals(listOf(true, true, false, false), Practice.checkTyped(words("a", "b", "c", "d"), "ab"))
        assertEquals(listOf(true, true), Practice.checkTyped(words("a", "b"), "abzz"))
        assertEquals(listOf(false, false), Practice.checkTyped(words("a", "b"), ""))
    }

    @Test
    fun curlyApostrophesAndQuotesCount() {
        assertEquals(listOf(true, true, true), Practice.checkTyped(words("'", "-", "\""), "’ - “"))
        assertEquals("'\"", Practice.normalize("‘”"))
    }
}
