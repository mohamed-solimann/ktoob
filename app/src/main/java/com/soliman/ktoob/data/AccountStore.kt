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
}

data class Account(
    val uid: String,
    val email: String,
    val name: String,
    val picture: String?,
)
