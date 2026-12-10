package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.delay

/**
 * 长按显示的提示气泡（SeslTooltipPopup）：
 * 背景 sesl_tooltip_background_*（gray_L1 / D5）、文字 sesl_tooltip_foreground_*，
 * 圆角 22dp / 阴影 8dp（sesl_hover_popup_*），内边距 左右 16dp、上下 6.5dp（sesl_tooltip_*_padding），
 * 触摸时位于锚点上方 16dp（sesl_tooltip_y_offset_touch）；
 * 淡入 decelerate_quad / 淡出 accelerate_quad，各 150ms（sesl_config_tooltipAnimTime）。
 * 文字 14sp 与停留 1.5s 为 [D]。
 */
@Composable
public fun OneuixTooltipBox(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    var showing by remember { mutableStateOf(false) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (visible) {
            showing = true
            alpha.animateTo(1f, tween(OneuixMotion.TooltipFadeMillis, easing = LinearOutSlowInEasing))
            delay(1500)
            visible = false
        } else if (showing) {
            alpha.animateTo(0f, tween(OneuixMotion.TooltipFadeMillis, easing = FastOutLinearInEasing))
            showing = false
        }
    }
    val offsetY = with(LocalDensity.current) { -16.dp.roundToPx() }
    Box(modifier.pointerInput(Unit) { detectTapGestures(onLongPress = { visible = true }) }) {
        content()
        if (showing) {
            Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, offsetY), onDismissRequest = { visible = false }) {
                val extras = OneuixTheme.extras
                Box(
                    Modifier
                        .graphicsLayer { this.alpha = alpha.value; translationY = -size.height }
                        .padding(8.dp)
                        .shadow(8.dp, RoundedCornerShape(22.dp))
                        .background(extras.tooltipBackground, RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 6.5.dp),
                ) {
                    Text(text, fontSize = 14.sp, color = extras.tooltipContent)
                }
            }
        }
    }
}
