package com.asb.asbkeyboard.settings

import com.asb.asbkeyboard.braille.OptionAction
import java.util.Locale

data class KeyboardSettings(
    /** Speak typed characters and commands. Mode and option announcements are always spoken. */
    val speech: Boolean = true,
    val vibration: Boolean = true,
    /** How fast the keyboard and the listening game speak, in percent of the normal speed. */
    val speechRate: Int = SpeechRate.DEFAULT,
    /** Idle time before the touched dots are committed as one character, in tenths of a second. */
    val typingDelay: Int = TypingDelay.DEFAULT,
    /** Treat touches near a zone border as uncertain (see DotGeometry). Off gives plain six zones. */
    val errorTolerance: Boolean = true,
    /** Show the voice typing button in a bottom corner (never in password fields). */
    val micButton: Boolean = true,
    /** Which bottom corner the voice typing button is in: over part of dot 6 on the right, dot 3 on the left. */
    val micPosition: MicPosition = MicPosition.RIGHT,
    /** The keyboard covers the whole screen. Off, it takes the bottom quarter, and the app stays in view. */
    val fullScreen: Boolean = true,
    /**
     * ç, ğ, ı, ö, ş and ü on the keyboard, whatever its language, and in the practice games.
     * At first on only when the phone is in Turkish.
     */
    val turkishLetters: Boolean = Locale.getDefault().language == "tr",
) {
    val typingDelayMillis: Long get() = typingDelay * 100L

    /** The part of the screen's height the keyboard takes. */
    val heightFraction: Float get() = if (fullScreen) 1f else QUARTER_SCREEN

    private companion object {
        const val QUARTER_SCREEN = 0.25f
    }
}

/** The speech rate's range, in percent: half as fast to three times as fast, in steps of 25. */
object SpeechRate {
    const val MIN = 50
    const val MAX = 300
    const val STEP = 25
    const val DEFAULT = 100

    fun clamp(value: Int): Int = (value.coerceIn(MIN, MAX) / STEP) * STEP

    /** The rate as [android.speech.tts.TextToSpeech.setSpeechRate] takes it: 1 is normal. */
    fun factor(value: Int): Float = clamp(value) / 100f
}

/** The typing delay's range, in tenths of a second: 0.1 s to 1.5 s. */
object TypingDelay {
    const val MIN = 1
    const val MAX = 15
    const val DEFAULT = 10

    fun clamp(value: Int): Int = value.coerceIn(MIN, MAX)
}

/** The bottom corner of the keyboard that the voice typing button sits in. */
enum class MicPosition { RIGHT, LEFT }

/** The settings after one action of the 123456 options menu. */
fun KeyboardSettings.with(action: OptionAction): KeyboardSettings = when (action) {
    OptionAction.TOGGLE_SPEECH -> copy(speech = !speech)
    OptionAction.TOGGLE_VIBRATION -> copy(vibration = !vibration)
    OptionAction.TOGGLE_TURKISH -> copy(turkishLetters = !turkishLetters)
    OptionAction.DELAY_UP -> copy(typingDelay = TypingDelay.clamp(typingDelay + 1))
    OptionAction.DELAY_DOWN -> copy(typingDelay = TypingDelay.clamp(typingDelay - 1))
    OptionAction.TOGGLE_MIC -> copy(micButton = !micButton)
}
