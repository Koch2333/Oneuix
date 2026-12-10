package io.github.oneuix.compose.component

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import io.github.oneuix.compose.theme.OneuixMotion
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * 浮层（对话框、底部面板）的预测性返回：手势进行中返回 0..1 的进度；
 * 松手确认时调用 [onBack]（浮层自己的退场动画接着播放），取消时进度回弹到 0。
 * Android 13 及以下没有手势进度，[onBack] 照常在按返回键时调用。
 */
@Composable
internal fun rememberOverlayPredictiveBack(enabled: Boolean, onBack: () -> Unit): Animatable<Float, AnimationVector1D> {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val currentOnBack by rememberUpdatedState(onBack)
    PredictiveBackHandler(enabled) { events ->
        try {
            events.collect { progress.snapTo(OneuixMotion.PredictiveBack.transform(it.progress)) }
            currentOnBack()
        } catch (e: CancellationException) {
            scope.launch { progress.animateTo(0f, tween(OneuixMotion.RecoilReleaseMillis, easing = OneuixMotion.Elastic50)) }
            throw e
        }
    }
    return progress
}

/** 随返回进度把浮层缩小到 90%（Material 预测性返回规范），缩放支点在 [origin]。 */
internal fun Modifier.predictiveBackScale(progress: () -> Float, origin: TransformOrigin): Modifier = graphicsLayer {
    val scale = 1f - (1f - OneuixMotion.PredictiveBackMinScale) * progress()
    scaleX = scale
    scaleY = scale
    transformOrigin = origin
}
