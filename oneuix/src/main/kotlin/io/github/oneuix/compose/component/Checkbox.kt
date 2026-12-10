package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/*
 * 时间线逐项取自 sesl_btn_check（animated-selector）→ sesl_btn_check_to_on_024 的 7 个 target：
 * - s3 / s3s1 / s3s2 整体缩放：0–133ms 1→0.8（cubic 0.5,0,0.82,1），133–283ms 0.8→1（cubic 0.1,0,0.12,1）
 * - Check_inCircle_0（短边 + 实心圆）：66ms 起 66ms 线性淡入；路径在 82/99/115ms 三帧把短边画满
 * - Check_inCircle_1（完整勾）：116ms 起完全不透明；长边在 149–299ms 间 10 帧画出，步长逐帧递减（减速）
 * 取消勾选（_002 / *_reverse）是同一时间线倒放，因此这里用一个 0–300ms 的时间值驱动所有属性。
 */
private const val TOTAL_MS = 300f
private val ShrinkEasing = CubicBezierEasing(0.5f, 0f, 0.82f, 1f)
private val GrowEasing = CubicBezierEasing(0.1f, 0f, 0.12f, 1f)
private val LongLegEasing = CubicBezierEasing(0.2f, 0.5f, 0.4f, 1f)

private fun scaleAt(t: Float): Float = when {
    t < 133f -> 1f - 0.2f * ShrinkEasing.transform(t / 133f)
    t < 283f -> 0.8f + 0.2f * GrowEasing.transform((t - 133f) / 150f)
    else -> 1f
}

/**
 * One UI 圆形勾选框，几何取自 sesl_btn_check_to_on_000 / _026（32dp 画布，矢量缩放 0.25）：
 * 未选为半径 9dp、1.5dp 描边的外圈（?colorControlNormal）；已选为半径 10dp 的主色实心圆 + 镂空勾号。
 */
@Composable
public fun OneuixCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val time = remember { Animatable(if (checked) TOTAL_MS else 0f) }
    LaunchedEffect(checked) {
        val target = if (checked) TOTAL_MS else 0f
        val remaining = kotlin.math.abs(target - time.value).toInt()
        time.animateTo(target, tween(remaining, easing = LinearEasing))
    }
    val primary = OneuixTheme.colors.primary
    val ring = OneuixTheme.extras.radioRing
    val interaction = if (onCheckedChange != null) {
        modifier.toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
    } else modifier
    Canvas(
        interaction
            .size(OneuixTheme.dimensions.radioSize)
            .alpha(if (enabled) 1f else 0.4f)
            // 勾号是镂空，需要离屏合成
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val t = time.value
        val c = Offset(size.width / 2f, size.height / 2f)
        scale(scaleAt(t), pivot = c) {
            // 外圈：始终存在，被 10dp 实心圆盖住即视为消失
            drawCircle(ring, radius = 9.dp.toPx(), center = c, style = Stroke(1.5.dp.toPx()))
            val fillAlpha = when {
                t < 66f -> 0f
                t < 116f -> ((t - 66f) / 66f).coerceIn(0f, 1f)
                else -> 1f
            }
            if (fillAlpha <= 0f) return@scale
            drawCircle(primary, radius = 10.dp.toPx(), center = c, alpha = fillAlpha)
            // 勾号中心线（由 _026 路径换算到 dp，相对圆心）
            val u = 1.dp.toPx()
            val a = Offset(c.x - 5.1f * u, c.y - 0.7f * u)
            val v = Offset(c.x - 0.97f * u, c.y + 3.0f * u)
            val b = Offset(c.x + 5.0f * u, c.y - 2.4f * u)
            val short = ((t - 66f) / (115f - 66f)).coerceIn(0f, 1f)
            val long = if (t < 149f) 0f else LongLegEasing.transform(((t - 149f) / (299f - 149f)).coerceIn(0f, 1f))
            val path = Path().apply {
                moveTo(a.x, a.y)
                lineTo(a.x + (v.x - a.x) * short, a.y + (v.y - a.y) * short)
                if (short >= 1f && long > 0f) lineTo(v.x + (b.x - v.x) * long, v.y + (b.y - v.y) * long)
            }
            drawPath(
                path,
                color = primary,
                style = Stroke(width = 1.85.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                blendMode = BlendMode.Clear,
            )
        }
    }
}
