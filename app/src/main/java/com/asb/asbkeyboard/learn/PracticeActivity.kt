package com.asb.asbkeyboard.learn

import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.VerbatimTtsAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.asb.asbkeyboard.R
import com.asb.asbkeyboard.braille.BrailleTable
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.feedback.SymbolNames
import com.asb.asbkeyboard.settings.SettingsRepository
import com.asb.asbkeyboard.ui.AsbTheme
import com.asb.asbkeyboard.ui.TitleBar

/**
 * A small game for practising braille, opened from the setup screen. It has two modes:
 * read 10 short braille words and type them, or see a character and fill in its dots.
 * The characters and the rules come from [Practice].
 */
class PracticeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AsbTheme {
                PracticeScreen(onBack = ::finish)
            }
        }
    }
}

private enum class Mode(@StringRes val label: Int) {
    LETTER(R.string.practice_mode_letter),
    BRAILLE(R.string.practice_mode_braille),
}

@Composable
private fun PracticeScreen(onBack: () -> Unit) {
    var mode by rememberSaveable { mutableStateOf(Mode.LETTER) }
    // The Turkish letters follow the keyboard's "Turkish characters" setting. Until it is read,
    // there is no game yet, so a game is never started with the wrong letters.
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }
    val settings by repository.settings.collectAsStateWithLifecycle(initialValue = null)
    val includeTurkish = settings?.turkishLetters ?: return
    val table = Practice.table(includeTurkish)
    val pool = remember(table) { Practice.pool(table) }
    Scaffold { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            // On a tall screen the whole game fits without scrolling: the dots and cells take the
            // room that is left. A short one, such as a phone on its side, has no room for that:
            // there the game scrolls, and the cells and dots keep a size of their own. Measured
            // without the keyboard, so opening it does not change the layout.
            val compact = maxHeight < COMPACT_HEIGHT
            val scroll = rememberScrollState()
            // The keyboard pushes the screen up, so the answer field stays in view.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
            ) {
                TitleBar(stringResource(R.string.practice_title), onBack)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .then(if (compact) Modifier.scrollBar(scroll).verticalScroll(scroll) else Modifier)
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // While an answer is typed, the keyboard leaves little room: the cells matter then, not these.
                    if (!keyboardOpen()) {
                        ModeChooser(mode, onModeChange = { mode = it })
                    }
                    // Another mode, or the Turkish characters setting changed, starts a new game.
                    key(mode, includeTurkish) {
                        when (mode) {
                            Mode.LETTER -> LetterGame(table, compact)
                            Mode.BRAILLE -> BrailleGame(pool, compact)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Below this height, without the keyboard, the game does not fit on the screen and scrolls
 * instead. Every phone is taller than this upright, and shorter on its side.
 */
private val COMPACT_HEIGHT = 560.dp

/** The height of the dots in a game that scrolls: three rows of 64 dp dots and the gaps between them. */
private val COMPACT_DOTS = 216.dp

@Composable
private fun ModeChooser(mode: Mode, onModeChange: (Mode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val modes = Mode.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, choice ->
            SegmentedButton(
                selected = choice == mode,
                onClick = { onModeChange(choice) },
                shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                // Yellow on black like the rest of the app, rather than the theme's default container colors.
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.primary,
                    activeContentColor = colors.onPrimary,
                    activeBorderColor = colors.primary,
                    inactiveContainerColor = colors.surface,
                    inactiveContentColor = colors.onSurface,
                    inactiveBorderColor = colors.primary,
                ),
            ) {
                Text(stringResource(choice.label))
            }
        }
    }
}

/**
 * A thin bar beside a scrolling area while not all of it fits, so it is clear there is more to
 * scroll to. It is drawn in the screen margin to the right of the area, clear of its content.
 */
@Composable
private fun Modifier.scrollBar(state: ScrollState): Modifier {
    val color = MaterialTheme.colorScheme.primary
    return drawWithContent {
        drawContent()
        if (state.maxValue == 0 || state.maxValue == Int.MAX_VALUE) return@drawWithContent
        val width = 4.dp.toPx()
        val length = size.height * size.height / (size.height + state.maxValue)
        val top = (size.height - length) * state.value / state.maxValue
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width + 8.dp.toPx(), top),
            size = Size(width, length),
            cornerRadius = CornerRadius(width / 2),
        )
    }
}

