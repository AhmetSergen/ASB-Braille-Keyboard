package com.asb.asbkeyboard.braille

/**
 * One touch on the keyboard. A touch well inside a zone is certain ([secondary] is null).
 * A touch near a border most likely means [primary], but may have been meant for the
 * neighbouring [secondary] dot.
 */
data class Touch(val primary: Int, val secondary: Int? = null) {
    init {
        require(primary in 1..6) { "Bad dot $primary" }
        require(secondary == null || (secondary in 1..6 && secondary != primary)) { "Bad dot $secondary" }
    }
}

/**
 * Collects the touches of one cell and decides which dots were meant
 * (README sections 2.3.1 and 2.3.2).
 *
 * Every dot is empty, CERTAIN, LIKELY (the "7" of the original algorithm: the primary dot of a
 * border touch) or POSSIBLE (the "8": the secondary dot of a border touch). The number of touches
 * is the budget of dots to raise: certain and likely dots are raised first, then possible ones,
 * each group in dot order, until the budget runs out. So touching the same zone twice near a
 * border recovers the neighbouring dot that was probably meant.
 */
class CellRecognizer {
    private val touches = ArrayList<Touch>(MAX_RECORDED_TOUCHES)

    /** Every touch counts toward the budget, even past [MAX_RECORDED_TOUCHES]. */
    var touchCount = 0
        private set

    val isEmpty: Boolean get() = touchCount == 0

    fun add(touch: Touch) {
        // A repeated certain touch changes no slot, only the budget, so it needs no record.
        // This keeps room for the other dots when a traced finger revisits a zone.
        val repeat = touch.secondary == null && touches.any { it == touch }
        if (!repeat && touches.size < MAX_RECORDED_TOUCHES) touches += touch
        touchCount++
    }

    fun clear() {
        touches.clear()
        touchCount = 0
    }

    /** The cell the touches so far stand for. Does not clear them. */
    fun resolve(): Cell {
        val slots = IntArray(6)
        for (touch in touches) {
            val primary = touch.primary - 1
            val secondary = touch.secondary?.minus(1)
            if (secondary == null) {
                slots[primary] = CERTAIN
            } else {
                if (slots[secondary] == EMPTY) slots[secondary] = POSSIBLE
                // The original only filled empty slots; a dot touched as primary is now also
                // promoted from POSSIBLE to LIKELY, because it was the nearest dot to a touch.
                if (slots[primary] == EMPTY || slots[primary] == POSSIBLE) slots[primary] = LIKELY
            }
        }

        var budget = touchCount
        var cell = Cell.EMPTY
        for (dot in 1..6) {
            val slot = slots[dot - 1]
            if ((slot == CERTAIN || slot == LIKELY) && budget > 0) {
                cell += dot
                budget--
            }
        }
        for (dot in 1..6) {
            if (slots[dot - 1] == POSSIBLE && budget > 0) {
                cell += dot
                budget--
            }
        }
        return cell
    }

    companion object {
        /** A cell has at most six dots, so only the first six touches are recorded, as before. */
        const val MAX_RECORDED_TOUCHES = 6

        private const val EMPTY = 0
        private const val CERTAIN = 1
        private const val LIKELY = 7
        private const val POSSIBLE = 8
    }
}
