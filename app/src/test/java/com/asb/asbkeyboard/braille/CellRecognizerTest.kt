package com.asb.asbkeyboard.braille

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CellRecognizerTest {
    private fun resolve(vararg touches: Touch): String {
        val recognizer = CellRecognizer()
        touches.forEach(recognizer::add)
        return recognizer.resolve().toString()
    }

    private fun certain(dot: Int) = Touch(dot)
    private fun border(primary: Int, secondary: Int) = Touch(primary, secondary)

    @Test
    fun certainTouchesAreRaisedInAnyOrder() {
        assertEquals("145", resolve(certain(5), certain(1), certain(4)))
    }

    @Test
    fun readmeExample() {
        // README 2.3.1: touches 2, 3, "65", 6 give current_code 023086 with 4 touches.
        assertEquals("2356", resolve(certain(2), certain(3), border(6, 5), certain(6)))
    }

    @Test
    fun singleBorderTouchGivesItsPrimaryDot() {
        assertEquals("1", resolve(border(1, 4)))
    }

    @Test
    fun secondTouchInTheSameZoneRecoversTheNeighbour() {
        // Wanted c (14) but both taps landed on the 1 side; the second was near the border.
        assertEquals("14", resolve(certain(1), border(1, 4)))
        // Wanted b (12): both taps near the 1/2 border on the 1 side.
        assertEquals("12", resolve(border(1, 2), border(1, 2)))
    }

    @Test
    fun repeatedCertainTouchDoesNotInventDots() {
        assertEquals("1", resolve(certain(1), certain(1)))
    }

    @Test
    fun budgetLimitsPossibleDots() {
        // Two border touches: both primaries are likely, both secondaries only possible.
        assertEquals("14", resolve(border(1, 2), border(4, 5)))
    }

    @Test
    fun touchedAsPrimaryBeatsLowerPossibleDot() {
        // Dot 5 is the nearest dot of the second touch, so it wins over dot 4.
        assertEquals("25", resolve(border(2, 5), border(5, 4)))
    }

    @Test
    fun onlySixTouchesAreRecordedButAllCount() {
        val recognizer = CellRecognizer()
        repeat(6) { recognizer.add(border(1, 4)) }
        recognizer.add(certain(2))
        assertEquals("14", recognizer.resolve().toString())
        assertEquals(7, recognizer.touchCount)
    }

    @Test
    fun repeatedCertainTouchesLeaveRoomForOtherDots() {
        // A traced finger that passes 1, 2, 1, 2 ... must not crowd out a later dot.
        val recognizer = CellRecognizer()
        repeat(6) { recognizer.add(certain(1)) }
        recognizer.add(certain(2))
        assertEquals("12", recognizer.resolve().toString())
        assertEquals(7, recognizer.touchCount)
    }

    @Test
    fun clearEmpties() {
        val recognizer = CellRecognizer()
        recognizer.add(certain(3))
        recognizer.clear()
        assertTrue(recognizer.isEmpty)
        assertTrue(recognizer.resolve().isEmpty)
    }
}
