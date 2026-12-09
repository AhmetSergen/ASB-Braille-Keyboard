package com.asb.asbkeyboard.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.asb.asbkeyboard.braille.Cell

/**
 * Draws a cell as on paper: dots 1, 2, 3 down the left, 4, 5, 6 down the right; raised dots filled.
 * Used by the chart ([LearnActivity]) and the practice game ([PracticeActivity]).
 */
@Composable
internal fun BrailleCell(cell: Cell, modifier: Modifier = Modifier.size(width = 40.dp, height = 60.dp)) {
    val raised = MaterialTheme.colorScheme.primary
    val flat = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    Canvas(modifier) {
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
