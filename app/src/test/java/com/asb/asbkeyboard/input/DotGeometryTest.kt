package com.asb.asbkeyboard.input

import com.asb.asbkeyboard.braille.Touch
import org.junit.Assert.assertEquals
import org.junit.Test

class DotGeometryTest {
    // A 1000 × 1500 keyboard: columns are 500 wide, rows are 500 high.
    private fun at(x: Float, y: Float, tolerance: Boolean = true) =
        DotGeometry.touchAt(x, y, 1000f, 1500f, tolerance)

    @Test
    fun zoneCentresAreCertain() {
        assertEquals(Touch(1), at(250f, 250f))
        assertEquals(Touch(2), at(250f, 750f))
        assertEquals(Touch(3), at(250f, 1250f))
        assertEquals(Touch(4), at(750f, 250f))
        assertEquals(Touch(5), at(750f, 750f))
        assertEquals(Touch(6), at(750f, 1250f))
    }

    @Test
    fun nearTheCentreLineTheOtherColumnIsSecondary() {
        assertEquals(Touch(1, 4), at(400f, 250f))
        assertEquals(Touch(4, 1), at(600f, 250f))
        // Layout 1: outer 30% of the width is certain.
        assertEquals(Touch(1), at(290f, 250f))
    }

    @Test
    fun nearARowBorderTheOtherRowIsSecondary() {
        assertEquals(Touch(1, 2), at(100f, 450f))
        assertEquals(Touch(2, 1), at(100f, 550f))
        assertEquals(Touch(5, 6), at(900f, 950f))
    }

    @Test
    fun nearACornerTheDiagonalIsSecondary() {
        assertEquals(Touch(1, 5), at(450f, 450f))
        assertEquals(Touch(5, 1), at(550f, 550f))
    }

    @Test
    fun outerEdgesHaveNoNeighbour() {
        assertEquals(Touch(1), at(0f, 0f))
        assertEquals(Touch(6), at(1000f, 1500f))
    }

    @Test
    fun toleranceOffIsAlwaysCertain() {
        assertEquals(Touch(1), at(450f, 450f, tolerance = false))
        assertEquals(Touch(5), at(550f, 550f, tolerance = false))
    }
}
