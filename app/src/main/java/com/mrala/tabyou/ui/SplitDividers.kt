package com.mrala.tabyou.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
internal fun SplitDivider(
    totalWidthPx: Float,
    onDragDelta: (Float) -> Unit
) {
    val c = LocalTabYouColors.current
    Box(
        modifier = Modifier
            .width(8.dp)
            .fillMaxHeight()
            .pointerInput(totalWidthPx) {
                detectHorizontalDragGestures { _, dragAmount ->
                    onDragDelta(dragAmount / totalWidthPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.divider)
        )
    }
}

@Composable
internal fun VerticalSplitDivider(
    totalHeightPx: Float,
    onDragDelta: (Float) -> Unit
) {
    val c = LocalTabYouColors.current
    Box(
        modifier = Modifier
            .height(8.dp)
            .fillMaxWidth()
            .pointerInput(totalHeightPx) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (totalHeightPx > 0f) onDragDelta(dragAmount / totalHeightPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .height(3.dp)
                .width(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.divider)
        )
    }
}
