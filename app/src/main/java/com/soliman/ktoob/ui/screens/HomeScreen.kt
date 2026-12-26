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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.SampleLibrary
import com.soliman.ktoob.ui.components.BookCover
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.GlassIconButton
import com.soliman.ktoob.ui.components.GlassPill
import com.soliman.ktoob.ui.components.HairlineProgress
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.SectionHeader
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
) {
    val c = KtoobPalette.colors
    val featured = books.firstOrNull { it.featured } ?: books.firstOrNull()

    KtoobBackdrop {
        LazyColumn(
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
                    Text(
                        "ktoob",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        maxLines = 1,
                        color = c.text,
                    )
                    Spacer(Modifier.width(10.dp))
                    HomeSearchBar(modifier = Modifier.weight(1f), onClick = onSearch)
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(Icons.Rounded.NotificationsNone, size = 40.dp)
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

            if (featured != null) {
                item {
                    FeaturedCard(featured, onClick = { onOpenBook(featured.id) }, onPlay = { onPlay(featured.id) })
                }
            }

            if (continueBook != null) {
                item { SectionHeader("كمّل من حيث وقفت") }
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        padding = 12.dp,
                        onClick = { onOpenBook(continueBook.id) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BookCover(
                                title = continueBook.title,
                                author = continueBook.author,
                                colorStart = continueBook.colorStart,
                                colorEnd = continueBook.colorEnd,
                                modifier = Modifier.width(68.dp).height(86.dp),
                                corner = 14.dp,
                                compact = true,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    continueBook.title,
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = c.text,
                                )
                                Text(
                                    "استماع · ${continueBook.readingMinutes} دقيقة متبقية",
                                    fontFamily = Cairo,
                                    fontSize = 11.sp,
                                    color = c.muted,
                                )
                                Spacer(Modifier.height(10.dp))
                                HairlineProgress(continueProgress)
                            }
                            Spacer(Modifier.width(12.dp))
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(c.yellow)
                                    .clickable { onPlay(continueBook.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }

            val homeCategories = listOf("تطوير ذات", "عادات", "إنتاجية", "علم نفس", "أعمال")
            homeCategories.forEach { cat ->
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
    val c = KtoobPalette.colors
    Box(
        Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(c.yellow, Color(0xFFFFE08A)))),
        contentAlignment = Alignment.Center,
    ) {
        Text("k", fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 22.sp, color = c.onYellow)
    }
}

@Composable
private fun FeaturedCard(book: Book, onClick: () -> Unit, onPlay: () -> Unit) {
    val c = KtoobPalette.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        padding = 14.dp,
        corner = 30.dp,
        onClick = onClick,
    ) {
        Box {
            BookCover(
                title = book.title,
                author = book.author,
                colorStart = book.colorStart,
                colorEnd = book.colorEnd,
                modifier = Modifier.fillMaxWidth().height(230.dp),
                corner = 22.dp,
                showMark = false,
            )
            Box(
                Modifier
                    .padding(14.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text("ملخص الأسبوع", fontFamily = Cairo, fontSize = 11.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(book.title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = c.text)
                Text(
                    "${book.author} · ${book.readingMinutes} دقيقة قراءة",
                    fontFamily = Cairo,
                    fontSize = 12.sp,
                    color = c.muted,
                )
            }
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Headphones, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(26.dp))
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
                    Text("${book.readingMinutes} دقيقة", fontFamily = Cairo, fontSize = 10.sp, color = c.muted)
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
    Column(Modifier.width(124.dp)) {
        Box {
            BookCover(
                title = book.title,
                author = book.author,
                colorStart = book.colorStart,
                colorEnd = book.colorEnd,
                modifier = Modifier.fillMaxWidth().height(186.dp),
                corner = 18.dp,
                showMark = false,
                showTitle = false,
            )
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .clickable(onClick = onPlay),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(18.dp))
            }
        }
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
            Text("${book.readingMinutes} دقيقة", fontFamily = Cairo, fontSize = 10.sp, color = c.onYellow)
        }
    }
}
