package com.soliman.ktoob.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.data.Book
import com.soliman.ktoob.ui.components.BookCover
import com.soliman.ktoob.ui.components.GlassIconButton
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme

fun formatTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val m = total / 60
    val s = total % 60
    return "%d:%02d".format(m, s)
}

@Composable
fun PlayerScreen(
    book: Book,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    speed: Float,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onSpeed: () -> Unit,
    onSkip: (Long) -> Unit,
    onClose: () -> Unit,
    onDownload: () -> Unit,
) {
    val c = KtoobPalette.colors
    Box(Modifier.fillMaxSize().background(c.bg)) {
        // Colour wash taken from the book artwork.
        Box(
            Modifier
                .fillMaxWidth()
                .height(760.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color(book.colorEnd).copy(alpha = 0.45f), Color.Transparent),
                        radius = 1200f,
                    )
                )
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Icons.Rounded.KeyboardArrowDown, onClick = onClose)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("قيد التشغيل", fontFamily = Cairo, fontSize = 10.sp, color = c.muted)
                    Text("ملخص صوتي", fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = c.text)
                }
                GlassIconButton(Icons.Rounded.Download, onClick = onDownload)
            }

            Spacer(Modifier.weight(0.55f))
            BookCover(
                title = book.title,
                author = book.author,
                colorStart = book.colorStart,
                colorEnd = book.colorEnd,
                coverUrl = book.coverUrl,
                modifier = Modifier.width(215.dp).height(275.dp),
                corner = 26.dp,
            )
            Spacer(Modifier.weight(0.3f))

            Text(book.title, fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = c.text, textAlign = TextAlign.Center)
            Text(book.author, fontFamily = Cairo, fontSize = 12.sp, color = c.muted)

            Spacer(Modifier.height(18.dp))
            Slider(
                value = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
                onValueChange = onSeek,
                colors = SliderDefaults.colors(
                    thumbColor = c.yellow,
                    activeTrackColor = c.yellow,
                    inactiveTrackColor = if (c.isDark) Color(0x33FFFFFF) else Color(0x22000000),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(positionMs), fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
                Text(formatTime(if (durationMs > 0) durationMs else book.readingMinutes * 60_000L), fontFamily = Cairo, fontSize = 11.sp, color = c.muted)
            }

            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillButton(icon = Icons.Rounded.Speed, label = if (speed % 1f == 0f) "${speed.toInt()}×" else "${speed}×", onClick = onSpeed)
                GlassIconButton(Icons.Rounded.Replay10, size = 52.dp, onClick = { onSkip(-10_000) })
                Box(
                    Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(c.yellow)
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = c.onYellow,
                        modifier = Modifier.size(40.dp),
                    )
                }
                GlassIconButton(Icons.Rounded.Forward10, size = 52.dp, onClick = { onSkip(10_000) })
                PillButton(icon = Icons.Rounded.Download, label = "أوفلاين", onClick = onDownload)
            }

            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (c.isDark) Color(0x14FFFFFF) else Color(0x8CFFFFFF))
                    .padding(14.dp),
            ) {
                Column {
                    Text("التسجيل بصوت صاحب التطبيق", fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = c.text)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (!book.hasAudio && durationMs == 0L)
                            "التسجيل هيظهر هنا أول ما ترفعه من لوحة التحكم. لحد ما يترفع، تقدر تقرا الملخص كامل من صفحة الكتاب."
                        else
                            "التسجيل متاح أوفلاين بعد التنزيل.",
                        fontFamily = Cairo,
                        fontSize = 11.sp,
                        lineHeight = 18.sp,
                        color = c.muted,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun PillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val c = KtoobPalette.colors
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (c.isDark) Color(0x14FFFFFF) else Color(0x8CFFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = c.text, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontFamily = Cairo, fontSize = 11.sp, color = c.text)
    }
}
