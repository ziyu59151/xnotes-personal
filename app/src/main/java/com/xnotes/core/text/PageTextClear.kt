package com.xnotes.core.text

import com.xnotes.core.history.Command
import com.xnotes.core.history.CompositeCommand

/** Clear visible character slices without taking text on an unselected page of the same paragraph. */
fun clearPageText(flow: TextFlow, frame: FlowFrame, pages: Set<Int>): Command? {
    val ranges = frame.lines.filter { it.first in pages }
        .groupBy { it.first to it.second.paraIndex }.map { (key, placed) ->
            FlowRange(FlowPos(key.second, placed.minOf { it.second.startChar }), FlowPos(key.second, placed.maxOf { it.second.endChar }))
        }.sortedWith(compareByDescending<FlowRange> { it.start.para }.thenByDescending { it.start.offset })
    val edits = ranges.filterNot { it.collapsed }.mapNotNull { FlowEditor(flow).deleteRange(it).first }
    return when (edits.size) { 0 -> null; 1 -> edits[0]; else -> CompositeCommand(edits) }
}
