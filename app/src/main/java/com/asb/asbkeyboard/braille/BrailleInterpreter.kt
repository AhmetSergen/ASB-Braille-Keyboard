package com.asb.asbkeyboard.braille

/** What the keyboard should do after a cell or command. The service turns these into text, speech and vibration. */
sealed interface Output {
    /** Insert [text], replacing any composing text. */
    data class Commit(val text: String) : Output

    /** Show [text] as tentative (composing) text that may still change. Empty text removes it. */
    data class Compose(val text: String) : Output

    /** An indicator changed how the next cells are read. */
    data class Mode(val change: ModeChange) : Output

    /** A prefix cell (5 or 456) is waiting for its second cell. */
    data class Prefix(val cell: Cell) : Output

    /** A cell typed while the options menu is open. */
    data class Option(val action: OptionAction) : Output

    /** The cell means nothing here. */
    data object Unknown : Output
}

enum class ModeChange { SINGLE_CAPS, WORD_CAPS, NUMBERS, LETTERS, OPTIONS_OPENED, OPTIONS_CLOSED }

/**
 * Options menu actions: dot 4 speech, dot 1 vibration, dot 3 Turkish characters, dots 5 and 2 the
 * typing delay, dot 6 the microphone button (README "Usage").
 */
enum class OptionAction { TOGGLE_SPEECH, TOGGLE_VIBRATION, TOGGLE_TURKISH, DELAY_UP, DELAY_DOWN, TOGGLE_MIC }

enum class Caps { NONE, SINGLE, WORD }

/**
 * Reads cells the way a braille reader would: indicators change the reading of the cells that
 * follow, and some symbols take two cells. It has no Android dependencies, so it can be tested
 * on its own.
 */
class BrailleInterpreter(var table: BrailleTable) {
    var caps = Caps.NONE
        private set
    var numberMode = false
        private set
    var optionsOpen = false
        private set

    /** First cell of a two-cell symbol, waiting for the second cell. */
    private var pendingPrefix: Cell? = null

    /** Forgets every indicator, for example when the user moves to another text field. */
    fun reset() {
        caps = Caps.NONE
        numberMode = false
        optionsOpen = false
        pendingPrefix = null
    }

    fun onCell(cell: Cell): List<Output> {
        val out = mutableListOf<Output>()

        if (cell == Indicators.OPTIONS) {
            out += flush()
            caps = Caps.NONE
            numberMode = false
            optionsOpen = !optionsOpen
            out += Output.Mode(if (optionsOpen) ModeChange.OPTIONS_OPENED else ModeChange.OPTIONS_CLOSED)
            return out
        }

        if (optionsOpen) {
            out += OPTION_CELLS[cell]?.let { Output.Option(it) } ?: Output.Unknown
            return out
        }

        val prefix = pendingPrefix
        if (prefix != null) {
            pendingPrefix = null
            val symbol = table.prefixed[prefix]?.get(cell)
            if (symbol != null) {
                out += commitSymbol(symbol)
                return out
            }
            out += abandon(prefix)
        }

        read(cell, out)
        return out
    }

    /** Space: ends capitals and number mode. */
    fun onSpace(): List<Output> {
        val out = flush()
        caps = Caps.NONE
        numberMode = false
        return out
    }

    /** Enter: ends number mode, and the next letter is a capital (as in the original keyboard). */
    fun onEnter(): List<Output> {
        val out = flush()
        caps = Caps.SINGLE
        numberMode = false
        return out
    }

    /** Finishes a waiting prefix: an apostrophe stays as typed, a lone 5 or 456 is unknown. */
    fun flush(): List<Output> {
        val prefix = pendingPrefix ?: return emptyList()
        pendingPrefix = null
        return listOf(abandon(prefix))
    }

    /**
     * Delete while a prefix is waiting removes the prefix instead of text.
     * Returns null when no prefix was waiting.
     */
    fun cancelPrefix(): List<Output>? {
        val prefix = pendingPrefix ?: return null
        pendingPrefix = null
        return if (table.letterOrPunctuation(prefix) != null) listOf(Output.Compose("")) else emptyList()
    }

    private fun read(cell: Cell, out: MutableList<Output>) {
        when {
            cell == Indicators.CAPITAL -> {
                numberMode = false
                caps = if (caps == Caps.NONE) Caps.SINGLE else Caps.WORD
                out += Output.Mode(if (caps == Caps.SINGLE) ModeChange.SINGLE_CAPS else ModeChange.WORD_CAPS)
            }

            cell == Indicators.NUMBER -> {
                numberMode = true
                caps = Caps.NONE
                out += Output.Mode(ModeChange.NUMBERS)
            }

            cell == Indicators.LETTER -> {
                numberMode = false
                out += Output.Mode(ModeChange.LETTERS)
            }

            numberMode && cell in table.digits -> out += Output.Commit(table.digits.getValue(cell).toString())

            // Decimal comma and point keep number mode on, as in standard braille.
            numberMode && cell in NUMBER_PUNCTUATION -> out += Output.Commit(table.punctuation.getValue(cell).toString())

            else -> {
                // Any other cell ends number mode and is read normally (it used to be dropped).
                numberMode = false
                if (table.isPrefix(cell)) {
                    pendingPrefix = cell
                    // A prefix that is also a symbol by itself (3 = apostrophe) shows that symbol
                    // until the next cell decides.
                    val alone = table.letterOrPunctuation(cell)
                    out += if (alone != null) Output.Compose(alone.toString()) else Output.Prefix(cell)
                    return
                }
                val char = table.letterOrPunctuation(cell)
                out += if (char != null) commitSymbol(char) else Output.Unknown
            }
        }
    }

    private fun abandon(prefix: Cell): Output =
        table.letterOrPunctuation(prefix)?.let { commitSymbol(it) } ?: Output.Unknown

    private fun commitSymbol(char: Char): Output.Commit {
        val text = if (char.isLetter() && caps != Caps.NONE) {
            char.toString().uppercase(table.locale)
        } else {
            char.toString()
        }
        if (caps == Caps.SINGLE) caps = Caps.NONE
        return Output.Commit(text)
    }

    private companion object {
        val NUMBER_PUNCTUATION = setOf(Cell.parse("2"), Cell.parse("256"))

        val OPTION_CELLS = mapOf(
            Cell.parse("4") to OptionAction.TOGGLE_SPEECH,
            Cell.parse("1") to OptionAction.TOGGLE_VIBRATION,
            Cell.parse("3") to OptionAction.TOGGLE_TURKISH,
            Cell.parse("5") to OptionAction.DELAY_UP,
            Cell.parse("2") to OptionAction.DELAY_DOWN,
            Cell.parse("6") to OptionAction.TOGGLE_MIC,
        )
    }
}
