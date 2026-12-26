package com.soliman.ktoob.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.data.SampleLibrary
import com.soliman.ktoob.ui.components.BookCover
import com.soliman.ktoob.ui.components.GlassCard
import com.soliman.ktoob.ui.components.GlassPill
import com.soliman.ktoob.ui.components.HairlineProgress
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme

@Composable
fun ExploreScreen(
    books: List<Book>,
    query: String,
    onQuery: (String) -> Unit,
    category: String,
    onCategory: (String) -> Unit,
    onOpenBook: (String) -> Unit,
    onPlay: (String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val c = KtoobPalette.colors
    val filtered = books.filter { b ->
        (category == "الكل" || b.category == category) &&
            (query.isBlank() || b.title.contains(query) || b.author.contains(query))
    }

    KtoobBackdrop {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "استكشف",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = c.text,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(CircleShape)
                        .background(c.glassTop)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = c.muted, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text("ابحث عن كتاب أو مؤلف", fontFamily = Cairo, fontSize = 14.sp, color = c.muted)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQuery,
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = Cairo, fontSize = 14.sp, color = c.text),
                            cursorBrush = SolidColor(c.yellow),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(SampleLibrary.categories) { cat ->
                        GlassPill(text = cat, selected = cat == category, onClick = { onCategory(cat) })
                    }
                }
            }
            item {
                Text(
                    "${filtered.size} ملخص",
                    fontFamily = Cairo,
                    fontSize = 12.sp,
                    color = c.muted,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            items(filtered) { book ->
                BookRow(book = book, onClick = { onOpenBook(book.id) }, onPlay = { onPlay(book.id) })
            }
        }
    }
}

@Composable
fun LibraryScreen(
    books: List<Book>,
    savedIds: Set<String>,
    progress: Map<String, Float>,
    onOpenBook: (String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val c = KtoobPalette.colors
    KtoobBackdrop {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    "مكتبتي",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = c.text,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCard("${savedIds.size}", "محفوظ", Modifier.weight(1f))
                    StatCard("${progress.count { it.value > 0.05f }}", "قيد القراءة", Modifier.weight(1f))
                    StatCard("${books.size}", "في المكتبة", Modifier.weight(1f))
                }
            }
            items(books.filter { savedIds.contains(it.id) || progress.containsKey(it.id) }.ifEmpty { books.take(3) }) { book ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    padding = 12.dp,
                    corner = 22.dp,
                    onClick = { onOpenBook(book.id) },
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
                            Text(book.title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.text)
                            Text(book.author, fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
                            Spacer(Modifier.height(10.dp))
                            HairlineProgress(progress[book.id] ?: 0f)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    GlassCard(modifier = modifier, padding = 14.dp, corner = 20.dp) {
        Text(value, fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = c.text)
        Text(label, fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
    }
}
