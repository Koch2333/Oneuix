package io.github.oneuix.compose.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import kotlinx.coroutines.launch
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/** 实测 sesl_button_corner_radius = 18dp、sesl_button_text_size = 15sp（labelLarge）。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun OneuixButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    // One UI 不用涟漪：与列表行一致，按下时叠一层平的高亮（pressOverlay）。
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
    Button(
        onClick = onClick, modifier = modifier
            .heightIn(min = OneuixTheme.dimensions.buttonMinHeight)
            .clip(RoundedCornerShape(OneuixTheme.dimensions.buttonCornerRadius))
            .pressOverlay(source, onTop = true, recoil = OneuixRecoil.Button),
        enabled = enabled,
        interactionSource = source,
        shape = RoundedCornerShape(OneuixTheme.dimensions.buttonCornerRadius),
        contentPadding = PaddingValues(
            horizontal = OneuixTheme.dimensions.roundButtonPaddingHorizontal,
            vertical = 12.dp,
        ),
        content = content,
    )
    }
}

@Composable
public fun OneuixCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(OneuixTheme.dimensions.cardCornerRadius),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier, shape = shape, color = OneuixTheme.colors.surface) {
        Column(content = content)
    }
}

/**
 * 传 null 表示纯展示（不可交互）。整行负责点按切换时，传入回调并设 [tapToToggle] = false：
 * 点按交给行，开关只处理拖动。
 *
 * 几何取自 sesl_switch_track_* / sesl_switch_thumb_on|off.xml：轨道 35x20dp、圆角 10dp；
 * 滑块 = 16dp 实心圆（gray_L1）+ 外套 20dp、2dp 描边的圆环（环从 8dp 到 10dp，紧贴轨道边缘），
 * 描边色开启时同轨道主色、关闭时 #8C8C8C（≈ 轨道灰），所以视觉上没有"白圈外一圈线"。
 * 触控区在轨道外上下 12dp、左右 6dp。
 */
@Composable
public fun OneuixSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tapToToggle: Boolean = true,
) {
    val dimensions = OneuixTheme.dimensions
    val colors = OneuixTheme.colors
    val extras = OneuixTheme.extras
    // SESL SwitchCompat：THUMB_ANIMATION_DURATION_ABOVE_M = 300ms，PathInterpolator(0.22, 0.25, 0, 1)（= Elastic50）；同时支持手指拖动滑块。
    val anim = remember { androidx.compose.animation.core.Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked) { anim.animateTo(if (checked) 1f else 0f, androidx.compose.animation.core.tween(300, easing = io.github.oneuix.compose.theme.OneuixMotion.Elastic50)) }
    val progress = anim.value
    val scope = rememberCoroutineScope()
    // SESL SwitchCompat.setChecked：切换时 semGetVibrationIndex(27)
    val haptics = rememberOneuixHaptics()
    val userChange: ((Boolean) -> Unit)? = onCheckedChange?.let { change -> { on: Boolean -> haptics.perform(OneuixHaptic.Switch, on); change(on) } }
    val currentChange = rememberUpdatedState(userChange)
    val currentChecked = rememberUpdatedState(checked)
    val rtl = LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val tapped by source.collectIsPressedAsState()
    var dragging by remember { androidx.compose.runtime.mutableStateOf(false) }
    val pressed = tapped || dragging
    val halo by animateFloatAsState(if (pressed) 1f else 0f, androidx.compose.animation.core.tween(if (pressed) io.github.oneuix.compose.theme.OneuixMotion.RecoilPressMillis else io.github.oneuix.compose.theme.OneuixMotion.RecoilReleaseMillis, easing = if (pressed) io.github.oneuix.compose.theme.OneuixMotion.RecoilPress else io.github.oneuix.compose.theme.OneuixMotion.Elastic50), label = "halo")
    val travelPx = with(androidx.compose.ui.platform.LocalDensity.current) { (dimensions.switchWidth - dimensions.switchTrackHeight).toPx() }
    val interaction = if (onCheckedChange != null) {
        (if (tapToToggle) modifier.toggleable(value = checked, interactionSource = source, indication = null, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange) else modifier)
            .pointerInput(enabled, travelPx, rtl) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = {
                        dragging = false
                        val on = anim.value > 0.5f
                        scope.launch { anim.animateTo(if (on) 1f else 0f, androidx.compose.animation.core.tween(300, easing = io.github.oneuix.compose.theme.OneuixMotion.Elastic50)) }
                        if (on != currentChecked.value) currentChange.value?.invoke(on)
                    },
                    onDragCancel = { dragging = false; scope.launch { anim.animateTo(if (currentChecked.value) 1f else 0f) } },
                ) { change, dx ->
                    change.consume()
                    val delta = dx / travelPx * (if (rtl) -1f else 1f)
                    scope.launch { anim.snapTo((anim.value + delta).coerceIn(0f, 1f)) }
                }
            }
    } else {
        modifier
    }
    Canvas(
        modifier = interaction
            .padding(horizontal = 6.dp, vertical = 12.dp)
            .size(width = dimensions.switchWidth, height = dimensions.switchTrackHeight)
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        val trackHeight = size.height
        val activeColor = extras.progressColor
        drawRoundRect(
            color = lerp(extras.switchTrackOff, activeColor, progress),
            cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
            size = size,
        )
        val thumbRadius = dimensions.switchThumbSize.toPx() / 2f
        val inset = (trackHeight - thumbRadius * 2f) / 2f
        val visualProgress = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) 1f - progress else progress
        val centerX = inset + thumbRadius + (size.width - 2f * (inset + thumbRadius)) * visualProgress
        // 按下光晕：sesl_switch_recoil_background_* = SeslRecoilDrawable(radius 13.5dp, sesl_ripple_color_*)
        if (halo > 0f) {
            drawCircle(color = extras.ripple.copy(alpha = extras.ripple.alpha * halo), radius = 13.5.dp.toPx(), center = Offset(centerX, trackHeight / 2f))
        }
        drawCircle(
            color = Color(0xFFFCFCFF),
            radius = thumbRadius,
            center = Offset(centerX, trackHeight / 2f),
        )
        // 20dp 圆环、2dp 描边：环在白色实心圆之外（8dp→10dp），颜色贴近轨道，因此看起来只是轨道的一部分
        val stroke = dimensions.switchThumbStroke.toPx()
        drawCircle(
            color = lerp(extras.switchThumbOffStroke, activeColor, progress),
            radius = thumbRadius + stroke / 2f,
            center = Offset(centerX, trackHeight / 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
        )
    }
}

/**
 * 实测 SESL 单选按钮（sesl_btn_radio_to_on_000 / _026）：32dp 画布、外圈半径 9dp
 * （描边 1.5dp，colorControlNormal = #CC99999E）、选中后外圈转主色并加深到 2dp、内点半径 5dp。
 */
@Composable
public fun OneuixRadioButton(
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val progress by animateFloatAsState(targetValue = if (selected) 1f else 0f, label = "radio")
    val primary = OneuixTheme.colors.primary
    val ring = OneuixTheme.extras.radioRing
    Canvas(
        modifier = modifier
            .size(OneuixTheme.dimensions.radioSize)
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = lerp(ring, primary, progress),
            radius = 9.dp.toPx(),
            center = center,
            style = Stroke(width = (1.5f + 0.5f * progress).dp.toPx()),
        )
        val dotRadius = 5.dp.toPx() * progress
        if (dotRadius > 0f) {
            drawCircle(color = primary, radius = dotRadius, center = center)
        }
    }
}
