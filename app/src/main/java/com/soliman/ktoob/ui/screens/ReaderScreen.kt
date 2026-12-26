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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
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
@Composable
fun ReaderScreen(
    book: Book,
    fontScale: Float,
    onBack: () -> Unit,
    onListen: () -> Unit,
) {
    val c = KtoobPalette.colors
    val listState = rememberLazyListState()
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
                            Column(Modifier.weight(1f)) {
                                Text(
                                    book.title,
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = c.text,
                                )
                                Text(
                                    "الملخص الكامل · ${book.readingMinutes} دقيقة",
                                    fontFamily = Cairo,
                                    fontSize = 11.sp,
                                    color = c.muted,
                                )
                            }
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
                            book.author,
                            fontFamily = Cairo,
                            fontSize = 12.sp,
                            color = c.muted,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Spacer(Modifier.height(20.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
                        Spacer(Modifier.height(18.dp))
                    }
                }
                book.sections.forEach { section ->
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
                            section.paragraphs.forEach { paragraph ->
                                Text(
                                    paragraph,
                                    fontFamily = Amiri,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = (18 * fontScale).sp,
                                    lineHeight = (33 * fontScale).sp,
                                    color = c.text.copy(alpha = 0.93f),
                                    modifier = Modifier.padding(bottom = 14.dp),
                                )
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
