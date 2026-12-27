package com.soliman.ktoob.ui.components

import android.provider.Settings
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.ui.theme.Cairo
import com.soliman.ktoob.ui.theme.KtoobPalette

/**
 * What a person sees the first time they open the app: the two gestures the reader
 * has and nothing else. It covers the app until they press the button, it is stored
 * as seen the moment they do, and the same panel can be opened again from the
 * settings so forgetting the gestures is never a dead end.
 *
 * The two drawings are painted here rather than shipped as images: they stay sharp at
 * any density and they follow the light and dark palette without a second asset.
 */
@Composable
fun FirstRunGuide(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    val context = LocalContext.current
    val calm = remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f) == 0f
    }
    // A short entrance so it arrives instead of blinking on. With reduced motion it
    // is the same panel with no movement at all.
    var t by remember { mutableFloatStateOf(if (calm) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (calm) return@LaunchedEffect
        animate(0f, 1f, animationSpec = tween(240)) { value, _ -> t = value }
    }
    val appear = t.coerceIn(0f, 1f)
    val lift = (1f - appear) * 14f

    Box(
        modifier
            .fillMaxSize()
            .testTag("guide")
            .background(Color(0x88000000))
            .graphicsLayer { alpha = 0.55f + 0.45f * appear },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(horizontal = 22.dp)
                .graphicsLayer { translationY = lift }
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .drawBehind {
                    val r = CornerRadius(28.dp.toPx(), 28.dp.toPx())
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(c.cardTop, c.cardBottom)),
                        size = size,
                        cornerRadius = r,
                    )
                }
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(c.glassBorder, Color.Transparent)),
                    RoundedCornerShape(28.dp),
                )
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "حاجتين قبل ما تبدأ",
                fontFamily = Cairo,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = c.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "حاجتين بسيطين، وهتعرف تستخدمه كله.",
                fontFamily = Cairo,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = c.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(18.dp))

            GuidePoint(
                art = { DrawerArt(Modifier.size(64.dp)) },
                title = "قايمة التظليلات",
                body = "وأنت بتقرأ، اسحب بإيدك لليمين على الصفحة. القايمة هتطلع من جنب " +
                    "الشاشة وتفضل ماسكة في صباعك. اسحبها في العكس عشان تقفل.",
            )
            Spacer(Modifier.height(16.dp))
            GuidePoint(
                art = { HighlightArt(Modifier.size(64.dp)) },
                title = "تظليل الكلام",
                body = "اضغط مطوّل على أي فقرة، هتطلع لك لوحة التظليل تختار منها اللون. " +
                    "ولو مسكت وسحبت على كلام معيّن ورفعت صباعك، الكلام ده بيتظلل على طول.",
            )

            Spacer(Modifier.height(22.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.yellow)
                    .testTag("guide-dismiss")
                    .tapSurface(onDismiss)
                    .padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    "تمام",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = c.onYellow,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "هتظهر مرة واحدة بس. تقدر ترجعها من الإعدادات.",
                fontFamily = Cairo,
                fontSize = 11.sp,
                color = c.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun GuidePoint(
    art: @Composable () -> Unit,
    title: String,
    body: String,
) {
    val c = KtoobPalette.colors
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (c.isDark) Color(0x14FFFFFF) else Color(0x14000000)),
            contentAlignment = Alignment.Center,
        ) { art() }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontFamily = Cairo,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = c.text,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                body,
                fontFamily = Cairo,
                fontSize = 12.sp,
                lineHeight = 20.sp,
                color = c.muted,
            )
        }
    }
}

/** A page with the marks panel pulled part way out of the side, and a finger pulling. */
@Composable
private fun DrawerArt(modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.11f
        val pageW = w - pad * 2
        val pageH = h - pad * 2
        // The page.
        drawRoundRect(
            color = c.muted.copy(alpha = 0.45f),
            topLeft = Offset(pad, pad),
            size = Size(pageW, pageH),
            cornerRadius = CornerRadius(w * 0.09f),
            style = Stroke(width = w * 0.03f),
        )
        // The panel, part way out of the leading edge, with its rows.
        val panelW = pageW * 0.42f
        drawRoundRect(
            color = c.yellow,
            topLeft = Offset(pad, pad),
            size = Size(panelW, pageH),
            cornerRadius = CornerRadius(w * 0.09f),
        )
        val rowX = pad + panelW * 0.18f
        val rowW = panelW * 0.64f
        listOf(0.28f, 0.44f, 0.60f).forEach { f ->
            drawRoundRect(
                color = c.onYellow.copy(alpha = 0.6f),
                topLeft = Offset(rowX, pad + pageH * f),
                size = Size(rowW, pageH * 0.065f),
                cornerRadius = CornerRadius(pageH * 0.033f),
            )
        }
        // The finger, pulling the panel outwards.
        val fy = h * 0.78f
        drawLine(
            color = c.text.copy(alpha = 0.45f),
            start = Offset(pad + panelW + w * 0.03f, fy),
            end = Offset(w * 0.74f, fy),
            strokeWidth = w * 0.028f,
        )
        drawCircle(
            color = c.text.copy(alpha = 0.85f),
            radius = w * 0.072f,
            center = Offset(w * 0.80f, fy),
        )
    }
}

/** Lines of a paragraph with one of them marked, and a finger holding it. */
@Composable
private fun HighlightArt(modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.14f
        val lineH = h * 0.10f
        val rows = listOf(0.26f, 0.44f, 0.62f)
        rows.forEachIndexed { i, f ->
            val wide = if (i == 2) 0.60f else 1f
            val lineW = (w - pad * 2) * wide
            if (i == 1) {
                // The marked line: a band the width of the text, in the marker colour.
                drawRoundRect(
                    color = c.yellow,
                    topLeft = Offset(w - pad - lineW, h * f - lineH * 0.45f),
                    size = Size(lineW, lineH * 1.9f),
                    cornerRadius = CornerRadius(lineH * 0.5f),
                )
            }
            drawRoundRect(
                color = c.muted.copy(alpha = if (i == 1) 0.75f else 0.35f),
                topLeft = Offset(w - pad - lineW, h * f),
                size = Size(lineW, lineH),
                cornerRadius = CornerRadius(lineH * 0.5f),
            )
        }
        // The finger, resting on the marked line.
        drawCircle(
            color = c.text.copy(alpha = 0.85f),
            radius = w * 0.075f,
            center = Offset(w * 0.30f, h * 0.50f),
        )
    }
}
