package com.soliman.ktoob

import com.soliman.ktoob.data.fitCardImage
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

    @Test
    fun theBannerAsksForTheWholePictureInsteadOfACroppedOne() {
        val cropped = "https://res.cloudinary.com/tlkr9ng3/image/upload/c_fill,w_1080,h_647,q_auto,f_auto/v1700000000/ktoob/covers/x.jpg"
        assertEquals(
            "https://res.cloudinary.com/tlkr9ng3/image/upload/c_fit,w_1080,h_647,q_auto,f_auto/v1700000000/ktoob/covers/x.jpg",
            fitCardImage(cropped),
        )
        // A picture uploaded without any transform still gets the fit version.
        assertEquals(
            "https://res.cloudinary.com/tlkr9ng3/image/upload/c_fit,w_1080,h_647,q_auto,f_auto/x.jpg",
            fitCardImage("https://res.cloudinary.com/tlkr9ng3/image/upload/v17/x.jpg"),
        )
        // Anything not on Cloudinary is left exactly as it is.
        assertEquals("https://example.com/a.jpg", fitCardImage("https://example.com/a.jpg"))
        assertNull(fitCardImage(null))
    }

    @Test
    fun theSuitableLinesComeFromTheDashboard() {
        val json = """
            {"books":[
              {"id":"a","title":"كتاب أ","tagline":"سطر",
               "suitableFor":["لمن يبدأ من الصفر","لمن عنده ١٠ دقايق"],
               "sections":[{"heading":"الفكرة الأساسية","text":"فقرة"}]}
            ]}
        """.trimIndent()
        val books = parseLibraryJson(json)
        assertEquals(listOf("لمن يبدأ من الصفر", "لمن عنده ١٠ دقايق"), books[0].suitableFor)
    }
}
