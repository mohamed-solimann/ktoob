package com.soliman.ktoob.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything the app keeps on this phone: reading progress, saved books, and the
 * signed-in account. An account is optional, so this is the source of truth and
 * the server copy is only a backup that follows the person between phones.
 */
class AccountStore(context: Context) {

    private val prefs = context.getSharedPreferences("ktoob_account", Context.MODE_PRIVATE)

    fun saved(): MutableSet<String> {
        val raw = prefs.getString("saved", null) ?: return mutableSetOf()
        return runCatching {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }.toMutableSet()
        }.getOrDefault(mutableSetOf())
    }

    fun progress(): MutableMap<String, Float> {
        val raw = prefs.getString("progress", null) ?: return mutableMapOf()
        return runCatching {
            val o = JSONObject(raw)
            val out = mutableMapOf<String, Float>()
            o.keys().forEach { k -> out[k] = o.optDouble(k, 0.0).toFloat() }
            out
        }.getOrDefault(mutableMapOf())
    }

    fun saveProgress(progress: Map<String, Float>, saved: Set<String>) {
        val o = JSONObject()
        progress.forEach { (k, v) -> o.put(k, v.toDouble()) }
        prefs.edit()
            .putString("progress", o.toString())
            .putString("saved", JSONArray(saved.toList()).toString())
            .apply()
    }

    /** Books this phone has opened, newest first, as bookId to when it was opened. */
    fun recent(): List<Pair<String, Long>> {
        val raw = prefs.getString("recent", null) ?: return emptyList()
        return runCatching {
            val o = JSONObject(raw)
            val out = mutableListOf<Pair<String, Long>>()
            val keys = o.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out.add(k to o.optLong(k))
            }
            out.sortedByDescending { it.second }.take(20)
        }.getOrDefault(emptyList())
    }

    fun markOpened(id: String) {
        if (id.isBlank()) return
        val next = recent().toMutableList()
        next.removeAll { it.first == id }
        next.add(0, id to System.currentTimeMillis())
        val o = JSONObject()
        next.take(20).forEach { (bookId, at) -> o.put(bookId, at) }
        prefs.edit().putString("recent", o.toString()).apply()
    }

    /** Marked passages for one book, newest first. */
    fun highlights(bookId: String): List<Highlight> {
        val raw = prefs.getString("highlights_" + bookId, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                Highlight(
                    section = o.optInt("section", -1),
                    paragraph = o.optInt("paragraph", -1),
                    color = o.optString("color", "yellow"),
                    note = o.optString("note").ifBlank { null },
                    at = o.optLong("at", 0L),
                    start = o.optInt("start", -1),
                    end = o.optInt("end", -1),
                )
            }.filter { it.section >= 0 && it.paragraph >= 0 }.sortedByDescending { it.at }
        }.getOrDefault(emptyList())
    }

    fun saveHighlight(bookId: String, highlight: Highlight) {
        // Overlapping ranges in the same paragraph are merged away, so a passage
        // cannot end up marked twice.
        val next = highlights(bookId).filterNot {
            it.section == highlight.section && it.paragraph == highlight.paragraph &&
                overlaps(it, highlight)
        } + highlight.copy(at = System.currentTimeMillis())
        writeHighlights(bookId, next)
    }

    private fun overlaps(a: Highlight, b: Highlight): Boolean {
        if (a.isWholeParagraph || b.isWholeParagraph) return true
        return a.start < b.end && b.start < a.end
    }

    /** Removes the marks in this paragraph that overlap the given range. */
    fun removeHighlight(bookId: String, section: Int, paragraph: Int, start: Int = -1, end: Int = -1) {
        val probe = Highlight(section, paragraph, "yellow", null, 0L, start, end)
        writeHighlights(bookId, highlights(bookId).filterNot {
            it.section == section && it.paragraph == paragraph && overlaps(it, probe)
        })
    }

    private fun writeHighlights(bookId: String, list: List<Highlight>) {
        val arr = JSONArray()
        list.forEach { h ->
            arr.put(
                JSONObject()
                    .put("section", h.section)
                    .put("paragraph", h.paragraph)
                    .put("color", h.color)
                    .put("note", h.note ?: "")
                    .put("at", h.at)
                    .put("start", h.start)
                    .put("end", h.end)
            )
        }
        prefs.edit().putString("highlights_" + bookId, arr.toString()).apply()
    }

    /** Reading font size, remembered across sessions. */
    var readerScale: Float
        get() = prefs.getFloat("reader_scale", 1f)
        set(value) = prefs.edit().putFloat("reader_scale", value).apply()

    fun account(): Account? {
        val raw = prefs.getString("account", null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            Account(
                uid = o.optString("uid"),
                email = o.optString("email"),
                name = o.optString("name"),
                picture = o.optString("picture").ifBlank { null },
            )
        }.getOrNull()?.takeIf { it.uid.isNotBlank() }
    }

    fun saveAccount(account: Account?) {
        if (account == null) {
            prefs.edit().remove("account").remove("token").apply()
        } else {
            val o = JSONObject()
                .put("uid", account.uid)
                .put("email", account.email)
                .put("name", account.name)
                .put("picture", account.picture ?: "")
            prefs.edit().putString("account", o.toString()).apply()
        }
    }

    fun token(): String? = prefs.getString("token", null)?.takeIf { it.isNotBlank() }

    fun saveToken(token: String?) {
        prefs.edit().apply { if (token == null) remove("token") else putString("token", token) }.apply()
    }

    var lastSync: Long
        get() = prefs.getLong("lastSync", 0L)
        set(value) = prefs.edit().putLong("lastSync", value).apply()

    /**
     * Whether the two first-run gestures have been shown. Stored the moment the person
     * presses the button, so the panel never comes back on its own; the settings row
     * can still open it again on purpose.
     */
    var guideSeen: Boolean
        get() = prefs.getBoolean("guide_seen", false)
        set(value) = prefs.edit().putBoolean("guide_seen", value).apply()
}

data class Account(
    val uid: String,
    val email: String,
    val name: String,
    val picture: String?,
)
