package com.soliman.ktoob.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.Highlight
import com.soliman.ktoob.data.markAt
import androidx.compose.ui.platform.testTag
import com.soliman.ktoob.ui.components.HighlightableText
import com.soliman.ktoob.ui.components.HairlineProgress
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.tapSurface
import com.soliman.ktoob.ui.theme.Amiri
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette

/**
 * The full written summary, laid out for reading: one continuous column, wide
 * line height, no controls over the text.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReaderScreen(
    book: Book,
    fontScale: Float,
    onBack: () -> Unit,
    onListen: () -> Unit,
    onFontScale: (Float) -> Unit = {},
    highlights: List<Highlight> = emptyList(),
    onSaveHighlight: (Int, Int, Int, Int, String, String?) -> Unit = { _, _, _, _, _, _ -> },
    onRemoveHighlight: (Int, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    previewSelection: IntRange? = null,
) {
    val c = KtoobPalette.colors
    val listState = rememberLazyListState()
    // Which paragraph the person is marking right now: section to paragraph.
    var target by remember { mutableStateOf<MarkTarget?>(null) }
    var draftColor by remember { mutableStateOf("yellow") }
    var draftNote by remember { mutableStateOf("") }
    val progress by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val total = info.totalItemsCount
            if (total == 0) 0f else {
                val first = info.visibleItemsInfo.firstOrNull()
                val scrolled = (first?.index ?: 0) + (if (first == null) 0f else {
                    val offset = -first.offset
                    if (first.size > 0) offset.toFloat() / first.size else 0f
                })
                (scrolled / total).coerceIn(0f, 1f)
            }
        }
    }

    KtoobBackdrop {
        Box(Modifier.fillMaxSize()) {
            val markTarget = target
            if (markTarget != null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .zIndex(2f)
                        .background(if (c.isDark) Color(0xB3000000) else Color(0x73000000))
                        .pointerInput(Unit) {
                            detectTapGestures { target = null }
                        },
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    HighlightSheet(
                        color = draftColor,
                        note = draftNote,
                        exists = markTarget.existing != null,
                        onColor = { draftColor = it },
                        onNote = { draftNote = it },
                        onSave = {
                            onSaveHighlight(
                                markTarget.section, markTarget.paragraph, markTarget.start, markTarget.end,
                                draftColor, draftNote.trim().ifBlank { null },
                            )
                            target = null
                        },
                        onRemove = {
                            onRemoveHighlight(markTarget.section, markTarget.paragraph, markTarget.start, markTarget.end)
                            target = null
                        },
                        onDismiss = { target = null },
                    )
                }
            }
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 64.dp),
            ) {
                item {
                    Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp)) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xCCFFFFFF))
                                    .border(1.dp, c.glassBorder, CircleShape)
                                    .tapSurface(onBack),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.ArrowForward,
                                    contentDescription = "رجوع",
                                    tint = c.text,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "الملخص الكامل · ${book.readingMinutes} دقيقة",
                                fontFamily = Cairo,
                                fontSize = 11.sp,
                                color = c.muted,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xCCFFFFFF))
                                    .border(1.dp, c.glassBorder, CircleShape)
                                    .tapSurface { onFontScale((fontScale - 0.1f).coerceAtLeast(0.85f)) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    contentDescription = "تصغير الخط",
                                    tint = c.text,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xCCFFFFFF))
                                    .border(1.dp, c.glassBorder, CircleShape)
                                    .tapSurface { onFontScale((fontScale + 0.1f).coerceAtMost(1.35f)) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "تكبير الخط",
                                    tint = c.text,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            if (book.hasAudio) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(c.yellow)
                                        .tapSurface(onListen),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Headphones,
                                        contentDescription = "استماع",
                                        tint = c.onYellow,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        HairlineProgress(progress)
                        Spacer(Modifier.height(18.dp))
                        Text(
                            book.title,
                            fontFamily = Amiri,
                            fontWeight = FontWeight.Bold,
                            fontSize = (30 * fontScale).sp,
                            lineHeight = (46 * fontScale).sp,
                            color = c.text,
                        )
                        Text(
                            "بقلم ${book.author}",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = c.muted,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        Spacer(Modifier.height(20.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
                        Spacer(Modifier.height(18.dp))
                    }
                }
                book.sections.forEachIndexed { sectionIndex, section ->
                    item {
                        Column(Modifier.padding(horizontal = 24.dp)) {
                            Text(
                                section.heading,
                                fontFamily = Cairo,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = c.text,
                                modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
                            )
                            section.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                                val marks = highlights.filter {
                                    it.section == sectionIndex && it.paragraph == paragraphIndex
                                }
                                HighlightableText(
                                    text = paragraph,
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = Amiri,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = (18 * fontScale).sp,
                                        lineHeight = (33 * fontScale).sp,
                                        color = c.text.copy(alpha = 0.93f),
                                    ),
                                    ranges = marks.map { mark ->
                                        val range = if (mark.isWholeParagraph) {
                                            0..(paragraph.length - 1).coerceAtLeast(0)
                                        } else {
                                            mark.start..(mark.end - 1).coerceAtLeast(mark.start)
                                        }
                                        range to markerColor(mark.color)
                                    },
                                    selectionColor = markerColor(draftColor).copy(alpha = 0.45f),
                                    handleColor = c.yellow,
                                    onRangeSelected = { start, end ->
                                        draftColor = "yellow"
                                        draftNote = ""
                                        target = MarkTarget(sectionIndex, paragraphIndex, start, end, null)
                                    },
                                    onHold = { offset ->
                                        // A hold inside a saved mark edits that mark: its own
                                        // colour and note load, and the sheet offers removal.
                                        val existing = marks.markAt(offset)
                                        draftColor = existing?.color ?: "yellow"
                                        draftNote = existing?.note ?: ""
                                        target = if (existing != null && !existing.isWholeParagraph) {
                                            MarkTarget(sectionIndex, paragraphIndex, existing.start, existing.end, existing)
                                        } else {
                                            MarkTarget(sectionIndex, paragraphIndex, -1, -1, existing)
                                        }
                                    },
                                    modifier = Modifier
                                        .testTag("para-$sectionIndex-$paragraphIndex")
                                        .padding(
                                            top = if (marks.isEmpty()) 0.dp else 8.dp,
                                            bottom = if (marks.isEmpty()) 14.dp else 8.dp,
                                        ),
                                    previewSelection = target
                                        ?.takeIf {
                                            it.section == sectionIndex && it.paragraph == paragraphIndex && it.start >= 0
                                        }
                                        ?.let { it.start until it.end }
                                        ?: if (sectionIndex == 0 && paragraphIndex == 0) previewSelection else null,
                                )
                                marks.filter { it.note != null }.forEach { mark ->
                                    Text(
                                        mark.note ?: "",
                                        fontFamily = Cairo,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        lineHeight = 18.sp,
                                        color = c.muted,
                                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Column(
                        Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                    ) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "الملخص ده مكتوب بكلامنا من أفكار الكتاب، مش ترجمة لنصه. الكتاب الأصلي متاح من ناشره.",
                            fontFamily = Cairo,
                            fontSize = 11.sp,
                            lineHeight = 18.sp,
                            color = c.muted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (c.isDark) Color(0x10FFFFFF) else c.yellow.copy(alpha = 0.10f))
                                .padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

/** The colours a passage can be marked with, in the palette's own family. */
fun markerColor(key: String): Color = when (key) {
    "green" -> Color(0xFF9BD48C)
    "blue" -> Color(0xFF9BB3D4)
    "pink" -> Color(0xFFE59BB0)
    else -> Color(0xFFFFC531)
}

