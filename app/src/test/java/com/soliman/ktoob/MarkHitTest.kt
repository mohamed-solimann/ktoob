package com.soliman.ktoob

import com.soliman.ktoob.data.Highlight
import com.soliman.ktoob.data.markAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarkHitTest {

    private fun mark(start: Int, end: Int, note: String? = null) =
        Highlight(0, 0, "yellow", note, 0L, start, end)

    @Test
    fun holdInsideARangeHitsThatMark() {
        val marks = listOf(mark(12, 20, "الأولى"))
        assertEquals("الأولى", marks.markAt(12)?.note)
        assertEquals("الأولى", marks.markAt(19)?.note)
    }

    @Test
    fun holdJustOutsideTheRangeMissesIt() {
        val marks = listOf(mark(12, 20))
        assertNull(marks.markAt(11))
        assertNull(marks.markAt(20))
    }

    @Test
    fun severalMarksInOneParagraphOfferTheOneUnderTheFinger() {
        val first = mark(4, 9, "الأولى")
        val second = mark(30, 44, "الثانية")
        val marks = listOf(first, second)
        assertEquals("الأولى", marks.markAt(6)?.note)
        assertEquals("الثانية", marks.markAt(40)?.note)
        assertNull(marks.markAt(20))
    }

    @Test
    fun aParagraphWideMarkIsHitAnywhere() {
        val marks = listOf(mark(-1, -1, "كل الفقرة"))
        assertEquals("كل الفقرة", marks.markAt(0)?.note)
        assertEquals("كل الفقرة", marks.markAt(80)?.note)
    }

    @Test
    fun aRangeWinsOverAParagraphWideMark() {
        val whole = mark(-1, -1, "كل الفقرة")
        val phrase = mark(10, 18, "عبارة")
        val marks = listOf(whole, phrase)
        assertEquals("عبارة", marks.markAt(14)?.note)
        assertEquals("كل الفقرة", marks.markAt(40)?.note)
    }

    @Test
    fun aRangeThatWrapsToASecondLineStillAnswersByCharacters() {
        // A wrapped range is still one contiguous character range: the second line
        // is only a layout fact, so offsets past the first line keep hitting it.
        val marks = listOf(mark(60, 95, "ملتفة"))
        assertEquals("ملتفة", marks.markAt(72)?.note)
        assertEquals("ملتفة", marks.markAt(94)?.note)
        assertNull(marks.markAt(95))
    }
}
