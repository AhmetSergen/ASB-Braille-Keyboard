package com.asb.asbkeyboard

import android.inputmethodservice.InputMethodService
import android.os.Build
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodSubtype
import com.asb.asbkeyboard.braille.BrailleInterpreter
import com.asb.asbkeyboard.braille.BrailleTables
import com.asb.asbkeyboard.braille.Caps
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.CellRecognizer
import com.asb.asbkeyboard.braille.Indicators
import com.asb.asbkeyboard.braille.ModeChange
import com.asb.asbkeyboard.braille.OptionAction
import com.asb.asbkeyboard.braille.Output
import com.asb.asbkeyboard.braille.Touch
import com.asb.asbkeyboard.feedback.Haptics
import com.asb.asbkeyboard.feedback.ModeNames
import com.asb.asbkeyboard.feedback.Speaker
import com.asb.asbkeyboard.input.BrailleInputView
import com.asb.asbkeyboard.input.BrailleInputView.Swipe
import com.asb.asbkeyboard.settings.KeyboardSettings
import com.asb.asbkeyboard.settings.MicPosition
import com.asb.asbkeyboard.settings.SettingsRepository
import com.asb.asbkeyboard.settings.SpeechRate
import com.asb.asbkeyboard.settings.with
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * The input method service.
 *
 * Braille dot code:
 *
 *     1 4
 *     2 5
 *     3 6
 *
 * The user touches the zones of the dots of one character. When no finger has touched the screen
 * for the typing delay, the touches are resolved into a cell ([CellRecognizer]), the cell is read
 * ([BrailleInterpreter]) and the result is typed, spoken and felt.
 *
 * Everything runs on the main thread; the typing delay is a coroutine that every new touch cancels.
 * The class keeps its original name: Android remembers an enabled keyboard by its class name.
 */
