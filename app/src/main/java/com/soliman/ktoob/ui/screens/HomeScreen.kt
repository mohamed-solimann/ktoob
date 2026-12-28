package com.soliman.ktoob.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.Episode
import com.soliman.ktoob.data.HomeSections
import com.soliman.ktoob.data.fitCardImage
import com.soliman.ktoob.data.formatLength
import com.soliman.ktoob.data.lengthLabel
import com.soliman.ktoob.data.lengthShort
import com.soliman.ktoob.data.Podcast
import com.soliman.ktoob.data.PodcastCardStyle
import com.soliman.ktoob.data.PodcastSection
import com.soliman.ktoob.data.SampleLibrary
import com.soliman.ktoob.ui.components.BookCover
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.GlassIconButton
import com.soliman.ktoob.ui.components.GlassPill
import com.soliman.ktoob.ui.components.HairlineProgress
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.KtoobPullToRefresh
import com.soliman.ktoob.ui.components.SectionHeader
import com.soliman.ktoob.ui.components.tapSurface
import com.soliman.ktoob.ui.theme.Amiri
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme

@Composable
fun HomeScreen(
    books: List<Book>,
    continueBook: Book?,
    continueProgress: Float,
    selectedCategory: String,
    onCategory: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    onPlay: (String) -> Unit,
    onSearch: () -> Unit,
    podcasts: List<Podcast> = emptyList(),
    podcastSections: List<PodcastSection> = emptyList(),
    sections: List<String> = HomeSections.DEFAULT_HOME_SECTIONS,
    onOpenPodcast: (String) -> Unit = {},
    onPlayEpisode: (Podcast, Episode) -> Unit = { _, _ -> },
    listState: LazyListState = rememberLazyListState(),
    carouselIntervalMs: Long = 5000L,
    refreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    refreshMessage: String? = null,
) {
    val c = KtoobPalette.colors
    // The banner cards at the top are the books marked "مميز" in the dashboard, in the
    // order the library gives them. With none marked the first book stands in, so the
    // top of the screen is never empty.
    val featuredBooks = books.filter { it.featured }.ifEmpty { listOfNotNull(books.firstOrNull()) }
    // The dashboard can split the podcasts into several rows and give each row its own
    // card style. A library that predates that, or one where every row was deleted,
    // still gets one row holding every show.
    val podRows = podcastSections.ifEmpty {
        if (podcasts.isEmpty()) emptyList()
        else listOf(PodcastSection("podcasts", "بودكاست", PodcastCardStyle.POSTER, podcasts))
    }

    KtoobBackdrop {
      KtoobPullToRefresh(isRefreshing = refreshing, onRefresh = onRefresh) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 12.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandMark(size = 38.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "ktoob",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            lineHeight = 20.sp,
                            maxLines = 1,
                            color = c.text,
                        )
                        // The Arabic name sits centred right under the wordmark, pulled up
                        // so the two words read as one lockup rather than two lines.
                        Text(
                            "كتووب",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            maxLines = 1,
                            color = c.muted,
                            modifier = Modifier.offset(y = (-9).dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    HomeSearchBar(modifier = Modifier.weight(1f), onClick = onSearch)
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(Icons.Rounded.NotificationsNone, size = 40.dp)
                }
            }

            if (refreshMessage != null) {
                item {
                    Text(
                        refreshMessage,
                        fontFamily = Cairo,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = c.muted,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(SampleLibrary.categories) { cat ->
                        GlassPill(text = cat, selected = cat == selectedCategory, onClick = { onCategory(cat) })
                    }
                }
            }

            // The dashboard decides which sections the home screen shows and in what
            // order. Each key draws exactly one block, and a key with nothing behind it
            // (no featured book yet, no podcasts uploaded yet) simply draws nothing.
            sections.forEach { key ->
                when {
                    key == HomeSections.FEATURED && featuredBooks.isNotEmpty() -> item {
                        FeaturedCarousel(
                            books = featuredBooks,
                            intervalMs = carouselIntervalMs,
                            onOpenBook = onOpenBook,
                            onPlay = onPlay,
                        )
                    }

                    key == HomeSections.CONTINUE && continueBook != null -> {
                        item { SectionHeader("كمّل من حيث وقفت") }
                        item {
                            ContinueCard(
                                book = continueBook,
                                progress = continueProgress,
                                onClick = { onOpenBook(continueBook.id) },
                                onPlay = { onPlay(continueBook.id) },
                            )
                        }
                    }

                    key.startsWith(HomeSections.CATEGORY_PREFIX) -> {
                        val cat = key.removePrefix(HomeSections.CATEGORY_PREFIX)
                        val list = books.filter { it.category == cat }
                        if (list.isNotEmpty()) {
                            item { CategorySectionHeader(cat, onClick = { onCategory(cat) }) }
                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(list) { book ->
                                        PortraitBookCard(
                                            book = book,
                                            onClick = { onOpenBook(book.id) },
                                            onPlay = { onPlay(book.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    key == HomeSections.AUTHORS -> {
                        item { CategorySectionHeader("المؤلفون", onClick = onSearch) }
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(books.map { it.author to it.authorPhotoUrl }.distinct()) { (author, photo) ->
                                    AuthorAvatar(author, photo, onClick = onSearch)
                                }
                            }
                        }
                    }

                    key == HomeSections.PODCASTS && podRows.isNotEmpty() -> {
                        podRows.forEach { row ->
                            item { CategorySectionHeader(row.title, onClick = onSearch) }
                            item {
                                // The row always scrolls sideways and the next card peeks
                                // in from the edge. How wide the cards are is the row's
                                // own choice, set from the dashboard.
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(row.podcasts) { pod ->
                                        when (row.style) {
                                            PodcastCardStyle.POSTER -> PosterPodcastCard(
                                                podcast = pod,
                                                onClick = { onOpenPodcast(pod.id) },
                                                onPlay = { onPlayEpisode(pod, pod.episodes.first()) },
                                            )
                                            PodcastCardStyle.COMPACT -> CompactPodcastCard(
                                                podcast = pod,
                                                onClick = { onOpenPodcast(pod.id) },
                                                onPlay = { onPlayEpisode(pod, pod.episodes.first()) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    key == HomeSections.CATEGORIES -> {
                        item { CategorySectionHeader("الأقسام", onClick = onSearch) }
                        item { CategoriesGrid(onCategory = onCategory) }
                    }
                }
            }
        }
      }
    }
}

@Composable
private fun HomeSearchBar(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = KtoobPalette.colors
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (c.isDark) c.glassTop else Color(0xE6FFFFFF))
            .border(1.dp, c.glassBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = c.muted, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            "ابحث عن كتاب أو مؤلف",
            fontFamily = Cairo,
            fontSize = 12.sp,
            color = c.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp = 42.dp) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(id = com.soliman.ktoob.R.drawable.ktoob_book_badge),
        contentDescription = null,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f)),
    )
}

// The five banner cards at the top of the home screen. They swap on their own every
// few seconds and stop while a finger is on them, so nothing is yanked away mid-read.
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FeaturedCarousel(
    books: List<Book>,
    intervalMs: Long,
    onOpenBook: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    val c = KtoobPalette.colors
    val state = rememberPagerState(pageCount = { books.size })
    LaunchedEffect(books.size, intervalMs) {
        if (books.size < 2 || intervalMs <= 0L) return@LaunchedEffect
        while (true) {
            delay(intervalMs)
            if (!state.isScrollInProgress) {
                state.animateScrollToPage((state.currentPage + 1) % books.size)
            }
        }
    }
    Column {
        HorizontalPager(
            state = state,
            modifier = Modifier.testTag("featured-pager"),
        ) { page ->
            val book = books[page]
            // One card at a time, with the same margins as the rest of the screen, so
            // nothing of the next card leaks in at the edge.
            Box(Modifier.padding(horizontal = 20.dp)) {
                FeaturedBannerCard(
                    book = book,
                    onClick = { onOpenBook(book.id) },
                    onPlay = { onPlay(book.id) },
                )
            }
        }
        if (books.size > 1) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(books.size) { i ->
                    val on = i == state.currentPage
                    Box(
                        Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (on) 18.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (on) c.yellow else c.muted.copy(alpha = 0.3f)),
                    )
                }
            }
        }
    }
}

// A wide banner: the artwork fills the card and the words sit on it, the way the
// reference card the user sent is built.
@Composable
private fun FeaturedBannerCard(book: Book, onClick: () -> Unit, onPlay: () -> Unit) {
    val c = KtoobPalette.colors
    // A card picture made in the dashboard is drawn for this shape (1080×647), so it fills
    // the card edge to edge and carries its own words. Without one the banner falls back to
    // the book cover, which is tall, so that one is shown whole on a dimmed copy of itself
    // instead of being cropped.
    val card = book.cardImageUrl
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1080f / 647f)
            .clip(RoundedCornerShape(24.dp))
            .tapSurface(onClick),
    ) {
        BookCover(
            title = book.title,
            author = book.author,
            colorStart = book.colorStart,
            colorEnd = book.colorEnd,
            coverUrl = card ?: fitCardImage(book.coverUrl),
            coverScale = if (card != null) ContentScale.Crop else ContentScale.Fit,
            backdropUrl = if (card != null) null else book.coverUrl,
            modifier = Modifier.fillMaxSize(),
            corner = 24.dp,
            showMark = false,
            showTitle = false,
        )
        if (card == null) {
            // The words sit on the artwork, so a soft shadow under them keeps them readable
            // whatever the cover looks like.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.35f to Color.Transparent,
                            0.72f to Color.Black.copy(alpha = 0.3f),
                            1f to Color.Black.copy(alpha = 0.78f),
                        )
                    )
            )
        }
        Row(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            if (card != null) {
                // His own picture already says the title, so the card stays as he designed it.
                Spacer(Modifier.weight(1f))
            } else {
            Column(Modifier.weight(1f)) {
                Text(
                    book.title,
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 27.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White,
                )
                // The details he writes for the book in the dashboard ride on the card.
                if (book.tagline.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        book.tagline,
                        fontFamily = Cairo,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${book.author} · ${book.lengthLabel()}",
                    fontFamily = Cairo,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
            Spacer(Modifier.width(12.dp))
            }
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Headphones, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun BookRow(book: Book, onClick: () -> Unit, onPlay: () -> Unit) {
    val c = KtoobPalette.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 12.dp,
        corner = 22.dp,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BookCover(
                title = book.title,
                author = book.author,
                colorStart = book.colorStart,
                colorEnd = book.colorEnd,
                coverUrl = book.coverUrl,
                modifier = Modifier.width(68.dp).height(90.dp),
                corner = 14.dp,
                compact = true,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(book.title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.text)
                Text(book.author, fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        book.category,
                        fontFamily = Cairo,
                        fontSize = 10.sp,
                        color = c.onYellow,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(c.yellow.copy(alpha = 0.9f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(book.lengthShort(), fontFamily = Cairo, fontSize = 10.sp, color = c.muted)
                }
            }
            GlassIconButton(Icons.Rounded.PlayArrow, size = 38.dp, onClick = onPlay)
        }
    }
}


@Composable
private fun CategorySectionHeader(title: String, onClick: () -> Unit) {
    val c = KtoobPalette.colors
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.text)
        Row(
            Modifier.clip(CircleShape).clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("أكثر", fontFamily = Cairo, fontSize = 12.sp, color = c.muted)
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = null,
                tint = c.muted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun PortraitBookCard(book: Book, onClick: () -> Unit, onPlay: () -> Unit) {
    val c = KtoobPalette.colors
    Column(Modifier.width(124.dp).clip(RoundedCornerShape(18.dp)).tapSurface(onClick)) {
        BookCover(
            title = book.title,
            author = book.author,
            colorStart = book.colorStart,
            colorEnd = book.colorEnd,
            coverUrl = book.coverUrl,
            modifier = Modifier.fillMaxWidth().height(186.dp).testTag("cover-${book.id}"),
            corner = 18.dp,
            showMark = false,
            showTitle = false,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            book.title,
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = c.text,
            modifier = Modifier.clickable(onClick = onClick),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            book.author,
            fontFamily = Cairo,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = c.muted,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier
                .clip(CircleShape)
                .background(c.yellow.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(11.dp))
            Spacer(Modifier.width(4.dp))
            Text(book.lengthShort(), fontFamily = Cairo, fontSize = 10.sp, color = c.onYellow)
        }
    }
}

@Composable
private fun AuthorAvatar(name: String, photoUrl: String?, onClick: () -> Unit) {
    val c = KtoobPalette.colors
    val tints = listOf(0xFFE8C468, 0xFF9BD48C, 0xFF8FB8E0, 0xFFE59BB0, 0xFFB79BE8, 0xFF7FD3C4)
    val tint = Color(tints[kotlin.math.abs(name.hashCode()) % tints.size])
    Column(
        Modifier.width(84.dp).tapSurface(onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = if (c.isDark) 0.34f else 0.42f))
                .border(2.dp, if (c.isDark) Color(0x33FFFFFF) else Color(0xCCFFFFFF), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.trim().take(1),
                fontFamily = Amiri,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = c.text,
            )
            if (photoUrl != null) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            name,
            fontFamily = Cairo,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = c.muted,
        )
    }
}

@Composable
private fun CategoriesGrid(onCategory: (String) -> Unit) {
    val tiles = listOf(
        "تطوير ذات" to Icons.Rounded.TrendingUp,
        "عادات" to Icons.Rounded.Autorenew,
        "إنتاجية" to Icons.Rounded.Bolt,
        "علم نفس" to Icons.Rounded.Psychology,
        "أعمال" to Icons.Rounded.Work,
    )
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        tiles.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (name, icon) ->
                    CategoryTile(name, icon, Modifier.weight(1f)) { onCategory(name) }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = KtoobPalette.colors
    GlassCard(modifier = modifier.height(112.dp), padding = 12.dp, corner = 22.dp, onClick = onClick) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(c.yellow.copy(alpha = if (c.isDark) 0.18f else 0.26f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            name,
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = c.text,
        )
    }
}

/** The book the person is in the middle of, with the play button that resumes it. */
@Composable
private fun ContinueCard(
    book: Book,
    progress: Float,
    onClick: () -> Unit,
    onPlay: () -> Unit,
) {
    val c = KtoobPalette.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 12.dp,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BookCover(
                title = book.title,
                author = book.author,
                colorStart = book.colorStart,
                colorEnd = book.colorEnd,
                coverUrl = book.coverUrl,
                modifier = Modifier.width(68.dp).height(86.dp),
                corner = 14.dp,
                compact = true,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    book.title,
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = c.text,
                )
                Text(
                    // What is left of the recording, not of the reading estimate.
                    "استماع · " + (
                        book.listeningMs?.let { formatLength((it * (1f - progress)).toLong()) + " متبقية" }
                            ?: "${book.readingMinutes} دقيقة متبقية"
                        ),
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    color = c.muted,
                )
                Spacer(Modifier.height(10.dp))
                HairlineProgress(progress)
            }
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(24.dp))
            }
        }
    }
}

