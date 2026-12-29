package com.soliman.ktoob.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.lengthShort
import com.soliman.ktoob.ui.components.BookCover
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.tapSurface
import com.soliman.ktoob.ui.theme.Amiri
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme
import kotlinx.coroutines.launch

@Composable
fun BookScreen(
    book: Book,
    saved: Boolean,
    fontScale: Float,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onPlay: () -> Unit,
    onProgress: (Float) -> Unit,
    allBooks: List<Book> = emptyList(),
    onOpenBook: (String) -> Unit = {},
    onDownload: () -> Unit = {},
    downloaded: Boolean = false,
    onRead: () -> Unit = {},
) {
    val c = KtoobPalette.colors
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var tab by remember(book.id) { mutableStateOf(0) }

    val progress by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            if (total == 0) 0f else (listState.firstVisibleItemIndex + 1).toFloat() / total
        }
    }
    LaunchedEffect(progress) { onProgress(progress) }

    val hasAudio = book.audioUrls.isNotEmpty() || book.audioAsset != null
    val tags = buildList {
        if (book.category.isNotBlank()) add(book.category)
        if (book.originalTitle.isNotBlank()) add(book.originalTitle)
    }
    val suggested = allBooks.filter { it.id != book.id }
        .sortedByDescending { it.category == book.category }
        .take(8)

    KtoobBackdrop {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(top = 6.dp, bottom = 140.dp),
            ) {
                item { BackRow(onBack) }
                item { HeroRow(book, tags) }
                item { StatsRow(book) }
                item {
                    ActionRow(
                        saved = saved,
                        hasAudio = hasAudio,
                        downloaded = downloaded,
                        onSave = onToggleSave,
                        onDownload = onDownload,
                        onPlaylist = onPlay,
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, book.title)
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "«${book.title}» — ${book.author}\n${book.tagline}\nمن ktoob",
                                )
                            }
                            context.startActivity(Intent.createChooser(intent, "مشاركة الكتاب"))
                        },
                    )
                }
                item { BookTabs(tab) { tab = it } }
                when (tab) {
                    0 -> {
                        item { SummaryBody(book, fontScale) }
                        item { SuitableCard(book) }
                        if (suggested.isNotEmpty()) {
                            item { SectionTitle("مقترح لك") }
                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(suggested) { other ->
                                        SuggestedCard(other) { onOpenBook(other.id) }
                                    }
                                }
                            }
                        }
                    }
                    1 -> item { AuthorTab(book, allBooks, onOpenBook) }
                    else -> item { ReviewsTab() }
                }
            }

            BottomActions(
                hasAudio = hasAudio,
                onRead = onRead,
                onListen = onPlay,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun BackRow(onBack: () -> Unit) {
    val c = KtoobPalette.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Start,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xCCFFFFFF))
                .border(1.dp, c.glassBorder, CircleShape)
                .tapSurface(onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.ArrowForward, contentDescription = "رجوع", tint = c.text, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HeroRow(book: Book, tags: List<String>) {
    val c = KtoobPalette.colors
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 20.dp, top = 2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box {
            BookCover(
                title = book.title,
                author = book.author,
                colorStart = book.colorStart,
                colorEnd = book.colorEnd,
                coverUrl = book.coverUrl,
                modifier = Modifier.width(132.dp).height(198.dp),
                corner = 16.dp,
                showMark = false,
                showTitle = false,
            )
            Row(
                Modifier.align(Alignment.TopEnd).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MiniBadge("ملخص كتاب")
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                book.title,
                fontFamily = Cairo,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 36.sp,
                color = c.text,
            )
            Spacer(Modifier.height(10.dp))
            Text(book.author, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.yellow)
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tags.take(2).forEach { tag ->
                    Text(
                        tag,
                        fontFamily = Cairo,
                        fontSize = 11.5.sp,
                        color = c.muted,
                        maxLines = 2,
                        lineHeight = 16.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (c.isDark) Color(0x14FFFFFF) else Color(0xB3FFFFFF))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniBadge(text: String) {
    Text(
        text,
        fontFamily = Cairo,
        fontWeight = FontWeight.Bold,
        fontSize = 9.sp,
        color = Color.White,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xB314141A))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun StatsRow(book: Book) {
    val c = KtoobPalette.colors
    val audioMinutes = book.audioUrls.size
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatCell(
            icon = Icons.Rounded.MenuBook,
            value = "${book.readingMinutes}",
            unit = "دقيقة قراءة",
            modifier = Modifier.weight(1f),
        )
        VerticalDivider()
        StatCell(
            icon = Icons.Rounded.Schedule,
            value = "${book.words}",
            unit = "كلمة",
            modifier = Modifier.weight(1f),
        )
        VerticalDivider()
        StatCell(
            icon = Icons.Rounded.Headphones,
            value = if (audioMinutes > 0) "$audioMinutes" else "—",
            unit = if (audioMinutes > 0) "مقطع صوتي" else "بدون صوت",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun VerticalDivider() {
    val c = KtoobPalette.colors
    Box(Modifier.width(1.dp).height(34.dp).background(c.hairline))
}

@Composable
private fun StatCell(icon: ImageVector, value: String, unit: String, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = c.muted, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(value, fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = c.text)
        }
        Spacer(Modifier.height(3.dp))
        Text(unit, fontFamily = Cairo, fontSize = 10.5.sp, color = c.muted)
    }
}

@Composable
private fun ActionRow(
    saved: Boolean,
    hasAudio: Boolean,
    downloaded: Boolean,
    onSave: () -> Unit,
    onDownload: () -> Unit,
    onPlaylist: () -> Unit,
    onShare: () -> Unit,
) {
    val c = KtoobPalette.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        ActionCircle(
            label = if (saved) "في مكتبتي" else "أضف لمكتبتي",
            icon = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            active = saved,
            onClick = onSave,
        )
        if (hasAudio) {
            ActionCircle(
                label = if (downloaded) "اتحمّل" else "تحميل",
                icon = if (downloaded) Icons.Rounded.DownloadDone else Icons.Rounded.FileDownload,
                active = downloaded,
                onClick = onDownload,
            )
            ActionCircle(label = "قائمة تشغيل", icon = Icons.Rounded.PlaylistPlay, onClick = onPlaylist)
        }
        ActionCircle(label = "مشاركة", icon = Icons.Rounded.Share, onClick = onShare)
    }
}

@Composable
private fun ActionCircle(
    label: String,
    icon: ImageVector,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val c = KtoobPalette.colors
    Column(Modifier.width(78.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (active) c.yellow.copy(alpha = 0.22f) else Color.Transparent)
                .border(1.dp, if (active) c.yellow else c.hairline, CircleShape)
                .tapSurface(onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = if (active) c.yellow else c.text, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            fontFamily = Cairo,
            fontSize = 10.5.sp,
            color = if (active) c.yellow else c.muted,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BookTabs(selected: Int, onSelect: (Int) -> Unit) {
    val c = KtoobPalette.colors
    val tabs = listOf("عن الكتاب", "المؤلف", "آراء القراء")
    Column {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            tabs.forEachIndexed { index, title ->
                val on = index == selected
                Column(
                    Modifier.tapSurface { onSelect(index) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        title,
                        fontFamily = Cairo,
                        fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 14.sp,
                        color = if (on) c.text else c.muted,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .width(if (on) 28.dp else 0.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(c.yellow),
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
    }
}

@Composable
private fun SummaryBody(book: Book, fontScale: Float) {
    val c = KtoobPalette.colors
    val first = book.sections.firstOrNull() ?: return
    // Only a taste of the idea here: four lines, then the whole summary is in the reader
    // behind the «قراءة» button.
    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(
            first.heading,
            fontFamily = Cairo,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = c.text,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Text(
            first.paragraphs.firstOrNull().orEmpty(),
            fontFamily = Amiri,
            fontWeight = FontWeight.Normal,
            fontSize = (17 * fontScale).sp,
            lineHeight = (30 * fontScale).sp,
            color = c.text.copy(alpha = 0.92f),
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SuitableCard(book: Book) {
    val c = KtoobPalette.colors
    // What he writes for the book in the dashboard wins; without it the app writes the
    // lines from the category, the tagline and the reading time.
    val rows = book.suitableFor.filter { it.isNotBlank() }.take(6).ifEmpty {
        buildList {
            if (book.category.isNotBlank()) add("لمن يشتغل على ${book.category}")
            if (book.tagline.isNotBlank()) add(book.tagline)
            add("لمن عنده ${book.readingMinutes} دقيقة قراءة")
        }.filter { it.isNotBlank() }.take(3)
    }
    if (rows.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (c.isDark) Color(0x14FFFFFF) else c.yellow.copy(alpha = 0.10f))
                .border(1.dp, if (c.isDark) Color(0x14FFFFFF) else c.yellow.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                .padding(16.dp),
        ) {
            Text("مناسب ل", fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = c.text)
            Spacer(Modifier.height(10.dp))
            rows.forEach { row ->
                Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = c.yellow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    // A long line (his tagline can be a whole sentence) wraps inside the card
                    // instead of running past its edge.
                    Text(
                        row,
                        fontFamily = Cairo,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        color = c.text.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val c = KtoobPalette.colors
    Text(
        text,
        fontFamily = Cairo,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        color = c.text,
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp),
        textAlign = TextAlign.Right,
    )
}

@Composable
private fun SuggestedCard(book: Book, onClick: () -> Unit) {
    val c = KtoobPalette.colors
    Column(Modifier.width(118.dp).tapSurface(onClick)) {
        BookCover(
            title = book.title,
            author = book.author,
            colorStart = book.colorStart,
            colorEnd = book.colorEnd,
            coverUrl = book.coverUrl,
            modifier = Modifier.fillMaxWidth().height(168.dp),
            corner = 14.dp,
            showMark = false,
            showTitle = false,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            book.title,
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = c.text,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = c.muted, modifier = Modifier.size(11.dp))
            Spacer(Modifier.width(4.dp))
            Text(book.lengthShort(), fontFamily = Cairo, fontSize = 10.sp, color = c.muted)
        }
    }
}

@Composable
private fun AuthorTab(book: Book, allBooks: List<Book>, onOpenBook: (String) -> Unit) {
    val c = KtoobPalette.colors
    val byAuthor = allBooks.filter { it.author == book.author && it.id != book.id }
    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(c.yellow.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    book.author.trim().take(1),
                    fontFamily = Amiri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = c.text,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(book.author, fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = c.text)
                Text(
                    if (byAuthor.isEmpty()) "صاحب «${book.title}»" else "${byAuthor.size + 1} ملخصات في ktoob",
                    fontFamily = Cairo,
                    fontSize = 11.5.sp,
                    color = c.muted,
                )
            }
        }
        if (byAuthor.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("ملخصات تانية للمؤلف", fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = c.text)
            Spacer(Modifier.height(10.dp))
            byAuthor.forEach { other ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp).tapSurface { onOpenBook(other.id) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BookCover(
                        title = other.title,
                        author = other.author,
                        colorStart = other.colorStart,
                        colorEnd = other.colorEnd,
                        coverUrl = other.coverUrl,
                        modifier = Modifier.width(46.dp).height(66.dp),
                        corner = 10.dp,
                        compact = true,
                        showMark = false,
                        showTitle = false,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(other.title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = c.text)
                }
            }
        }
    }
}

@Composable
private fun ReviewsTab() {
    val c = KtoobPalette.colors
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("لسه مفيش آراء على الكتاب ده", fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.text)
        Spacer(Modifier.height(6.dp))
        Text(
            "أول ما يبدأ القراء يكتبوا رأيهم، هيظهر هنا.",
            fontFamily = Cairo,
            fontSize = 12.sp,
            color = c.muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BottomActions(
    hasAudio: Boolean,
    onRead: () -> Unit,
    onListen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = KtoobPalette.colors
    Box(
        modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.22f to c.bg,
                    1f to c.bg,
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent)
                    .border(1.2.dp, if (c.isDark) Color(0x33FFFFFF) else Color(0x33000000), CircleShape)
                    .tapSurface(onRead),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = c.text, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("قراءة", fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.text)
                }
            }
            if (hasAudio) {
                Box(
                    Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(c.yellow)
                        .tapSurface(onListen),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Headphones, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("استماع", fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = c.onYellow)
                    }
                }
            }
        }
    }
}
@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeMode: (String) -> Unit,
    fontScale: Float,
    onFontScale: (Float) -> Unit,
    accountEmail: String? = null,
    accountName: String? = null,
    onOpenAccount: () -> Unit = {},
    onPrivacy: () -> Unit = {},
    onShowGuide: () -> Unit = {},
    onBack: (() -> Unit)? = null,
) {
    val c = KtoobPalette.colors
    KtoobBackdrop {
        LazyColumn(
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        com.soliman.ktoob.ui.components.KtoobBackButton(onBack)
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(
                        "الإعدادات",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (onBack != null) 26.sp else 30.sp,
                        color = c.text,
                    )
                }
            }
            item {
                com.soliman.ktoob.ui.components.GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 18.dp,
                    corner = 24.dp,
                    onClick = onOpenAccount,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (accountEmail == null) "حسابك" else (accountName ?: accountEmail),
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = c.text,
                            )
                            Text(
                                if (accountEmail == null)
                                    "سجّل بحساب جوجل عشان تقدمك يرجع لك على أي موبايل. اختياري تمامًا."
                                else accountEmail,
                                fontFamily = Cairo,
                                fontSize = 11.sp,
                                color = c.muted,
                            )
                        }
                        Icon(
                            androidx.compose.material.icons.Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = c.muted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            item {
                SettingCard("المظهر") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("فاتح", "غامق", "تلقائي").forEach { mode ->
                            com.soliman.ktoob.ui.components.GlassPill(
                                text = mode,
                                selected = themeMode == mode,
                                onClick = { onThemeMode(mode) },
                            )
                        }
                    }
                }
            }
            item {
                SettingCard("حجم خط القراءة") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("أ", fontFamily = Amiri, fontSize = 14.sp, color = c.muted)
                        androidx.compose.material3.Slider(
                            value = fontScale,
                            onValueChange = onFontScale,
                            valueRange = 0.85f..1.35f,
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                        )
                        Text("أ", fontFamily = Amiri, fontSize = 24.sp, color = c.muted)
                    }
                }
            }
            item {
                com.soliman.ktoob.ui.components.GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 18.dp,
                    corner = 24.dp,
                    onClick = onPrivacy,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "سياسة الخصوصية",
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = c.text,
                            )
                            Text(
                                "إيه اللي بنحفظه وليه، وإزاي تحذفه",
                                fontFamily = Cairo,
                                fontSize = 11.sp,
                                color = c.muted,
                            )
                        }
                        com.soliman.ktoob.ui.components.RowChevron()
                    }
                }
            }
            item {
                com.soliman.ktoob.ui.components.GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 18.dp,
                    corner = 24.dp,
                    onClick = onShowGuide,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "إزاي تستخدم التطبيق",
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = c.text,
                            )
                            Text(
                                "سحب قايمة التظليلات، وتظليل الكلام",
                                fontFamily = Cairo,
                                fontSize = 11.sp,
                                color = c.muted,
                            )
                        }
                        com.soliman.ktoob.ui.components.RowChevron()
                    }
                }
            }
            item {
                SettingCard("عن ktoob") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.soliman.ktoob.R.drawable.ic_ktoob_mark),
                            contentDescription = null,
                            modifier = Modifier.size(58.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("ktoob", fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = c.text)
                            Text("ملخصات كتب، تقراها وتسمعها", fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "مكتبة ملخصات كتب عربية، مقروءة ومسموعة. الملخصات مكتوبة بكلماتنا، والكتب الأصلية متاحة من ناشريها.",
                        fontFamily = Cairo,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = c.muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "الإصدار ${com.soliman.ktoob.BuildConfig.VERSION_NAME} · ${com.soliman.ktoob.BuildConfig.GIT_SHA}",
                        fontFamily = Cairo,
                        fontSize = 11.sp,
                        color = c.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingCard(title: String, content: @Composable () -> Unit) {
    val c = KtoobPalette.colors
    com.soliman.ktoob.ui.components.GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 18.dp,
        corner = 24.dp,
    ) {
        Text(title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.text)
        Spacer(Modifier.height(12.dp))
        content()
    }
}
