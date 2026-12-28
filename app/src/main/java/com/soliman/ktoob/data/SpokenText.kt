package com.soliman.ktoob.data

/**
 * The sentences of a paragraph, as ranges over the paragraph itself, in the order they are
 * read. The recorder splits a section with the same rule, so index 3 here is the sentence
 * whose start time is at index 3 of [SummarySection.sentenceStarts].
 *
 * A sentence ends at one of these marks, and the mark stays with its sentence so the
 * highlighted piece reads like the sentence he sees.
 */
fun sentenceRanges(paragraph: String): List<IntRange> {
    val enders = charArrayOf('.', '!', '?', '؟', '…', ':', '؛', ';')
    val out = ArrayList<IntRange>()
    var start = -1
    for (i in paragraph.indices) {
        val ch = paragraph[i]
        if (start < 0 && !ch.isWhitespace()) start = i
        if (start < 0) continue
        val ends = ch in enders || ch == '\n'
        if (!ends) continue
        var end = i
        // Keep a run of closing marks and the quote after them with the sentence.
        while (end + 1 < paragraph.length && (paragraph[end + 1] in enders || paragraph[end + 1] == '"' || paragraph[end + 1] == '»')) end++
        out.add(start..end)
        start = -1
    }
    if (start >= 0) out.add(start..paragraph.length - 1)
    return out
}

/** Every sentence of a section, paragraph after paragraph, matching [sentenceRanges]. */
fun sectionSentenceRanges(paragraphs: List<String>): List<Pair<Int, IntRange>> {
    val out = ArrayList<Pair<Int, IntRange>>()
    paragraphs.forEachIndexed { index, paragraph ->
        sentenceRanges(paragraph).forEach { out.add(index to it) }
    }
    return out
}

/**
 * Which sentence of the section is being read at [positionMs], or null when the section has
 * no timing map or the position is before the first sentence.
 */
fun spokenSentenceIndex(starts: List<Long>, positionMs: Long): Int? {
    if (starts.isEmpty()) return null
    var found: Int? = null
    starts.forEachIndexed { index, start -> if (positionMs >= start) found = index }
    return found
}
