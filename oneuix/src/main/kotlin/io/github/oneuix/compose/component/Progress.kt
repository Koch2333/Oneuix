package io.github.oneuix.compose.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 环状进度尺寸，实测 `sesl_progress_circle_size*` 与 `sesl_progress_circle_size_*_width`：
 * small 24dp / 3.5dp、small_title 16dp / 2.3dp、large 60dp / 8.8dp、xlarge 75dp / 10.9dp。
 */
public enum class OneuixProgressSize(public val diameter: Dp, public val strokeWidth: Dp) {
    SmallTitle(16.dp, 2.3.dp),
    Small(24.dp, 3.5.dp),
    Large(60.dp, 8.8.dp),
    XLarge(75.dp, 10.9.dp),
}

/**
 * One UI 环状加载指示器。实测 `sesl_vector_drawable_progress.xml` + `sesl_progress.xml`：
 * 96x96 视口、四颗圆点分布在半径 35 的圆周上（0°/90°/180°/270°）、
 * 每颗点半径 2.25 x scale 4 = 9（即 9/96 视口）、
 * 颜色为 `?progressCircleDotColor1`（#23C492 绿，一颗）与 `?progressCircleDotColor2`（#387AFF 蓝，三颗），
 * 整环以约 1s/圈 匀速旋转（anim1：983ms 转 354°），同时每颗点沿自身轴线向圆心收拢：
 * `anim3/anim5` 的 translateX/Y 在 500ms 内 35 → 15，再在 483ms 回到 35（sine_in_out_70）。
 */
@Composable
public fun OneuixCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: OneuixProgressSize = OneuixProgressSize.Small,
    color: Color = OneuixTheme.extras.progressColor,
    headColor: Color = OneuixTheme.extras.progressDotHead,
) {
    val transition = rememberInfiniteTransition(label = "oneuix-circular-progress")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 983, easing = LinearEasing)),
        label = "rotation",
    )
    // 0 = 外圈半径 35，1 = 收拢到 15（同一 96 视口）
    val squeeze by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 983
                0f at 0
                1f at 500 using FastOutSlowInEasing
                0f at 983 using LinearOutSlowInEasing
            },
        ),
        label = "squeeze",
    )
    Canvas(modifier.size(size.diameter)) {
        val extent = this.size.minDimension
        val center = Offset(extent / 2f, extent / 2f)
        val orbit = extent * (35f - 20f * squeeze) / 96f
        val dotRadius = extent * 9f / 96f
        for (index in 0 until 4) {
            val degrees = rotation + index * 90f
            val radians = Math.toRadians(degrees.toDouble())
            val dotCenter = Offset(
                x = center.x + orbit * cos(radians).toFloat(),
                y = center.y + orbit * sin(radians).toFloat(),
            )
            drawCircle(
                color = if (index == 0) headColor else color,
                radius = dotRadius,
                center = dotCenter,
            )
        }
    }
}

/**
 * 条形进度。实测 `sesl_progress_bar_height` = 4dp、`sesl_progress_bar_min_height` = 21dp（触控高度）；
 * 轨道色 `sesl_progress_control_color_normal`（#73C9C9CC），进度色同上。
 *
 * @param progress 0f..1f 为确定态；传 null 表示不确定态（循环滑动块）。
 */
@Composable
public fun OneuixLinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    color: Color = OneuixTheme.extras.progressColor,
    trackColor: Color = OneuixTheme.extras.progressTrack,
) {
    val height = OneuixTheme.dimensions.progressBarHeight
    val slide = if (progress == null) {
        val transition = rememberInfiniteTransition(label = "oneuix-linear-progress")
        val offset by transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 1400, easing = LinearEasing)),
            label = "slide",
        )
        offset
    } else {
        0f
    }
    Canvas(modifier.height(height).fillMaxWidth()) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, size = size, cornerRadius = radius)
        if (progress != null) {
            val fraction = progress.coerceIn(0f, 1f)
            if (fraction > 0f) {
                drawRoundRect(
                    color = color,
                    size = Size(size.width * fraction, size.height),
                    cornerRadius = radius,
                )
            }
        } else {
            val segment = size.width * 0.35f
            val start = (slide * size.width).coerceAtMost(size.width)
            val end = (start + segment).coerceAtLeast(0f)
            val clippedStart = start.coerceAtLeast(0f)
            val clippedEnd = end.coerceAtMost(size.width)
            if (clippedEnd > clippedStart) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(clippedStart, 0f),
                    size = Size(clippedEnd - clippedStart, size.height),
                    cornerRadius = radius,
                )
            }
        }
    }
}