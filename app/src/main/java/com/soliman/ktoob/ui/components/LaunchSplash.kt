package com.soliman.ktoob.ui.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.soliman.ktoob.R
import com.soliman.ktoob.ui.theme.KtoobPalette

/** Ease-out for the mark settling in. */
private fun easeOut(x: Float): Float {
    val v = x.coerceIn(0f, 1f)
    return 1f - (1f - v) * (1f - v) * (1f - v)
}

/**
 * The opening moment: the app's own mark settling onto warm paper while one amber
 * ring breathes out behind it, then the whole veil lifts.
 *
 * It is an overlay, never a gate. The app composes underneath the whole time and is
 * already usable, the clock starts with the first frame the animation can draw so a
 * slow start cannot leave a frozen picture, and the veil removes itself when done.
 * With the system animation scale at zero it falls back to a plain short fade.
 */
@Composable
fun LaunchSplash(onDone: () -> Unit, modifier: Modifier = Modifier) {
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
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(if (calm) 420 else 920, easing = LinearEasing),
        ) { value, _ -> t = value }
        onDone()
    }

    val appear = easeOut((t - 0.02f) / 0.36f)
    val ring = ((t - 0.24f) / 0.52f).coerceIn(0f, 1f)
    val fade = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)
    val scale = if (calm) 1f else 0.9f + 0.1f * appear
    val lift = if (calm) 0f else (1f - appear) * 12f

    Box(
        modifier
            .fillMaxSize()
            .testTag("splash")
            .graphicsLayer { alpha = 1f - fade }
            .background(c.bg),
        contentAlignment = Alignment.Center,
    ) {
        // Warm paper light behind the mark, amber in the light theme.
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(listOf(c.glowA, Color.Transparent))),
        )
        if (!calm && ring > 0f && ring < 1f) {
            Canvas(Modifier.size(300.dp)) {
                drawCircle(
                    color = c.yellow.copy(alpha = 0.30f * (1f - ring)),
                    radius = size.minDimension / 2f * (0.50f + 0.50f * ring),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.ic_ktoob_mark),
            contentDescription = null,
            modifier = Modifier
                .size(112.dp)
                .graphicsLayer {
                    alpha = if (calm) 1f else appear
                    scaleX = scale
                    scaleY = scale
                    translationY = lift
                },
        )
    }
}
