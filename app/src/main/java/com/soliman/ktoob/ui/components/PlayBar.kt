package com.soliman.ktoob.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette

/**
 * The two ways to take a book in: the words or the recording. The active side is the
 * yellow one, so the reader and the player each show where you are.
 */
@Composable
fun ListenModeSwitch(
    audioActive: Boolean,
    onText: () -> Unit,
    onAudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = KtoobPalette.colors
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xE6FFFFFF))
            .border(1.dp, if (c.isDark) Color(0x1FFFFFFF) else Color(0x66FFFFFF), RoundedCornerShape(50))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        ModeSide(
            active = !audioActive,
            icon = Icons.Rounded.MenuBook,
            label = "قراءة",
            onClick = onText,
        )
        Spacer(Modifier.width(4.dp))
        ModeSide(
            active = audioActive,
            icon = Icons.Rounded.Headphones,
            label = "استماع",
            onClick = onAudio,
        )
    }
}

@Composable
private fun ModeSide(
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val c = KtoobPalette.colors
    Box(
        Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(if (active) c.yellow else Color.Transparent)
            .tapSurface(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) c.onYellow else c.muted,
            modifier = Modifier.size(21.dp),
        )
    }
}

/**
 * The bar that stays above the bottom navigation while a recording plays, so leaving the
 * player does not lose the sound or the place in the book.
 */
@Composable
fun MiniPlayerBar(
    title: String,
    subtitle: String,
    coverUrl: String?,
    colorStart: Long,
    colorEnd: Long,
    isPlaying: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = KtoobPalette.colors
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(shape)
            .background(if (c.isDark) Color(0xF516161A) else Color(0xF7FFFFFF))
            .border(1.dp, if (c.isDark) Color(0x1FFFFFFF) else Color(0x66FFFFFF), shape)
            .tapSurface(onOpen),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(if (c.isDark) Color(0x22FFFFFF) else Color(0x14000000)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(c.yellow),
            )
        }
        // The picture sits at the start of the row, which is the right edge in Arabic, the
        // way his reference card reads.
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(
                title = title,
                author = subtitle,
                colorStart = colorStart,
                colorEnd = colorEnd,
                coverUrl = coverUrl,
                modifier = Modifier.width(38.dp).height(50.dp),
                corner = 10.dp,
                showTitle = false,
                showMark = false,
                compact = true,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = c.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    color = c.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(c.yellow)
                    .tapSurface(onPlayPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                    tint = c.onYellow,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Icon(
                Icons.Rounded.QueueMusic,
                contentDescription = "القائمة",
                tint = c.muted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
