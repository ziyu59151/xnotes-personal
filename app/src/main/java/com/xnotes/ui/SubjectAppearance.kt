package com.xnotes.ui

/** The colours a subject's dot takes, by name in turn, as Notability's subjects wear them. */
internal val SUBJECT_DOTS = listOf(
    com.xnotes.core.model.Rgba(0xF2, 0x9E, 0x3B),
    com.xnotes.core.model.Rgba(0xE0, 0x5E, 0x5B),
    com.xnotes.core.model.Rgba(0x5E, 0xA5, 0x5C),
    com.xnotes.core.model.Rgba(0x4C, 0x8D, 0xD9),
    com.xnotes.core.model.Rgba(0x8E, 0x6F, 0xC9),
    com.xnotes.core.model.Rgba(0x3F, 0xA6, 0x9C),
)

internal fun subjectDot(name: String): com.xnotes.core.model.Rgba {
    val i = ((name.hashCode() % SUBJECT_DOTS.size) + SUBJECT_DOTS.size) % SUBJECT_DOTS.size
    return SUBJECT_DOTS[i]
}


internal fun subjectColor(entry: BrowseEntry) = entry.color ?: subjectDot(entry.name)
