package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.launch

/** 弹出菜单的一项。[checked] 为 true 时文字用主色（sesl_popup_menu_item_text_color_checked）。 */
public data class OneuixMenuItem(
    val text: String,
    val checked: Boolean = false,
    val enabled: Boolean = true,
    /** 在此项之后画分隔线（sesl_popup_menu_divider_*）。 */
    val dividerAfter: Boolean = false,
    /** 第二行说明文字（SpinnerPreference 式的带摘要选项）。 */
    val summary: String? = null,
    /** 行首图标，建议 24dp。 */
    val icon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
)

/**
 * One UI 弹出菜单 / 下拉列表（SeslMenuPopupHelper / SeslListPopupWindow）。
 * 放在锚点的父布局里（如 `Box { 锚点; OneuixPopupMenu(...) }`），默认贴锚点的右上角弹出。
 *
 * 几何（sesl_menu_popup_* / sesl_popup_menu_*）：圆角 26dp、阴影 8dp、最小宽 168dp、最大高 464dp、
 * 首末项额外上下 6dp；每项最小高 44dp、左右 24dp、上下 11.5dp、文字 16sp；
 * 分隔线左右 12dp、上下 7.25dp。背景 gray_L1 / D5。
 *
 * 动效（sesl_menu_popup_enter / exit）：缩放 0.8→1 350ms cubic(0.22,0.25,0,1) + 淡入 200ms；
 * 收起缩放到 0.8 200ms sine_in_out_33 + 淡出 200ms；缩放支点在锚点一侧。
 */
@Composable
public fun OneuixPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OneuixMenuItem>,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopEnd,
    offset: IntOffset = IntOffset.Zero,
) {
    val scale = remember { Animatable(OneuixMotion.PopupInitialScale) }
    val alpha = remember { Animatable(0f) }
    var showing by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) {
            showing = true
            launch { alpha.animateTo(1f, tween(OneuixMotion.PopupFadeMillis, easing = LinearEasing)) }
            scale.animateTo(1f, tween(OneuixMotion.PopupEnterScaleMillis, easing = OneuixMotion.Elastic50))
        } else if (showing) {
            launch { alpha.animateTo(0f, tween(OneuixMotion.PopupFadeMillis, easing = LinearEasing)) }
            scale.animateTo(OneuixMotion.PopupInitialScale, tween(OneuixMotion.PopupExitScaleMillis, easing = OneuixMotion.SineInOut33))
            showing = false
        }
    }
    if (!showing) return
    val extras = OneuixTheme.extras
    val origin = TransformOrigin(
        pivotFractionX = if (alignment == Alignment.TopStart || alignment == Alignment.BottomStart) 0f else 1f,
        pivotFractionY = if (alignment == Alignment.BottomStart || alignment == Alignment.BottomEnd) 1f else 0f,
    )
    Popup(
        alignment = alignment,
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier
                .padding(8.dp) // 给阴影留位置
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    transformOrigin = origin
                }
                .shadow(8.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(extras.popupBackground)
                .widthIn(min = 168.dp)
                .heightIn(max = 464.dp)
                .width(IntrinsicSize.Max)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
        ) {
            items.forEach { item ->
                val textColor = when {
                        !item.enabled -> OneuixTheme.colors.onSurface.copy(alpha = 0.4f)
                        item.checked -> OneuixTheme.colors.primary
                        else -> OneuixTheme.colors.onSurface
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .oneuixClickable(enabled = item.enabled, role = Role.Button, recoil = OneuixRecoil.None) {
                            item.onClick()
                            onDismissRequest()
                        }
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 24.dp, vertical = 11.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.icon != null) {
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { item.icon.invoke() }
                        Spacer(Modifier.width(16.dp))
                    }
                    Column {
                        Text(item.text, fontSize = 16.sp, color = textColor)
                        if (item.summary != null) {
                            Text(
                                item.summary,
                                fontSize = 13.sp,
                                color = OneuixTheme.colors.onSurfaceVariant.copy(alpha = if (item.enabled) 1f else 0.4f),
                            )
                        }
                    }
                }
                if (item.dividerAfter) {
                    Box(
                        Modifier
                            .padding(horizontal = 12.dp, vertical = 7.25.dp)
                            .fillMaxWidth()
                            .height(OneuixTheme.dimensions.dividerThickness)
                            .background(extras.popupDivider),
                    )
                }
            }
        }
    }
}
