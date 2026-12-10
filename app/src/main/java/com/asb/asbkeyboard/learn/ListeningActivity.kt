package com.asb.asbkeyboard.learn

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.viewinterop.AndroidView
import com.asb.asbkeyboard.R
import com.asb.asbkeyboard.braille.BrailleTable
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.CellRecognizer
import com.asb.asbkeyboard.braille.Output
import com.asb.asbkeyboard.braille.Touch
import com.asb.asbkeyboard.feedback.Haptics
import com.asb.asbkeyboard.feedback.ModeNames
import com.asb.asbkeyboard.feedback.Speaker
import com.asb.asbkeyboard.input.BrailleInputView
import com.asb.asbkeyboard.input.BrailleInputView.Swipe
import com.asb.asbkeyboard.learn.ListeningGame.Step
import com.asb.asbkeyboard.settings.KeyboardSettings
import com.asb.asbkeyboard.settings.SettingsRepository
import com.asb.asbkeyboard.ui.AsbTheme
import com.asb.asbkeyboard.ui.TitleBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The listening game, for blind people: a character is spoken, and the player writes it on a
 * braille surface with the same zones and swipes as the keyboard, and the same size: the whole
 * screen, or its bottom quarter when the keyboard is not full screen. It does not need the
 * keyboard to be turned on. Everything is spoken; the text is for a sighted helper. The rules are
 * in [ListeningGame].
 */
class ListeningActivity : ComponentActivity() {
    private val scope = MainScope()
    private lateinit var session: ListeningSession

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        session = ListeningSession(this, scope, onExit = ::finish)
        setContent {
            AsbTheme {
                ListeningScreen(session, onBack = ::finish)
            }
        }
    }

    // Back from another app: say again what to write.
    override fun onRestart() {
        super.onRestart()
        session.resume()
    }

    override fun onStop() {
        session.pause()
        super.onStop()
    }

    override fun onDestroy() {
        session.shutdown()
        scope.cancel()
        super.onDestroy()
    }
}

/**
 * Plays one listening game: turns touches into cells as the keyboard does, hands them to the
 * [ListeningGame], and says what happened. Its state is read by [ListeningScreen].
 */
