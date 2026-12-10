package io.github.oneuix.compose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * 下拉刷新（SeslSwipeRefreshLayout）：圆形底板 sesl_swipe_refresh_background_*（#FAFAFF / #252528）
 * 中放四点环 [OneuixCircularProgressIndicator]，随下拉距离下移并淡入，松手后停在顶部转动。
 * 底板 40dp 与下移距离为 [D]（SeslSwipeRefreshLayout 的尺寸写在代码里）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun OneuixPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    val dark = isDarkBackground()
    // SESL SwipeRefreshLayout.moveSpinner：拉过触发阈值时振动（semGetVibrationIndex(108)）
    val haptics = rememberOneuixHaptics()
    val armed = remember { booleanArrayOf(false) }
    androidx.compose.runtime.LaunchedEffect(state) {
        androidx.compose.runtime.snapshotFlow { state.distanceFraction >= 1f }.collect { over ->
            if (over && !armed[0] && !isRefreshing) haptics.perform(OneuixHaptic.Refresh)
            armed[0] = over
        }
    }
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            val fraction = if (isRefreshing) 1f else state.distanceFraction.coerceIn(0f, 1.2f)
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        translationY = fraction * 72.dp.toPx() - 40.dp.toPx()
                        alpha = fraction.coerceAtMost(1f)
                    }
                    .size(40.dp)
                    .shadow(4.dp, CircleShape)
                    .background(if (dark) Color(0xFF252528) else Color(0xFFFAFAFF), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                OneuixCircularProgressIndicator()
            }
        },
        content = content,
    )
}

@Composable
private fun isDarkBackground(): Boolean =
    io.github.oneuix.compose.theme.OneuixTheme.colors.background.let { it.red + it.green + it.blue < 1.5f }
