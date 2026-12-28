package com.soliman.ktoob.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Reads the library the dashboard publishes.
 *
 * Order of truth: the live JSON, then the last copy kept on disk, then the
 * bundled [SampleLibrary]. That way a book published from the dashboard shows up
 * on the next open, and the app is never empty when the network is down.
 */
class RemoteBookRepository(private val context: Context) {

    private val cacheFile = File(context.filesDir, "library.json")

    fun cached(): List<Book>? = runCatching {
        if (!cacheFile.exists()) null else parseLibraryJson(cacheFile.readText())
    }.getOrNull()?.takeIf { it.isNotEmpty() }

    /** The last copy kept on disk, as a full feed. */
    fun cachedFeed(): LibraryFeed? = runCatching {
        if (!cacheFile.exists()) null else feedOf(cacheFile.readText())
    }.getOrNull()?.takeIf { it.books.isNotEmpty() }

    /** The live document, as a full feed: books, podcasts and the home section order. */
    suspend fun fetchFeed(): LibraryFeed? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LIBRARY_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("accept", "application/json")
                setRequestProperty("cache-control", "no-cache")
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val feed = feedOf(text)
            if (feed.books.isEmpty()) {
                null
            } else {
                runCatching { cacheFile.writeText(text) }
                feed
            }
        }.getOrNull()
    }

    private fun feedOf(raw: String): LibraryFeed {
        val podcasts = parsePodcasts(raw)
        return LibraryFeed(
            books = parseLibraryJson(raw),
            podcasts = podcasts,
            homeSections = parseHomeSections(raw),
            podcastSections = parsePodcastSections(raw, podcasts),
        )
    }

    suspend fun fetch(): List<Book>? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LIBRARY_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("accept", "application/json")
                setRequestProperty("cache-control", "no-cache")
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val books = parseLibraryJson(text)
            if (books.isEmpty()) {
                null
            } else {
                runCatching { cacheFile.writeText(text) }
                books
            }
        }.getOrNull()
    }

    companion object {
        /** Published by the dashboard worker. */
        const val LIBRARY_URL = "https://ktoob.mohamed-solimann01.workers.dev/api/library"
    }
}

/**
 * Everything the dashboard publishes that the home screen needs: the books, the
 * podcasts, and the order of the home sections. They travel together because they
 * come from one JSON document.
 */
data class LibraryFeed(
    val books: List<Book>,
    val podcasts: List<Podcast> = emptyList(),
    val homeSections: List<String> = HomeSections.DEFAULT_HOME_SECTIONS,
    /** The rows of podcasts, each with the card style the dashboard picked for it. */
    val podcastSections: List<PodcastSection> = emptyList(),
)

