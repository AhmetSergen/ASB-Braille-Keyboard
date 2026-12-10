package com.asb.asbkeyboard

/**
 * What the two-finger delete removes from the text before the cursor, as in the Ctrl+Backspace
 * of desktop editors: the spaces right before the cursor, then the word before them, which runs
 * back to the previous space or line break and includes its punctuation ("world." in "Hello world.").
 * A line break right before the cursor is removed on its own, so lines are joined one at a time.
 */
internal object WordDeletion {
    /** How many chars to read before the cursor. A longer word loses only its last part. */
    const val LOOK_BACK = 256

    /** The number of chars at the end of [before] to delete. */
    fun length(before: String): Int {
        if (before.isEmpty()) return 0
        if (before.endsWith("\r\n")) return 2
        if (before.last().isLineBreak()) return 1
        var start = before.length
        while (start > 0 && before[start - 1].isSpace()) start--
        while (start > 0 && !before[start - 1].isWhitespace()) start--
        // The text read may start in the middle of a two-char character (emoji): keep its half.
        if (start == 0 && before[0].isLowSurrogate()) start = 1
        return before.length - start
    }

    private fun Char.isLineBreak() = this == '\n' || this == '\r'

    private fun Char.isSpace() = isWhitespace() && !isLineBreak()
}
