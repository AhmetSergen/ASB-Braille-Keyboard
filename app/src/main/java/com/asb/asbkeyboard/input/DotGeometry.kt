package com.asb.asbkeyboard.input

import com.asb.asbkeyboard.braille.Touch
import kotlin.math.abs
import kotlin.math.min

/**
 * Maps a touch position to braille dots. The keyboard is a grid of 2 columns and 3 rows:
 *
 *     1 4
 *     2 5
 *     3 6
 *
 * With error tolerance on, touches near a border are uncertain (see [com.asb.asbkeyboard.braille.CellRecognizer]).
 * The uncertain strips are sized like the original 28-button "Layout 1": 20% of the screen width on
 * each side of the centre line, and about 10% of the screen height on each side of a row border.
 * Because this is worked out from the touch position instead of from buttons, it works on every
 * screen size.
 */
object DotGeometry {
    /** Half-width of the uncertain strip around the centre line, in column widths (Layout 1: 20% of the screen). */
    const val COLUMN_BAND = 0.4f

    /** Half-height of the uncertain strip around each row border, in row heights (Layout 1: 10% of the screen). */
    const val ROW_BAND = 0.3f

    fun dot(column: Int, row: Int): Int = column * 3 + row + 1

    fun touchAt(x: Float, y: Float, width: Float, height: Float, tolerance: Boolean): Touch {
        // Grid coordinates: u in 0..2 (column border at 1), v in 0..3 (row borders at 1 and 2).
        val u = (x / (width / 2f)).coerceIn(0f, 2f)
        val v = (y / (height / 3f)).coerceIn(0f, 3f)
        val column = min(u.toInt(), 1)
        val row = min(v.toInt(), 2)
        val primary = dot(column, row)
        if (!tolerance) return Touch(primary)

        val otherColumn = if (abs(u - 1f) < COLUMN_BAND) 1 - column else column

        val withinRow = v - row
        val upper = withinRow < 0.5f
        val neighbourRow = if (upper) row - 1 else row + 1
        val distanceToBorder = if (upper) withinRow else 1f - withinRow
        val otherRow = if (neighbourRow in 0..2 && distanceToBorder < ROW_BAND) neighbourRow else row

        // Near both borders (a corner) the secondary dot is the diagonal one, as in Layout 1.
        return if (otherColumn == column && otherRow == row) {
            Touch(primary)
        } else {
            Touch(primary, dot(otherColumn, otherRow))
        }
    }

    /**
     * The dot whose zone a tracing finger is clearly inside, or null near an inner border.
     * A finger has to be [TRACE_MARGIN] past a border before the new zone counts, so sliding
     * along a border or across a corner does not pick up the zones beside it.
     */
    fun tracedDotAt(x: Float, y: Float, width: Float, height: Float): Int? {
        val u = (x / (width / 2f)).coerceIn(0f, 2f)
        val v = (y / (height / 3f)).coerceIn(0f, 3f)
        val column = min(u.toInt(), 1)
        val row = min(v.toInt(), 2)
        val inColumn = if (column == 0) u < 1f - TRACE_MARGIN else u > 1f + TRACE_MARGIN
        val withinRow = v - row
        val inRow = (row == 0 || withinRow > TRACE_MARGIN) && (row == 2 || withinRow < 1f - TRACE_MARGIN)
        return if (inColumn && inRow) dot(column, row) else null
    }

    /** How far past a border a tracing finger must be, in zone widths or heights. */
    const val TRACE_MARGIN = 0.2f
}
