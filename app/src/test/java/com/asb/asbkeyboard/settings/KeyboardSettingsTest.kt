package com.asb.asbkeyboard.settings

import com.asb.asbkeyboard.braille.OptionAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardSettingsTest {
    @Test
    fun defaultsMatchTheOriginalKeyboard() {
        val settings = KeyboardSettings()
        assertTrue(settings.speech)
        assertTrue(settings.vibration)
        assertEquals(1000L, settings.typingDelayMillis)
        assertTrue(settings.micButton)
        assertEquals(MicPosition.RIGHT, settings.micPosition)
        assertTrue(settings.fullScreen)
        assertEquals(1f, settings.heightFraction)
    }

    @Test
    fun notFullScreenIsFortyPercentOfTheScreen() {
        assertEquals(1f, KeyboardSettings(fullScreen = true).heightFraction)
        assertEquals(0.4f, KeyboardSettings(fullScreen = false).heightFraction)
    }

    @Test
    fun togglesFlipOnlyTheirOwnSwitch() {
        val settings = KeyboardSettings()
        val noSpeech = settings.with(OptionAction.TOGGLE_SPEECH)
        assertFalse(noSpeech.speech)
        assertTrue(noSpeech.vibration)
        assertTrue(noSpeech.with(OptionAction.TOGGLE_SPEECH).speech)

        val noVibration = settings.with(OptionAction.TOGGLE_VIBRATION)
        assertFalse(noVibration.vibration)
        assertTrue(noVibration.speech)
        assertTrue(noVibration.with(OptionAction.TOGGLE_VIBRATION).vibration)

        val noMic = settings.with(OptionAction.TOGGLE_MIC)
        assertFalse(noMic.micButton)
        assertTrue(noMic.speech)
        assertTrue(noMic.vibration)
        assertTrue(noMic.with(OptionAction.TOGGLE_MIC).micButton)
    }

    @Test
    fun turkishCharactersToggleOnTheirOwn() {
        val settings = KeyboardSettings(turkishLetters = false)
        val turkish = settings.with(OptionAction.TOGGLE_TURKISH)
        assertTrue(turkish.turkishLetters)
        assertTrue(turkish.vibration)
        assertTrue(turkish.speech)
        assertFalse(turkish.with(OptionAction.TOGGLE_TURKISH).turkishLetters)
    }

    @Test
    fun delayStaysBetweenATenthAndOneAndAHalfSeconds() {
        var settings = KeyboardSettings()
        repeat(20) { settings = settings.with(OptionAction.DELAY_UP) }
        assertEquals(1500L, settings.typingDelayMillis)
        repeat(20) { settings = settings.with(OptionAction.DELAY_DOWN) }
        assertEquals(100L, settings.typingDelayMillis)
        assertEquals(200L, settings.with(OptionAction.DELAY_UP).typingDelayMillis)
    }

    @Test
    fun speechRateIsKeptInItsRangeAndSteps() {
        assertEquals(100, KeyboardSettings().speechRate)
        assertEquals(1f, SpeechRate.factor(SpeechRate.DEFAULT))
        assertEquals(50, SpeechRate.clamp(10))
        assertEquals(300, SpeechRate.clamp(500))
        assertEquals(125, SpeechRate.clamp(130))
        assertEquals(1.5f, SpeechRate.factor(150))
    }
}