/** Whether the system keyboard is on screen. */
@Composable
private fun keyboardOpen(): Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0

private fun newQuestions(pool: Map<Char, Cell>): String = Practice.questions(pool).joinToString("")

private fun newSeries(table: BrailleTable): String = Practice.encode(Practice.series(table))

/** Guess the letter: a series of braille words, typed in one field. [compact]: the screen scrolls. */
@Composable
private fun ColumnScope.LetterGame(table: BrailleTable, compact: Boolean) {
    val keyboard = LocalSoftwareKeyboardController.current
    // Kept as text so it survives rotation.
    var series by rememberSaveable { mutableStateOf(newSeries(table)) }
    var typed by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    val words = remember(series) { Practice.decode(table, series) }
    val answers = Practice.typedWords(words, typed)
    val results = Practice.checkTyped(words, typed)

    fun check() {
        if (typed.isBlank()) return
        checked = true
        keyboard?.hide()
    }

    // Once checked, the results under the words take the room of the instructions.
    if (!keyboardOpen() && !checked) {
        Text(
            stringResource(R.string.practice_letter_intro, Practice.LENGTH),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    // The words take the room that is left. When they do not all fit, as with the results under
    // them or while the system keyboard is open, they scroll inside their own area. On a screen
    // that scrolls as a whole, they take the room they need.
    val scroll = rememberScrollState()
    Box(
        modifier = if (compact) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .scrollBar(scroll)
                .verticalScroll(scroll)
        },
    ) {
        // Braille is written left to right in every language, so the series is never mirrored.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            // Words stand well apart, so the space between them is clear.
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                words.forEachIndexed { index, word ->
                    SeriesWord(
                        number = index + 1,
                        word = word,
                        typed = answers[index],
                        checked = checked,
                    )
                }
            }
        }
    }
    OutlinedTextField(
        value = typed,
        onValueChange = { typed = it },
        readOnly = checked,
        singleLine = true,
        label = { Text(stringResource(R.string.practice_answer_hint)) },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { check() }),
        modifier = Modifier.fillMaxWidth(),
    )
    val summary = if (checked) stringResource(R.string.practice_series_score, results.count { it }, Practice.LENGTH) else ""
    Announcement(AnnotatedString(summary), Modifier.height(40.dp)) {
        Text(summary, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
    }
    // One button that changes its job, so TalkBack focus stays on it.
    if (!checked) {
        Button(onClick = { check() }, enabled = typed.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.practice_check))
        }
    } else {
        Button(
            onClick = {
                series = newSeries(table)
                typed = ""
                checked = false
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.practice_new_series))
        }
    }
}

