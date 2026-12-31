package de.hauskauf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal actual fun AppVerticalScrollbar(state: LazyListState, modifier: Modifier) {
    val layout by remember(state) { derivedStateOf { state.layoutInfo } }
    Canvas(modifier.width(6.dp).fillMaxHeight()) {
        val total = layout.totalItemsCount
        val visible = layout.visibleItemsInfo
        if (total <= visible.size || visible.isEmpty()) return@Canvas

        val viewport = layout.viewportSize.height.toFloat().coerceAtLeast(1f)
        val averageItem = visible.sumOf { it.size }.toFloat() / visible.size
        val content = averageItem * total
        val thumbHeight = (viewport * (viewport / content)).coerceAtLeast(22.dp.toPx()).coerceAtMost(viewport)
        val maxStart = (total - visible.size).coerceAtLeast(1)
        val first = visible.first()
        val progress = ((first.index + first.offset / averageItem) / maxStart).coerceIn(0f, 1f)
        val top = progress * (viewport - thumbHeight)
        drawRoundRect(
            color = Color(0x26003D39),
            topLeft = Offset(0f, 0f),
            size = Size(size.width, viewport),
            cornerRadius = CornerRadius(size.width / 2f)
        )
        drawRoundRect(
            color = Color(0xAA006A60),
            topLeft = Offset(0f, top),
            size = Size(size.width, thumbHeight),
            cornerRadius = CornerRadius(size.width / 2f)
        )
    }
}
