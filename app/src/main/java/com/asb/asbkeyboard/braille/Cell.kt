package com.asb.asbkeyboard.braille

/**
 * One six-dot braille cell. Dots are numbered as in the braille writing system:
 *
 *     1 4
 *     2 5
 *     3 6
 *
 * Stored as a bit mask (dot n is bit n-1), so the 2^6 = 64 possible cells are the values 0..63.
 * [toString] gives the dot-number notation used in the README, for example "145" for d.
 */
@JvmInline
value class Cell(val mask: Int) {
    init {
        require(mask in 0..ALL_DOTS) { "Not a six-dot cell: $mask" }
    }

    operator fun contains(dot: Int): Boolean = dot in 1..6 && (mask and bit(dot)) != 0

    val dots: List<Int> get() = (1..6).filter { it in this }

    val isEmpty: Boolean get() = mask == 0

    operator fun plus(dot: Int): Cell = Cell(mask or bit(dot))

    /** This cell with [dot] raised if it was flat, or flat if it was raised. */
    fun toggle(dot: Int): Cell = Cell(mask xor bit(dot))

    override fun toString(): String = dots.joinToString("")

    companion object {
        private const val ALL_DOTS = 0b111111

        val EMPTY = Cell(0)

        private fun bit(dot: Int): Int {
            require(dot in 1..6) { "Braille dots are numbered 1 to 6, got $dot" }
            return 1 shl (dot - 1)
        }

        fun of(vararg dots: Int): Cell = Cell(dots.fold(0) { mask, dot -> mask or bit(dot) })

        /** Parses dot-number notation such as "145". */
        fun parse(code: String): Cell = of(*code.map { it.digitToInt() }.toIntArray())
    }
}
