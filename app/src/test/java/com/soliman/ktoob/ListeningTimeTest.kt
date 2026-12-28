package com.soliman.ktoob

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.SummarySection
import com.soliman.ktoob.data.formatLength
import com.soliman.ktoob.data.lengthLabel
import com.soliman.ktoob.data.lengthShort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * A card shows how long the recording is when the book is recorded all the way through,
 * and falls back to the reading estimate when it is not.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ListeningTimeTest {

    private fun book(durations: List<Long>) = Book(
        id = "b",
        title = "كتاب",
        originalTitle = "Book",
        author = "مؤلف",
        category = "أعمال",
        tagline = "",
        sections = durations.map { SummarySection("قسم", listOf("كلام ".repeat(180).trim())) },
        colorStart = 0L,
        colorEnd = 0L,
        audioDurationsMs = durations,
    )

    @Test
    fun theWholeRecordingIsTheListeningTime() {
        val b = book(listOf(120_000L, 480_000L, 348_120L))
        assertEquals(948_120L, b.listeningMs)
        assertEquals("15:48", formatLength(b.listeningMs!!))
        assertEquals("استماع 15:48", b.lengthLabel())
        assertEquals("15:48", b.lengthShort())
    }

    @Test
    fun aHalfRecordedBookKeepsTheReadingEstimate() {
        val b = book(listOf(120_000L, 0L, 348_120L))
        assertNull(b.listeningMs)
        assertEquals("${b.readingMinutes} دقيقة قراءة", b.lengthLabel())
        assertEquals("${b.readingMinutes} دقيقة", b.lengthShort())
    }

    @Test
    fun aBookWithoutAnyRecordingKeepsTheReadingEstimate() {
        val b = book(emptyList())
        assertNull(b.listeningMs)
        assertEquals("${b.readingMinutes} دقيقة قراءة", b.lengthLabel())
    }
}
