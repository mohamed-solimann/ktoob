package com.soliman.ktoob

import com.soliman.ktoob.data.SampleLibrary
import org.junit.Test
import java.io.File

/**
 * Exports the bundled sample library as the dashboard's seed JSON, so the web
 * dashboard and the app start from exactly the same content.
 */
class SeedExportTest {

    private fun esc(s: String): String = buildString {
        for (c in s) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
            }
        }
    }

    private fun q(s: String): String = "\"" + esc(s) + "\""

    @Test
    fun exportSeed() {
        val books = SampleLibrary.books
        val catIds = linkedMapOf(
            "تطوير ذات" to "self-dev",
            "عادات" to "habits",
            "إنتاجية" to "productivity",
            "علم نفس" to "psychology",
            "أعمال" to "business",
        )
        val authorIds = LinkedHashMap<String, String>()

        val sb = StringBuilder()
        sb.append("{\n  \"version\": 1,\n  \"updatedAt\": \"2026-12-26T19:00:00.000Z\",\n")
        sb.append("  \"categories\": [\n")
        sb.append(catIds.entries.joinToString(",\n") { (name, id) ->
            "    {\"id\": ${q(id)}, \"name\": ${q(name)}}"
        })
        sb.append("\n  ],\n")

        books.forEach { b ->
            if (!authorIds.containsKey(b.author)) authorIds[b.author] = "author-${authorIds.size + 1}"
        }
        sb.append("  \"authors\": [\n")
        sb.append(authorIds.entries.joinToString(",\n") { (name, id) ->
            "    {\"id\": ${q(id)}, \"name\": ${q(name)}, \"photo\": null}"
        })
        sb.append("\n  ],\n")

        sb.append("  \"books\": [\n")
        sb.append(books.joinToString(",\n") { b ->
            val sections = b.sections.mapIndexed { i, s ->
                "        {\"id\": \"s${i + 1}\", \"heading\": ${q(s.heading)}, " +
                    "\"text\": ${q(s.paragraphs.joinToString("\n\n"))}, \"audio\": null, \"audioMs\": 0}"
            }.joinToString(",\n")
            "    {\n" +
                "      \"id\": ${q(b.id)},\n" +
                "      \"title\": ${q(b.title)},\n" +
                "      \"originalTitle\": ${q(b.originalTitle)},\n" +
                "      \"authorId\": ${q(authorIds[b.author]!!)},\n" +
                "      \"author\": ${q(b.author)},\n" +
                "      \"authorPhoto\": null,\n" +
                "      \"categoryId\": ${q(catIds[b.category] ?: "self-dev")},\n" +
                "      \"category\": ${q(b.category)},\n" +
                "      \"tagline\": ${q(b.tagline)},\n" +
                "      \"cover\": null,\n" +
                "      \"featured\": ${b.featured},\n" +
                "      \"sections\": [\n$sections\n      ]\n" +
                "    }"
        })
        sb.append("\n  ]\n}\n")

        val out = File("build/seed-library.json")
        out.parentFile?.mkdirs()
        out.writeText(sb.toString())
        println("seed written: ${out.absolutePath} (${books.size} books, ${books.sumOf { it.words }} words)")
    }
}
