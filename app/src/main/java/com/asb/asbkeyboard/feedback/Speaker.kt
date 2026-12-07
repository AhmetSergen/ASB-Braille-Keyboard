package com.asb.asbkeyboard.feedback

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.TtsSpan
import androidx.annotation.StringRes
import com.asb.asbkeyboard.R
import java.util.Locale

/**
 * Spoken feedback. Created once with the keyboard service and shut down with it.
 *
 * Phrases come from the resources of the keyboard's language (the active subtype), not the
 * phone's language, so the words always match the voice.
 */
class Speaker(private val context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context, this)
    private var ready = false
    private var locale: Locale = Locale.getDefault()
    private var strings: Resources = context.resources
    private var flushNext = true

    /** Speak typed characters and commands. Announcements (modes, options, errors) are always spoken. */
    var echoEnabled = true

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        ready = true
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        applyLanguage()
    }

    fun setLanguage(locale: Locale) {
        this.locale = locale
        val configuration = Configuration(context.resources.configuration).apply { setLocale(locale) }
        strings = context.createConfigurationContext(configuration).resources
        if (ready) applyLanguage()
    }

    private fun applyLanguage() {
        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.getDefault())
        }
    }

    /**
     * Call at the start of each user action. Its first phrase interrupts whatever is still being
     * said; later phrases of the same action are queued behind it.
     */
    fun newAction() {
        flushNext = true
    }

    fun announce(@StringRes id: Int, vararg args: Any) = speak(strings.getString(id, *args))

    fun echo(@StringRes id: Int, vararg args: Any) {
        if (echoEnabled) announce(id, *args)
    }

    /** Echoes a template such as "Deleted ^1" whose argument keeps its speech hints. */
    fun echoTemplate(@StringRes id: Int, argument: CharSequence) {
        if (echoEnabled) speak(TextUtils.expandTemplate(strings.getText(id), argument))
    }

    fun echoCharacter(text: String) {
        if (echoEnabled) speak(describe(text))
    }

    /** How a typed character is spoken: symbols by name, letters spelled, capitals marked. */
    fun describe(text: String): CharSequence {
        SYMBOL_NAMES[text]?.let { return strings.getString(it) }
        val spelled = SpannableString(text).apply {
            setSpan(TtsSpan.VerbatimBuilder(text).build(), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val first = text.firstOrNull() ?: return text
        return if (first.isUpperCase()) TextUtils.expandTemplate(strings.getText(R.string.speak_capital), spelled) else spelled
    }

    private fun speak(text: CharSequence) {
        if (!ready) return
        val mode = if (flushNext) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        flushNext = false
        tts.speak(text, mode, null, UTTERANCE_ID)
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }

    private companion object {
        const val UTTERANCE_ID = "asb"

        val SYMBOL_NAMES = mapOf(
            " " to R.string.speak_space,
            "\n" to R.string.speak_enter,
            "," to R.string.symbol_comma,
            ";" to R.string.symbol_semicolon,
            ":" to R.string.symbol_colon,
            "." to R.string.symbol_period,
            "?" to R.string.symbol_question,
            "!" to R.string.symbol_exclamation,
            "'" to R.string.symbol_apostrophe,
            "-" to R.string.symbol_hyphen,
            "\"" to R.string.symbol_quote,
            "(" to R.string.symbol_left_parenthesis,
            ")" to R.string.symbol_right_parenthesis,
            "/" to R.string.symbol_slash,
            "\\" to R.string.symbol_backslash,
        )
    }
}
