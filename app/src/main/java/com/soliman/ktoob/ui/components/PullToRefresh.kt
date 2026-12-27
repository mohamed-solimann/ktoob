package com.soliman.ktoob.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Pull-to-refresh on our own palette.
 *
 * The pull is one plain float written straight from the scroll callbacks, so the
 * indicator and the content follow the finger without a frame of lag. Everything
 * that is not the finger is a single animation: a spring back when the pull is let
 * go early, and a spring up to the resting point when the threshold is passed. The
 * content and the indicator both settle to the same place the pull was at, so the
 * list never moves a second time when the refresh ends.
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
    val scope = rememberCoroutineScope()

    // Written synchronously by the drag, animated only when the finger is gone.
    var pull by remember { mutableFloatStateOf(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }

    fun settleTo(target: Float) {
        settleJob?.cancel()
        val from = pull
        if (from == target) return
        settleJob = scope.launch {
            animate(
                initialValue = from,
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ) { value, _ -> pull = value }
        }
    }

    val connection = remember(threshold, maxPull) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.Drag && available.y < 0f && pull > 0f) {
                    // Scrolling back up eats the pull first, exactly as far as the finger goes.
                    val next = (pull + available.y).coerceAtLeast(0f)
                    val used = next - pull
                    settleJob?.cancel()
                    pull = next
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
                    settleJob?.cancel()
                    // Resistance grows with the distance, so the pull never feels stuck.
                    val eased = available.y * (0.62f - 0.28f * (pull / maxPull).coerceIn(0f, 1f))
                    pull = (pull + eased).coerceAtMost(maxPull)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull >= threshold && !isRefreshing) {
                    onRefresh()
                    settleTo(threshold)
                } else if (pull > 0f) {
                    settleTo(0f)
                }
                return if (pull > 0f || isRefreshing) Velocity(0f, available.y) else Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                // A release with no fling still has to settle.
                if (pull >= threshold && !isRefreshing) {
                    onRefresh()
                    settleTo(threshold)
                } else if (pull > 0f) {
                    settleTo(0f)
                }
                return Velocity.Zero
            }
        }
    }

    // The caller owns the fetch: hold the resting pull while it runs, let go when it ends.
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) settleTo(threshold) else settleTo(0f)
    }

    Box(modifier.fillMaxSize().nestedScroll(connection)) {
        Box(Modifier.fillMaxSize().graphicsLayer { translationY = pull }) {
            content()
        }
        if (pull > 0f || isRefreshing) {
            val progress = (pull / threshold).coerceIn(0f, 1f)
            RefreshIndicator(
                progress = progress,
                refreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .graphicsLayer {
                        // Sits in the gap the content leaves, its bottom edge on the content's
                        // top edge, so it never lands on the search bar and never hops on release.
                        translationY = (pull - 38.dp.toPx()).coerceAtLeast(0f)
                        alpha = if (isRefreshing) 1f else progress
                        scaleX = if (isRefreshing) 1f else 0.7f + 0.3f * progress
                        scaleY = scaleX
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
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "refresh-angle",
    )
    // The arc closes as the pull approaches the threshold, so passing it reads as "go".
    val settle = remember { Animatable(1f) }
    LaunchedEffect(refreshing) {
        settle.animateTo(if (refreshing) 1f else 0f, tween(180, easing = FastOutSlowInEasing))
    }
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
