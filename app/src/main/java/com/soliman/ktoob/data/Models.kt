package com.soliman.ktoob.data

/** A heading plus its body paragraphs inside one summary. */
data class SummarySection(
    val heading: String,
    val paragraphs: List<String>,
)

/**
 * One book summary.
 *
 * [audioAsset] is the name of a file in res/raw (for example "cant_hurt_me").
 * When it is null the summary has no recording yet: the app shows the reading
 * experience and the player shows a quiet "no recording" state.
 */
data class Book(
    val id: String,
    val title: String,
    val originalTitle: String,
    val author: String,
    val category: String,
    val tagline: String,
    val sections: List<SummarySection>,
    val colorStart: Long,
    val colorEnd: Long,
    val audioAsset: String? = null,
    val audioDurationMs: Long = 0L,
    val featured: Boolean = false,
) {
    val words: Int
        get() = sections.sumOf { s -> s.paragraphs.sumOf { it.split(" ").size } }

    val readingMinutes: Int
        get() = (words / 180).coerceAtLeast(1)

    val plainText: String
        get() = sections.joinToString("\n\n") { s ->
            s.heading + "\n\n" + s.paragraphs.joinToString("\n\n")
        }
}

data class Category(val name: String, val count: Int)