private class ListeningSession(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onExit: () -> Unit,
) : BrailleInputView.Listener {
    /** Follows the keyboard's "Turkish characters" setting: a change starts a new game. */
    private var includeTurkish = KeyboardSettings().turkishLetters
    private var table: BrailleTable = Practice.table(includeTurkish)
    private var game = ListeningGame.new(table)

    var index by mutableIntStateOf(0)
        private set
    var score by mutableIntStateOf(0)
        private set
    val finished: Boolean get() = index >= Listening.LENGTH

    /**
     * The braille surface's part of the screen's height, as the keyboard's "Full screen keyboard"
     * setting makes it: 1 for the whole screen. Null until the settings are read.
     */
    var heightFraction by mutableStateOf<Float?>(null)
        private set

    /** What to write now, or the score once the game is over, shown for a sighted helper. */
    var prompt by mutableStateOf("")
        private set

    /** The result of the last answer, or a reminder of the swipes, shown under [prompt]. */
    var message by mutableStateOf("")
        private set

    var view: BrailleInputView? = null
        set(value) {
            field = value
            value?.errorTolerance = settings.errorTolerance
        }

    private val haptics = Haptics(context)
    private val recognizer = CellRecognizer()
    private var settings = KeyboardSettings()
    private var commitJob: Job? = null

    /** Waits for the second cell of a two-cell symbol; when none comes, the first is the answer. */
    private var waitJob: Job? = null
    private var waiting = false
    private var started = false

    // The game speaks the phone's language when it is Turkish, English otherwise, like the screens.
    private val speaker = Speaker(context, onReady = {
        // Give TalkBack a moment to read the screen's title first.
        scope.launch {
            delay(START_DELAY_MILLIS)
            start()
        }
    }).apply {
        setLanguage(if (Practice.turkishByDefault(deviceLocale())) Locale.forLanguageTag("tr-TR") else Locale.US)
    }

    init {
        // Shown at once, before the voice is ready, and even if the phone has no voice at all.
        message = speaker.phrase(R.string.listen_hint)
        refresh()
        // The player's own typing delay, error tolerance and vibration, as on the keyboard.
        scope.launch {
            SettingsRepository(context).settings.collect {
                settings = it
                haptics.enabled = it.vibration
                view?.errorTolerance = it.errorTolerance
                heightFraction = it.heightFraction
                if (it.turkishLetters != includeTurkish) setTurkish(it.turkishLetters)
            }
        }
    }

    private fun start() {
        started = true
        say(listOf(speaker.phrase(R.string.listen_intro)), thenPrompt = true, shown = speaker.phrase(R.string.listen_hint))
    }

    private fun setTurkish(on: Boolean) {
        includeTurkish = on
        table = Practice.table(on)
        game = ListeningGame.new(table)
        newGame()
    }

    fun restart() {
        game.restart(Listening.questions(table))
        newGame()
    }

    private fun newGame() {
        discardCell()
        refresh()
        message = speaker.phrase(R.string.listen_hint)
        if (started) say(emptyList(), thenPrompt = true)
    }

    fun resume() {
        if (started) say(emptyList(), thenPrompt = true)
    }

    fun pause() {
        discardCell()
        game.cancel()
        speaker.stop()
    }

    fun shutdown() {
        speaker.shutdown()
    }

    // region Touches, as in the keyboard service

    override fun onFingerDown() {
        commitJob?.cancel()
        // A touch may be the second cell: do not answer with the first one meanwhile.
        waitJob?.cancel()
    }

    override fun onDotTouched(touch: Touch) {
        if (finished) return
        recognizer.add(touch)
        haptics.play(Haptics.Kind.TAP)
        view?.raisedDots = recognizer.resolve()
    }

    override fun onAllFingersUp() {
        if (recognizer.isEmpty) {
            // The touch was a swipe or nothing: go on waiting for the second cell.
            if (waiting) startWaiting()
            return
        }
        commitJob = scope.launch {
            delay(settings.typingDelayMillis)
            commitCell()
        }
    }

    private fun commitCell() {
        commitJob?.cancel()
        commitJob = null
        if (recognizer.isEmpty) return
        val cell = recognizer.resolve()
        recognizer.clear()
        view?.raisedDots = Cell.EMPTY
        if (finished) return
        handle(game.onCell(cell), cell)
    }

    private fun discardCell() {
        commitJob?.cancel()
        commitJob = null
        waitJob?.cancel()
        waiting = false
        recognizer.clear()
        view?.raisedDots = Cell.EMPTY
    }

    private fun startWaiting() {
        waitJob?.cancel()
        waitJob = scope.launch {
            delay(SECOND_CELL_WAIT_MILLIS)
            waiting = false
            game.finishWaiting()?.let { handle(it, cell = null) }
        }
    }

    // endregion

    // region Swipes: up to hear it again, right to skip, left to cancel, down to leave

    override fun onSwipe(direction: Swipe) {
        when (direction) {
            Swipe.UP -> if (finished) restart() else say(emptyList(), thenPrompt = true)
            Swipe.RIGHT -> skip()
            Swipe.LEFT -> cancel()
            // As the keyboard closes with a swipe down, the game is left with one.
            Swipe.DOWN -> {
                discardCell()
                onExit()
            }
        }
    }

    override fun onTwoFingerSwipe(direction: Swipe) = Unit

    /** The keyboard's options shortcut: here it says the instructions again. */
    override fun onLongHold() {
        discardCell()
        say(listOf(speaker.phrase(R.string.listen_intro)), thenPrompt = true, shown = speaker.phrase(R.string.listen_hint))
    }

    override fun onMicTapped() = Unit

    private fun skip() {
        discardCell()
        val char = game.skip() ?: return
        refresh()
        haptics.play(Haptics.Kind.COMMIT)
        say(listOf(speaker.phrase(R.string.listen_skipped), answer(char)), thenPrompt = true)
    }

    private fun cancel() {
        val had = !recognizer.isEmpty or game.cancel()
        discardCell()
        if (!had) return
        haptics.play(Haptics.Kind.COMMIT)
        say(listOf(speaker.phrase(R.string.speak_cancelled)), thenPrompt = false)
    }

    // endregion

    /** [cell] is the cell just written, or null when the wait for a second cell ran out. */
    private fun handle(step: Step, cell: Cell?) {
        waiting = false
        when (step) {
            is Step.Partial -> {
                haptics.play(Haptics.Kind.MODE)
                val parts = step.outputs.mapNotNull { output ->
                    when (output) {
                        is Output.Mode -> speaker.phrase(ModeNames.of(output.change))
                        is Output.Prefix -> speaker.phrase(R.string.speak_dots, output.cell.dots.joinToString(" "))
                        // Dot 3 is the apostrophe or the start of the quotation mark: only its dots are said.
                        is Output.Compose -> cell?.let { speaker.phrase(R.string.speak_dots, it.dots.joinToString(" ")) }
                        else -> null
                    }
                }
                if (parts.isNotEmpty()) say(parts, thenPrompt = false)
                if (step.waiting) {
                    waiting = true
                    startWaiting()
                }
            }

            is Step.Correct -> {
                haptics.play(Haptics.Kind.COMMIT)
                refresh()
                say(listOf(speaker.phrase(R.string.practice_correct)), thenPrompt = true)
            }

            is Step.Wrong -> {
                haptics.play(Haptics.Kind.ERROR)
                val wrote = if (step.typed != null) {
                    speaker.template(R.string.listen_wrote, speaker.describe(step.typed))
                } else {
                    speaker.template(R.string.listen_not_character, cellsText(step.cells))
                }
                say(
                    listOf(speaker.phrase(R.string.practice_wrong), wrote, answer(step.expected), speaker.phrase(R.string.listen_try_again)),
                    thenPrompt = false,
                )
            }
        }
    }

    /** What to write now, or the final score once the game is over. */
    private fun next(): CharSequence {
        val char = game.current ?: return speaker.phrase(R.string.listen_final, game.score, Listening.LENGTH)
        return speaker.template(R.string.listen_prompt, speaker.describe(char.toString()))
    }

    /** "b is dots 1 2", "2 is dots 3 4 5 6, then dots 1 2". */
    private fun answer(char: Char): CharSequence =
        speaker.template(R.string.listen_answer, speaker.describe(char.toString()), cellsText(Listening.cells(table, char)))

    private fun cellsText(cells: List<Cell>): String =
        cells.map { speaker.phrase(R.string.learn_dots, it.dots.joinToString(" ")) }
            .reduce { first, second -> speaker.phrase(R.string.listen_then, first, second) }

    /**
     * Says [feedback], then what to write now when [thenPrompt], cutting off what was being said.
     * The feedback is shown under the prompt, or [shown] instead when given.
     */
    private fun say(feedback: List<CharSequence>, thenPrompt: Boolean, shown: String? = null) {
        speaker.newAction()
        feedback.forEach(speaker::say)
        if (thenPrompt) speaker.say(next())
        message = when {
            shown != null -> shown
            // Once the game is over, the final score and how to play again stay on screen.
            thenPrompt && game.current == null -> (feedback + next()).joinToString(" ")
            feedback.isNotEmpty() -> feedback.joinToString(" ")
            else -> message
        }
    }

    private fun refresh() {
        index = game.index
        score = game.score
        prompt = if (game.current == null) {
            speaker.phrase(R.string.practice_final, game.score, Listening.LENGTH)
        } else {
            next().toString()
        }
    }

    private companion object {
        const val START_DELAY_MILLIS = 1_000L
        const val SECOND_CELL_WAIT_MILLIS = 3_000L

        fun deviceLocale(): Locale = Resources.getSystem().configuration.locales[0]
    }
}