class ASBKeyboard : InputMethodService(), BrailleInputView.Listener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var speaker: Speaker
    private lateinit var haptics: Haptics

    private val recognizer = CellRecognizer()
    private val interpreter = BrailleInterpreter(BrailleTables.ENGLISH)
    private var settings = KeyboardSettings()

    /** The language of the keyboard's subtype, as a BCP 47 tag. */
    private var languageTag = Locale.getDefault().toLanguageTag()
    private var inputView: BrailleInputView? = null
    private var commitJob: Job? = null

    /** Typed characters are never spoken in password fields (README 1.4: others could hear them). */
    private var passwordField = false

    /** The options menu is being described aloud ([describeOptions]): the next touch stops it. */
    private var describingOptions = false

    /** Swipe left is held down and has deleted quietly: "Deleted" is said once the finger lifts. */
    private var heldDeleted = false

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        speaker = Speaker(this)
        haptics = Haptics(this)
        applySubtype(getSystemService(InputMethodManager::class.java)?.currentInputMethodSubtype)
        scope.launch { settingsRepository.settings.collect(::applySettings) }
    }

    override fun onDestroy() {
        scope.cancel()
        speaker.shutdown()
        super.onDestroy()
    }

    override fun onCreateInputView(): View = BrailleInputView(this).also { view ->
        view.listener = this
        // Swipe left held down goes on deleting, like a held Delete key.
        view.repeatingSwipes = setOf(Swipe.LEFT)
        view.errorTolerance = settings.errorTolerance
        view.heightFraction = settings.heightFraction
        inputView = view
        updateStatus()
        updateMic()
    }

    /**
     * Never switch to the landscape "extract" editor: the keyboard draws over the app itself,
     * on the whole screen or on the part of it chosen in the settings.
     */
    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInput(attribute: EditorInfo, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        passwordField = attribute.isPassword()
        updateMic()
        if (!restarting) {
            discardCell()
            interpreter.reset()
            updateStatus()
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        discardCell()
        stopDescribingOptions()
        heldDeleted = false
        super.onFinishInputView(finishingInput)
    }

    override fun onCurrentInputMethodSubtypeChanged(newSubtype: InputMethodSubtype?) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        applySubtype(newSubtype)
    }

    // region Touches

    /** Called for every touch: a dot, a swipe, the microphone button, or TalkBack exploring. */
    override fun onFingerDown() {
        commitJob?.cancel()
        stopDescribingOptions()
    }

    override fun onDotTouched(touch: Touch) {
        recognizer.add(touch)
        haptics.play(Haptics.Kind.TAP)
        inputView?.raisedDots = recognizer.resolve()
    }

    override fun onAllFingersUp() {
        if (heldDeleted) {
            heldDeleted = false
            speaker.newAction()
            speaker.echo(R.string.speak_word_deleted)
        }
        if (recognizer.isEmpty) return
        commitJob?.cancel()
        commitJob = scope.launch {
            delay(settings.typingDelayMillis)
            commitCell()
        }
    }

    /** Reads the touched dots as one cell and types the result. */
    private fun commitCell() {
        commitJob?.cancel()
        commitJob = null
        if (recognizer.isEmpty) return
        val cell = recognizer.resolve()
        recognizer.clear()
        inputView?.raisedDots = Cell.EMPTY
        speaker.newAction()
        perform(interpreter.onCell(cell))
        updateStatus()
    }

    private fun discardCell() {
        commitJob?.cancel()
        commitJob = null
        recognizer.clear()
        inputView?.raisedDots = Cell.EMPTY
    }

    /**
     * The options shortcut, for people who find all six dots hard to touch: the dots of the
     * held character are dropped, and the hold then counts exactly as typing 123456.
     */
    override fun onLongHold() {
        discardCell()
        speaker.newAction()
        perform(interpreter.onCell(Indicators.OPTIONS))
        updateStatus()
    }

    /**
     * Hands over to the phone's voice typing (for example Google voice typing), like the
     * microphone key of other keyboards. It is a temporary keyboard: when the person stops
     * speaking, Android switches back to this one. Nothing is spoken first, so the
     * microphone does not hear it.
     */
    override fun onMicTapped() {
        commitCell()
        speaker.newAction()
        val voice = voiceInput()
        if (voice == null) {
            haptics.play(Haptics.Kind.ERROR)
            speaker.announce(R.string.speak_voice_unavailable)
            return
        }
        val (method, subtype) = voice
        haptics.play(Haptics.Kind.MODE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            switchInputMethod(method.id, subtype)
        } else {
            val token = window.window?.attributes?.token ?: return
            @Suppress("DEPRECATION")
            getSystemService(InputMethodManager::class.java)?.setInputMethodAndSubtype(token, method.id, subtype)
        }
    }

    /** The first enabled voice typing method, with its voice subtype. */
    private fun voiceInput(): Pair<InputMethodInfo, InputMethodSubtype>? {
        val manager = getSystemService(InputMethodManager::class.java) ?: return null
        for (method in manager.enabledInputMethodList) {
            if (method.packageName == packageName) continue
            val subtype = manager.getEnabledInputMethodSubtypeList(method, true)
                .firstOrNull { it.mode == VOICE_MODE } ?: continue
            return method to subtype
        }
        return null
    }

    // endregion

    // region Swipes

    override fun onSwipe(direction: Swipe) {
        speaker.newAction()
        when (direction) {
            Swipe.LEFT -> delete()
            Swipe.RIGHT -> {
                // The character being typed comes first, then the space.
                commitCell()
                perform(interpreter.onSpace())
                currentInputConnection?.commitText(" ", 1)
                speaker.echo(R.string.speak_space)
                haptics.play(Haptics.Kind.COMMIT)
            }
            Swipe.UP -> {
                commitCell()
                perform(interpreter.onEnter())
                enter()
                speaker.echo(R.string.speak_enter)
                haptics.play(Haptics.Kind.COMMIT)
            }
            Swipe.DOWN -> {
                commitCell()
                perform(interpreter.flush())
                haptics.play(Haptics.Kind.COMMIT)
                requestHideSelf(0)
            }
        }
        updateStatus()
    }

    /**
     * Swipe left is held down: one more character goes each time, without a word, so speech does
     * not stutter through every character. "Deleted" is said once, when the finger lifts.
     */
    override fun onSwipeRepeat(direction: Swipe) {
        if (direction != Swipe.LEFT) return
        speaker.newAction()
        if (delete(quiet = true)) heldDeleted = true
        updateStatus()
    }

    override fun onTwoFingerSwipe(direction: Swipe) {
        // Only the two-finger swipe left has a job: it deletes a whole word.
        if (direction != Swipe.LEFT) return
        speaker.newAction()
        deleteWord()
        updateStatus()
    }

    /** Uses the field's own action (Search, Send, Done...) when it has one, otherwise a new line. */
    private fun enter() {
        if (!sendDefaultEditorAction(true)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
    }

    /**
     * A character still being typed, or the first cell of a two-cell symbol, is cancelled instead
     * of deleting text. Returns whether there was one.
     */
    private fun cancelTyping(): Boolean {
        if (!recognizer.isEmpty) {
            discardCell()
            speaker.echo(R.string.speak_cancelled)
            haptics.play(Haptics.Kind.COMMIT)
            return true
        }
        val outputs = interpreter.cancelPrefix() ?: return false
        outputs.filterIsInstance<Output.Compose>().forEach { currentInputConnection?.setComposingText(it.text, 1) }
        speaker.echo(R.string.speak_cancelled)
        haptics.play(Haptics.Kind.COMMIT)
        return true
    }

    /**
     * Deletes the character before the cursor, or the selection. [quiet]: nothing is said, only
     * felt. Returns whether text was deleted, not just the character being typed cancelled.
     */
    private fun delete(quiet: Boolean = false): Boolean {
        if (cancelTyping()) return false
        val ic = currentInputConnection ?: return false
        haptics.play(Haptics.Kind.COMMIT)

        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            ic.commitText("", 1)
            if (!quiet) speaker.echo(R.string.speak_delete)
            return true
        }
        val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        if (before.isEmpty()) {
            // Nothing we can see before the cursor: let the app handle a Delete key.
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            if (!quiet) speaker.echo(R.string.speak_delete)
            return true
        }
        // Delete one whole character, even if it is made of two chars (emoji).
        val deleted = before.substring(before.offsetByCodePoints(before.length, -1))
        ic.deleteSurroundingTextInCodePoints(1, 0)
        when {
            quiet -> Unit
            passwordField -> speaker.echo(R.string.speak_delete)
            else -> speaker.echoTemplate(R.string.speak_deleted, speaker.describe(deleted))
        }
        return true
    }

    /**
     * Deletes the word before the cursor and the spaces after it (see [WordDeletion]), or the
     * selection. It only says "Deleted", not the word, and has its own long vibration.
     */
    private fun deleteWord() {
        if (cancelTyping()) return
        val ic = currentInputConnection ?: return
        haptics.play(Haptics.Kind.WORD_DELETED)
        speaker.echo(R.string.speak_word_deleted)

        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        val before = ic.getTextBeforeCursor(WordDeletion.LOOK_BACK, 0)?.toString().orEmpty()
        val length = WordDeletion.length(before)
        if (length == 0) {
            // Nothing we can see before the cursor: let the app handle a Delete key.
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }
        ic.deleteSurroundingText(length, 0)
    }

    // endregion

    // region Outputs

    private fun perform(outputs: List<Output>) {
        if (outputs.isEmpty()) return
        val ic = currentInputConnection
        var haptic = Haptics.Kind.COMMIT
        for (output in outputs) {
            when (output) {
                is Output.Commit -> {
                    ic?.commitText(output.text, 1)
                    echoCharacter(output.text)
                }
                is Output.Compose -> {
                    ic?.setComposingText(output.text, 1)
                    if (output.text.isNotEmpty()) echoCharacter(output.text)
                }
                is Output.Mode -> {
                    speaker.announce(ModeNames.of(output.change))
                    if (output.change == ModeChange.OPTIONS_OPENED) describeOptions()
                    haptic = maxOf(haptic, Haptics.Kind.MODE)
                }
                is Output.Prefix -> {
                    speaker.announce(R.string.speak_dots, output.cell.dots.joinToString(" "))
                    haptic = maxOf(haptic, Haptics.Kind.MODE)
                }
                is Output.Option -> {
                    applyOption(output.action)
                    haptic = maxOf(haptic, Haptics.Kind.MODE)
                }
                Output.Unknown -> {
                    speaker.announce(R.string.speak_unknown)
                    haptic = Haptics.Kind.ERROR
                }
            }
        }
        haptics.play(haptic)
    }

    private fun echoCharacter(text: String) {
        if (!passwordField) speaker.echoCharacter(text)
    }

    private fun applyOption(action: OptionAction) {
        val updated = settings.with(action)
        applySettings(updated) // at once, so the very next character uses it
        // Save the values just announced, not the toggle: flipping the stored value could disagree
        // with what was heard if the saved settings had not finished loading yet.
        scope.launch {
            settingsRepository.update {
                it.copy(
                    speech = updated.speech,
                    vibration = updated.vibration,
                    typingDelay = updated.typingDelay,
                    turkishLetters = updated.turkishLetters,
                    micButton = updated.micButton,
                )
            }
        }
        when (action) {
            OptionAction.TOGGLE_SPEECH ->
                speaker.announce(if (updated.speech) R.string.speak_speech_on else R.string.speak_speech_off)
            OptionAction.TOGGLE_VIBRATION ->
                speaker.announce(if (updated.vibration) R.string.speak_vibration_on else R.string.speak_vibration_off)
            OptionAction.TOGGLE_TURKISH ->
                speaker.announce(if (updated.turkishLetters) R.string.speak_turkish_on else R.string.speak_turkish_off)
            OptionAction.DELAY_UP, OptionAction.DELAY_DOWN -> speaker.announce(R.string.speak_delay, updated.typingDelay)
            OptionAction.TOGGLE_MIC ->
                speaker.announce(if (updated.micButton) R.string.speak_mic_on else R.string.speak_mic_off)
        }
    }

    /**
     * Says, after "Options menu on", what each dot of the menu does and what it is set to now, so
     * the menu can be used without remembering it. Always spoken, even with speech turned off:
     * it is how to turn speech back on. It is long, so the next touch cuts it short.
     */
    private fun describeOptions() {
        fun state(on: Boolean) = speaker.phrase(if (on) R.string.speak_state_on else R.string.speak_state_off)
        speaker.announce(
            R.string.speak_options_help,
            state(settings.speech),
            state(settings.vibration),
            state(settings.turkishLetters),
            settings.typingDelay,
            state(settings.micButton),
        )
        describingOptions = true
    }

    /**
     * Every phrase starts with a touch, so until the next one only the description can be
     * speaking: stopping the voice stops just that.
     */
    private fun stopDescribingOptions() {
        if (!describingOptions) return
        describingOptions = false
        speaker.stop()
    }

    // endregion

    private fun applySettings(newSettings: KeyboardSettings) {
        val turkishChanged = newSettings.turkishLetters != settings.turkishLetters
        settings = newSettings
        if (turkishChanged) updateTable()
        speaker.echoEnabled = newSettings.speech
        speaker.speechRate = SpeechRate.factor(newSettings.speechRate)
        haptics.enabled = newSettings.vibration
        inputView?.errorTolerance = newSettings.errorTolerance
        inputView?.heightFraction = newSettings.heightFraction
        updateMic()
    }

    /** No voice typing in password fields: the password would be said out loud. */
    private fun updateMic() {
        inputView?.micOnLeft = settings.micPosition == MicPosition.LEFT
        inputView?.micVisible = settings.micButton && !passwordField
    }

    private fun applySubtype(subtype: InputMethodSubtype?) {
        languageTag = subtype?.languageTag?.takeIf { it.isNotEmpty() } ?: Locale.getDefault().toLanguageTag()
        updateTable()
    }

    /** The keyboard's language and the Turkish characters setting together make its braille table. */
    private fun updateTable() {
        val table = BrailleTables.forLanguage(languageTag, settings.turkishLetters)
        interpreter.table = table
        speaker.setLanguage(table.locale)
    }

    private fun updateStatus() {
        inputView?.status = when {
            interpreter.optionsOpen -> getString(R.string.status_options)
            interpreter.numberMode -> "123"
            interpreter.caps == Caps.WORD -> "ABC"
            interpreter.caps == Caps.SINGLE -> "Abc"
            else -> ""
        }
    }
}

/** The subtype mode voice typing methods declare (the platform has no constant for it). */
private const val VOICE_MODE = "voice"

private fun EditorInfo.isPassword(): Boolean {
    val variation = inputType and InputType.TYPE_MASK_VARIATION
    return when (inputType and InputType.TYPE_MASK_CLASS) {
        InputType.TYPE_CLASS_TEXT ->
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        else -> false
    }
}
