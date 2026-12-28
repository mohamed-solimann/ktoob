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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.Job
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material.icons.rounded.Close
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.spokenSentenceIndex
import com.soliman.ktoob.data.sectionSentenceRanges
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
    /** Which section is playing right now, and how far into it, for the reading marker. */
    spokenSection: Int? = null,
    spokenPositionMs: Long = 0L,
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
    var flash by remember { mutableStateOf<MarkTarget?>(null) }
    val scope = rememberCoroutineScope()
    // The list of marks in this book, pulled in with a swipe to the right.
    // 0 is closed, 1 is open; the panel follows the finger while the drag is live.
    val drawerProgress = remember { mutableFloatStateOf(0f) }
    var drawerVisible by remember { mutableStateOf(false) }
    var drawerJob by remember { mutableStateOf<Job?>(null) }

    // One motion for both directions: the same tween opens it and closes it.
    fun settleDrawer(target: Float) {
        drawerJob?.cancel()
        if (target > 0f) drawerVisible = true
        drawerJob = scope.launch {
            animate(
                initialValue = drawerProgress.floatValue,
                targetValue = target,
                animationSpec = tween(260, easing = FastOutSlowInEasing),
            ) { value, _ -> drawerProgress.floatValue = value }
            if (target == 0f) drawerVisible = false
        }
    }
    // Where each paragraph sits in the list, so a tapped mark can be scrolled to.
    val paragraphSlots = remember(book) {
        var slot = 1
        val map = mutableMapOf<Pair<Int, Int>, Int>()
        book.sections.forEachIndexed { sectionIndex, section ->
            slot++ // the section heading
            section.paragraphs.forEachIndexed { paragraphIndex, _ ->
                map[sectionIndex to paragraphIndex] = slot
                slot++
            }
        }
        map
    }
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
        Box(
            Modifier
                .fillMaxSize()
                .testTag("reader-root")
                // A sideways drag anywhere on the page moves the marks drawer with the
                // finger: right pulls it in, left pushes it back out. A vertical drag
                // never starts this, so scrolling and the long press on a paragraph
                // keep working. Read on the Initial pass so the swipe is seen before
                // the paragraph or the list can swallow the movement.
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitPointerEvent(PointerEventPass.Initial)
                                .changes.firstOrNull { it.pressed } ?: continue
                            val startX = down.position.x
                            val startY = down.position.y
                            val from = drawerProgress.floatValue
                            // The page width comes from this gesture's own node, so the drag can
                            // never divide by a placeholder before layout has run.
                            val widthPx = size.width.toFloat().coerceAtLeast(1f)
                            var sideways = false
                            var prevX = startX
                            var prevTime = down.uptimeMillis
                            var velocity = 0f
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val dx = change.position.x - startX
                                val dy = change.position.y - startY
                                if (!sideways && abs(dx) > 12.dp.toPx() && abs(dx) > abs(dy) * 1.5f) {
                                    sideways = true
                                    drawerJob?.cancel()
                                    drawerVisible = true
                                }
                                if (sideways) {
                                    // The lift-off event repeats the last position, so it must not
                                    // overwrite the speed of the real move before it: a flick would
                                    // read as a dead stop and fall back to the distance rule.
                                    if (change.position.x != prevX) {
                                        val dt = (change.uptimeMillis - prevTime).coerceAtLeast(1L)
                                        velocity = (change.position.x - prevX) / dt.toFloat() * 1000f
                                        prevX = change.position.x
                                        prevTime = change.uptimeMillis
                                    }
                                    drawerProgress.floatValue = (from + dx / widthPx).coerceIn(0f, 1f)
                                    change.consume()
                                }
                                if (!change.pressed) break
                            }
                            if (sideways) {
                                // A flick decides for itself; otherwise the panel settles
                                // by how far it has travelled.
                                val target = when {
                                    velocity > 700f -> 1f
                                    velocity < -700f -> 0f
                                    drawerProgress.floatValue > 0.35f -> 1f
                                    else -> 0f
                                }
                                settleDrawer(target)
                            }
                        }
                    }
                },
        ) {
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
            if (drawerVisible) {
                HighlightsDrawer(
                    book = book,
                    marks = highlights.sortedWith(byReadingOrder),
                    progress = { drawerProgress.floatValue },
                    onPick = { mark ->
                        settleDrawer(0f)
                        val slot = paragraphSlots[mark.section to mark.paragraph]
                        if (slot != null) {
                            scope.launch {
                                listState.animateScrollToItem(slot, scrollOffset = -140)
                                flash = MarkTarget(mark.section, mark.paragraph, mark.start, mark.end, mark)
                                delay(2400)
                                flash = null
                            }
                        }
                    },
                    onClose = { settleDrawer(0f) },
                )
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
                    item(key = "head-$sectionIndex") {
                        Text(
                            section.heading,
                            fontFamily = Cairo,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = c.text,
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .padding(top = 10.dp, bottom = 10.dp),
                        )
                    }
                    section.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                        item(key = "para-$sectionIndex-$paragraphIndex") {
                            Column(Modifier.padding(horizontal = 24.dp)) {
                                val marks = highlights.filter {
                                    it.section == sectionIndex && it.paragraph == paragraphIndex
                                }
                                // The sentence the recording is on right now, when this
                                // section was recorded sentence by sentence.
                                val spokenHere: IntRange? = if (spokenSection == sectionIndex) {
                                    val index = spokenSentenceIndex(section.sentenceStarts, spokenPositionMs)
                                    val hit = index?.let { sectionSentenceRanges(section.paragraphs).getOrNull(it) }
                                    if (hit != null && hit.first == paragraphIndex) hit.second else null
                                } else null
                                HighlightableText(
                                    text = paragraph,
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = Amiri,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = (18 * fontScale).sp,
                                        lineHeight = (33 * fontScale).sp,
                                        color = c.text.copy(alpha = 0.93f),
                                    ),
                                    ranges = listOfNotNull(
                                        spokenHere?.let { it to c.yellow.copy(alpha = 0.28f) },
                                    ) + marks.map { mark ->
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
                                    flash = flash
                                        ?.takeIf { it.section == sectionIndex && it.paragraph == paragraphIndex }
                                        ?.let { if (it.start >= 0) it.start until it.end else 0 until paragraph.length },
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
                            "هذا الملخص مكتوب بكلماتنا من أفكار الكتاب، وليس ترجمة لنصه. الكتاب الأصلي متاح من ناشره.",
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

/** Reading order: section, then paragraph, then the start of the range. */
private val byReadingOrder = compareBy<Highlight>({ it.section }, { it.paragraph }, { it.start })

/**
 * Every mark in the book being read, in reading order.
 * A row shows the mark's colour, the words it covers and its note underneath.
 */
@Composable
private fun HighlightsDrawer(
    book: Book,
    marks: List<Highlight>,
    progress: () -> Float,
    onPick: (Highlight) -> Unit,
    onClose: () -> Unit,
) {
    val c = KtoobPalette.colors
    val total = marks.size
    Box(Modifier.fillMaxSize().zIndex(3f)) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress() }
                .background(if (c.isDark) Color(0x99000000) else Color(0x66000000))
                .pointerInput(Unit) { detectTapGestures { onClose() } },
        )
        Column(
            Modifier
                .align(Alignment.CenterEnd) // physical left edge under RTL
                .fillMaxHeight()
                .fillMaxWidth(0.82f)
                // The layer comes before the background on purpose: a background drawn
                // outside the layer would stay put at full width while only the content
                // slid, which reads as the panel popping open.
                .graphicsLayer { translationX = -(1f - progress()) * size.width }
                .background(if (c.isDark) Color(0xFF141417) else Color(0xFFFFFDF7))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp)
                .testTag("drawer"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "التظليلات",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = c.text,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "$total",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = c.muted,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0x11000000))
                        .tapSurface(onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "إغلاق",
                        tint = c.text,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            if (total == 0) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "لا توجد تظليلات في هذا الكتاب بعد",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = c.text,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اضغط مطولًا على أي فقرة لتظليلها.",
                        fontFamily = Cairo,
                        fontSize = 12.sp,
                        color = c.muted,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(marks.size) { index ->
                        val mark = marks[index]
                        val paragraph = book.sections.getOrNull(mark.section)
                            ?.paragraphs?.getOrNull(mark.paragraph).orEmpty()
                        val raw = if (mark.isWholeParagraph) {
                            paragraph
                        } else {
                            paragraph.substring(
                                mark.start.coerceIn(0, paragraph.length),
                                mark.end.coerceIn(0, paragraph.length),
                            )
                        }.trim()
                        val note = mark.note?.trim().orEmpty()
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (c.isDark) Color(0x14FFFFFF) else Color(0x0F000000))
                                .tapSurface { onPick(mark) }
                                .padding(12.dp)
                                .testTag("drawer-row-$index"),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                Modifier
                                    .width(4.dp)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(markerColor(mark.color)),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    preview(raw, 60),
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = c.text,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (note.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        preview(note, 50),
                                        fontFamily = Cairo,
                                        fontSize = 11.5.sp,
                                        color = c.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The first words of a passage, cut at a word rather than mid-word. */
private fun preview(text: String, max: Int): String {
    if (text.length <= max) return text
    val cut = text.take(max)
    val space = cut.lastIndexOf(' ')
    val kept = if (space > max / 2) cut.take(space) else cut
    return kept.trimEnd().trimEnd('،', '؛', ',') + "…"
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
