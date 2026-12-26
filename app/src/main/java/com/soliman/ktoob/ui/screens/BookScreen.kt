package com.soliman.ktoob.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.ui.components.BookCover
import com.soliman.ktoob.ui.components.GlassIconButton
import com.soliman.ktoob.ui.components.HairlineProgress
import com.soliman.ktoob.ui.components.KtoobBackdrop
import com.soliman.ktoob.ui.components.YellowButton
import com.soliman.ktoob.ui.theme.Amiri
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme

@Composable
fun BookScreen(
    book: Book,
    saved: Boolean,
    fontScale: Float,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onPlay: () -> Unit,
    onProgress: (Float) -> Unit,
) {
    val c = KtoobPalette.colors
    val listState = rememberLazyListState()
    val progress by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            if (total == 0) 0f else (listState.firstVisibleItemIndex + 1).toFloat() / total
        }
    }
    LaunchedEffect(progress) { onProgress(progress) }

    KtoobBackdrop {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 130.dp),
        ) {
            item {
                Box(Modifier.fillMaxWidth().height(330.dp)) {
                    BookCover(
                        title = book.title,
                        author = book.author,
                        colorStart = book.colorStart,
                        colorEnd = book.colorEnd,
                        coverUrl = book.coverUrl,
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        corner = 0.dp,
                        showMark = false,
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        GlassIconButton(Icons.Rounded.ArrowForward, onClick = onBack)
                        GlassIconButton(
                            if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            tint = if (saved) c.yellow else null,
                            onClick = onToggleSave,
                        )
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = 22.dp)) {
                    Text(
                        book.title,
                        fontFamily = Cairo,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = c.text,
                    )
                    Text(
                        "${book.author} · ${book.originalTitle}",
                        fontFamily = Cairo,
                        fontSize = 12.sp,
                        color = c.muted,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetaChip("${book.readingMinutes} دقيقة قراءة")
                        MetaChip("${book.words} كلمة")
                        MetaChip(book.category)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        YellowButton(
                            text = "استمع للملخص",
                            icon = Icons.Rounded.Headphones,
                            modifier = Modifier.weight(1f),
                            onClick = onPlay,
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                }
            }
            book.sections.forEachIndexed { index, section ->
                item {
                    Column(Modifier.padding(horizontal = 22.dp)) {
                        Text(
                            "${index + 1}. ${section.heading}",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = c.text,
                        )
                        Spacer(Modifier.height(10.dp))
                        section.paragraphs.forEach { p ->
                            Text(
                                text = p,
                                fontFamily = Amiri,
                                fontSize = (19 * fontScale).sp,
                                lineHeight = (34 * fontScale).sp,
                                color = if (c.isDark) Color(0xFFE9E3D6) else Color(0xFF221E16),
                                textAlign = TextAlign.Justify,
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Spacer(Modifier.height(18.dp))
                    }
                }
            }
            item {
                Column(Modifier.padding(22.dp)) {
                    Text(
                        "هذا ملخص بالمعنى، مكتوب بكلماتنا. الكتاب الأصلي متاح من ناشره.",
                        fontFamily = Cairo,
                        fontSize = 11.sp,
                        color = c.muted,
                    )
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 18.dp),
        ) {
            HairlineProgress(progress)
        }
    }
}

@Composable
fun MetaChip(text: String) {
    val c = KtoobPalette.colors
    Text(
        text = text,
        fontFamily = Cairo,
        fontSize = 11.sp,
        color = c.muted,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (c.isDark) c.glassTop else Color(0xCCFFFFFF))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeMode: (String) -> Unit,
    fontScale: Float,
    onFontScale: (Float) -> Unit,
) {
    val c = KtoobPalette.colors
    KtoobBackdrop {
        LazyColumn(
            contentPadding = PaddingValues(top = 18.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    "الإعدادات",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = c.text,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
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
                    Text("الإصدار 1.0.0", fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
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
