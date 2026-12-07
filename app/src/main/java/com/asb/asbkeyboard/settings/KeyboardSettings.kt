package com.asb.asbkeyboard.settings

import com.asb.asbkeyboard.braille.OptionAction

data class KeyboardSettings(
    /** Speak typed characters and commands. Mode and option announcements are always spoken. */
    val speech: Boolean = true,
    val vibration: Boolean = true,
    /** Idle time before the touched dots are committed as one character, in tenths of a second. */
    val typingDelay: Int = TypingDelay.DEFAULT,
    /** Treat touches near a zone border as uncertain (see DotGeometry). Off gives plain six zones. */
    val errorTolerance: Boolean = true,
) {
    val typingDelayMillis: Long get() = typingDelay * 100L
}

object TypingDelay {
    const val MIN = 2
    const val MAX = 15
    const val DEFAULT = 10

    fun clamp(value: Int): Int = value.coerceIn(MIN, MAX)
}

/** The settings after one action of the 123456 options menu. */
fun KeyboardSettings.with(action: OptionAction): KeyboardSettings = when (action) {
    OptionAction.SPEECH_ON -> copy(speech = true)
    OptionAction.SPEECH_OFF -> copy(speech = false)
    OptionAction.DELAY_UP -> copy(typingDelay = TypingDelay.clamp(typingDelay + 1))
    OptionAction.DELAY_DOWN -> copy(typingDelay = TypingDelay.clamp(typingDelay - 1))
    OptionAction.VIBRATION_ON -> copy(vibration = true)
    OptionAction.VIBRATION_OFF -> copy(vibration = false)
}
