package com.asb.asbkeyboard.learn

import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.VerbatimTtsAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.asb.asbkeyboard.R
import com.asb.asbkeyboard.braille.BrailleTables
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.Indicators
import com.asb.asbkeyboard.feedback.SymbolNames
import com.asb.asbkeyboard.ui.AsbTheme

/**
 * A chart of the braille characters the keyboard knows, for learning them. It is built from
 * [BrailleTables], so it always shows what the keyboard types. Each card is one TalkBack item,
 * for example "d, dots 1 4 5".
 */
class LearnActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AsbTheme {
                LearnScreen(onBack = ::finish)
            }
        }
    }
}

/** One card: the cells to type, in order, and what they give. */
private class Entry(
    val cells: List<Cell>,
    /** Shown on the card: the character itself, or an indicator's name. */
    val shown: String,
    /** True when [shown] is a character, drawn large. */
    val isCharacter: Boolean,
    /** What TalkBack reads: symbols by name, letters spelled, then the dots. */
    val description: AnnotatedString,
)

private class Section(val title: String, val note: String?, val entries: List<Entry>)

private fun chart(res: Resources): List<Section> {
    fun dots(cell: Cell) = res.getString(R.string.learn_dots, cell.dots.joinToString(" "))

    fun entry(cells: List<Cell>, shown: String, isCharacter: Boolean, name: String?): Entry {
        val typed = cells.map(::dots).reduce { first, next -> res.getString(R.string.learn_then, first, next) }
        val description = buildAnnotatedString {
            if (name != null) {
                append(name)
            } else {
                // Spelled, so "a" is read as the letter and not as a word.
                pushTtsAnnotation(VerbatimTtsAnnotation(shown))
                append(shown)
                pop()
            }
            append(", ")
            append(typed)
        }
        return Entry(cells, shown, isCharacter, description)
    }

    fun character(cells: List<Cell>, char: Char): Entry {
        val text = char.toString()
        return entry(cells, text, isCharacter = true, name = SymbolNames.of(text)?.let(res::getString))
    }

    fun characters(table: Map<Cell, Char>) = table.map { (cell, char) -> character(listOf(cell), char) }

    fun indicator(cell: Cell, @StringRes name: Int): Entry {
        val text = res.getString(name)
        return entry(listOf(cell), text, isCharacter = false, name = text)
    }

    val english = BrailleTables.ENGLISH
    val turkish = BrailleTables.TURKISH
    return listOf(
        Section(res.getString(R.string.learn_letters), null, characters(english.letters)),
        Section(
            res.getString(R.string.learn_turkish_letters),
            res.getString(R.string.learn_turkish_letters_note),
            characters(turkish.letters - english.letters.keys),
        ),
        Section(
            res.getString(R.string.learn_indicators),
            res.getString(R.string.learn_indicators_note),
            listOf(
                indicator(Indicators.CAPITAL, R.string.learn_indicator_capital),
                indicator(Indicators.NUMBER, R.string.learn_indicator_number),
                indicator(Indicators.LETTER, R.string.learn_indicator_letter),
                indicator(Indicators.OPTIONS, R.string.learn_indicator_options),
            ),
        ),
        Section(res.getString(R.string.learn_numbers), res.getString(R.string.learn_numbers_note), characters(english.digits)),
        Section(res.getString(R.string.learn_punctuation), null, characters(english.punctuation)),
        Section(
            res.getString(R.string.learn_two_cell),
            res.getString(R.string.learn_two_cell_note),
            english.prefixed.flatMap { (prefix, seconds) ->
                seconds.map { (second, char) -> character(listOf(prefix, second), char) }
            },
        ),
    )
}

@Composable
private fun LearnScreen(onBack: () -> Unit) {
    val resources = LocalResources.current
    val sections = remember(resources) { chart(resources) }
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 20.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.learn_back),
                    )
                }
                Text(
                    text = stringResource(R.string.learn_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .semantics { heading() },
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(stringResource(R.string.learn_intro), style = MaterialTheme.typography.bodyLarge)
                }
                for (section in sections) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(section)
                    }
                    items(section.entries, span = { GridItemSpan(minOf(it.cells.size, maxLineSpan)) }) {
                        EntryCard(it)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(section: Section) {
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = section.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        if (section.note != null) {
            Text(section.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EntryCard(entry: Entry) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { text = entry.description },
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.heightIn(min = 40.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = entry.shown,
                    style = if (entry.isCharacter) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            // Braille is written left to right in every language, so the cells are never mirrored.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    for (cell in entry.cells) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BrailleCell(cell)
                            Text(
                                text = cell.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Draws a cell as on paper: dots 1, 2, 3 down the left, 4, 5, 6 down the right; raised dots filled. */
@Composable
private fun BrailleCell(cell: Cell) {
    val raised = MaterialTheme.colorScheme.primary
    val flat = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    Canvas(Modifier.size(width = 40.dp, height = 60.dp)) {
        val radius = size.width / 5f
        val outline = Stroke(width = 1.5.dp.toPx())
        for (dot in 1..6) {
            val column = (dot - 1) / 3
            val row = (dot - 1) % 3
            val center = Offset(size.width * (2 * column + 1) / 4f, size.height * (2 * row + 1) / 6f)
            if (dot in cell) {
                drawCircle(raised, radius, center)
            } else {
                drawCircle(flat, radius - outline.width / 2, center, style = outline)
            }
        }
    }
}
