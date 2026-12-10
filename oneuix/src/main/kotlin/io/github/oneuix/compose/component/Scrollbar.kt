package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * One UI 滚动条（sesl_scroll_thumb.xml）：宽 3dp、圆角 3dp、距内容边 10dp（layer-list right inset），
 * 颜色 sesl_scrollbar_handle_tint_color = gray_L7 #DEDEE1 / gray_D7 #5A5A5D。
 * 滚动时出现，停止后 300ms 开始淡出、250ms 淡完（ViewConfiguration 的 scrollBarDefaultDelay / scrollBarFadeDuration）。
 * 最短 40dp（sesl_fast_scroll_thumb_min_height）。
 */
public fun Modifier.oneuixScrollbar(
    state: LazyListState,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
): Modifier = scrollbarImpl(
    isScrolling = { state.isScrollInProgress },
    topPadding = topPadding,
    bottomPadding = bottomPadding,
    metrics = metrics@{ viewport ->
        val info = state.layoutInfo
        val visible = info.visibleItemsInfo
        if (visible.isEmpty() || info.totalItemsCount == 0) return@metrics null
        val avg = visible.sumOf { it.size }.toFloat() / visible.size
        val content = avg * info.totalItemsCount + info.beforeContentPadding + info.afterContentPadding
        if (content <= viewport + 1f) return@metrics null
        val offset = state.firstVisibleItemIndex * avg + state.firstVisibleItemScrollOffset
        content to offset
    },
)

/** [androidx.compose.foundation.verticalScroll] 用的版本。 */
public fun Modifier.oneuixScrollbar(
    state: ScrollState,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
): Modifier = scrollbarImpl(
    isScrolling = { state.isScrollInProgress },
    topPadding = topPadding,
    bottomPadding = bottomPadding,
    metrics = { viewport ->
        if (state.maxValue == 0 || state.maxValue == Int.MAX_VALUE) null
        else (viewport + state.maxValue) to state.value.toFloat()
    },
)

private fun Modifier.scrollbarImpl(
    isScrolling: () -> Boolean,
    topPadding: Dp,
    bottomPadding: Dp,
    metrics: (viewport: Float) -> Pair<Float, Float>?,
): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        snapshotFlow(isScrolling).collectLatest { scrolling ->
            if (scrolling) {
                alpha.snapTo(1f)
            } else if (alpha.value > 0f) {
                delay(300)
                alpha.animateTo(0f, tween(250, easing = LinearEasing))
            }
        }
    }
    val color = if (isSystemInDarkTheme()) Color(0xFF5A5A5D) else Color(0xFFDEDEE1)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    drawWithContent {
        drawContent()
        val a = alpha.value
        if (a <= 0f) return@drawWithContent
        val (content, offset) = metrics(size.height) ?: return@drawWithContent
        val top = topPadding.toPx()
        val track = size.height - top - bottomPadding.toPx()
        if (track <= 0f) return@drawWithContent
        val thumbH = (track * size.height / content).coerceIn(40.dp.toPx().coerceAtMost(track), track)
        val maxOffset = (content - size.height).coerceAtLeast(1f)
        val y = top + (track - thumbH) * (offset / maxOffset).coerceIn(0f, 1f)
        val w = 3.dp.toPx()
        val inset = 10.dp.toPx()
        val x = if (rtl) inset else size.width - inset - w
        drawRoundRect(color, Offset(x, y), Size(w, thumbH), CornerRadius(w / 2), alpha = a)
    }
}
