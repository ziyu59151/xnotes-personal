package com.xnotes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xnotes.R
import com.xnotes.core.model.Rgba
import com.xnotes.core.tools.ToolConversions
import com.xnotes.ui.theme.ColorMath
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * What a bar leads with, as GoodNotes does: the nib's three widths and the three colours in use,
 * both one tap away, rather than a row of five swatches and a width buried in a popup.
 *
 * A preset arms itself with one tap; tapping the one already armed opens the fine control behind
 * it, the pen's own popup for a width and the fifteen-preset palette for a colour.
 */

/** Thin, medium and thick, as fractions of a tool's range: what a hand reaches for without measuring. */
private val WIDTH_FRACTIONS = listOf(0.22f, 0.45f, 0.78f)

/** The widths a tool offers on the bar, snapped to the step its slider moves in. */
internal fun widthsFor(range: ClosedFloatingPointRange<Double>): List<Float> {
    val span = (range.endInclusive - range.start).toFloat()
    val step = ToolConversions.WIDTH_STEP.toFloat()
    return WIDTH_FRACTIONS.map { f -> snapToStep(range.start.toFloat() + span * f, step, range) }
}

/** Which of [widths] the nib is at, or the nearest when it sits between two. */
internal fun armedWidth(widths: List<Float>, width: Float, step: Float): Int =
    widths.indices.minByOrNull { abs(widths[it] - width) } ?: 0

@Composable
internal fun ToolbarWidthDots(
    width: Float,
    range: ClosedFloatingPointRange<Double>,
    onPick: (Float) -> Unit,
    onCustom: () -> Unit,
) {
    val widths = remember(range) { widthsFor(range) }
    val armed = armedWidth(widths, width, ToolConversions.WIDTH_STEP.toFloat())
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        widths.forEachIndexed { i, preset ->
            Tooltip(stringResource(R.string.caption_width)) {
                Box(
                    Modifier
                        .size(width = 34.dp, height = 30.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .then(
                            if (i == armed) {
                                Modifier.background(LocalPalette.current.accent.toComposeColor().copy(alpha = 0.16f))
                            } else {
                                Modifier
                            },
                        )
                        .clickable { if (i == armed) onCustom() else onPick(preset) },
                    contentAlignment = Alignment.Center,
                ) {
                    // A stroke of the width it stands for: three lines a hand can tell apart at a
                    // glance, where three circles read as colours.
                    Box(
                        Modifier
                            .size(width = 24.dp, height = strokeFor(preset, range))
                            .clip(RoundedCornerShape(percent = 50))
                            .background(LocalPalette.current.text.toComposeColor()),
                    )
                }
            }
        }
    }
}

/** The line a preset draws with, from a hairline to a marker's stroke. */
private fun strokeFor(width: Float, range: ClosedFloatingPointRange<Double>): androidx.compose.ui.unit.Dp {
    val span = (range.endInclusive - range.start).coerceAtLeast(1.0).toFloat()
    val t = ((width - range.start.toFloat()) / span).coerceIn(0f, 1f)
    return (2f + 9f * t).dp
}

/** The width tool's own popup: the fine slider behind its three lines, as the colour tool has its palette. */
@Composable
internal fun WidthPopup(
    width: Float,
    range: ClosedFloatingPointRange<Double>,
    onDismiss: () -> Unit,
    onWidth: (Float) -> Unit,
) {
    DropdownMenu(expanded = true, onDismissRequest = onDismiss, containerColor = panelColors().sheet) {
        Column(Modifier.width(240.dp).padding(horizontal = 14.dp, vertical = 6.dp)) {
            MenuSlider(
                stringResource(R.string.caption_width), width,
                range.start.toFloat()..range.endInclusive.toFloat(),
                step = ToolConversions.WIDTH_STEP.toFloat(),
            ) { onWidth(it) }
        }
    }
}

private fun snapToStep(value: Float, step: Float, range: ClosedFloatingPointRange<Double>): Float =
    ((value / step).roundToInt() * step).coerceIn(range.start.toFloat(), range.endInclusive.toFloat())

/** The palest tint, a mid tone and a deep shade of five hues: GoodNotes' fifteen, three rows of five. */
private val PALETTE_HUES = listOf(0.0, 32.0, 130.0, 210.0, 275.0)
private val PALETTE_SHADES = listOf(0.30 to 1.00, 0.72 to 0.98, 0.92 to 0.62)

/** Fifteen presets in three rows, and the full picker behind the line beneath them. */
@Composable
internal fun PalettePopup(onDismiss: () -> Unit, onPick: (Rgba) -> Unit) {
    var custom by remember { mutableStateOf(false) }
    DropdownMenu(expanded = true, onDismissRequest = onDismiss, containerColor = panelColors().sheet) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PALETTE_SHADES.forEach { (s, v) ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PALETTE_HUES.forEach { h ->
                        val color = ColorMath.hsvToRgb(h, s, v)
                        Box(
                            Modifier.size(32.dp).clip(CircleShape).clickable { onPick(color) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(26.dp).clip(CircleShape).background(color.toComposeColor()))
                        }
                    }
                }
            }
            Text(
                stringResource(R.string.colour_custom),
                color = LocalPalette.current.accent.toComposeColor(),
                modifier = Modifier.clickable { custom = true }.padding(vertical = 8.dp),
            )
        }
        if (custom) {
            ColorPickerPopup(initial = null, recents = emptyList(), onDismiss = { custom = false }) {
                onPick(it)
                custom = false
            }
        }
    }
}
