package com.asb.asbkeyboard.braille

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CellTest {
    @Test
    fun parseAndPrintUseDotNumbers() {
        assertEquals("145", Cell.parse("145").toString())
        assertEquals(Cell.of(1, 4, 5), Cell.parse("541"))
        assertEquals("", Cell.EMPTY.toString())
    }

    @Test
    fun containsAndPlus() {
        val cell = Cell.of(2, 6)
        assertTrue(2 in cell)
        assertFalse(3 in cell)
        assertEquals(Cell.of(2, 3, 6), cell + 3)
    }

    @Test
    fun toggleRaisesAndLowers() {
        val cell = Cell.of(1, 4)
        assertEquals(Cell.of(1, 4, 5), cell.toggle(5))
        assertEquals(Cell.of(4), cell.toggle(1))
        assertEquals(cell, cell.toggle(2).toggle(2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDotSeven() {
        Cell.of(7)
    }
}