@Composable
private fun ListeningScreen(session: ListeningSession, onBack: () -> Unit) {
    // Until the settings are read, the size of the braille surface is not known.
    val heightFraction = session.heightFraction ?: return
    // A surface, for the text's colour on the background.
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val cutout = WindowInsets.displayCutout
            if (heightFraction >= 1f) {
                // As the full screen keyboard: the braille surface covers the screen, and the game's
                // text is written over its top. The text takes no touches and is hidden from TalkBack,
                // so every touch is a dot; the game says it all aloud anyway. The top row's rings
                // move down below the text.
                var surfaceTop by remember { mutableFloatStateOf(0f) }
                var textBottom by remember { mutableFloatStateOf(0f) }
                BrailleSurface(
                    session,
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars.union(cutout))
                        .onGloballyPositioned { surfaceTop = it.positionInRoot().y },
                    labelInsetTop = (textBottom - surfaceTop).roundToInt().coerceAtLeast(0),
                )
                GameText(
                    session,
                    compact = true,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .onGloballyPositioned { textBottom = it.boundsInRoot().bottom }
                        .background(Color.Black.copy(alpha = 0.85f))
                        .windowInsetsPadding(
                            WindowInsets.statusBars.union(cutout).only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .clearAndSetSemantics {},
                )
            } else {
                // As the keyboard when it is not full screen: the same height at the bottom, worked out
                // as the keyboard does, and the text above it, where the surface does not cover it.
                val bottomBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val surfaceHeight = max(maxHeight * heightFraction, BrailleInputView.MIN_HEIGHT_DP.dp + bottomBar)
                    .coerceAtMost(maxHeight)
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = surfaceHeight)
                        .windowInsetsPadding(
                            WindowInsets.statusBars.union(cutout).only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                        ),
                ) {
                    TitleBar(stringResource(R.string.listen_title), onBack)
                    GameText(
                        session,
                        compact = false,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                }
                BrailleSurface(
                    session,
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(surfaceHeight)
                        .windowInsetsPadding(
                            WindowInsets.systemBars.union(cutout).only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                        ),
                )
            }
        }
    }
}

/** The question and score, what to write, and the result of the last answer. */
@Composable
private fun GameText(session: ListeningSession, compact: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 12.dp)) {
        if (!session.finished) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    stringResource(R.string.practice_round, session.index + 1, Listening.LENGTH),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(R.string.practice_score, session.score), style = MaterialTheme.typography.titleMedium)
            }
        }
        // Not live regions: the game says it all aloud itself.
        Text(
            text = session.prompt,
            style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = if (compact) 1 else 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = session.message,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (compact) 2 else 6,
            overflow = TextOverflow.Ellipsis,
        )
        // Over the full screen surface nothing may take touches: there, swipe up plays again.
        if (session.finished && !compact) {
            Button(onClick = session::restart, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.practice_play_again))
            }
        }
    }
}

/** The braille surface: the keyboard's own view, without the microphone button. */
@Composable
private fun BrailleSurface(session: ListeningSession, modifier: Modifier, labelInsetTop: Int = 0) {
    AndroidView(
        factory = { context ->
            BrailleInputView(context).apply {
                // The screen keeps it clear of the system bars, and gives it its height.
                fitsSystemBars = false
                micVisible = false
                listener = session
                session.view = this
            }
        },
        modifier = modifier,
        update = { it.labelInsetTop = labelInsetTop },
    )
}
