package io.github.oneuix.compose.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneUIXMotion
import io.github.oneuix.compose.theme.OneUIXTheme

/**
 * One UI 圆形勾选框，几何取自 sesl_btn_check_to_on_000 / _026（32dp 画布，矢量缩放 0.25）：
 * - 未选：外圈半径 9dp、描边 1.5dp、?colorControlNormal（与单选圈同色）
 * - 已选：半径 10dp 的主色实心圆，勾号为镂空（透出底色），勾号线宽约 1.85dp、圆头
 * 过渡为 sesl_btn_check 的 26 帧 @60fps（≈433ms）：外圈淡出、实心圆放大、勾号按笔画画出。
 * 帧间插值为近似复原（逐帧路径未逐一移植）。
 */
@Composable
fun OneUIXCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(OneUIXMotion.CheckboxMillis, easing = OneUIXMotion.SineOut70),
        label = "checkbox",
    )
    val primary = OneUIXTheme.colors.primary
    val ring = OneUIXTheme.extras.radioRing
    val interaction = if (onCheckedChange != null) {
        modifier.toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
    } else modifier
    Canvas(
        interaction
            .size(OneUIXTheme.dimensions.radioSize)
            .alpha(if (enabled) 1f else 0.4f)
            // 勾号镂空需要离屏合成
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        // 外圈：前 40% 淡出
        val ringAlpha = (1f - progress / 0.4f).coerceIn(0f, 1f)
        if (ringAlpha > 0f) {
            drawCircle(ring, radius = 9.dp.toPx(), center = c, style = Stroke(1.5.dp.toPx()), alpha = ringAlpha)
        }
        // 实心圆：0→60% 从 9dp 长到 10dp 并淡入
        val fill = (progress / 0.6f).coerceIn(0f, 1f)
        if (fill > 0f) {
            drawCircle(primary, radius = (9f + fill).dp.toPx(), center = c, alpha = fill)
        }
        // 勾号：40%→100% 按笔画画出，镂空
        val check = ((progress - 0.4f) / 0.6f).coerceIn(0f, 1f)
        if (check > 0f) {
            val u = 1.dp.toPx()
            val path = Path().apply {
                moveTo(c.x - 5.1f * u, c.y - 0.7f * u)
                lineTo(c.x - 0.97f * u, c.y + 3.0f * u)
                lineTo(c.x + 5.0f * u, c.y - 2.4f * u)
            }
            val measure = PathMeasure().apply { setPath(path, false) }
            val partial = Path()
            measure.getSegment(0f, measure.length * check, partial, true)
            drawPath(
                partial,
                color = primary,
                style = Stroke(width = 1.85.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                blendMode = BlendMode.Clear,
            )
        }
    }
}
