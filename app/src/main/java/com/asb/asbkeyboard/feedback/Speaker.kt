package com.asb.asbkeyboard.feedback

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.media.AudioAttributes
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.TtsSpan
import androidx.annotation.StringRes
import com.asb.asbkeyboard.R
import java.util.Locale

/**
 * Spoken feedback. Created once with the keyboard service and shut down with it; the listening
 * game has its own. [onReady] is called once the voice can speak: anything said before is lost.
 *
 * Phrases come from the resources of the keyboard's language (the active subtype), not the
 * phone's language, so the words always match the voice.
 */
class Speaker(private val context: Context, private val onReady: () -> Unit = {}) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context, this)
    private var ready = false
    private var locale: Locale = Locale.getDefault()
    private var strings: Resources = context.resources
    private var flushNext = true

    /** Speak typed characters and commands. Announcements (modes, options, errors) are always spoken. */
    var echoEnabled = true

    /**
     * How fast to speak, as a part of the phone's own voice speed (the one TalkBack speaks at):
     * 1 is the same speed, 2 twice as fast.
     */
    var speechRate = 1f
        set(value) {
            field = value
            appliedRate = null
        }

    /** The rate last given to the voice; null when it must be worked out again. */
    private var appliedRate: Float? = null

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
        onReady()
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
        if (echoEnabled) speak(template(id, argument))
    }

    /** The phrase [id] in the speech language. */
    fun phrase(@StringRes id: Int, vararg args: Any): String = strings.getString(id, *args)

    /** The template [id] in the speech language, such as "^1 is ^2", with arguments that keep their speech hints. */
    fun template(@StringRes id: Int, vararg arguments: CharSequence): CharSequence =
        TextUtils.expandTemplate(strings.getText(id), *arguments)

    /** Says [text] as it is, after [newAction] rules. */
    fun say(text: CharSequence) = speak(text)

    /** Stops speaking at once, for example when the screen is left. */
    fun stop() {
        if (ready) tts.stop()
    }

    fun echoCharacter(text: String) {
        if (echoEnabled) speak(describe(text))
    }

    /** How a typed character is spoken: symbols by name, letters spelled, capitals marked. */
    fun describe(text: String): CharSequence {
        SymbolNames.of(text)?.let { return strings.getString(it) }
        val spelled = SpannableString(text).apply {
            setSpan(TtsSpan.VerbatimBuilder(text).build(), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val first = text.firstOrNull() ?: return text
        return if (first.isUpperCase()) TextUtils.expandTemplate(strings.getText(R.string.speak_capital), spelled) else spelled
    }

    /**
     * The template [id] with [describe] of [text] as ^1 and [rest] as ^2 and on. A name such as
     * "Backslash" or "Capital B" keeps its capital letter when it starts the sentence and loses it
     * inside one: "Backslash is dots 1 2 5 6", but "Write backslash." Each language puts the name
     * where its own grammar wants it.
     */
    fun describeIn(@StringRes id: Int, text: String, vararg rest: CharSequence): CharSequence {
        val template = strings.getText(id)
        val described = describe(text)
        val name = if (template.startsWith("^1")) described else described.withSmallFirstLetter()
        return TextUtils.expandTemplate(template, name, *rest)
    }

    private fun CharSequence.withSmallFirstLetter(): CharSequence {
        val first = firstOrNull()?.takeIf { it.isUpperCase() } ?: return this
        return SpannableStringBuilder(this).replace(0, 1, first.toString().lowercase(locale))
    }

    private fun speak(text: CharSequence) {
        if (!ready) return
        applyRate()
        val mode = if (flushNext) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        flushNext = false
        tts.speak(text, mode, null, UTTERANCE_ID)
    }

    /**
     * Setting a rate replaces the phone's own speed, so it is multiplied by it. Read before each
     * phrase, so a change made in Android's settings is followed at once.
     */
    private fun applyRate() {
        val phoneRate = Settings.Secure.getInt(context.contentResolver, Settings.Secure.TTS_DEFAULT_RATE, NORMAL_RATE) / NORMAL_RATE.toFloat()
        val rate = speechRate * phoneRate
        if (rate != appliedRate) {
            tts.setSpeechRate(rate)
            appliedRate = rate
        }
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }

    private companion object {
        const val UTTERANCE_ID = "asb"

        /** [Settings.Secure.TTS_DEFAULT_RATE] for the normal speed. */
        const val NORMAL_RATE = 100
    }
}
