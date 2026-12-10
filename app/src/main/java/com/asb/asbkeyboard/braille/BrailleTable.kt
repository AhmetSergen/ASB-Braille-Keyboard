package com.asb.asbkeyboard.braille

import java.util.Locale

/** Indicator cells. They are the same in every table and change how the following cells are read. */
object Indicators {
    /** The next letter is a capital. Typed twice, the rest of the word is in capitals. */
    val CAPITAL = Cell.parse("6")

    /** The following cells are digits, until space, Enter, the letter indicator or a non-digit cell. */
    val NUMBER = Cell.parse("3456")

    /** Ends number mode, so letters a to j can follow digits directly. */
    val LETTER = Cell.parse("56")

    /** Opens and closes the keyboard's options menu: all six dots. */
    val OPTIONS = Cell.parse("123456")
}

/** What each cell means in one language. */
class BrailleTable(
    /** Language of the table. Used for capitals (Turkish i becomes İ) and for speech. */
    val locale: Locale,
    /** Cells read as (lowercase) letters. */
    val letters: Map<Cell, Char>,
    /** Punctuation typed with a single cell. */
    val punctuation: Map<Cell, Char>,
    /** Digits, read after the number indicator. */
    val digits: Map<Cell, Char>,
    /** Two-cell symbols: prefix cell, then second cell, gives the symbol. */
    val prefixed: Map<Cell, Map<Cell, Char>>,
) {
    fun letterOrPunctuation(cell: Cell): Char? = letters[cell] ?: punctuation[cell]

    fun isPrefix(cell: Cell): Boolean = cell in prefixed
}

object BrailleTables {
    private fun cells(vararg entries: Pair<String, Char>): Map<Cell, Char> =
        entries.associate { (code, char) -> Cell.parse(code) to char }

    private val LATIN_LETTERS = cells(
        "1" to 'a', "12" to 'b', "14" to 'c', "145" to 'd', "15" to 'e',
        "124" to 'f', "1245" to 'g', "125" to 'h', "24" to 'i', "245" to 'j',
        "13" to 'k', "123" to 'l', "134" to 'm', "1345" to 'n', "135" to 'o',
        "1234" to 'p', "12345" to 'q', "1235" to 'r', "234" to 's', "2345" to 't',
        "136" to 'u', "1236" to 'v', "2456" to 'w', "1346" to 'x', "13456" to 'y',
        "1356" to 'z',
    )

    private val TURKISH_LETTERS = cells(
        "16" to 'ç', "126" to 'ğ', "35" to 'ı', "246" to 'ö', "146" to 'ş', "1256" to 'ü',
    )

    private val PUNCTUATION = cells(
        "2" to ',', "23" to ';', "25" to ':', "256" to '.',
        "236" to '?', "235" to '!', "3" to '\'', "36" to '-',
    )

    private val DIGITS = cells(
        "1" to '1', "12" to '2', "14" to '3', "145" to '4', "15" to '5',
        "124" to '6', "1245" to '7', "125" to '8', "24" to '9', "245" to '0',
    )

    private val PREFIXED = mapOf(
        Cell.parse("3") to cells("2356" to '"'),
        Cell.parse("5") to cells("126" to '(', "345" to ')'),
        Cell.parse("456") to cells("34" to '/', "16" to '\\'),
    )

    val TURKISH = BrailleTable(
        locale = Locale.forLanguageTag("tr-TR"),
        letters = LATIN_LETTERS + TURKISH_LETTERS,
        punctuation = PUNCTUATION,
        digits = DIGITS,
        prefixed = PREFIXED,
    )

    val ENGLISH = BrailleTable(
        locale = Locale.US,
        letters = LATIN_LETTERS,
        punctuation = PUNCTUATION,
        digits = DIGITS,
        prefixed = PREFIXED,
    )

    /**
     * The keyboard's table. The language (the keyboard's subtype) decides how capitals are made
     * (Turkish i becomes İ) and the voice; [turkishLetters], a setting, adds ç, ğ, ı, ö, ş and ü.
     */
    fun forLanguage(languageTag: String, turkishLetters: Boolean): BrailleTable {
        val turkishLanguage = Locale.forLanguageTag(languageTag).language == "tr"
        return when {
            turkishLanguage && turkishLetters -> TURKISH
            !turkishLanguage && !turkishLetters -> ENGLISH
            else -> BrailleTable(
                locale = if (turkishLanguage) TURKISH.locale else ENGLISH.locale,
                letters = if (turkishLetters) TURKISH.letters else ENGLISH.letters,
                punctuation = PUNCTUATION,
                digits = DIGITS,
                prefixed = PREFIXED,
            )
        }
    }
}
