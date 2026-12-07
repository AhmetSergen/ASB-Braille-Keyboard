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
    }

    @Test
    fun switches() {
        val settings = KeyboardSettings()
        assertFalse(settings.with(OptionAction.SPEECH_OFF).speech)
        assertTrue(settings.with(OptionAction.SPEECH_OFF).with(OptionAction.SPEECH_ON).speech)
        assertFalse(settings.with(OptionAction.VIBRATION_OFF).vibration)
        assertTrue(settings.with(OptionAction.VIBRATION_OFF).with(OptionAction.VIBRATION_ON).vibration)
    }

    @Test
    fun delayStaysBetweenTwoAndFifteen() {
        var settings = KeyboardSettings()
        repeat(20) { settings = settings.with(OptionAction.DELAY_UP) }
        assertEquals(TypingDelay.MAX, settings.typingDelay)
        repeat(20) { settings = settings.with(OptionAction.DELAY_DOWN) }
        assertEquals(TypingDelay.MIN, settings.typingDelay)
        assertEquals(TypingDelay.MIN + 1, settings.with(OptionAction.DELAY_UP).typingDelay)
    }
}
