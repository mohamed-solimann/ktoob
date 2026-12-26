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
        if (!cacheFile.exists()) null else parse(cacheFile.readText())
    }.getOrNull()?.takeIf { it.isNotEmpty() }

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
            val books = parse(text)
            if (books.isEmpty()) {
                null
            } else {
                runCatching { cacheFile.writeText(text) }
                books
            }
        }.getOrNull()
    }

    private fun parse(raw: String): List<Book> {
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
                    val body = s.optString("text")
                    val paragraphs = body.split("\n\n", "\r\n\r\n", "\n")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    if (paragraphs.isNotEmpty()) sections.add(SummarySection(heading, paragraphs))
                    val audio = s.optString("audio")
                    if (audio.startsWith("http")) {
                        audioUrls.add(audio)
                        audioTitles.add(heading)
                    }
                }
            }
            if (sections.isEmpty()) continue
            val (start, end) = palette(id)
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
                    authorPhotoUrl = o.optString("authorPhoto").takeIf { it.startsWith("http") },
                    audioUrls = audioUrls,
                    audioTitles = audioTitles,
                )
            )
        }
        return out
    }

    /** Same gradient plates the bundled library uses, picked by id so they stay stable. */
    private fun palette(id: String): Pair<Long, Long> {
        val plate = PLATES[Math.floorMod(id.hashCode(), PLATES.size)]
        return plate.first to plate.second
    }

    companion object {
        /** Published by the dashboard worker. */
        const val LIBRARY_URL = "https://ktoob.mohamed-solimann01.workers.dev/api/library"

        private val PLATES = listOf(
            0xFF1E1E24L to 0xFFFFC531L,
            0xFF13342A to 0xFF6FD8A6L,
            0xFF33202A to 0xFFE0836FL,
            0xFF1B2E33 to 0xFF7FD3C4L,
            0xFF2A1B33 to 0xFFB79BE8L,
            0xFF1B2438 to 0xFF8FB8E0L,
        )
    }
}
