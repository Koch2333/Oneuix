package io.github.oneuix.compose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlin.math.abs

/**
 * One UI 滚轮选择器（SeslNumberPicker 的 spinner 模式）：
 * 宽 90dp（sesl_number_picker_spinner_width）、每行 56dp（sesl_number_picker_spinner_edit_text_height）、
 * 文字 28sp（sesl_time_picker_spinner_text_size）、颜色 text2；选中行背后 #0D000000 高亮（sesl_number_picker_text_highlight_color）。
 * 显示 3 行、上下行随距离淡出缩小，滑动结束吸附到整行。淡出幅度为 [D]。
 */
@Composable
public fun OneuixNumberPicker(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    wrap: Boolean = false,
    label: (Int) -> String = { it.toString().padStart(2, '0') },
) {
    val count = range.last - range.first + 1
    val total = if (wrap) count * 1000 else count
    val start = if (wrap) count * 500 + (value - range.first) else value - range.first
    val state = rememberLazyListState(initialFirstVisibleItemIndex = start)
    val fling = rememberSnapFlingBehavior(state)
    val itemHeight = 56.dp
    val current by rememberUpdatedState(onValueChange)
    // SESL SeslNumberPicker：滚过每一个值都振动（semGetVibrationIndex(32)）
    val haptics = rememberOneuixHaptics()
    LaunchedEffect(state) {
        snapshotFlow {
            val info = state.layoutInfo
            val center = info.viewportStartOffset + info.viewportSize.height / 2f
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - center) }?.index
        }.distinctUntilChanged().drop(1).collect { if (state.isScrollInProgress) haptics.perform(OneuixHaptic.Picker) }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }.distinctUntilChanged().collect { scrolling ->
            if (!scrolling) {
                val info = state.layoutInfo
                val center = info.viewportStartOffset + info.viewportSize.height / 2f
                val centered = info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - center) } ?: return@collect
                current(range.first + centered.index % count)
            }
        }
    }
    Box(modifier.width(90.dp).height(itemHeight * 3), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(if (isDark()) androidx.compose.ui.graphics.Color(0x1AFFFFFF) else androidx.compose.ui.graphics.Color(0x0D000000), RoundedCornerShape(12.dp)),
        )
        LazyColumn(
            state = state,
            flingBehavior = fling,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(total) { index ->
                val v = range.first + index % count
                Box(
                    Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val info = state.layoutInfo
                            val center = info.viewportStartOffset + info.viewportSize.height / 2f
                            val item = info.visibleItemsInfo.firstOrNull { it.index == index }
                            val d = if (item == null) 1f else (abs(item.offset + item.size / 2f - center) / item.size).coerceIn(0f, 1.5f)
                            alpha = 1f - 0.6f * (d / 1.5f).coerceAtMost(1f)
                            val s = 1f - 0.15f * (d / 1.5f).coerceAtMost(1f)
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label(v), fontSize = 28.sp, color = OneuixTheme.colors.onSurface)
                }
            }
        }
    }
}

@Composable
private fun isDark(): Boolean = OneuixTheme.colors.background.let { it.red + it.green + it.blue < 1.5f }