/** One word of the series; once checked, what was typed for it, and the right text if that was wrong. */
@Composable
private fun SeriesWord(number: Int, word: Practice.Word, typed: String, checked: Boolean) {
    val resources = LocalResources.current
    val colors = MaterialTheme.colorScheme
    val correct = typed == word.text
    val description = buildAnnotatedString {
        append(resources.getString(R.string.practice_word, number))
        word.cells.forEach { cell ->
            append(", ")
            append(resources.dots(cell))
        }
        if (checked) {
            append(", ")
            if (typed.isEmpty()) {
                append(resources.getString(R.string.practice_not_typed))
            } else {
                append(resources.withText(R.string.practice_typed, typed))
            }
            append(", ")
            if (correct) {
                append(resources.getString(R.string.practice_correct))
            } else {
                append(resources.getString(R.string.practice_wrong))
                append(", ")
                append(resources.withText(R.string.practice_it_is, word.text))
            }
        }
    }
    Column(
        modifier = Modifier.clearAndSetSemantics { text = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // The cells of one word close together, as on paper. A little smaller than in the chart,
        // so that a series of words, with their indicators, fits on a phone screen.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            word.cells.forEach { BrailleCell(it, Modifier.size(width = 32.dp, height = 48.dp)) }
        }
        if (checked) {
            Text(
                text = if (correct) "$typed ✓" else listOf(typed, "✗").filter { it.isNotEmpty() }.joinToString(" "),
                style = MaterialTheme.typography.titleMedium,
                color = if (correct) colors.primary else colors.error,
            )
            if (!correct) {
                // The right text, on yellow.
                Text(
                    text = word.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onPrimary,
                    modifier = Modifier
                        .background(colors.primary, MaterialTheme.shapes.small)
                        .padding(horizontal = 8.dp),
                )
            }
        }
    }
}

/** Guess the braille: one character at a time, answered by filling in the dots of a cell. [compact]: the screen scrolls. */
@Composable
private fun ColumnScope.BrailleGame(pool: Map<Char, Cell>, compact: Boolean) {
    val resources = LocalResources.current
    val colors = MaterialTheme.colorScheme
    var questions by rememberSaveable { mutableStateOf(newQuestions(pool)) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var mask by rememberSaveable { mutableIntStateOf(0) }
    var sent by rememberSaveable { mutableStateOf(false) }
    // Null once every question is answered.
    val char = questions.getOrNull(index)
    val answer = char?.let(pool::getValue)
    val filled = Cell(mask)
    val correct = filled == answer
    // On a screen that scrolls, Next is pressed with the screen scrolled down to it: bring the next
    // character and its dots back into view. Not the question the screen opens on.
    val questionInView = remember { BringIntoViewRequester() }
    val opened = remember { questions to index }
    LaunchedEffect(questions, index) {
        if (compact && char != null && (questions to index) != opened) questionInView.bringIntoView()
    }

    if (char != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.practice_round, index + 1, Practice.LENGTH), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.practice_score, score), style = MaterialTheme.typography.titleMedium)
        }
        Text(stringResource(R.string.practice_braille_intro), style = MaterialTheme.typography.bodyLarge)
        // The character beside its cell, as in the chart. The dots get all the height that is left,
        // or a height of their own on a screen that scrolls.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (compact) Modifier.height(COMPACT_DOTS) else Modifier.weight(1f))
                .bringIntoViewRequester(questionInView),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TargetCharacter(char, Modifier.weight(1f))
            DotPicker(
                cell = filled,
                enabled = !sent,
                onToggle = { dot -> mask = filled.toggle(dot).mask },
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight(),
            )
        }
    } else if (!compact) {
        Spacer(Modifier.weight(1f))
    }

    val shown = when {
        char == null -> stringResource(R.string.practice_final, score, Practice.LENGTH)
        !sent -> ""
        correct -> stringResource(R.string.practice_correct)
        else -> stringResource(R.string.practice_wrong)
    }
    val wrongAnswer = if (sent && !correct) answer else null
    val spoken = if (char != null && wrongAnswer != null) {
        buildAnnotatedString {
            append(shown)
            append(", ")
            append(resources.withText(R.string.practice_character_is, char.toString(), resources.dots(wrongAnswer)))
        }
    } else {
        AnnotatedString(shown)
    }
    // Always the same height, so the dots do not shrink when the result appears.
    Announcement(spoken, Modifier.height(72.dp)) {
        if (wrongAnswer != null) BrailleCell(wrongAnswer)
        Column {
            Text(
                text = shown,
                style = MaterialTheme.typography.headlineSmall,
                color = if (wrongAnswer != null) colors.error else colors.primary,
            )
            if (wrongAnswer != null) {
                Text(
                    text = stringResource(R.string.practice_correct_answer, resources.dots(wrongAnswer)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
    when {
        char == null -> Button(
            onClick = {
                questions = newQuestions(pool)
                index = 0
                score = 0
                mask = 0
                sent = false
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.practice_play_again))
        }
        !sent -> Button(
            onClick = {
                sent = true
                if (correct) score++
            },
            enabled = !filled.isEmpty,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.practice_send))
        }
        else -> Button(
            onClick = {
                index++
                mask = 0
                sent = false
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.practice_next))
        }
    }
}

