package com.soliman.ktoob.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints

/**
 * Paragraph text with character-level marking.
 *
 * Compose's own selection does not expose the selected range to the app, so this
 * measures the paragraph itself, maps touches to character offsets with
 * [TextLayoutResult.getOffsetForPosition], paints the marked ranges line by line,
 * and draws the selection with handles. RTL is handled by the layout: offsets and
 * boxes come from the same text layout the reader draws, so a selection in Arabic
 * text (with tashkeel) maps to the characters the person sees under the finger.
 *
 * A long press without movement reports the offset under the finger, so a hold on an
 * existing mark opens that mark and a hold anywhere else marks the whole paragraph;
 * a long press then drag reports only the range between the two offsets.
 */
@Composable
fun HighlightableText(
    text: String,
    style: TextStyle,
    ranges: List<Pair<IntRange, Color>>,
    selectionColor: Color,
    handleColor: Color,
    onRangeSelected: (Int, Int) -> Unit,
    onHold: (Int) -> Unit,
    modifier: Modifier = Modifier,
    previewSelection: IntRange? = null,
    flash: IntRange? = null,
) {
    val measurer = rememberTextMeasurer(cacheSize = 32)
    var dragging by remember { mutableStateOf<IntRange?>(null) }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val widthPx = constraints.maxWidth
        val layout = remember(text, style, widthPx) {
            measurer.measure(
                text = AnnotatedString(text),
                style = style,
                constraints = Constraints(maxWidth = widthPx),
            )
        }
        val heightDp = with(LocalDensity.current) { layout.size.height.toDp() }
        val shown = dragging ?: previewSelection
        Box(
            Modifier
                .fillMaxWidth()
                .height(heightDp)
                .drawBehind {
                    ranges.forEach { (range, color) -> drawRange(layout, range, color) }
                    // A short flash after jumping to a mark from the list, so it is
                    // obvious which passage the person landed on.
                    flash?.let { drawRange(layout, it, handleColor.copy(alpha = 0.55f)) }
                    if (shown != null) {
                        drawRange(layout, shown, selectionColor)
                        drawHandles(layout, shown, handleColor)
                    }
                    drawText(layout, topLeft = Offset.Zero)
                }
                .pointerInput(text, layout) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        // A scroll that starts before the long press wins here: the
                        // helper returns null and we leave the page alone.
                        val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                        longPress.consume()
                        val anchor = layout.getOffsetForPosition(longPress.position)
                        var current = anchor
                        var moved = false
                        dragging = anchor..anchor
                        var committed = false
                        fun commit() {
                            if (committed) return
                            committed = true
                            val picked = dragging
                            dragging = null
                            if (picked == null) return
                            if (!moved || picked.first == picked.last) {
                                // The offset under the finger, so the reader can tell
                                // whether the hold landed on a mark that already exists.
                                onHold(anchor)
                            } else {
                                onRangeSelected(picked.first, picked.last + 1)
                            }
                        }
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val offset = layout.getOffsetForPosition(change.position)
                                if (offset != current) {
                                    current = offset
                                    moved = true
                                    dragging = minOf(anchor, current)..maxOf(anchor, current)
                                }
                                // Consume so the scroll container cannot take the
                                // gesture away after the long press has started.
                                change.consume()
                                if (!change.pressed) break
                            }
                        } finally {
                            // Runs on lift and also if the gesture is cancelled, so a
                            // selection is never lost between finger and sheet.
                            commit()
                        }
                    }
                },
        )
    }
}

/** One line-by-line band for a character range, so a wrapped range looks continuous. */
private fun DrawScope.drawRange(result: TextLayoutResult, range: IntRange, color: Color) {
    val start = range.first.coerceIn(0, result.layoutInput.text.length)
    val end = (range.last + 1).coerceIn(0, result.layoutInput.text.length)
    if (start >= end) return
    var lineTop = Float.NaN
    var lineBottom = 0f
    var left = Float.MAX_VALUE
    var right = -Float.MAX_VALUE
    fun flush() {
        if (left < right && !lineTop.isNaN()) {
            drawRoundRect(
                color = color,
                topLeft = Offset(left, lineTop),
                size = Size(right - left, (lineBottom - lineTop).coerceAtLeast(1f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
            )
        }
        lineTop = Float.NaN
        lineBottom = 0f
        left = Float.MAX_VALUE
        right = -Float.MAX_VALUE
    }
    for (i in start until end) {
        val box = result.getBoundingBox(i)
        if (box.width <= 0.01f && box.height <= 0.01f) continue
        if (!lineTop.isNaN() && (box.top < lineTop - 1f || box.bottom > lineBottom + 1f)) flush()
        if (lineTop.isNaN()) {
            lineTop = box.top
            lineBottom = box.bottom
        } else {
            lineTop = minOf(lineTop, box.top)
            lineBottom = maxOf(lineBottom, box.bottom)
        }
        left = minOf(left, box.left)
        right = maxOf(right, box.right)
    }
    flush()
}

/** Two small handles at the ends of the selection, drawn below the text line. */
private fun DrawScope.drawHandles(result: TextLayoutResult, range: IntRange, color: Color) {
    val startBox = result.getBoundingBox(range.first.coerceIn(0, result.layoutInput.text.length - 1))
    val endBox = result.getBoundingBox((range.last).coerceIn(0, result.layoutInput.text.length - 1))
    listOf(startBox, endBox).forEach { box: Rect ->
        val x = if (box.width > 0) box.left + box.width / 2f else box.left
        val y = box.bottom
        drawCircle(color = color, radius = 9f, center = Offset(x, y + 14f))
        drawRect(
            color = color,
            topLeft = Offset(x - 2f, y),
            size = Size(4f, 16f),
        )
    }
}
