package com.asb.asbkeyboard.learn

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

    @Test
    fun exactAnswerIsAllCorrect() {
        assertEquals(List(5) { true }, Practice.checkTyped("hello".toList(), "hello", Locale.US))
    }

    @Test
    fun capitalsAndSpacesDoNotMatter() {
        assertEquals(List(5) { true }, Practice.checkTyped("hello".toList(), " H e L l O ", Locale.US))
    }

    @Test
    fun eachPlaceIsMarkedOnItsOwn() {
        assertEquals(listOf(true, false, true, false), Practice.checkTyped("abcd".toList(), "axcy", Locale.US))
    }

    @Test
    fun missingCharactersAreWrongAndExtraOnesAreIgnored() {
        assertEquals(listOf(true, true, false, false), Practice.checkTyped("abcd".toList(), "ab", Locale.US))
        assertEquals(listOf(true, true), Practice.checkTyped("ab".toList(), "abzz", Locale.US))
        assertEquals(listOf(false, false), Practice.checkTyped("ab".toList(), "", Locale.US))
    }

    @Test
    fun turkishCapitalsLowercaseTheTurkishWay() {
        // Turkish "I" is the capital of dotless "ı", and "İ" the capital of "i".
        assertEquals(listOf(true, true), Practice.checkTyped("ıi".toList(), "Iİ", tr))
        assertEquals("ıi", Practice.normalize("Iİ", tr))
    }

    @Test
    fun curlyApostrophesCount() {
        assertEquals(listOf(true, true), Practice.checkTyped("'-".toList(), "’-", Locale.US))
        assertEquals("'", Practice.normalize("‘", Locale.US))
    }
}