/**
 * The big podcast card. Wide, but never the width of the screen: the row
 * scrolls sideways and the next card peeks in from the edge. The artwork is where the
 * details live — the show name sits on the cover, and the line underneath carries how
 * many episodes there are and how long the whole thing runs, so a show with one
 * episode and a show with twelve both read at a glance.
 */
@Composable
private fun PosterPodcastCard(
    podcast: Podcast,
    onClick: () -> Unit,
    onPlay: () -> Unit,
) {
    val c = KtoobPalette.colors
    val totalMinutes = (podcast.episodes.sumOf { it.durationMs } / 60000L).toInt()
    GlassCard(
        modifier = Modifier.width(300.dp),
        padding = 10.dp,
        onClick = onClick,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(192.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(podcast.colorStart), Color(podcast.colorEnd)))),
        ) {
            if (podcast.coverUrl != null) {
                coil.compose.AsyncImage(
                    model = podcast.coverUrl,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(30.dp, 58.dp, 40.dp).forEach { barHeight ->
                        Box(
                            Modifier
                                .width(10.dp)
                                .height(barHeight)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.9f)),
                        )
                    }
                }
            }
            // The shade sits only under the words; the artwork above them stays clear.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.66f)))),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.34f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Podcasts,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text("بودكاست", fontFamily = Cairo, fontSize = 11.sp, color = Color.White)
            }
            Text(
                podcast.title,
                fontFamily = Cairo,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 26.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            )
        }
        if (podcast.description.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                podcast.description,
                fontFamily = Cairo,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = c.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                if (podcast.singleEpisode) "حلقة واحدة" else "${podcast.episodes.size} حلقات",
                fontFamily = Cairo,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = c.text,
            )
            if (totalMinutes > 0) {
                Spacer(Modifier.width(7.dp))
                Icon(
                    Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = c.muted,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("$totalMinutes دقيقة", fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
            }
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = null,
                tint = c.muted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * The small podcast card, drawn at the same size as the book cards so a row of them
 * reads like the other rows. Same show, less room: the cover carries the count and the
 * line under it says how long the whole thing runs.
 */
@Composable
private fun CompactPodcastCard(
    podcast: Podcast,
    onClick: () -> Unit,
    onPlay: () -> Unit,
) {
    val c = KtoobPalette.colors
    val totalMinutes = (podcast.episodes.sumOf { it.durationMs } / 60000L).toInt()
    Column(
        Modifier
            .width(124.dp)
            .clip(RoundedCornerShape(18.dp))
            .tapSurface(onClick),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(124.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(podcast.colorStart), Color(podcast.colorEnd)))),
        ) {
            if (podcast.coverUrl != null) {
                coil.compose.AsyncImage(
                    model = podcast.coverUrl,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(18.dp, 34.dp, 24.dp).forEach { barHeight ->
                        Box(
                            Modifier
                                .width(6.dp)
                                .height(barHeight)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White.copy(alpha = 0.9f)),
                        )
                    }
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            podcast.title,
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = c.text,
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(c.yellow.copy(alpha = 0.92f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Podcasts, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(11.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    if (podcast.singleEpisode) "حلقة" else "${podcast.episodes.size} حلقات",
                    fontFamily = Cairo,
                    fontSize = 10.sp,
                    color = c.onYellow,
                )
            }
            if (totalMinutes > 0) {
                Spacer(Modifier.width(6.dp))
                Text(
                    "$totalMinutes دقيقة",
                    fontFamily = Cairo,
                    fontSize = 10.sp,
                    color = c.muted,
                    maxLines = 1,
                )
            }
        }
    }
}

