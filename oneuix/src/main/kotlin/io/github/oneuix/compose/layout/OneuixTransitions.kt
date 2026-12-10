package io.github.oneuix.compose.layout

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import io.github.oneuix.compose.theme.OneuixMotion

/**
 * 页面切换，取自 sesl_fragment_open_* / sesl_fragment_close_*：
 * - 进入二级页：新页从右侧滑入 450ms cubic(0.22,0.5,0,1)；旧页同步左移 33.3% 并在 150ms 内线性淡出。
 * - 返回：旧页从 -33.3% 回到原位 400ms cubic(0.22,0.25,0,1) 并 150ms 淡入；当前页向右滑出 400ms。
 * 用于 `AnimatedContent(transitionSpec = { if (前进) OneuixTransitions.forward() else OneuixTransitions.backward() })`。
 * RTL 下方向自动镜像由调用方根据 LayoutDirection 传入 [rtl]。
 */
public object OneuixTransitions {
    public fun forward(rtl: Boolean = false): ContentTransform {
        val dir = if (rtl) -1 else 1
        val slide = tween<IntOffset>(OneuixMotion.PageOpenMillis, easing = OneuixMotion.PageOpen)
        return (slideInHorizontally(slide) { it * dir } togetherWith
            (slideOutHorizontally(slide) { -(it * OneuixMotion.PageUnderlayFraction).toInt() * dir } +
                fadeOut(tween(OneuixMotion.PageFadeMillis, easing = LinearEasing))))
            .apply { targetContentZIndex = 1f }
    }

    public fun backward(rtl: Boolean = false): ContentTransform {
        val dir = if (rtl) -1 else 1
        val slide = tween<IntOffset>(OneuixMotion.PageCloseMillis, easing = OneuixMotion.Elastic50)
        return ((slideInHorizontally(slide) { -(it * OneuixMotion.PageUnderlayFraction).toInt() * dir } +
            fadeIn(tween(OneuixMotion.PageFadeMillis, easing = LinearEasing))) togetherWith
            slideOutHorizontally(slide) { it * dir })
            .apply { targetContentZIndex = -1f }
    }
}
