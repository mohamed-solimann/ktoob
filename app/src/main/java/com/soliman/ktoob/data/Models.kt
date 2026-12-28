package com.soliman.ktoob.data

/** A heading plus its body paragraphs inside one summary. */
data class SummarySection(
    val heading: String,
    val paragraphs: List<String>,
)

/**
 * One book summary.
 *
 * [audioAsset] is the name of a file in res/raw (for example "cant_hurt_me") and
 * [audioUrls] are recordings hosted on Cloudinary, uploaded from the dashboard.
 * When both are empty the summary has no recording yet: the app shows the reading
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
    /** Cover artwork uploaded from the dashboard; null means the app draws its own plate. */
    val coverUrl: String? = null,
    /**
     * A separate wide picture for the banner cards at the top of the home screen, made for
     * that shape. Null means the banner falls back to [coverUrl].
     */
    val cardImageUrl: String? = null,
    /** Author portrait uploaded from the dashboard; null means the initial letter avatar. */
    val authorPhotoUrl: String? = null,
    /**
     * The lines of the «مناسب ل» card on the book page, written in the dashboard. Empty
     * means the app writes them itself from the category, the tagline and the reading time.
     */
    val suitableFor: List<String> = emptyList(),
    /** Recordings uploaded from the dashboard, one per section that has one. */
    val audioUrls: List<String> = emptyList(),
    /** Headings for [audioUrls], in the same order. */
    val audioTitles: List<String> = emptyList(),
    /** How long each section's recording is, in the same order as [sections]. */
    val audioDurationsMs: List<Long> = emptyList(),
) {
    val hasAudio: Boolean
        get() = audioUrls.isNotEmpty() || audioAsset != null

    val words: Int
        get() = sections.sumOf { s -> s.paragraphs.sumOf { it.split(" ").size } }

    val readingMinutes: Int
        get() = (words / 180).coerceAtLeast(1)

    /**
     * The real length of the whole book as a recording, or null when the book is not
     * recorded all the way through. The cards show this instead of the reading estimate,
     * because it is what listening to the book actually takes.
     */
    val listeningMs: Long?
        get() {
            if (sections.isEmpty() || audioDurationsMs.size != sections.size) return null
            if (audioDurationsMs.any { it <= 0L }) return null
            return audioDurationsMs.sum()
        }

    val plainText: String
        get() = sections.joinToString("\n\n") { s ->
            s.heading + "\n\n" + s.paragraphs.joinToString("\n\n")
        }
}

/**
 * The card picture the dashboard uploaded may carry a Cloudinary crop transform, which
 * cuts the top and bottom of a tall picture. The banner wants the whole picture, so ask
 * for a fit version of the same file instead. Already-saved books get the same fix
 * without being re-uploaded, because this runs on the URL the library returns.
 */
fun fitCardImage(url: String?): String? {
    if (url.isNullOrBlank()) return null
    if (!url.contains("cloudinary.com")) return url
    val marker = "/upload/"
    val at = url.indexOf(marker)
    if (at < 0) return url
    val rest = url.substring(at + marker.length)
    val slash = rest.indexOf('/')
    if (slash < 0) return url
    return url.substring(0, at + marker.length) + "c_fit,w_1080,h_647,q_auto,f_auto" + rest.substring(slash)
}

/**
 * A marked passage. Stored per book, keyed by section and paragraph, so it comes
 * back when the book is reopened and survives a restart.
 */
data class Highlight(
    val section: Int,
    val paragraph: Int,
    val color: String,
    val note: String? = null,
    val at: Long = 0L,
    /** Character range inside the paragraph. -1 means the whole paragraph. */
    val start: Int = -1,
    val end: Int = -1,
) {
    val isWholeParagraph: Boolean get() = start < 0 || end <= start
}

data class Category(val name: String, val count: Int)

/**
 * The mark a hold landed on. A character range wins over a paragraph-wide mark, and
 * the test is against the saved range itself, so a phrase in the middle of a line or
 * one that wraps to the next line answers the same way.
 */
fun List<Highlight>.markAt(offset: Int): Highlight? {
    val ranged = firstOrNull { !it.isWholeParagraph && offset >= it.start && offset < it.end }
    return ranged ?: firstOrNull { it.isWholeParagraph }
}

/** One episode of a podcast. A podcast can have one episode or many. */
data class Episode(
    val id: String,
    val title: String,
    val audioUrl: String,
    val durationMs: Long = 0L,
)

/**
 * A podcast the dashboard publishes. [episodes] is never empty for a podcast that
 * should appear: a single-episode podcast is just a list of one, and the home card
 * plays it straight away instead of opening a list.
 */
data class Podcast(
    val id: String,
    val title: String,
    val description: String,
    val coverUrl: String?,
    val colorStart: Long,
    val colorEnd: Long,
    val episodes: List<Episode>,
) {
    val singleEpisode: Boolean get() = episodes.size == 1
}

/**
 * How one row of podcasts draws its cards. [POSTER] is the tall card with the show
 * name on the artwork and the details underneath; [COMPACT] is the small card that
 * matches the book cards in the other rows. The dashboard picks one per row, so two
 * rows of podcasts can look different on the same home screen.
 */
enum class PodcastCardStyle {
    POSTER,
    COMPACT;

    companion object {
        fun of(raw: String?): PodcastCardStyle =
            if (raw?.trim()?.lowercase() == "compact") COMPACT else POSTER
    }
}

/** One row of podcasts on the home screen: a title, a card style, and the shows in it. */
data class PodcastSection(
    val id: String,
    val title: String,
    val style: PodcastCardStyle,
    val podcasts: List<Podcast>,
)

/**
 * The order the home screen draws its sections in. The dashboard writes this list;
 * an unknown or missing key falls back to [DEFAULT_HOME_SECTIONS], so an older or
 * half-written library can never leave the home screen empty.
 */
object HomeSections {
    const val FEATURED = "featured"
    const val CONTINUE = "continue"
    const val AUTHORS = "authors"
    const val CATEGORIES = "categories"
    const val PODCASTS = "podcasts"
    /** A category row, written as "category:<name>". */
    const val CATEGORY_PREFIX = "category:"

    val DEFAULT_HOME_SECTIONS = listOf(
        FEATURED,
        CONTINUE,
        PODCASTS,
        "${CATEGORY_PREFIX}تطوير ذات",
        "${CATEGORY_PREFIX}عادات",
        "${CATEGORY_PREFIX}إنتاجية",
        "${CATEGORY_PREFIX}علم نفس",
        "${CATEGORY_PREFIX}أعمال",
        AUTHORS,
        CATEGORIES,
    )
}

/** A length as minutes and seconds, like 15:48, for the listening time on the cards. */
fun formatLength(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(total / 60, total % 60)
}

/** The length line on a card: the real listening time, or the reading estimate. */
fun Book.lengthLabel(): String =
    listeningMs?.let { "استماع ${formatLength(it)}" } ?: "$readingMinutes دقيقة قراءة"

/** Just the length, for a place that already shows a headphone beside it. */
fun Book.lengthShort(): String =
    listeningMs?.let { formatLength(it) } ?: "$readingMinutes دقيقة"
