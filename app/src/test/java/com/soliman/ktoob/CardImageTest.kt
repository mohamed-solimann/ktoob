package com.soliman.ktoob

import com.soliman.ktoob.data.parseLibraryJson
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * A book can carry a wide picture made for the banner cards at the top of the home
 * screen, separate from its cover. The banner reads it; the lists keep the cover.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CardImageTest {

    private val raw = """
        {"books":[
          {"id":"a","title":"كتاب أ","tagline":"سطر","featured":true,
           "cover":"https://cdn.example/cover-a.jpg","cardImage":"https://cdn.example/wide-a.jpg",
           "sections":[{"heading":"١","text":"فقرة"}]},
          {"id":"b","title":"كتاب ب",
           "cover":"https://cdn.example/cover-b.jpg",
           "sections":[{"heading":"١","text":"فقرة"}]}
        ]}
    """.trimIndent()

    @Test
    fun theWidePictureIsReadBesideTheCover() {
        val books = parseLibraryJson(raw)
        assertEquals(2, books.size)
        assertEquals("https://cdn.example/wide-a.jpg", books[0].cardImageUrl)
        assertEquals("https://cdn.example/cover-a.jpg", books[0].coverUrl)
    }

    @Test
    fun aBookWithoutAWidePictureFallsBackToItsCover() {
        val books = parseLibraryJson(raw)
        assertNull(books[1].cardImageUrl)
        assertEquals("https://cdn.example/cover-b.jpg", books[1].coverUrl)
    }
}
