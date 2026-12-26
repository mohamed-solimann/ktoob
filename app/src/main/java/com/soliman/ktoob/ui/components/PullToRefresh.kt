package com.soliman.ktoob.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.soliman.ktoob.ui.theme.KtoobPalette
import kotlinx.coroutines.launch

/**
 * Pull-to-refresh that runs on our own palette instead of Material's indicator.
 * Pulling past the threshold calls [onRefresh]; the caller owns the fetch and
 * flips [isRefreshing] back when it is done.
 */
@Composable
fun KtoobPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val threshold = with(density) { 62.dp.toPx() }
    val maxPull = with(density) { 130.dp.toPx() }
    val pull = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val connection = remember(threshold, maxPull) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.Drag && available.y < 0 && pull.value > 0f) {
                    val next = (pull.value + available.y).coerceAtLeast(0f)
                    val used = next - pull.value
                    scope.launch { pull.snapTo(next) }
                    return Offset(0f, used)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.Drag && available.y > 0f && !isRefreshing) {
                    val next = (pull.value + available.y * 0.55f).coerceAtMost(maxPull)
                    scope.launch { pull.snapTo(next) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull.value >= threshold && !isRefreshing) {
                    onRefresh()
                    pull.animateTo(threshold)
                    return Velocity(0f, available.y)
                }
                if (pull.value > 0f) pull.animateTo(0f)
                return Velocity.Zero
            }
        }
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            pull.animateTo(threshold)
        } else if (pull.value > 0f) {
            pull.animateTo(0f)
        }
    }

    Box(modifier.fillMaxSize().nestedScroll(connection)) {
        // The content moves with the finger so the indicator has room above it
        // instead of landing on the search bar.
        Box(Modifier.fillMaxSize().graphicsLayer { translationY = pull.value }) {
            content()
        }
        val progress = (pull.value / threshold).coerceIn(0f, 1f)
        if (pull.value > 1f || isRefreshing) {
            RefreshIndicator(
                progress = progress,
                refreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .graphicsLayer {
                        translationY = if (isRefreshing) 0f else pull.value * 0.7f
                        alpha = if (isRefreshing) 1f else progress.coerceIn(0f, 1f)
                    },
            )
        }
    }
}

@Composable
private fun RefreshIndicator(progress: Float, refreshing: Boolean, modifier: Modifier = Modifier) {
    val c = KtoobPalette.colors
    val spin = rememberInfiniteTransition(label = "refresh-spin")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "refresh-angle",
    )
    Canvas(modifier.size(38.dp)) {
        drawCircle(color = if (c.isDark) Color(0xCC16161A) else Color(0xFFFFFFFF))
        drawCircle(
            color = if (c.isDark) Color(0x1FFFFFFF) else Color(0x14000000),
            style = Stroke(width = 2.5.dp.toPx()),
        )
        val pad = 9.dp.toPx()
        val start = if (refreshing) angle - 90f else -90f
        val sweep = if (refreshing) 120f else 340f * progress
        if (sweep > 0.5f) {
            drawArc(
                color = c.yellow,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = Size(size.width - pad * 2, size.height - pad * 2),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}
