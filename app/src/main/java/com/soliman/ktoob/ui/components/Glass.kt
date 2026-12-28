package com.soliman.ktoob.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.soliman.ktoob.ui.theme.Amiri
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette
import com.soliman.ktoob.ui.theme.KtoobTheme

/** Warm paper background with two soft yellow glows behind the glass. */
@Composable
fun KtoobBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = KtoobPalette.colors
    // Painted in one pass: two radial washes, no blur layer and no edge to clip.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.bg)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(c.glowA, Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 1.45f,
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(c.glowB, Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.32f),
                        radius = size.width * 1.1f,
                    )
                )
            },
        content = content,
    )
}

/**
 * Back control for a pushed screen. RTL is the app's only direction, so this sits
 * on the leading edge (the right) and points outward. Every screen uses it, so the
 * arrow can never end up pointing at the edge it is attached to.
 */
@Composable
fun KtoobBackButton(onClick: () -> Unit, size: Dp = 40.dp) {
    val c = KtoobPalette.colors
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xCCFFFFFF))
            .border(1.dp, c.glassBorder, CircleShape)
            .tapSurface(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Rounded.ArrowForward,
            contentDescription = "رجوع",
            tint = c.text,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

/** Disclosure chevron for a row that opens something: points to the trailing edge. */
@Composable
fun RowChevron(tint: Color? = null, size: Dp = 20.dp) {
    val c = KtoobPalette.colors
    Icon(
        Icons.Rounded.ChevronLeft,
        contentDescription = null,
        tint = tint ?: c.muted,
        modifier = Modifier.size(size),
    )
}

/** Clickable with no ripple and no state layer: the surface itself is the feedback. */
@Composable
fun Modifier.tapSurface(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return this.clickable(
        interactionSource = interaction,
        indication = null,
        onClick = onClick,
    )
}

/** The core frosted surface: layered translucency, a light top edge, soft shadow. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 26.dp,
    padding: Dp = 16.dp,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = KtoobPalette.colors
    val shape = RoundedCornerShape(corner)
    // One surface, painted once: no elevation layer, no second background, nothing
    // translucent behind the text. Every card in the app goes through here.
    Column(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                val r = CornerRadius(corner.toPx(), corner.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(c.cardTop, c.cardBottom)),
                    size = size,
                    cornerRadius = r,
                )
                if (tint != null) drawRoundRect(color = tint, size = size, cornerRadius = r)
            }
            .border(1.dp, Brush.verticalGradient(listOf(c.glassBorder, Color.Transparent)), shape)
            .then(if (onClick != null) Modifier.tapSurface(onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit = {},
) {
    val c = KtoobPalette.colors
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) c.yellow else if (c.isDark) Color(0x1AFFFFFF) else Color(0xB3FFFFFF))
            .border(
                1.dp,
                if (selected) Color.Transparent else c.glassBorder,
                CircleShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(
            text = text,
            fontFamily = Cairo,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) c.onYellow else c.text,
        )
    }
}

@Composable
fun YellowButton(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val c = KtoobPalette.colors
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(c.yellow)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = c.onYellow, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.onYellow)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color? = null,
    onClick: () -> Unit = {},
) {
    val c = KtoobPalette.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (c.isDark) Color(0x1FFFFFFF) else Color(0xCCFFFFFF))
            .border(1.dp, c.glassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: c.text, modifier = Modifier.size(size * 0.45f))
    }
}

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    val c = KtoobPalette.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.text)
        if (action != null) {
            Text(
                action,
                fontFamily = Cairo,
                fontSize = 12.sp,
                color = c.muted,
                modifier = Modifier.clickable(onClick = onAction),
            )
        }
    }
}

/** Book artwork: a coloured gradient plate with the title set in the reading face. */
@Composable
fun BookCover(
    title: String,
    author: String,
    colorStart: Long,
    colorEnd: Long,
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    compact: Boolean = false,
    showMark: Boolean = true,
    showTitle: Boolean = true,
    coverUrl: String? = null,
    /** Crop fills the plate and cuts the edges; Fit shows the whole picture. */
    coverScale: ContentScale = ContentScale.Crop,
    /**
     * The same picture, blown up and dimmed behind the whole one, so a tall picture shown
     * whole in a wide card has its own colours on the sides instead of empty bars.
     */
    backdropUrl: String? = null,
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(colorStart), Color(colorEnd)),
                )
            ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0x33000000), Color(0x00000000), Color(0x66000000)))
                )
        )
        if (backdropUrl != null) {
            AsyncImage(
                model = backdropUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.55f,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (!showTitle) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = title.trim().take(1),
                    fontFamily = Amiri,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 44.sp else 64.sp,
                    color = Color.White.copy(alpha = 0.34f),
                )
            }
        }
        Column(
            Modifier.fillMaxSize().padding(if (compact) 12.dp else 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (showMark) {
                Text(
                    text = "ktoob",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 10.sp else 12.sp,
                    color = Color.White.copy(alpha = 0.75f),
                )
            } else {
                Spacer(Modifier.height(1.dp))
            }
            Column {
                if (showTitle) {
                    Text(
                        text = title,
                        fontFamily = Amiri,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 24.sp,
                        lineHeight = if (compact) 16.sp else 32.sp,
                        maxLines = if (compact) 3 else 4,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                        textAlign = TextAlign.Right,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = author,
                        fontFamily = Cairo,
                        fontSize = if (compact) 9.sp else 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }
        if (coverUrl != null) {
            AsyncImage(
                model = coverUrl,
                contentDescription = title,
                contentScale = coverScale,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun HairlineProgress(progress: Float, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    Box(
        modifier
            .height(4.dp)
            .clip(CircleShape)
            .background(if (c.isDark) Color(0x26FFFFFF) else Color(0x1F000000)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(4.dp)
                .clip(CircleShape)
                .background(c.yellow),
        )
    }
}
