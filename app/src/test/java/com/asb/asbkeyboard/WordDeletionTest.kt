package com.asb.asbkeyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class WordDeletionTest {
    private fun afterDelete(before: String) = before.dropLast(WordDeletion.length(before))

    @Test
    fun deletesTheLastWord() {
        assertEquals("Hello ", afterDelete("Hello world"))
        assertEquals("", afterDelete("Hello"))
    }

    @Test
    fun spacesBeforeTheCursorGoWithTheWord() {
        assertEquals("Hello ", afterDelete("Hello world  "))
        assertEquals("", afterDelete("   "))
    }

    @Test
    fun punctuationBelongsToItsWord() {
        assertEquals("Hello, ", afterDelete("Hello, world."))
        assertEquals("I said ", afterDelete("I said don't"))
        assertEquals("Price ", afterDelete("Price 3,5"))
    }

    @Test
    fun aLineBreakIsDeletedOnItsOwn() {
        assertEquals("first line", afterDelete("first line\n"))
        assertEquals("first line\n", afterDelete("first line\nsecond"))
        assertEquals("first line", afterDelete("first line\r\n"))
    }

    @Test
    fun nothingBeforeTheCursorDeletesNothing() {
        assertEquals(0, WordDeletion.length(""))
    }

    @Test
    fun emojiStayWhole() {
        assertEquals("ok ", afterDelete("ok 😀😀"))
        // Read from the middle of an emoji: its second half is kept, not left broken in the text.
        val cut = "😀abc".substring(1)
        assertEquals(cut.length - 1, WordDeletion.length(cut))
    }
}
