package com.soliman.ktoob.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Talks to the dashboard worker: sign-in, progress backup and restore. */
class AccountClient {

    suspend fun signIn(idToken: String): SignInResult = withContext(Dispatchers.IO) {
        val body = JSONObject().put("idToken", idToken).toString()
        val text = request("POST", "$BASE/api/auth/google", body, token = null)
        val root = JSONObject(text)
        val acc = root.getJSONObject("account")
        val progress = root.optJSONObject("progress")
        SignInResult(
            account = Account(
                uid = acc.optString("uid"),
                email = acc.optString("email"),
                name = acc.optString("name"),
                picture = acc.optString("picture").ifBlank { null },
            ),
            progress = readProgress(progress),
        )
    }

    suspend fun pull(idToken: String): RemoteProgress = withContext(Dispatchers.IO) {
        val text = request("GET", "$BASE/api/progress", null, token = idToken)
        readProgress(JSONObject(text).optJSONObject("progress"))
    }

    suspend fun push(
        idToken: String,
        progress: Map<String, Float>,
        saved: Set<String>,
    ) = withContext(Dispatchers.IO) {
        val books = JSONObject()
        progress.forEach { (k, v) -> books.put(k, v.toDouble()) }
        val body = JSONObject()
            .put("books", books)
            .put("saved", org.json.JSONArray(saved.toList()))
            .toString()
        request("PUT", "$BASE/api/progress", body, token = idToken)
        Unit
    }

    private fun readProgress(o: JSONObject?): RemoteProgress {
        if (o == null) return RemoteProgress(emptyMap(), emptySet())
        val books = mutableMapOf<String, Float>()
        o.optJSONObject("books")?.let { b ->
            b.keys().forEach { k -> books[k] = b.optDouble(k, 0.0).toFloat() }
        }
        val saved = mutableSetOf<String>()
        o.optJSONArray("saved")?.let { arr ->
            for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { saved.add(it) }
        }
        return RemoteProgress(books, saved)
    }

    private fun request(method: String, url: String, body: String?, token: String?): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 15_000
            requestMethod = method
            setRequestProperty("accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("content-type", "application/json; charset=utf-8")
            }
            if (token != null) setRequestProperty("authorization", "Bearer $token")
        }
        try {
            if (body != null) conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code == 401) throw Unauthorized()
            if (code !in 200..299) throw IOException("http $code")
            return text
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        const val BASE = "https://ktoob.mohamed-solimann01.workers.dev"
    }
}

class Unauthorized : IOException("unauthorized")

data class RemoteProgress(val books: Map<String, Float>, val saved: Set<String>)

data class SignInResult(val account: Account, val progress: RemoteProgress)
