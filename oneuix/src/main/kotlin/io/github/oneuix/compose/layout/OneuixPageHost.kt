package io.github.oneuix.compose.layout

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme
import androidx.compose.foundation.background
import kotlin.coroutines.cancellation.CancellationException

/**
 * 按返回栈切换页面，带 One UI 页面转场与预测性返回。不是导航框架：返回栈由调用方持有。
 *
 * - 栈变长时播放 [OneuixTransitions.forward]，变短时播放 [OneuixTransitions.backward]。
 * - Android 14+ 的预测性返回手势会“拖动”返回转场：顶层页随手指向右滑出、下层页从左侧滑入；
 *   松手确认后调用 [onBack]，并从当前位置继续播完；取消则滑回原位。
 *   旧系统上按返回键直接调用 [onBack]。
 * - 每一层页面的 rememberSaveable 状态（如列表滚动位置）在被上层覆盖时保留，返回时恢复；
 *   出栈的页面状态随即丢弃。
 *
 * 需要在应用的 `<application>` 上设置 `android:enableOnBackInvokedCallback="true"` 才能看到手势预览。
 *
 * @param backStack 当前返回栈，最后一项是显示中的页面；元素需可作为 Bundle 值（String、Int、枚举等）保存。
 * @param onBack 用户确认返回时调用，调用方应移除栈顶。栈只剩一项时不拦截返回。
 */
@Composable
public fun <T : Any> OneuixPageHost(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    require(backStack.isNotEmpty()) { "backStack must not be empty" }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val holder = rememberSaveableStateHolder()
    val transitionState = remember { SeekableTransitionState(backStack) }
    val transition = rememberTransition(transitionState, label = "OneuixPageHost")
    val currentOnBack by rememberUpdatedState(onBack)
    val currentStack by rememberUpdatedState(backStack)

    // 栈变化（入栈、普通返回、手势确认后）：从当前位置动画到新栈，并丢弃已出栈页面的状态
    LaunchedEffect(backStack) {
        if (transitionState.targetState != backStack || transitionState.currentState != backStack) {
            val previous = transitionState.currentState
            transitionState.animateTo(backStack)
            previous.indices
                .filter { it >= backStack.size || previous[it] != backStack[it] }
                .forEach { holder.removeState(pageKey(it, previous[it])) }
        }
    }

    PredictiveBackHandler(enabled = backStack.size > 1) { events ->
        val stack = currentStack
        val popped = stack.dropLast(1)
        try {
            // 返回转场带 Elastic50 缓动；按缓动的反函数换算时间进度，让页面位移与手指位移一致，而不是跑在手指前面
            events.collect { event ->
                transitionState.seekTo(inverseEasing(OneuixMotion.Elastic50, event.progress), targetState = popped)
            }
            currentOnBack()
        } catch (e: CancellationException) {
            transitionState.animateTo(stack)
        }
    }

    transition.AnimatedContent(
        // 旧页在转场中会淡出：底下垫一层主题底色，否则会露出窗口背景（深色模式下应用窗口若是浅色主题就会闪白）
        modifier = modifier.background(OneuixTheme.colors.background),
        transitionSpec = {
            if (targetState.size >= initialState.size) OneuixTransitions.forward(rtl) else OneuixTransitions.backward(rtl)
        },
        contentKey = { pageKey(it.lastIndex, it.last()) },
    ) { stack ->
        holder.SaveableStateProvider(pageKey(stack.lastIndex, stack.last())) {
            content(stack.last())
        }
    }
}

/** 数值求 [easing] 的反函数：返回 t，使 easing(t) ≈ [y]。 */
private fun inverseEasing(easing: Easing, y: Float): Float {
    var lo = 0f
    var hi = 1f
    repeat(24) {
        val mid = (lo + hi) / 2f
        if (easing.transform(mid) < y) lo = mid else hi = mid
    }
    return (lo + hi) / 2f
}

private fun pageKey(index: Int, entry: Any): String = "$index:$entry"
