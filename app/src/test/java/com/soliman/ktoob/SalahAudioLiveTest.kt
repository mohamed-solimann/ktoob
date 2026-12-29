package com.soliman.ktoob

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soliman.ktoob.data.formatLength
import com.soliman.ktoob.data.lengthLabel
import com.soliman.ktoob.data.parseLibraryJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Parses the live /api/library payload the app actually receives for «فاتتني صلاة». */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SalahAudioLiveTest {

    private fun book() = parseLibraryJson(
        javaClass.classLoader!!.getResource("library-salah-live.json")!!.readText()
    ).first { it.id == "b0df2xli" }

    @Test
    fun fifteenTracksInChapterOrderWithTheFullListeningTime() {
        val b = book()
        assertEquals(15, b.sections.size)
        assertEquals(15, b.audioUrls.size)
        assertEquals(15, b.audioTitles.size)
        assertEquals(15, b.audioDurationsMs.size)
        assertEquals("الفصل الأول: فاتتني صلاة!!! (بداية التساؤل)", b.audioTitles.first())
        assertTrue(b.audioUrls.all { it.startsWith("https://res.cloudinary.com/tlkr9ng3/") })
        assertEquals(1_514_440L, b.listeningMs)
        assertEquals("25:14", formatLength(b.listeningMs!!))
        assertEquals("استماع 25:14", b.lengthLabel())
        assertTrue(b.hasAudio)
        assertTrue(b.audioDurationsMs.all { it > 0L })
    }
}
