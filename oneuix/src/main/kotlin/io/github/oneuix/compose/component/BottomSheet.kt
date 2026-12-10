package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.launch

/**
 * 底部面板（Settings 内使用的 Material BottomSheetDialog，套 One UI 圆角）：
 * 进出动画取自 design_bottom_sheet_slide_in / out：自下 20% 屏高位移 + 淡入，150ms fast_out_linear_in。
 * 顶部圆角 26dp（sesl_rounded_corner_radius）、阴影 16dp（design_bottom_sheet_modal_elevation）。
 * 可向下拖动关闭：拖过面板高度的 1/3 即收起。拖动手柄为 [D]。
 */
@Composable
public fun OneuixBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val drag = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var height by remember { mutableStateOf(1) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(150, easing = FastOutLinearInEasing)) }
    fun close() {
        if (closing) return
        closing = true
        scope.launch {
            progress.animateTo(0f, tween(150, easing = FastOutLinearInEasing))
            onDismissRequest()
        }
    }
    Dialog(onDismissRequest = { close() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        EdgeToEdgeDialogWindow()
        val back = rememberOverlayPredictiveBack(enabled = !closing) { close() }
        Box(
            Modifier
                .fillMaxSize()
                .clickable(remember { MutableInteractionSource() }, indication = null) { close() },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .onSizeChanged { height = it.height.coerceAtLeast(1) }
                    .predictiveBackScale({ back.value }, TransformOrigin(0.5f, 1f))
                    .graphicsLayer {
                        translationY = drag.value + (1f - progress.value) * size.height * 0.2f
                        alpha = progress.value
                    }
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(OneuixTheme.colors.surface)
                    .clickable(remember { MutableInteractionSource() }, indication = null) {}
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta -> scope.launch { drag.snapTo((drag.value + delta).coerceAtLeast(0f)) } },
                        onDragStopped = { velocity ->
                            if (drag.value > height / 3f || velocity > 2000f) close()
                            else drag.animateTo(0f, tween(250))
                        },
                    )
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Box(
                    Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 4.dp)
                        .background(OneuixTheme.colors.outline.copy(alpha = 0.4f), RoundedCornerShape(2.dp)),
                )
                if (title != null) {
                    Text(
                        title,
                        fontSize = 17.sp,
                        style = OneuixTheme.typography.titleMedium,
                        color = OneuixTheme.colors.onSurface,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
                    )
                }
                content()
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