/** The character to write, large; punctuation also by name. Read out when the next question comes. */
@Composable
private fun TargetCharacter(char: Char, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    val name = SymbolNames.of(char.toString())
    Column(
        modifier = modifier.clearAndSetSemantics {
            text = spoken(resources, char.toString())
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(char.toString(), style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
        if (name != null) {
            Text(
                text = stringResource(name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Six dots to touch, laid out as on paper: 1, 2, 3 down the left, 4, 5, 6 down the right.
 * They are as large as the space allows, so they are easy to hit on any screen.
 */
@Composable
private fun DotPicker(cell: Cell, enabled: Boolean, onToggle: (Int) -> Unit, modifier: Modifier = Modifier) {
    // Braille is written left to right in every language, so the cell is never mirrored.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
            val gap = 12.dp
            val size = minOf((maxHeight - gap * 2) / 3, (maxWidth - gap * 2) / 2, MAX_DOT).coerceAtLeast(MIN_DOT)
            Row(horizontalArrangement = Arrangement.spacedBy(gap * 2)) {
                for (column in 0..1) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        for (row in 0..2) {
                            val dot = column * 3 + row + 1
                            Dot(dot, size, raised = dot in cell, enabled = enabled, onToggle = { onToggle(dot) })
                        }
                    }
                }
            }
        }
    }
}

/** Dots never get smaller than a comfortable touch target, nor huge on tablets. */
private val MIN_DOT = 48.dp
private val MAX_DOT = 96.dp

/** One dot: a checkbox for TalkBack ("Dot 1, checked"), filled in yellow when raised. */
@Composable
private fun Dot(dot: Int, size: Dp, raised: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.practice_dot, dot)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (raised) colors.primary else Color.Transparent)
            .border(2.dp, if (raised) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.6f), CircleShape)
            .semantics { contentDescription = label }
            .toggleable(value = raised, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() }),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = dot.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = if (raised) colors.onPrimary else colors.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

/**
 * A result area that TalkBack reads out when it changes, so the result is heard without moving
 * focus away from the button. It stays in place while empty: a live region is only announced
 * when its text changes, not when it first appears.
 */
@Composable
private fun Announcement(spoken: AnnotatedString, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                if (spoken.isNotEmpty()) text = spoken
                liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

private fun Resources.dots(cell: Cell): String = getString(R.string.learn_dots, cell.dots.joinToString(" "))

/**
 * [text] as TalkBack should read it: a punctuation mark by name, anything else spelled out,
 * so "a" is not read as a word and "ABC" is read letter by letter.
 */
private fun spoken(resources: Resources, text: String): AnnotatedString = buildAnnotatedString {
    val name = SymbolNames.of(text)
    if (name != null) {
        append(resources.getString(name))
    } else {
        pushTtsAnnotation(VerbatimTtsAnnotation(text))
        append(text)
        pop()
    }
}

/** The string [id], with [text] as its first argument read as by [spoken], and [args] after it. */
private fun Resources.withText(@StringRes id: Int, text: String, vararg args: Any): AnnotatedString {
    val formatted = getString(id, CHARACTER_MARK, *args)
    val at = formatted.indexOf(CHARACTER_MARK)
    return buildAnnotatedString {
        append(formatted.substring(0, at))
        append(spoken(this@withText, text))
        append(formatted.substring(at + CHARACTER_MARK.length))
    }
}

/** Stands in for the text while a string is formatted; it never appears in the strings themselves. */
private const val CHARACTER_MARK = "￼"
