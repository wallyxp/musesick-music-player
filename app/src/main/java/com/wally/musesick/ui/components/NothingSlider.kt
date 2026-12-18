package com.wally.musesick.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.wally.musesick.ui.theme.NothingBorder
import com.wally.musesick.ui.theme.NothingRed

@Composable
fun NothingSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val haptics = rememberAppHaptics()
    var isDragging by remember { mutableFloatStateOf(-1f) }
    var lastHapticBucket by remember { mutableIntStateOf(-1) }

    val displayValue = if (isDragging >= 0f) isDragging else value.coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                    haptics.perform(AppHapticKind.TICK)
                    onValueChange(fraction)
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { offset ->
                        val frac = (offset.x / size.width).coerceIn(0f, 1f)
                        isDragging = frac
                        lastHapticBucket = (frac * 20f).toInt()
                        haptics.perform(AppHapticKind.TICK)
                    },
                    onDragEnd = {
                        if (isDragging >= 0f) {
                            haptics.perform(AppHapticKind.TICK)
                            onValueChange(isDragging)
                            isDragging = -1f
                        }
                        lastHapticBucket = -1
                    },
                    onDragCancel = {
                        isDragging = -1f
                        lastHapticBucket = -1
                    },
                    onDrag = { change, _ ->
                        val frac = (change.position.x / size.width).coerceIn(0f, 1f)
                        isDragging = frac
                        val bucket = (frac * 20f).toInt()
                        if (bucket != lastHapticBucket) {
                            lastHapticBucket = bucket
                            haptics.perform(AppHapticKind.SEGMENT_TICK)
                        }
                    }
                )
            }
    ) {
        val centerY = size.height / 2f
        val trackHeight = 2.dp.toPx()
        val thumbRadius = 4.5.dp.toPx()

        // Background track
        drawLine(
            color = NothingBorder,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = trackHeight
        )

        // Active track (Nothing Red)
        val activeEnd = size.width * displayValue
        drawLine(
            color = NothingRed,
            start = Offset(0f, centerY),
            end = Offset(activeEnd, centerY),
            strokeWidth = trackHeight
        )

        // Scrubber thumb
        drawCircle(
            color = NothingRed,
            radius = thumbRadius,
            center = Offset(activeEnd, centerY)
        )
    }
}

