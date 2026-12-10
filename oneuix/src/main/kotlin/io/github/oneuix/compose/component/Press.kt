package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.flow.collectLatest

/*
 * 按压态 = SeslRecoilDrawable（平的高亮，无涟漪）+ sesl_recoil_*_selector（轻微缩小）。
 * 全部取自 Settings 16 解包资源：
 * - 高亮色 sesl_ripple_color_light #1A000000 / dark #33FFFFFF（= extras.ripple）
 * - 按下 100ms 线性（sesl_recoil_pressed），松开 350ms cubic(0.22,0.25,0,1)（sesl_recoil_released）
 * - 缩放：列表/卡片 0.98，按钮/对话框按钮 0.96
 * 轻点时 Press 与 Release 可能落在同一帧，因此直接订阅交互事件；松开时先补完 100ms 按下动画，再回弹，
 * 保证轻点也看得到完整的一次按压。
 */

/** 按压时的缩放幅度。 */
public enum class OneuixRecoil(internal val scale: Float) {
    None(1f),
    List(OneuixMotion.RecoilScaleList),
    Button(OneuixMotion.RecoilScaleButton),
}

internal fun Modifier.pressOverlay(
    source: MutableInteractionSource,
    onTop: Boolean = false,
    recoil: OneuixRecoil = OneuixRecoil.None,
): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(source) {
        val press = tween<Float>(OneuixMotion.RecoilPressMillis, easing = OneuixMotion.RecoilPress)
        val release = tween<Float>(OneuixMotion.RecoilReleaseMillis, easing = OneuixMotion.Elastic50)
        source.interactions.collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> progress.animateTo(1f, press)
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    if (progress.value < 1f) progress.animateTo(1f, press)
                    progress.animateTo(0f, release)
                }
            }
        }
    }
    val color = OneuixTheme.extras.ripple
    val scaled = if (recoil == OneuixRecoil.None) this else graphicsLayer {
        val s = 1f - (1f - recoil.scale) * progress.value
        scaleX = s
        scaleY = s
    }
    if (onTop) {
        scaled.drawWithContent { drawContent(); if (progress.value > 0f) drawRect(color, alpha = progress.value) }
    } else {
        scaled.drawBehind { if (progress.value > 0f) drawRect(color, alpha = progress.value) }
    }
}

public fun Modifier.oneuixClickable(
    enabled: Boolean = true,
    role: Role? = null,
    recoil: OneuixRecoil = OneuixRecoil.List,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressOverlay(source, recoil = recoil).clickable(interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick)
}

public fun Modifier.oneuixToggleable(
    value: Boolean,
    enabled: Boolean = true,
    role: Role? = null,
    recoil: OneuixRecoil = OneuixRecoil.List,
    onValueChange: (Boolean) -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressOverlay(source, recoil = recoil).toggleable(value = value, interactionSource = source, indication = null, enabled = enabled, role = role, onValueChange = onValueChange)
}

public fun Modifier.oneuixSelectable(
    selected: Boolean,
    enabled: Boolean = true,
    role: Role? = null,
    recoil: OneuixRecoil = OneuixRecoil.List,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    pressOverlay(source, recoil = recoil).selectable(selected = selected, interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick)
}
