package com.soliman.ktoob

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soliman.ktoob.data.AccountStore
import com.soliman.ktoob.data.Highlight
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Marks are written to the phone's own storage, so a new store sees what the last one left. */
@RunWith(AndroidJUnit4::class)
class HighlightStoreTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun aSavedMarkIsStillThereAfterARestart() {
        val book = "book-" + System.nanoTime()
        AccountStore(context).saveHighlight(book, Highlight(0, 1, "green", "فكرة", start = 10, end = 30))
        val afterRestart = AccountStore(context).highlights(book)
        assertEquals(1, afterRestart.size)
        assertEquals(10, afterRestart.first().start)
        assertEquals(30, afterRestart.first().end)
        assertEquals("green", afterRestart.first().color)
    }

    @Test
    fun aDeletedMarkStaysDeletedAfterARestart() {
        val book = "book-" + System.nanoTime()
        AccountStore(context).saveHighlight(book, Highlight(0, 1, "green", "فكرة", start = 10, end = 30))
        AccountStore(context).removeHighlight(book, 0, 1, 10, 30)
        assertEquals(0, AccountStore(context).highlights(book).size)
    }

    @Test
    fun deletingOneMarkLeavesTheOthersInTheParagraph() {
        val book = "book-" + System.nanoTime()
        AccountStore(context).saveHighlight(book, Highlight(0, 1, "green", "الأولى", start = 10, end = 30))
        AccountStore(context).saveHighlight(book, Highlight(0, 1, "yellow", "الثانية", start = 60, end = 90))
        AccountStore(context).removeHighlight(book, 0, 1, 10, 30)
        val left = AccountStore(context).highlights(book)
        assertEquals(1, left.size)
        assertEquals("الثانية", left.first().note)
    }
}