private val markerKeys = listOf("yellow", "green", "blue", "pink")

/**
 * What opens when a passage is held: pick a colour, leave an optional note, save
 * or remove. The note is optional by design, so saving with it empty is normal.
 */
@Composable
private fun HighlightSheet(
    color: String,
    note: String,
    exists: Boolean,
    onColor: (String) -> Unit,
    onNote: (String) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = KtoobPalette.colors
    Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(if (c.isDark) Color(0xFF1C1C20) else Color(0xFFFFFDF7))
                .border(1.dp, c.glassBorder, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
        ) {
            Text(
                "تظليل النص",
                fontFamily = Cairo,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = c.text,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                markerKeys.forEach { key ->
                    val selected = key == color
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(markerColor(key).copy(alpha = if (selected) 1f else 0.55f))
                            .then(
                                if (selected) Modifier.border(2.dp, c.text, CircleShape) else Modifier
                            )
                            .tapSurface { onColor(key) },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = note,
                onValueChange = onNote,
                placeholder = { Text("ملاحظة قصيرة (اختياري)", fontFamily = Cairo, fontSize = 12.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = Cairo, fontSize = 13.sp, color = c.text),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.yellow)
                        .tapSurface(onSave)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text("حفظ", fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.onYellow)
                }
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0x11000000))
                        .tapSurface(if (exists) onRemove else onDismiss)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        if (exists) "حذف التظليل" else "إلغاء",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = c.text,
                    )
                }
            }
        }
}

/** The passage being marked: section and paragraph, plus the character range. */
private data class MarkTarget(
    val section: Int,
    val paragraph: Int,
    val start: Int,
    val end: Int,
    val existing: Highlight?,
)
