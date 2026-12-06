package io.github.oneuix.compose.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import io.github.oneuix.compose.theme.OneUIXTheme
import kotlinx.coroutines.delay

/*
 * 按压态：真机实测（docs/device-measurements.md）按住设置行时，整行叠一层平的灰色高亮，
 * 无涟漪、被卡片圆角裁切。浅色下卡片 #FCFCFF → #E2E2E5，约等于 10% 黑。
 * 渐入 80ms / 渐出 220ms 为 [D] 估值（录屏帧率不足以量出）。
 */

private const val MIN_SHOW_MILLIS = 150L

private fun Modifier.pressOverlay(source: MutableInteractionSource): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    // 轻点时按下到松开只有几十毫秒，页面切换又立刻开始，高亮会一闪而过。
    // 真机录屏里切换开始后旧页上那一行仍是灰的，所以按下后至少显示 [MIN_SHOW_MILLIS]，再渐出。
    var shown by remember { mutableStateOf(false) }
    var downAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(pressed) {
        if (pressed) {
            downAt = System.currentTimeMillis()
            shown = true
        } else if (shown) {
            delay((MIN_SHOW_MILLIS - (System.currentTimeMillis() - downAt)).coerceAtLeast(0L))
            shown = false
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(if (shown) 80 else 300),
        label = "press",
    )
    val color = OneUIXTheme.colors.onSurface.copy(alpha = 0.10f)
    drawBehind { if (alpha > 0f) drawRect(color, alpha = alpha) }
}

fun Modifier.oneUIXClickable(
    enabled: Boolean = true,
    role: Role? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressOverlay(source).clickable(interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick)
}

fun Modifier.oneUIXToggleable(
    value: Boolean,
    enabled: Boolean = true,
    role: Role? = null,
    onValueChange: (Boolean) -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressOverlay(source).toggleable(value = value, interactionSource = source, indication = null, enabled = enabled, role = role, onValueChange = onValueChange)
}

fun Modifier.oneUIXSelectable(
    selected: Boolean,
    enabled: Boolean = true,
    role: Role? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressOverlay(source).selectable(selected = selected, interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick)
}