/** Maps the dashboard's JSON to the models the screens use. */
internal fun parseLibraryJson(raw: String): List<Book> {
    val root = JSONObject(raw)
    val array = root.optJSONArray("books") ?: return emptyList()
    val out = ArrayList<Book>(array.length())
    for (i in 0 until array.length()) {
        val o = array.optJSONObject(i) ?: continue
        val id = o.optString("id")
        val title = o.optString("title")
        if (id.isBlank() || title.isBlank()) continue
        val sectionsJson = o.optJSONArray("sections")
        val sections = ArrayList<SummarySection>()
        val audioUrls = ArrayList<String>()
        val audioTitles = ArrayList<String>()
        if (sectionsJson != null) {
            for (j in 0 until sectionsJson.length()) {
                val s = sectionsJson.optJSONObject(j) ?: continue
                val heading = s.optString("heading").ifBlank { "القسم ${j + 1}" }
                val paragraphs = s.optString("text")
                    .split("\r\n\r\n", "\n\n", "\n")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                val starts = s.optJSONArray("sentenceStarts")?.let { arr ->
                    (0 until arr.length()).map { arr.optLong(it) }.filter { it >= 0L }
                } ?: emptyList()
                if (paragraphs.isNotEmpty()) sections.add(SummarySection(heading, paragraphs, starts))
                val audio = s.optString("audio")
                if (audio.startsWith("http")) {
                    audioUrls.add(audio)
                    audioTitles.add(heading)
                }
            }
        }
        if (sections.isEmpty()) continue
        val (start, end) = plateFor(id)
        out.add(
            Book(
                id = id,
                title = title,
                originalTitle = o.optString("originalTitle"),
                author = o.optString("author").ifBlank { "بدون مؤلف" },
                category = o.optString("category").ifBlank { "أعمال" },
                tagline = o.optString("tagline"),
                sections = sections,
                colorStart = start,
                colorEnd = end,
                featured = o.optBoolean("featured"),
                coverUrl = o.optString("cover").takeIf { it.startsWith("http") },
                cardImageUrl = o.optString("cardImage").takeIf { it.startsWith("http") },
                authorPhotoUrl = o.optString("authorPhoto").takeIf { it.startsWith("http") },
                suitableFor = o.optJSONArray("suitableFor")?.let { arr ->
                    (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
                } ?: emptyList(),
                audioUrls = audioUrls,
                audioTitles = audioTitles,
            )
        )
    }
    return out
}

/**
 * The home section order the dashboard saved. Anything unrecognised is dropped and
 * the rest is kept, so a typo in one row cannot reorder the others or blank the page.
 */
internal fun parseHomeSections(raw: String): List<String> {
    val root = runCatching { JSONObject(raw) }.getOrNull() ?: return HomeSections.DEFAULT_HOME_SECTIONS
    val arr = root.optJSONArray("homeSections") ?: return HomeSections.DEFAULT_HOME_SECTIONS
    val known = listOf(
        HomeSections.FEATURED, HomeSections.CONTINUE,
        HomeSections.AUTHORS, HomeSections.CATEGORIES, HomeSections.PODCASTS,
    )
    val out = ArrayList<String>()
    for (i in 0 until arr.length()) {
        val key = arr.optString(i).trim()
        if (key.isBlank()) continue
        val ok = key in known || key.startsWith(HomeSections.CATEGORY_PREFIX)
        if (ok && key !in out) out.add(key)
    }
    return out.ifEmpty { HomeSections.DEFAULT_HOME_SECTIONS }
}

/** Podcasts, each with its episodes. A podcast with no playable episode is skipped. */
internal fun parsePodcasts(raw: String): List<Podcast> {
    val root = runCatching { JSONObject(raw) }.getOrNull() ?: return emptyList()
    val arr = root.optJSONArray("podcasts") ?: return emptyList()
    val out = ArrayList<Podcast>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val id = o.optString("id")
        val title = o.optString("title")
        if (id.isBlank() || title.isBlank()) continue
        val eps = o.optJSONArray("episodes")
        val episodes = ArrayList<Episode>()
        if (eps != null) {
            for (j in 0 until eps.length()) {
                val e = eps.optJSONObject(j) ?: continue
                val url = e.optString("audio")
                if (!url.startsWith("http")) continue
                episodes.add(
                    Episode(
                        id = e.optString("id").ifBlank { "e${j + 1}" },
                        title = e.optString("title").ifBlank { title },
                        audioUrl = url,
                        durationMs = (e.optDouble("durationMs", 0.0) * 1).toLong(),
                    )
                )
            }
        }
        if (episodes.isEmpty()) continue
        val (start, end) = plateFor(id)
        out.add(
            Podcast(
                id = id,
                title = title,
                description = o.optString("description"),
                coverUrl = o.optString("cover").takeIf { it.startsWith("http") },
                colorStart = start,
                colorEnd = end,
                episodes = episodes,
            )
        )
    }
    return out
}

/** Same gradient plates the bundled library uses, picked by id so they stay stable. */
private fun plateFor(id: String): Pair<Long, Long> {
    val plates = listOf(
        0xFF1E1E24L to 0xFFFFC531L,
        0xFF13342A to 0xFF6FD8A6L,
        0xFF33202A to 0xFFE0836FL,
        0xFF1B2E33 to 0xFF7FD3C4L,
        0xFF2A1B33 to 0xFFB79BE8L,
        0xFF1B2438 to 0xFF8FB8E0L,
    )
    return plates[Math.floorMod(id.hashCode(), plates.size)]
}

/**
 * The rows of podcasts the dashboard published. Each row names the shows it holds and
 * the card style it draws them with. A library written before rows existed (or with
 * every row deleted) still gets one row with everything in it, so the section can
 * never go missing because the row list is empty.
 */
internal fun parsePodcastSections(raw: String, podcasts: List<Podcast>): List<PodcastSection> {
    if (podcasts.isEmpty()) return emptyList()
    val root = runCatching { JSONObject(raw) }.getOrNull() ?: return emptyList()
    val arr = root.optJSONArray("podcastSections") ?: return emptyList()
    val byId = podcasts.associateBy { it.id }
    val out = ArrayList<PodcastSection>()
    val seen = HashSet<String>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val ids = o.optJSONArray("podcasts") ?: continue
        val list = ArrayList<Podcast>()
        for (j in 0 until ids.length()) {
            val id = ids.optString(j)
            val pod = byId[id] ?: continue
            if (!seen.add(pod.id)) continue
            list.add(pod)
        }
        if (list.isEmpty()) continue
        val title = o.optString("title").ifBlank { "بودكاست" }
        out.add(
            PodcastSection(
                id = o.optString("id").ifBlank { "podcasts-${i + 1}" },
                title = title,
                style = PodcastCardStyle.of(o.optString("style")),
                podcasts = list,
            )
        )
    }
    // A show the dashboard has not placed in a row yet still shows up, at the end.
    val rest = podcasts.filter { it.id !in seen }
    if (rest.isNotEmpty()) {
        out.add(PodcastSection("podcasts-rest", "بودكاست", PodcastCardStyle.POSTER, rest))
    }
    return out
}
